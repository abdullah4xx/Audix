package com.abdullah4xx.audix.data

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.compose.runtime.Immutable
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.abdullah4xx.audix.R
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

enum class DownloadTaskStatus {
    QUEUED,
    INITIALIZING,
    DOWNLOADING,
    CONVERTING,
    SAVING,
    DONE,
    CANCELLED,
    FAILED,
}

@Immutable
data class AudioDownloadTask(
    val id: String = UUID.randomUUID().toString(),
    val url: String,
    val title: String,
    val format: AudioLinkFormat,
    val quality: AudioLinkQuality,
    val estimatedBytes: Long = 0L,
    val progress: Float = 0f,
    val etaSeconds: Long = 0L,
    val status: DownloadTaskStatus = DownloadTaskStatus.QUEUED,
    val outputFileName: String = "",
    val errorMessage: String = "",
    val createdAtMs: Long = System.currentTimeMillis(),
) {
    val isActive: Boolean
        get() =
            status == DownloadTaskStatus.QUEUED ||
                status == DownloadTaskStatus.INITIALIZING ||
                status == DownloadTaskStatus.DOWNLOADING ||
                status == DownloadTaskStatus.CONVERTING ||
                status == DownloadTaskStatus.SAVING
}

/**
 * Application-scoped background download queue powered by yt-dlp & FFmpeg.
 *
 * Downloads continue seamlessly after closing the share sheet or switching screens,
 * post subtle progress notifications when permission is granted, and persist history
 * so users can review every download inside Settings → Downloads.
 */
object AudioDownloadManager {
    private const val PREFS_NAME = "audix_downloads_history"
    private const val KEY_TASKS = "tasks_json"
    private const val MAX_HISTORY = 60
    private const val CHANNEL_ID = "audix_downloads_channel"

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val processIds = ConcurrentHashMap<String, String>()
    private val _tasks = MutableStateFlow<List<AudioDownloadTask>>(emptyList())
    val tasks: StateFlow<List<AudioDownloadTask>> = _tasks.asStateFlow()

    private val _completedSeq = MutableStateFlow(0)
    val completedSeq: StateFlow<Int> = _completedSeq.asStateFlow()

    @Volatile private var loadedFromDisk = false

    fun ensureLoaded(context: Context) {
        if (loadedFromDisk) return
        synchronized(this) {
            if (loadedFromDisk) return
            val app = context.applicationContext
            val prefs = app.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val raw = prefs.getString(KEY_TASKS, null)
            val restored =
                if (!raw.isNullOrBlank()) {
                    parseTasks(raw).map { task ->
                        // Mark tasks interrupted by app termination as cancelled so UI stays accurate
                        if (task.isActive) task.copy(status = DownloadTaskStatus.CANCELLED) else task
                    }
                } else {
                    emptyList()
                }
            _tasks.value = restored
            loadedFromDisk = true
        }
    }

    fun enqueue(
        context: Context,
        url: String,
        title: String,
        format: AudioLinkFormat,
        quality: AudioLinkQuality,
        estimatedBytes: Long = 0L,
    ): AudioDownloadTask {
        val app = context.applicationContext
        ensureLoaded(app)
        ensureChannel(app)

        val task =
            AudioDownloadTask(
                url = url,
                title = title.ifBlank { SharedLinkParser.sourceDisplayName(url) },
                format = format,
                quality = quality,
                estimatedBytes = estimatedBytes,
                status = DownloadTaskStatus.QUEUED,
            )
        _tasks.update { list -> (listOf(task) + list).take(MAX_HISTORY) }
        persist(app)
        launchTask(app, task)
        return task
    }

    fun retry(context: Context, taskId: String) {
        val app = context.applicationContext
        ensureLoaded(app)
        val existing = _tasks.value.firstOrNull { it.id == taskId } ?: return
        if (existing.isActive) return
        val reset =
            existing.copy(
                status = DownloadTaskStatus.QUEUED,
                progress = 0f,
                etaSeconds = 0L,
                errorMessage = "",
                createdAtMs = System.currentTimeMillis(),
            )
        _tasks.update { list -> list.map { if (it.id == taskId) reset else it } }
        persist(app)
        launchTask(app, reset)
    }

    fun cancel(taskId: String) {
        val pid = processIds[taskId]
        if (pid != null) {
            YtDlpAudioDownloader.cancel(pid)
        } else {
            _tasks.update { list ->
                list.map { if (it.id == taskId && it.isActive) it.copy(status = DownloadTaskStatus.CANCELLED) else it }
            }
        }
    }

    fun remove(context: Context, taskId: String) {
        val app = context.applicationContext
        cancel(taskId)
        _tasks.update { list -> list.filterNot { it.id == taskId } }
        persist(app)
    }

    fun clearFinished(context: Context) {
        val app = context.applicationContext
        _tasks.update { list -> list.filter { it.isActive } }
        persist(app)
    }

    private fun launchTask(app: Context, task: AudioDownloadTask) {
        val pid = "audix_${UUID.randomUUID()}"
        processIds[task.id] = pid
        val notifId = task.id.hashCode() and 0x7FFFFFFF
        var lastNotifAt = 0L

        scope.launch {
            try {
                YtDlpAudioDownloader.downloadAudio(
                    context = app,
                    url = task.url,
                    format = task.format,
                    quality = task.quality,
                    processId = pid,
                    onState = { st ->
                        when (st) {
                            AudioDownloadState.Idle -> Unit
                            AudioDownloadState.Initializing -> {
                                updateTask(task.id) { it.copy(status = DownloadTaskStatus.INITIALIZING) }
                                postNotification(app, notifId, task.title, app.getString(R.string.share_link_init_engine), -1, ongoing = true)
                            }
                            is AudioDownloadState.Downloading -> {
                                updateTask(task.id) {
                                    it.copy(
                                        status = DownloadTaskStatus.DOWNLOADING,
                                        progress = st.progress,
                                        etaSeconds = st.etaSeconds,
                                    )
                                }
                                val now = System.currentTimeMillis()
                                if (now - lastNotifAt > 900L) {
                                    lastNotifAt = now
                                    postNotification(
                                        app,
                                        notifId,
                                        task.title,
                                        "${st.progress.toInt().coerceIn(0, 100)}%",
                                        st.progress.toInt().coerceIn(0, 100),
                                        ongoing = true,
                                    )
                                }
                            }
                            AudioDownloadState.Converting -> {
                                updateTask(task.id) { it.copy(status = DownloadTaskStatus.CONVERTING, progress = 100f) }
                                postNotification(app, notifId, task.title, app.getString(R.string.share_link_converting), -1, ongoing = true)
                            }
                            AudioDownloadState.Saving -> {
                                updateTask(task.id) { it.copy(status = DownloadTaskStatus.SAVING, progress = 100f) }
                            }
                            is AudioDownloadState.Done -> {
                                updateTask(task.id) {
                                    it.copy(
                                        status = DownloadTaskStatus.DONE,
                                        progress = 100f,
                                        etaSeconds = 0L,
                                        outputFileName = st.fileName,
                                    )
                                }
                                _completedSeq.update { it + 1 }
                                postNotification(
                                    app,
                                    notifId,
                                    task.title,
                                    app.getString(R.string.share_link_download_done, st.fileName),
                                    -1,
                                    ongoing = false,
                                )
                            }
                            AudioDownloadState.Cancelled -> {
                                updateTask(task.id) { it.copy(status = DownloadTaskStatus.CANCELLED) }
                                cancelNotification(app, notifId)
                            }
                            is AudioDownloadState.Error -> {
                                updateTask(task.id) {
                                    it.copy(
                                        status = DownloadTaskStatus.FAILED,
                                        errorMessage = st.message,
                                    )
                                }
                                postNotification(
                                    app,
                                    notifId,
                                    task.title,
                                    app.getString(R.string.share_link_download_error, st.message),
                                    -1,
                                    ongoing = false,
                                )
                            }
                        }
                    },
                )
            } finally {
                processIds.remove(task.id)
                persist(app)
            }
        }
    }

    private fun updateTask(id: String, transform: (AudioDownloadTask) -> AudioDownloadTask) {
        _tasks.update { list -> list.map { if (it.id == id) transform(it) else it } }
    }

    private fun persist(app: Context) {
        runCatching {
            val arr = JSONArray()
            _tasks.value.take(MAX_HISTORY).forEach { t ->
                arr.put(
                    JSONObject()
                        .put("id", t.id)
                        .put("url", t.url)
                        .put("title", t.title)
                        .put("format", t.format.name)
                        .put("quality", t.quality.name)
                        .put("estimatedBytes", t.estimatedBytes)
                        .put("progress", t.progress.toDouble())
                        .put("status", t.status.name)
                        .put("outputFileName", t.outputFileName)
                        .put("errorMessage", t.errorMessage)
                        .put("createdAtMs", t.createdAtMs),
                )
            }
            app.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_TASKS, arr.toString())
                .apply()
        }
    }

    private fun parseTasks(raw: String): List<AudioDownloadTask> =
        runCatching {
            val arr = JSONArray(raw)
            val result = mutableListOf<AudioDownloadTask>()
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val url = obj.optString("url", "")
                if (!SharedLinkParser.isSafeExternalUrl(url)) continue
                result.add(
                    AudioDownloadTask(
                        id = obj.optString("id", UUID.randomUUID().toString()),
                        url = url,
                        title = obj.optString("title", url),
                        format = AudioLinkFormat.entries.find { it.name == obj.optString("format") } ?: AudioLinkFormat.M4A,
                        quality = AudioLinkQuality.entries.find { it.name == obj.optString("quality") } ?: AudioLinkQuality.Q320,
                        estimatedBytes = obj.optLong("estimatedBytes", 0L),
                        progress = obj.optDouble("progress", 0.0).toFloat().coerceIn(0f, 100f),
                        status = DownloadTaskStatus.entries.find { it.name == obj.optString("status") } ?: DownloadTaskStatus.CANCELLED,
                        outputFileName = obj.optString("outputFileName", ""),
                        errorMessage = obj.optString("errorMessage", ""),
                        createdAtMs = obj.optLong("createdAtMs", 0L),
                    ),
                )
            }
            result.sortedByDescending { it.createdAtMs }
        }.getOrDefault(emptyList())

    private fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val mgr = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
            val existing = mgr.getNotificationChannel(CHANNEL_ID)
            if (existing == null) {
                val ch =
                    NotificationChannel(
                        CHANNEL_ID,
                        context.getString(R.string.dl_page_title),
                        NotificationManager.IMPORTANCE_LOW,
                    )
                mgr.createNotificationChannel(ch)
            }
        }
    }

    private fun hasNotificationPermission(context: Context): Boolean =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }

    private fun postNotification(
        context: Context,
        id: Int,
        title: String,
        text: String,
        progress: Int,
        ongoing: Boolean,
    ) {
        if (!hasNotificationPermission(context)) return
        runCatching {
            val smallIcon =
                if (ongoing) android.R.drawable.stat_sys_download
                else android.R.drawable.stat_sys_download_done
            val builder =
                NotificationCompat.Builder(context, CHANNEL_ID)
                    .setSmallIcon(smallIcon)
                    .setContentTitle(title)
                    .setContentText(text)
                    .setOnlyAlertOnce(true)
                    .setOngoing(ongoing)
                    .setAutoCancel(!ongoing)
            if (ongoing) {
                if (progress in 0..100) {
                    builder.setProgress(100, progress, false)
                } else {
                    builder.setProgress(0, 0, true)
                }
            }
            NotificationManagerCompat.from(context).notify(id, builder.build())
        }
    }

    private fun cancelNotification(context: Context, id: Int) {
        runCatching { NotificationManagerCompat.from(context).cancel(id) }
    }
}
