package com.abdullah4xx.audix.data

import android.app.Notification
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.abdullah4xx.audix.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Keeps the process alive while a download runs.
 *
 * The work itself is still [AudioDownloadManager]'s: this service only holds the
 * process in the foreground so Android does not stop it the moment the app
 * leaves the screen, and shows the progress of the running tasks in one
 * notification. It stops itself once nothing is running.
 */
class DownloadService : Service() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var watch: Job? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        AudioDownloadManager.ensureLoaded(this)
        startInForeground(buildNotification(activeTasks()))

        watch =
            scope.launch {
                AudioDownloadManager.tasks.collect { tasks ->
                    val active = tasks.filter { it.isActive }
                    if (active.isEmpty()) {
                        // let the last state change be seen, then leave the foreground
                        delay(1500)
                        if (AudioDownloadManager.tasks.value.none { it.isActive }) {
                            stopSelf()
                            return@collect
                        }
                    }
                    runCatching {
                        NotificationManagerCompat.from(this@DownloadService)
                            .notify(NOTIFICATION_ID, buildNotification(active))
                    }
                }
            }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int = START_STICKY

    override fun onDestroy() {
        watch?.cancel()
        scope.cancel()
        super.onDestroy()
    }

    private fun activeTasks(): List<AudioDownloadTask> = AudioDownloadManager.tasks.value.filter { it.isActive }

    private fun startInForeground(notification: Notification) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(NOTIFICATION_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC)
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
    }

    private fun buildNotification(active: List<AudioDownloadTask>): Notification {
        val progress =
            if (active.isEmpty()) {
                null
            } else {
                (active.map { it.progress.coerceIn(0f, 1f) }.average() * 100).toInt().coerceIn(0, 100)
            }
        val text =
            when {
                active.isEmpty() -> getString(R.string.dl_page_title)
                active.size == 1 -> active.first().title
                else -> getString(R.string.dl_service_running, active.size)
            }
        val builder =
            NotificationCompat.Builder(this, AudioDownloadManager.CHANNEL_ID)
                .setSmallIcon(android.R.drawable.stat_sys_download)
                .setContentTitle(getString(R.string.dl_service_title))
                .setContentText(text)
                .setOnlyAlertOnce(true)
                .setOngoing(true)
                .setSilent(true)
        if (progress != null) {
            builder.setProgress(100, progress, false)
        } else {
            builder.setProgress(0, 0, true)
        }
        return builder.build()
    }

    companion object {
        private const val NOTIFICATION_ID = 4401

        fun start(context: android.content.Context) {
            val intent = Intent(context, DownloadService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }
    }
}
