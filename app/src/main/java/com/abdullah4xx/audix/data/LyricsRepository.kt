package com.abdullah4xx.audix.data

import android.content.Context
import android.net.Uri
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object LrcParser {
    private val TIMESTAMP_REGEX = Regex("\\[(\\d{1,3}):(\\d{2})(?:[.:](\\d{1,3}))?]")
    private val OFFSET_TAG_REGEX = Regex("^\\[offset:([+-]?\\d+)]$", RegexOption.IGNORE_CASE)
    private val META_TAG_REGEX = Regex("^\\[[a-zA-Z]+:.*]$")

    data class ParsedLrc(
        val lines: List<LyricLine>,
        val plainText: String,
        val embeddedOffsetMs: Long,
    )

    fun parse(rawText: String): ParsedLrc {
        if (rawText.isBlank()) return ParsedLrc(emptyList(), "", 0L)
        var embeddedOffset = 0L
        val timed = mutableListOf<LyricLine>()
        val plainLines = mutableListOf<String>()

        rawText.lineSequence().forEach { rawLine ->
            val trimmed = rawLine.trim()
            if (trimmed.isEmpty()) return@forEach

            val offsetMatch = OFFSET_TAG_REGEX.matchEntire(trimmed)
            if (offsetMatch != null) {
                embeddedOffset = offsetMatch.groupValues[1].toLongOrNull() ?: 0L
                return@forEach
            }

            val matches = TIMESTAMP_REGEX.findAll(trimmed).toList()
            if (matches.isEmpty()) {
                if (!META_TAG_REGEX.matches(trimmed)) {
                    plainLines.add(trimmed)
                }
                return@forEach
            }

            val lyricText = TIMESTAMP_REGEX.replace(trimmed, "").trim()
            if (lyricText.isEmpty()) return@forEach

            matches.forEach { m ->
                val minutes = m.groupValues[1].toLongOrNull() ?: 0L
                val seconds = m.groupValues[2].toLongOrNull() ?: 0L
                val fracRaw = m.groupValues[3]
                val millis =
                    when (fracRaw.length) {
                        0 -> 0L
                        1 -> (fracRaw.toLongOrNull() ?: 0L) * 100L
                        2 -> (fracRaw.toLongOrNull() ?: 0L) * 10L
                        else -> fracRaw.take(3).toLongOrNull() ?: 0L
                    }
                val totalMs = minutes * 60_000L + seconds * 1_000L + millis
                timed.add(LyricLine(timestampMs = totalMs, text = lyricText))
            }
        }

        val sorted = timed.sortedBy { it.timestampMs }
        val plain = if (sorted.isEmpty()) plainLines.joinToString("\n") else ""
        return ParsedLrc(
            lines = sorted,
            plainText = plain,
            embeddedOffsetMs = embeddedOffset,
        )
    }

    fun activeLineIndex(
        lines: List<LyricLine>,
        positionMs: Long,
        offsetMs: Long,
    ): Int {
        if (lines.isEmpty()) return -1
        val adjusted = (positionMs + offsetMs).coerceAtLeast(0L)
        var low = 0
        var high = lines.lastIndex
        var ans = -1
        while (low <= high) {
            val mid = (low + high) ushr 1
            if (lines[mid].timestampMs <= adjusted) {
                ans = mid
                low = mid + 1
            } else {
                high = mid - 1
            }
        }
        return ans
    }
}

class LyricsRepository(
    private val context: Context,
    private val playlistRepository: PlaylistRepository,
) {
    suspend fun loadLyricsForSong(song: Song): LyricsDocument =
        withContext(Dispatchers.IO) {
            val meta = playlistRepository.getPlaybackMeta(song.id)
            val savedOffset = meta?.lrcOffsetMs ?: 0L
            val customUri = meta?.lrcUri?.takeIf { it.isNotBlank() }

            if (customUri != null) {
                val rawCustom = readTextFromUri(customUri)
                if (!rawCustom.isNullOrBlank()) {
                    val parsed = LrcParser.parse(rawCustom)
                    return@withContext LyricsDocument(
                        songId = song.id,
                        lines = parsed.lines,
                        plainText = parsed.plainText,
                        source = LyricsSource.CUSTOM_FILE,
                        offsetMs = savedOffset,
                        customUri = customUri,
                    )
                }
            }

            if (song.path.isNotBlank()) {
                val sidecar = findSidecarFile(song.path)
                if (sidecar != null) {
                    val rawSidecar = runCatching { sidecar.readText() }.getOrNull()
                    if (!rawSidecar.isNullOrBlank()) {
                        val parsed = LrcParser.parse(rawSidecar)
                        return@withContext LyricsDocument(
                            songId = song.id,
                            lines = parsed.lines,
                            plainText = parsed.plainText,
                            source = LyricsSource.LOCAL_SIDECAR,
                            offsetMs = savedOffset + parsed.embeddedOffsetMs,
                            customUri = null,
                        )
                    }
                }
            }

            LyricsDocument(
                songId = song.id,
                source = LyricsSource.NONE,
                offsetMs = savedOffset,
            )
        }

    private fun findSidecarFile(audioPath: String): File? {
        val audioFile = File(audioPath)
        val parent = audioFile.parentFile ?: return null
        val base = audioFile.nameWithoutExtension
        val lrc = File(parent, "$base.lrc")
        if (lrc.exists() && lrc.isFile) return lrc
        val txt = File(parent, "$base.txt")
        if (txt.exists() && txt.isFile) return txt
        return null
    }

    private fun readTextFromUri(uriStr: String): String? =
        runCatching {
            val uri = Uri.parse(uriStr)
            context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
        }.getOrNull()
}
