package com.abdullah4xx.audix.data

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.os.Build
import androidx.compose.runtime.Immutable
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.abdullah4xx.audix.R
import java.util.Locale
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

enum class DownloadNetworkMode {
    WIFI_AND_DATA,
    WIFI_ONLY,
    DATA_ONLY,
}

@Immutable
data class DownloadSettings(
    val networkMode: DownloadNetworkMode = DownloadNetworkMode.WIFI_AND_DATA,
    val maxConcurrent: Int = 2,
)

enum class DownloadTaskStatus {
    QUEUED,
    WAITING_NETWORK,
    INITIALIZING,
    DOWNLOADING,
    CONVERTING,
    SAVING,
    PAUSED,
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
    val downloadedBytes: Long = 0L,
    val totalBytes: Long = 0L,
    val progress: Float = 0f,
    val etaSeconds: Long = 0L,
    val status: DownloadTaskStatus = DownloadTaskStatus.QUEUED,
    val outputFileName: String = "",
    val errorMessage: String = "",
    val createdAtMs: Long = System.currentTimeMillis(),
) {
    val isRunningProcess: Boolean
        get() =
            status == DownloadTaskStatus.INITIALIZING ||
                status == DownloadTaskStatus.DOWNLOADING ||
                status == DownloadTaskStatus.CONVERTING ||
                status == DownloadTaskStatus.SAVING

    val isActive: Boolean
        get() =
            isRunningProcess ||
                status == DownloadTaskStatus.QUEUED ||
                status == DownloadTaskStatus.WAITING_NETWORK

    val canResume: Boolean
        get() =
            status == DownloadTaskStatus.PAUSED ||
                status == DownloadTaskStatus.CANCELLED ||
                status == DownloadTaskStatus.FAILED

    val effectiveTotalBytes: Long
        get() = totalBytes.takeIf { it > 0L } ?: estimatedBytes.coerceAtLeast(0L)
}

/**
 * Application-scoped background download queue powered by yt-dlp & FFmpeg.
 *
 * Enforces user-configured network constraints (Wi-Fi only / Mobile data only / Both),
 * bounded concurrent download slots, live downloaded/total MB telemetry, and seamless
 * pause/resume from the exact last downloaded byte (`--continue`).
 */
object AudioDownloadManager {
    private const val PREFS_NAME = "audix_downloads_history"
    private const val KEY_TASKS = "tasks_json"
    private const val KEY_NETWORK_MODE = "dl_network_mode"
    private const val KEY_MAX_CONCURRENT = "dl_max_concurrent"
    private const val MAX_HISTORY = 60
    const val CHANNEL_ID = "audix_downloads_channel"
    const val MIN_CONCURRENT = 1
    const val MAX_CONCURRENT = 4

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val processIds = ConcurrentHashMap<String, String>()
    private val pausedIntentIds = ConcurrentHashMap.newKeySet<String>()
    private val waitingIntentIds = ConcurrentHashMap.newKeySet<String>()
    private val removedIntentIds = ConcurrentHashMap.newKeySet<String>()
    private val activeTaskIds = ConcurrentHashMap.newKeySet<String>()
    private val scheduleLock = Any()

    private val _tasks = MutableStateFlow<List<AudioDownloadTask>>(emptyList())
    val tasks: StateFlow<List<AudioDownloadTask>> = _tasks.asStateFlow()

    private val _settings = MutableStateFlow(DownloadSettings())
    val settings: StateFlow<DownloadSettings> = _settings.asStateFlow()

    private val _completedSeq = MutableStateFlow(0)
    val completedSeq: StateFlow<Int> = _completedSeq.asStateFlow()

    @Volatile private var loadedFromDisk = false
    @Volatile private var networkCallbackRegistered = false

    fun ensureLoaded(context: Context) {
        if (!loadedFromDisk) {
            synchronized(this) {
                if (!loadedFromDisk) {
                    val app = context.applicationContext
                    val prefs = app.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                    val modeName = prefs.getString(KEY_NETWORK_MODE, null)
                    val savedMode =
                        DownloadNetworkMode.entries.find { it.name == modeName }
                            ?: DownloadNetworkMode.WIFI_AND_DATA
                    val savedConcurrent =
                        prefs.getInt(KEY_MAX_CONCURRENT, 2).coerceIn(MIN_CONCURRENT, MAX_CONCURRENT)
                    _settings.value = DownloadSettings(networkMode = savedMode, maxConcurrent = savedConcurrent)

                    val raw = prefs.getString(KEY_TASKS, null)
                    val restored =
                        if (!raw.isNullOrBlank()) {
                            parseTasks(raw).map { task ->
                                // Tasks interrupted when the process exited remain resumable in PAUSED state
                                if (task.isActive) task.copy(status = DownloadTaskStatus.PAUSED) else task
                            }
                        } else {
                            emptyList()
                        }
                    _tasks.value = restored
                    loadedFromDisk = true
                }
            }
        }
        registerNetworkObserver(context.applicationContext)
    }

    fun updateSettings(
        context: Context,
        transform: (DownloadSettings) -> DownloadSettings,
    ) {
        val app = context.applicationContext
        ensureLoaded(app)
        val next = transform(_settings.value).let {
            it.copy(maxConcurrent = it.maxConcurrent.coerceIn(MIN_CONCURRENT, MAX_CONCURRENT))
        }
        _settings.value = next
        app.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_NETWORK_MODE, next.networkMode.name)
            .putInt(KEY_MAX_CONCURRENT, next.maxConcurrent)
            .apply()

        if (!isNetworkAllowed(app, next.networkMode)) {
            pauseRunningForNetworkConstraint(app)
        } else {
            // Re-enable any tasks waiting for network right away
            _tasks.update { list ->
                list.map {
                    if (it.status == DownloadTaskStatus.WAITING_NETWORK) {
                        it.copy(status = DownloadTaskStatus.QUEUED)
                    } else {
                        it
                    }
                }
            }
        }
        persist(app)
        scheduleNextDownloads(app)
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
        scheduleNextDownloads(app)
        return task
    }

    fun pause(context: Context, taskId: String) {
        val app = context.applicationContext
        ensureLoaded(app)
        val target = _tasks.value.firstOrNull { it.id == taskId } ?: return
        if (!target.isActive) return

        pausedIntentIds.add(taskId)
        waitingIntentIds.remove(taskId)
        _tasks.update { list ->
            list.map {
                if (it.id == taskId) {
                    it.copy(status = DownloadTaskStatus.PAUSED, etaSeconds = 0L)
                } else {
                    it
                }
            }
        }
        persist(app)

        val pid = processIds[taskId]
        if (pid != null) {
            YtDlpAudioDownloader.cancel(pid)
        }
        val notifId = taskId.hashCode() and 0x7FFFFFFF
        cancelNotification(app, notifId)
        scheduleNextDownloads(app)
    }

    fun resume(context: Context, taskId: String) {
        val app = context.applicationContext
        ensureLoaded(app)
        ensureChannel(app)
        val existing = _tasks.value.firstOrNull { it.id == taskId } ?: return
        if (existing.isRunningProcess || existing.status == DownloadTaskStatus.DONE) return

        pausedIntentIds.remove(taskId)
        waitingIntentIds.remove(taskId)
        removedIntentIds.remove(taskId)

        val resumed =
            existing.copy(
                status = DownloadTaskStatus.QUEUED,
                etaSeconds = 0L,
                errorMessage = "",
            )
        _tasks.update { list -> list.map { if (it.id == taskId) resumed else it } }
        persist(app)
        scheduleNextDownloads(app)
    }

    fun retry(context: Context, taskId: String) {
        resume(context, taskId)
    }

    fun cancel(taskId: String) {
        pausedIntentIds.remove(taskId)
        waitingIntentIds.remove(taskId)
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
        removedIntentIds.add(taskId)
        pausedIntentIds.remove(taskId)
        waitingIntentIds.remove(taskId)
        processIds[taskId]?.let { YtDlpAudioDownloader.cancel(it) }
        _tasks.update { list -> list.filterNot { it.id == taskId } }
        persist(app)
        scope.launch {
            YtDlpAudioDownloader.deleteTaskTempDir(app, taskId)
        }
        cancelNotification(app, taskId.hashCode() and 0x7FFFFFFF)
        scheduleNextDownloads(app)
    }

    fun clearFinished(context: Context) {
        val app = context.applicationContext
        val toDelete = _tasks.value.filter { it.status == DownloadTaskStatus.DONE || it.status == DownloadTaskStatus.CANCELLED }
        val toDeleteIds = toDelete.map { it.id }.toSet()
        _tasks.update { list -> list.filterNot { it.id in toDeleteIds } }
        persist(app)
        if (toDelete.isNotEmpty()) {
            scope.launch {
                toDelete.forEach { YtDlpAudioDownloader.deleteTaskTempDir(app, it.id) }
            }
        }
    }

    internal fun evaluateNetworkAllowed(
        hasInternet: Boolean,
        hasWifiOrEthernet: Boolean,
        hasCellular: Boolean,
        mode: DownloadNetworkMode,
    ): Boolean {
        if (!hasInternet) return false
        return when (mode) {
            DownloadNetworkMode.WIFI_AND_DATA -> true
            DownloadNetworkMode.WIFI_ONLY -> hasWifiOrEthernet
            DownloadNetworkMode.DATA_ONLY -> hasCellular
        }
    }

    @SuppressLint("MissingPermission")
    fun isNetworkAllowed(
        context: Context,
        mode: DownloadNetworkMode = _settings.value.networkMode,
    ): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return true
        val activeNetwork = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(activeNetwork) ?: return false
        val hasInternet = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        val hasWifiOrEth =
            caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
                caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)
        val hasCell = caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)
        return when (mode) {
            DownloadNetworkMode.WIFI_AND_DATA -> hasInternet
            DownloadNetworkMode.WIFI_ONLY -> hasInternet && hasWifiOrEth
            DownloadNetworkMode.DATA_ONLY -> hasInternet && hasCell
        }
    }

    @SuppressLint("MissingPermission")
    private fun registerNetworkObserver(app: Context) {
        if (networkCallbackRegistered) return
        synchronized(this) {
            if (networkCallbackRegistered) return
            runCatching {
                val cm = app.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return
                cm.registerDefaultNetworkCallback(
                    object : ConnectivityManager.NetworkCallback() {
                        override fun onAvailable(network: Network) {
                            onNetworkChanged(app)
                        }

                        override fun onCapabilitiesChanged(
                            network: Network,
                            networkCapabilities: NetworkCapabilities,
                        ) {
                            onNetworkChanged(app)
                        }

                        override fun onLost(network: Network) {
                            onNetworkChanged(app)
                        }
                    },
                )
                networkCallbackRegistered = true
            }
        }
    }

    private fun onNetworkChanged(app: Context) {
        val mode = _settings.value.networkMode
        if (isNetworkAllowed(app, mode)) {
            var changed = false
            _tasks.update { list ->
                list.map {
                    if (it.status == DownloadTaskStatus.WAITING_NETWORK) {
                        changed = true
                        it.copy(status = DownloadTaskStatus.QUEUED)
                    } else {
                        it
                    }
                }
            }
            if (changed) persist(app)
            scheduleNextDownloads(app)
        } else {
            pauseRunningForNetworkConstraint(app)
        }
    }

    private fun pauseRunningForNetworkConstraint(app: Context) {
        var changed = false
        _tasks.update { list ->
            list.map { t ->
                if (t.status == DownloadTaskStatus.QUEUED || t.isRunningProcess) {
                    changed = true
                    if (t.isRunningProcess) {
                        waitingIntentIds.add(t.id)
                        processIds[t.id]?.let { YtDlpAudioDownloader.cancel(it) }
                    }
                    t.copy(status = DownloadTaskStatus.WAITING_NETWORK, etaSeconds = 0L)
                } else {
                    t
                }
            }
        }
        if (changed) persist(app)
    }

    private fun scheduleNextDownloads(app: Context) {
        val toLaunch = mutableListOf<AudioDownloadTask>()
        synchronized(scheduleLock) {
            val currentSettings = _settings.value
            val allowed = isNetworkAllowed(app, currentSettings.networkMode)
            if (!allowed) {
                val hasQueued = _tasks.value.any { it.status == DownloadTaskStatus.QUEUED }
                if (hasQueued) {
                    _tasks.update { list ->
                        list.map {
                            if (it.status == DownloadTaskStatus.QUEUED) {
                                it.copy(status = DownloadTaskStatus.WAITING_NETWORK)
                            } else {
                                it
                            }
                        }
                    }
                    persist(app)
                }
                return
            }

            val availableSlots = (currentSettings.maxConcurrent - activeTaskIds.size).coerceAtLeast(0)
            if (availableSlots == 0) return

            val queuedCandidates =
                _tasks.value
                    .asReversed() // FIFO order: oldest queued/waiting task first
                    .filter {
                        (it.status == DownloadTaskStatus.QUEUED || it.status == DownloadTaskStatus.WAITING_NETWORK) &&
                            it.id !in activeTaskIds
                    }
                    .take(availableSlots)

            queuedCandidates.forEach { task ->
                activeTaskIds.add(task.id)
                toLaunch.add(task)
            }
        }

        if (toLaunch.isNotEmpty()) {
            runCatching { DownloadService.start(app) }
                .onFailure { android.util.Log.w("AudioDownloadManager", "download service did not start", it) }
        }

        toLaunch.forEach { task ->
            launchTask(app, task)
        }
    }

    private fun launchTask(app: Context, task: AudioDownloadTask) {
        val pid = "audix_${UUID.randomUUID()}"
        processIds[task.id] = pid
        val notifId = task.id.hashCode() and 0x7FFFFFFF
        var lastNotifAt = 0L
        var lastDiskPersistAt = 0L

        updateTask(task.id) {
            it.copy(
                status = DownloadTaskStatus.INITIALIZING,
                errorMessage = "",
            )
        }

        scope.launch {
            try {
                YtDlpAudioDownloader.downloadAudio(
                    context = app,
                    taskId = task.id,
                    url = task.url,
                    format = task.format,
                    quality = task.quality,
                    processId = pid,
                    initialTotalBytes = task.effectiveTotalBytes,
                    onState = { st ->
                        if (removedIntentIds.contains(task.id)) return@downloadAudio
                        when (st) {
                            AudioDownloadState.Idle -> Unit
                            AudioDownloadState.Initializing -> {
                                if (pausedIntentIds.contains(task.id) || waitingIntentIds.contains(task.id)) return@downloadAudio
                                updateTask(task.id) { it.copy(status = DownloadTaskStatus.INITIALIZING) }
                                postNotification(app, notifId, task.title, app.getString(R.string.share_link_init_engine), -1, ongoing = true)
                            }
                            is AudioDownloadState.Downloading -> {
                                if (pausedIntentIds.contains(task.id) || waitingIntentIds.contains(task.id)) return@downloadAudio
                                updateTask(task.id) { current ->
                                    val mergedTotal =
                                        maxOf(current.totalBytes, st.totalBytes)
                                    val mergedDl =
                                        maxOf(current.downloadedBytes, st.downloadedBytes)
                                    val mergedPct =
                                        if (current.downloadedBytes > st.downloadedBytes && st.progress <= 0f) {
                                            current.progress
                                        } else {
                                            st.progress
                                        }
                                    current.copy(
                                        status = DownloadTaskStatus.DOWNLOADING,
                                        progress = mergedPct,
                                        etaSeconds = st.etaSeconds,
                                        downloadedBytes = mergedDl,
                                        totalBytes = mergedTotal,
                                    )
                                }
                                val now = System.currentTimeMillis()
                                if (now - lastDiskPersistAt > 2500L) {
                                    lastDiskPersistAt = now
                                    persist(app)
                                }
                                if (now - lastNotifAt > 900L) {
                                    lastNotifAt = now
                                    val latest = _tasks.value.firstOrNull { it.id == task.id }
                                    val pct = st.progress.toInt().coerceIn(0, 100)
                                    val sizeSummary =
                                        formatDownloadProgressLabel(
                                            downloadedBytes = latest?.downloadedBytes ?: st.downloadedBytes,
                                            totalBytes = latest?.effectiveTotalBytes ?: st.totalBytes,
                                            progress = st.progress,
                                        )
                                    postNotification(
                                        app,
                                        notifId,
                                        task.title,
                                        sizeSummary.ifBlank { "$pct%" },
                                        pct,
                                        ongoing = true,
                                    )
                                }
                            }
                            AudioDownloadState.Converting -> {
                                if (pausedIntentIds.contains(task.id) || waitingIntentIds.contains(task.id)) return@downloadAudio
                                updateTask(task.id) { it.copy(status = DownloadTaskStatus.CONVERTING, progress = 100f) }
                                postNotification(app, notifId, task.title, app.getString(R.string.share_link_converting), -1, ongoing = true)
                            }
                            AudioDownloadState.Saving -> {
                                if (pausedIntentIds.contains(task.id) || waitingIntentIds.contains(task.id)) return@downloadAudio
                                updateTask(task.id) { it.copy(status = DownloadTaskStatus.SAVING, progress = 100f) }
                            }
                            is AudioDownloadState.Done -> {
                                pausedIntentIds.remove(task.id)
                                waitingIntentIds.remove(task.id)
                                updateTask(task.id) {
                                    val finalSize = st.fileSizeBytes.takeIf { s -> s > 0L } ?: it.effectiveTotalBytes
                                    it.copy(
                                        status = DownloadTaskStatus.DONE,
                                        progress = 100f,
                                        etaSeconds = 0L,
                                        downloadedBytes = finalSize,
                                        totalBytes = finalSize,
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
                                when {
                                    waitingIntentIds.remove(task.id) -> {
                                        updateTask(task.id) {
                                            it.copy(status = DownloadTaskStatus.WAITING_NETWORK, etaSeconds = 0L)
                                        }
                                        cancelNotification(app, notifId)
                                    }
                                    pausedIntentIds.remove(task.id) -> {
                                        updateTask(task.id) {
                                            it.copy(status = DownloadTaskStatus.PAUSED, etaSeconds = 0L)
                                        }
                                        cancelNotification(app, notifId)
                                    }
                                    else -> {
                                        updateTask(task.id) {
                                            it.copy(status = DownloadTaskStatus.CANCELLED, etaSeconds = 0L)
                                        }
                                        cancelNotification(app, notifId)
                                    }
                                }
                            }
                            is AudioDownloadState.Error -> {
                                when {
                                    waitingIntentIds.remove(task.id) -> {
                                        updateTask(task.id) {
                                            it.copy(status = DownloadTaskStatus.WAITING_NETWORK, etaSeconds = 0L)
                                        }
                                        cancelNotification(app, notifId)
                                    }
                                    pausedIntentIds.remove(task.id) -> {
                                        updateTask(task.id) {
                                            it.copy(status = DownloadTaskStatus.PAUSED, etaSeconds = 0L)
                                        }
                                        cancelNotification(app, notifId)
                                    }
                                    else -> {
                                        updateTask(task.id) {
                                            it.copy(
                                                status = DownloadTaskStatus.FAILED,
                                                etaSeconds = 0L,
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
                            }
                        }
                    },
                )
            } finally {
                processIds.remove(task.id)
                activeTaskIds.remove(task.id)
                pausedIntentIds.remove(task.id)
                waitingIntentIds.remove(task.id)
                removedIntentIds.remove(task.id)
                persist(app)
                scheduleNextDownloads(app)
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
                        .put("downloadedBytes", t.downloadedBytes)
                        .put("totalBytes", t.totalBytes)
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
                        downloadedBytes = obj.optLong("downloadedBytes", 0L),
                        totalBytes = obj.optLong("totalBytes", 0L),
                        progress = obj.optDouble("progress", 0.0).toFloat().coerceIn(0f, 100f),
                        status = DownloadTaskStatus.entries.find { it.name == obj.optString("status") } ?: DownloadTaskStatus.PAUSED,
                        outputFileName = obj.optString("outputFileName", ""),
                        errorMessage = obj.optString("errorMessage", ""),
                        createdAtMs = obj.optLong("createdAtMs", 0L),
                    ),
                )
            }
            result.sortedByDescending { it.createdAtMs }
        }.getOrDefault(emptyList())

    fun formatBytesMb(bytes: Long): String {
        if (bytes <= 0L) return ""
        val mb = bytes.toDouble() / (1024.0 * 1024.0)
        return when {
            mb >= 100.0 -> String.format(Locale.US, "%.0f MB", mb)
            mb >= 0.1 -> String.format(Locale.US, "%.1f MB", mb)
            else -> {
                val kb = (bytes.toDouble() / 1024.0).coerceAtLeast(1.0)
                String.format(Locale.US, "%.0f KB", kb)
            }
        }
    }

    fun formatDownloadProgressLabel(
        downloadedBytes: Long,
        totalBytes: Long,
        progress: Float,
    ): String {
        val pct = progress.toInt().coerceIn(0, 100)
        val dlStr = formatBytesMb(downloadedBytes)
        val totStr = formatBytesMb(totalBytes)
        return when {
            dlStr.isNotEmpty() && totStr.isNotEmpty() -> "$dlStr / $totStr · $pct%"
            dlStr.isNotEmpty() -> "$dlStr · $pct%"
            totStr.isNotEmpty() -> "$totStr · $pct%"
            else -> "$pct%"
        }
    }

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
