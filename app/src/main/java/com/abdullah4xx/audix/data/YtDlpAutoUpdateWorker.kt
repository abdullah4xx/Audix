package com.abdullah4xx.audix.data

import android.content.Context
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Silently checks and updates the yt-dlp engine every 24 hours in the background
 * without showing any toast, notification, or dialog to the user.
 */
class YtDlpAutoUpdateWorker(
    appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result =
        withContext(Dispatchers.IO) {
            checkIfDueSilently(applicationContext)
            Result.success()
        }

    companion object {
        private const val UNIQUE_WORK_NAME = "audix_ytdlp_auto_update"
        private const val PREFS_NAME = "audix_ytdlp_prefs"
        private const val KEY_LAST_CHECK_MS = "last_auto_update_check_ms"
        internal const val CHECK_INTERVAL_MS = 24L * 60L * 60L * 1000L

        internal fun shouldCheckForUpdate(
            lastCheckMs: Long,
            nowMs: Long,
            intervalMs: Long = CHECK_INTERVAL_MS,
        ): Boolean = lastCheckMs <= 0L || nowMs < lastCheckMs || (nowMs - lastCheckMs) >= intervalMs

        fun schedule(context: Context) {
            val app = context.applicationContext
            runCatching {
                val constraints =
                    Constraints.Builder()
                        .setRequiredNetworkType(NetworkType.CONNECTED)
                        .build()
                val request =
                    PeriodicWorkRequestBuilder<YtDlpAutoUpdateWorker>(24L, TimeUnit.HOURS)
                        .setConstraints(constraints)
                        .build()
                WorkManager.getInstance(app).enqueueUniquePeriodicWork(
                    UNIQUE_WORK_NAME,
                    ExistingPeriodicWorkPolicy.KEEP,
                    request,
                )
            }
        }

        suspend fun checkIfDueSilently(context: Context) {
            val app = context.applicationContext
            // Never interrupt an active audio download with a binary self-update
            if (AudioDownloadManager.tasks.value.any { it.isActive }) return

            val prefs = app.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val nowMs = System.currentTimeMillis()
            val lastCheckMs = prefs.getLong(KEY_LAST_CHECK_MS, 0L)
            if (!shouldCheckForUpdate(lastCheckMs, nowMs)) return

            prefs.edit().putLong(KEY_LAST_CHECK_MS, nowMs).apply()
            runCatching {
                YtDlpAudioDownloader.updateBinary(app)
            }
        }
    }
}
