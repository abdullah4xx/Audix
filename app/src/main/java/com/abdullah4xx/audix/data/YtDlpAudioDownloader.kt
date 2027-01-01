package com.abdullah4xx.audix.data

import android.content.ContentValues
import android.content.Context
import android.media.MediaScannerConnection
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import com.yausername.ffmpeg.FFmpeg
import com.yausername.youtubedl_android.YoutubeDL
import com.yausername.youtubedl_android.YoutubeDLRequest
import java.io.File
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

sealed interface AudioDownloadState {
    data object Idle : AudioDownloadState
    data object Initializing : AudioDownloadState
    data class Downloading(
        val progress: Float,
        val etaSeconds: Long,
        val downloadedBytes: Long,
        val totalBytes: Long,
        val detail: String,
    ) : AudioDownloadState
    data object Converting : AudioDownloadState
    data object Saving : AudioDownloadState
    data class Done(
        val fileName: String,
        val savedUri: Uri?,
        val fileSizeBytes: Long,
    ) : AudioDownloadState
    data object Cancelled : AudioDownloadState
    data class Error(val message: String) : AudioDownloadState
}

enum class YtDlpUpdateResult {
    UPDATED,
    UP_TO_DATE,
    FAILED,
}

internal data class ParsedDownloadMetrics(
    val progress: Float,
    val downloadedBytes: Long,
    val totalBytes: Long,
)

object YtDlpAudioDownloader {
    private const val TAG = "YtDlpAudioDownloader"
    private val initMutex = Mutex()
    @Volatile private var initialized = false

    private val PROGRESS_PCT_TOTAL_REGEX =
        Regex("""(\d+(?:\.\d+)?)%\s+of\s+~?\s*([\d.]+)\s*(GiB|MiB|KiB|GB|MB|KB|B)\b""", RegexOption.IGNORE_CASE)
    private val FRACTION_BYTES_REGEX =
        Regex("""([\d.]+)\s*(GiB|MiB|KiB|GB|MB|KB|B)\s*/\s*([\d.]+)\s*(GiB|MiB|KiB|GB|MB|KB|B)\b""", RegexOption.IGNORE_CASE)

    internal fun audioFormatArg(format: AudioLinkFormat): String =
        when (format) {
            AudioLinkFormat.M4A -> "m4a"
            AudioLinkFormat.MP3 -> "mp3"
            AudioLinkFormat.OPUS -> "opus"
            AudioLinkFormat.FLAC -> "flac"
        }

    internal fun audioQualityArg(quality: AudioLinkQuality): String =
        when (quality) {
            AudioLinkQuality.Q128 -> "128K"
            AudioLinkQuality.Q192 -> "192K"
            AudioLinkQuality.Q320 -> "320K"
            AudioLinkQuality.LOSSLESS -> "0"
        }

    internal fun mimeTypeForExtension(ext: String): String =
        when (ext.lowercase().trimStart('.')) {
            "m4a", "mp4" -> "audio/mp4"
            "mp3" -> "audio/mpeg"
            "opus" -> "audio/opus"
            "ogg" -> "audio/ogg"
            "flac" -> "audio/flac"
            "wav" -> "audio/wav"
            "webm" -> "audio/webm"
            else -> "audio/*"
        }

    internal fun isAudioExtension(ext: String): Boolean =
        ext.lowercase().trimStart('.') in setOf("m4a", "mp3", "opus", "flac", "ogg", "wav", "webm", "aac")

    internal fun shouldEmbedThumbnail(format: AudioLinkFormat): Boolean =
        format == AudioLinkFormat.M4A || format == AudioLinkFormat.MP3 || format == AudioLinkFormat.FLAC

    internal fun taskTempDir(context: Context, taskId: String): File {
        val safeId = taskId.replace(Regex("[^A-Za-z0-9_.-]"), "_").ifBlank { "default" }
        return File(context.applicationContext.cacheDir, "ytdlp_tmp/$safeId")
    }

    internal fun deleteTaskTempDir(context: Context, taskId: String) {
        runCatching {
            val dir = taskTempDir(context, taskId)
            if (dir.exists()) dir.deleteRecursively()
        }
    }

    internal fun parseSizeToBytes(value: Double, unit: String): Long {
        val mult =
            when (unit.lowercase(Locale.US)) {
                "gib" -> 1024.0 * 1024.0 * 1024.0
                "mib" -> 1024.0 * 1024.0
                "kib" -> 1024.0
                "gb" -> 1000.0 * 1000.0 * 1000.0
                "mb" -> 1000.0 * 1000.0
                "kb" -> 1000.0
                else -> 1.0
            }
        return (value * mult).toLong().coerceAtLeast(0L)
    }

    internal fun parseDownloadMetrics(
        rawLine: String,
        callbackProgress: Float,
        tempDirDiskBytes: Long = 0L,
        knownTotalBytes: Long = 0L,
    ): ParsedDownloadMetrics {
        val clampedPct = if (callbackProgress.isNaN()) 0f else callbackProgress.coerceIn(0f, 100f)

        val fracMatch = FRACTION_BYTES_REGEX.find(rawLine)
        if (fracMatch != null) {
            val dlVal = fracMatch.groupValues[1].toDoubleOrNull() ?: 0.0
            val dlUnit = fracMatch.groupValues[2]
            val totVal = fracMatch.groupValues[3].toDoubleOrNull() ?: 0.0
            val totUnit = fracMatch.groupValues[4]
            val dlBytes = parseSizeToBytes(dlVal, dlUnit)
            val totBytes = parseSizeToBytes(totVal, totUnit)
            val pct =
                if (totBytes > 0L) ((dlBytes.toDouble() / totBytes.toDouble()) * 100.0).toFloat().coerceIn(0f, 100f)
                else clampedPct
            return ParsedDownloadMetrics(
                progress = maxOf(clampedPct, pct),
                downloadedBytes = maxOf(dlBytes, tempDirDiskBytes),
                totalBytes = maxOf(totBytes, knownTotalBytes),
            )
        }

        val pctTotalMatch = PROGRESS_PCT_TOTAL_REGEX.find(rawLine)
        if (pctTotalMatch != null) {
            val linePct = (pctTotalMatch.groupValues[1].toFloatOrNull() ?: clampedPct).coerceIn(0f, 100f)
            val totVal = pctTotalMatch.groupValues[2].toDoubleOrNull() ?: 0.0
            val totUnit = pctTotalMatch.groupValues[3]
            val totBytes = parseSizeToBytes(totVal, totUnit)
            val effectivePct = maxOf(clampedPct, linePct)
            val fromPctBytes =
                if (totBytes > 0L) ((totBytes.toDouble() * effectivePct.toDouble()) / 100.0).toLong()
                else 0L
            return ParsedDownloadMetrics(
                progress = effectivePct,
                downloadedBytes = maxOf(fromPctBytes, tempDirDiskBytes),
                totalBytes = maxOf(totBytes, knownTotalBytes),
            )
        }

        val fallbackTotal = knownTotalBytes.coerceAtLeast(0L)
        val fromPct =
            if (fallbackTotal > 0L && clampedPct > 0f) {
                ((fallbackTotal.toDouble() * clampedPct.toDouble()) / 100.0).toLong()
            } else {
                0L
            }
        return ParsedDownloadMetrics(
            progress = clampedPct,
            downloadedBytes = maxOf(fromPct, tempDirDiskBytes),
            totalBytes = fallbackTotal,
        )
    }

    internal fun measureTempDirBytes(tempDir: File): Long =
        runCatching {
            tempDir.listFiles()
                ?.filter { it.isFile }
                ?.sumOf { it.length() }
                ?: 0L
        }.getOrDefault(0L)

    suspend fun ensureInitialized(context: Context): Result<Unit> =
        withContext(Dispatchers.IO) {
            if (initialized) return@withContext Result.success(Unit)
            initMutex.withLock {
                if (initialized) return@withContext Result.success(Unit)
                val appContext = context.applicationContext
                runCatching {
                    YoutubeDL.getInstance().init(appContext)
                    FFmpeg.getInstance().init(appContext)
                    initialized = true
                }
            }
        }

    suspend fun downloadAudio(
        context: Context,
        taskId: String,
        url: String,
        format: AudioLinkFormat,
        quality: AudioLinkQuality,
        processId: String,
        initialTotalBytes: Long = 0L,
        onState: (AudioDownloadState) -> Unit,
    ): AudioDownloadState =
        withContext(Dispatchers.IO) {
            if (!SharedLinkParser.isSafeExternalUrl(url)) {
                val err = AudioDownloadState.Error("Invalid URL")
                onState(err)
                return@withContext err
            }

            onState(AudioDownloadState.Initializing)
            val initResult = ensureInitialized(context)
            if (initResult.isFailure) {
                val msg = initResult.exceptionOrNull()?.localizedMessage ?: "Failed to initialize yt-dlp"
                val err = AudioDownloadState.Error(msg)
                onState(err)
                return@withContext err
            }

            val appContext = context.applicationContext
            val tempDir = taskTempDir(appContext, taskId).apply { mkdirs() }
            var completedSuccessfully = false
            try {
                val outputTemplate = "${tempDir.absolutePath}/%(title).100s.%(ext)s"
                val request =
                    YoutubeDLRequest(url).apply {
                        addOption("-x")
                        addOption("--continue")
                        addOption("--audio-format", audioFormatArg(format))
                        addOption("--audio-quality", audioQualityArg(quality))
                        addOption("--no-playlist")
                        addOption("--no-mtime")
                        addOption("--embed-metadata")
                        if (shouldEmbedThumbnail(format)) {
                            addOption("--embed-thumbnail")
                            addOption("--convert-thumbnails", "jpg")
                        }
                        addOption("--newline")
                        addOption("-o", outputTemplate)
                    }

                var lastConverting = false
                var knownTotal = initialTotalBytes.coerceAtLeast(0L)
                var lastDiskSampleAt = 0L
                var cachedDiskBytes = measureTempDirBytes(tempDir)
                YoutubeDL.getInstance().execute(request, processId) { progress, etaInSeconds, line ->
                    val rawLine = line.orEmpty()
                    val isPostProcess =
                        rawLine.contains("[ExtractAudio]", ignoreCase = true) ||
                            rawLine.contains("[Metadata]", ignoreCase = true) ||
                            rawLine.contains("[Merger]", ignoreCase = true) ||
                            rawLine.contains("ffmpeg", ignoreCase = true)
                    if (isPostProcess) {
                        if (!lastConverting) {
                            lastConverting = true
                            onState(AudioDownloadState.Converting)
                        }
                    } else {
                        val now = System.currentTimeMillis()
                        if (now - lastDiskSampleAt > 600L) {
                            lastDiskSampleAt = now
                            cachedDiskBytes = measureTempDirBytes(tempDir)
                        }
                        val metrics =
                            parseDownloadMetrics(
                                rawLine = rawLine,
                                callbackProgress = progress,
                                tempDirDiskBytes = cachedDiskBytes,
                                knownTotalBytes = knownTotal,
                            )
                        if (metrics.totalBytes > knownTotal) {
                            knownTotal = metrics.totalBytes
                        }
                        onState(
                            AudioDownloadState.Downloading(
                                progress = metrics.progress,
                                etaSeconds = etaInSeconds.coerceAtLeast(0L),
                                downloadedBytes = metrics.downloadedBytes,
                                totalBytes = knownTotal,
                                detail = rawLine.take(100),
                            ),
                        )
                    }
                }

                val downloadedFile =
                    tempDir
                        .listFiles()
                        ?.filter { it.isFile && it.length() > 0L && isAudioExtension(it.extension) }
                        ?.maxByOrNull { it.lastModified() }
                        ?: tempDir.listFiles()?.firstOrNull { it.isFile && it.length() > 0L }

                if (downloadedFile == null) {
                    val err = AudioDownloadState.Error("No audio output file was produced")
                    onState(err)
                    return@withContext err
                }

                val finalBytes = downloadedFile.length().coerceAtLeast(0L)
                onState(AudioDownloadState.Saving)
                val savedUri = saveAudioToMusicLibrary(appContext, downloadedFile)
                completedSuccessfully = true
                val done =
                    AudioDownloadState.Done(
                        fileName = downloadedFile.name,
                        savedUri = savedUri,
                        fileSizeBytes = finalBytes,
                    )
                onState(done)
                done
            } catch (e: Throwable) {
                val msg = e.localizedMessage.orEmpty()
                val isCancelled =
                    e is InterruptedException ||
                        msg.contains("cancel", ignoreCase = true) ||
                        msg.contains("destroy", ignoreCase = true) ||
                        msg.contains("killed", ignoreCase = true)
                val state =
                    if (isCancelled) AudioDownloadState.Cancelled
                    else AudioDownloadState.Error(msg.ifBlank { "Download failed" })
                onState(state)
                state
            } finally {
                // Keep partial .part chunks on Pause / Cancel / Error so Resume continues from the last byte!
                if (completedSuccessfully) {
                    runCatching { tempDir.deleteRecursively() }
                }
            }
        }

    fun cancel(processId: String) {
        runCatching {
            YoutubeDL.getInstance().destroyProcessById(processId)
        }.onFailure { Log.w(TAG, "could not stop the download process", it) }
    }

    suspend fun updateBinary(context: Context): YtDlpUpdateResult =
        withContext(Dispatchers.IO) {
            val initResult = ensureInitialized(context)
            if (initResult.isFailure) return@withContext YtDlpUpdateResult.FAILED
            runCatching {
                when (YoutubeDL.getInstance().updateYoutubeDL(context.applicationContext, YoutubeDL.UpdateChannel.STABLE)) {
                    YoutubeDL.UpdateStatus.DONE -> YtDlpUpdateResult.UPDATED
                    YoutubeDL.UpdateStatus.ALREADY_UP_TO_DATE -> YtDlpUpdateResult.UP_TO_DATE
                    else -> YtDlpUpdateResult.FAILED
                }
            }.getOrDefault(YtDlpUpdateResult.FAILED)
        }

    private fun saveAudioToMusicLibrary(
        context: Context,
        sourceFile: File,
    ): Uri? {
        val displayName = sanitizeDisplayName(sourceFile.name)
        val mime = mimeTypeForExtension(sourceFile.extension)

        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val resolver = context.contentResolver
            val values =
                ContentValues().apply {
                    put(MediaStore.Audio.Media.DISPLAY_NAME, displayName)
                    put(MediaStore.Audio.Media.MIME_TYPE, mime)
                    put(MediaStore.Audio.Media.RELATIVE_PATH, "${Environment.DIRECTORY_MUSIC}/Audix")
                    put(MediaStore.Audio.Media.IS_MUSIC, 1)
                    put(MediaStore.Audio.Media.IS_PENDING, 1)
                }
            val uri = resolver.insert(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, values) ?: return null
            val copied =
                runCatching {
                    resolver.openOutputStream(uri)?.use { out ->
                        sourceFile.inputStream().use { input ->
                            input.copyTo(out)
                        }
                    } ?: error("Cannot open output stream")
                }.onFailure {
                    Log.w(TAG, "could not write the track into the Music library", it)
                }.isSuccess
            if (copied) {
                val doneValues = ContentValues().apply { put(MediaStore.Audio.Media.IS_PENDING, 0) }
                runCatching { resolver.update(uri, doneValues, null, null) }
                uri
            } else {
                runCatching { resolver.delete(uri, null, null) }
                null
            }
        } else {
            @Suppress("DEPRECATION")
            val musicRoot = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MUSIC)
            val targetDir = File(musicRoot, "Audix").apply { mkdirs() }
            val dest = uniqueFile(targetDir, displayName)
            sourceFile.copyTo(dest, overwrite = false)
            MediaScannerConnection.scanFile(
                context,
                arrayOf(dest.absolutePath),
                arrayOf(mime),
                null,
            )
            Uri.fromFile(dest)
        }
    }

    internal fun sanitizeDisplayName(rawName: String): String {
        val cleaned = rawName.replace(Regex("[\\\\/:*?\"<>|]"), "_").trim()
        return cleaned.ifBlank { "audix_${System.currentTimeMillis()}.m4a" }
    }

    private fun uniqueFile(dir: File, name: String): File {
        var candidate = File(dir, name)
        if (!candidate.exists()) return candidate
        val base = candidate.nameWithoutExtension
        val ext = candidate.extension
        var idx = 1
        while (candidate.exists()) {
            val fileName = if (ext.isNotEmpty()) "${base}_$idx.$ext" else "${base}_$idx"
            candidate = File(dir, fileName)
            idx++
        }
        return candidate
    }
}
