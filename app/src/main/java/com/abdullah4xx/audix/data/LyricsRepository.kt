package com.abdullah4xx.audix.data

import android.content.Context
import android.net.Uri
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.security.MessageDigest
import kotlin.math.abs
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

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

internal object LyricsQueryCleaner {
    private val LEADING_TRACK_NUM = Regex("^\\s*\\d{1,3}\\s*[.\\-_)]\\s*")
    private val BRACKET_NOISE =
        Regex(
            pattern =
                "\\s*[(\\[](official\\s*(music\\s*)?(video|audio|lyric(s)?|visualizer|mv)|" +
                    "lyric(s)?|audio|video|hd|4k|hq|remaster(ed)?|slowed.*|reverb.*|" +
                    "كلمات|فيديو كليب|حصريا|حصرياً|رسمي|بدون موسيقى|موسيقى)[)\\]]",
            option = RegexOption.IGNORE_CASE,
        )
    private val MULTI_SPACE = Regex("\\s+")
    private val UNKNOWN_ARTISTS = setOf("unknown", "unknown artist", "<unknown>", "فنان غير معروف", "")

    fun cleanTitle(raw: String): String =
        raw
            .replace(LEADING_TRACK_NUM, "")
            .replace(BRACKET_NOISE, "")
            .replace(MULTI_SPACE, " ")
            .trim()
            .ifBlank { raw.trim() }

    fun cleanArtist(raw: String): String {
        val trimmed = raw.trim()
        return if (trimmed.lowercase() in UNKNOWN_ARTISTS) "" else trimmed
    }

    fun buildCacheKey(title: String, artist: String, durationSec: Int): String {
        val payload = "${title.lowercase()}|${artist.lowercase()}|$durationSec"
        val digest = MessageDigest.getInstance("SHA-256").digest(payload.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }.take(32)
    }

    fun pickBestCandidate(
        results: JSONArray,
        targetDurationSec: Int,
    ): String? {
        var bestSynced: String? = null
        var bestSyncedDiff = Double.MAX_VALUE
        var bestPlain: String? = null
        var bestPlainDiff = Double.MAX_VALUE

        for (i in 0 until results.length()) {
            val item = results.optJSONObject(i) ?: continue
            val isInstrumental = item.optBoolean("instrumental", false)
            if (isInstrumental) continue
            val candDur = item.optDouble("duration", -1.0)
            val diff = if (targetDurationSec > 0 && candDur > 0) abs(candDur - targetDurationSec) else 0.0
            if (targetDurationSec > 0 && candDur > 0 && diff > 25.0) continue

            val synced = item.optString("syncedLyrics", "").trim()
            if (synced.isNotEmpty() && diff < bestSyncedDiff) {
                bestSynced = synced
                bestSyncedDiff = diff
            }

            val plain = item.optString("plainLyrics", "").trim()
            if (plain.isNotEmpty() && diff < bestPlainDiff) {
                bestPlain = plain
                bestPlainDiff = diff
            }
        }
        return bestSynced ?: bestPlain
    }
}

class LyricsRepository(
    private val context: Context,
    private val playlistRepository: PlaylistRepository,
) {
    private val cacheDir: File by lazy {
        File(context.cacheDir, "lyrics_cache").apply { mkdirs() }
    }

    suspend fun loadLyricsForSong(
        song: Song,
        forceRefreshOnline: Boolean = false,
    ): LyricsDocument =
        withContext(Dispatchers.IO) {
            val meta = playlistRepository.getPlaybackMeta(song.id)
            val savedOffset = meta?.lrcOffsetMs ?: 0L
            val customUri = meta?.lrcUri?.takeIf { it.isNotBlank() }

            if (!forceRefreshOnline && customUri != null) {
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

            if (!forceRefreshOnline && song.path.isNotBlank()) {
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

            val cleanTitle = LyricsQueryCleaner.cleanTitle(song.title)
            val cleanArtist = LyricsQueryCleaner.cleanArtist(song.artist)
            val durationSec = (song.durationMs / 1000L).toInt().coerceAtLeast(0)
            val cacheFile = File(cacheDir, "${LyricsQueryCleaner.buildCacheKey(cleanTitle, cleanArtist, durationSec)}.lrc")

            if (!forceRefreshOnline && cacheFile.exists() && cacheFile.length() > 0L) {
                val cached = runCatching { cacheFile.readText() }.getOrNull()
                if (!cached.isNullOrBlank()) {
                    if (cached == NEGATIVE_CACHE_MARKER) {
                        return@withContext LyricsDocument(
                            songId = song.id,
                            source = LyricsSource.NONE,
                            offsetMs = savedOffset,
                        )
                    }
                    val parsed = LrcParser.parse(cached)
                    if (parsed.lines.isNotEmpty() || parsed.plainText.isNotBlank()) {
                        return@withContext LyricsDocument(
                            songId = song.id,
                            lines = parsed.lines,
                            plainText = parsed.plainText,
                            source = LyricsSource.ONLINE_AUTO,
                            offsetMs = savedOffset + parsed.embeddedOffsetMs,
                            customUri = null,
                        )
                    }
                }
            }

            val onlineRaw =
                if (cleanTitle.isNotBlank()) {
                    fetchLyricsFromLrclib(cleanTitle, cleanArtist, durationSec)
                } else {
                    null
                }

            if (!onlineRaw.isNullOrBlank()) {
                val parsed = LrcParser.parse(onlineRaw)
                if (parsed.lines.isNotEmpty() || parsed.plainText.isNotBlank()) {
                    runCatching { cacheFile.writeText(onlineRaw) }
                    return@withContext LyricsDocument(
                        songId = song.id,
                        lines = parsed.lines,
                        plainText = parsed.plainText,
                        source = LyricsSource.ONLINE_AUTO,
                        offsetMs = savedOffset + parsed.embeddedOffsetMs,
                        customUri = null,
                    )
                }
            } else {
                // Only cache negative hits when we got a definite network response without throwing
                if (onlineRaw != null) {
                    runCatching { cacheFile.writeText(NEGATIVE_CACHE_MARKER) }
                }
            }

            LyricsDocument(
                songId = song.id,
                source = LyricsSource.NONE,
                offsetMs = savedOffset,
            )
        }

    /**
     * Returns non-blank lyrics string when found, empty string `""` when server responded with no match,
     * or `null` on network/IO failure so offline tracks can retry later.
     */
    private fun fetchLyricsFromLrclib(
        title: String,
        artist: String,
        durationSec: Int,
    ): String? {
        var sawHttpResponse = false

        if (artist.isNotBlank()) {
            val getParams =
                buildString {
                    append("track_name=").append(encode(title))
                    append("&artist_name=").append(encode(artist))
                    if (durationSec > 0) append("&duration=").append(durationSec)
                }
            val getResp = httpGet("https://lrclib.net/api/get?$getParams")
            if (getResp != null) {
                sawHttpResponse = true
                if (getResp.isNotBlank()) {
                    val obj = runCatching { JSONObject(getResp) }.getOrNull()
                    if (obj != null && !obj.optBoolean("instrumental", false)) {
                        val synced = obj.optString("syncedLyrics", "").trim()
                        if (synced.isNotEmpty()) return synced
                        val plain = obj.optString("plainLyrics", "").trim()
                        if (plain.isNotEmpty()) return plain
                    }
                }
            }
        }

        val query = if (artist.isNotBlank()) "$artist $title" else title
        val searchResp = httpGet("https://lrclib.net/api/search?q=${encode(query)}")
        if (searchResp != null) {
            sawHttpResponse = true
            if (searchResp.isNotBlank()) {
                val arr = runCatching { JSONArray(searchResp) }.getOrNull()
                if (arr != null && arr.length() > 0) {
                    val picked = LyricsQueryCleaner.pickBestCandidate(arr, durationSec)
                    if (!picked.isNullOrBlank()) return picked
                }
            }
        }

        return if (sawHttpResponse) "" else null
    }

    private fun httpGet(urlString: String): String? =
        runCatching {
            val conn = (URL(urlString).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 5_000
                readTimeout = 6_000
                setRequestProperty("User-Agent", "AudixMusicPlayer/1.0 (Android)")
                setRequestProperty("Accept", "application/json")
            }
            try {
                when (val code = conn.responseCode) {
                    in 200..299 -> conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
                    404 -> ""
                    else -> if (code in 400..499) "" else null
                }
            } finally {
                conn.disconnect()
            }
        }.getOrNull()

    private fun encode(value: String): String =
        URLEncoder.encode(value, Charsets.UTF_8.name())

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

    private companion object {
        const val NEGATIVE_CACHE_MARKER = "__AUDIX_NO_LYRICS__"
    }
}
