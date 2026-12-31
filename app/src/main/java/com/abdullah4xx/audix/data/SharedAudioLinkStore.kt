package com.abdullah4xx.audix.data

import android.content.Context
import android.net.Uri
import androidx.compose.runtime.Immutable
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

enum class AudioLinkFormat(val label: String) {
    M4A("M4A"),
    MP3("MP3"),
    OPUS("OPUS"),
    FLAC("FLAC"),
}

enum class AudioLinkQuality(val key: String) {
    Q128("128k"),
    Q192("192k"),
    Q320("320k"),
    LOSSLESS("lossless"),
}

@Immutable
data class SharedAudioLink(
    val id: String = UUID.randomUUID().toString(),
    val url: String,
    val title: String,
    val author: String = "",
    val thumbnailUrl: String = "",
    val sourceName: String = "",
    val format: AudioLinkFormat = AudioLinkFormat.M4A,
    val quality: AudioLinkQuality = AudioLinkQuality.Q320,
    val savedAtMs: Long = System.currentTimeMillis(),
)

data class ResolvedLinkMetadata(
    val title: String,
    val author: String,
    val thumbnailUrl: String,
    val sourceName: String,
    val durationSeconds: Long = 0L,
)

object SharedLinkParser {
    private val URL_REGEX = Regex("https?://[\\w\\-._~:/?#\\[\\]@!$&'()*+,;=%]+", RegexOption.IGNORE_CASE)
    private val TRAILING_PUNCT = charArrayOf('.', ',', ';', ')', ']', '>', '"', '\'')
    private val ALLOWED_SCHEMES = setOf("http", "https")
    private val YOUTUBE_HOSTS = setOf("youtube.com", "www.youtube.com", "m.youtube.com", "music.youtube.com", "youtu.be")
    private val YOUTUBE_ID_REGEX = Regex("^[A-Za-z0-9_-]{11}$")

    fun extractFirstSafeUrl(sharedText: String?): String? {
        if (sharedText.isNullOrBlank()) return null
        val match = URL_REGEX.find(sharedText) ?: return null
        val candidate = match.value.trimEnd(*TRAILING_PUNCT)
        return candidate.takeIf { isSafeExternalUrl(it) }
    }

    fun isSafeExternalUrl(url: String?): Boolean {
        if (url.isNullOrBlank()) return false
        val parsed = runCatching { Uri.parse(url.trim()) }.getOrNull() ?: return false
        val scheme = parsed.scheme?.lowercase() ?: return false
        val host = parsed.host?.lowercase() ?: return false
        return scheme in ALLOWED_SCHEMES && host.isNotBlank() && host.contains('.')
    }

    fun isYouTubeUrl(url: String): Boolean {
        val host = runCatching { Uri.parse(url).host?.lowercase() }.getOrNull() ?: return false
        return host in YOUTUBE_HOSTS || host.endsWith(".youtube.com")
    }

    fun extractYouTubeVideoId(url: String): String? {
        val uri = runCatching { Uri.parse(url) }.getOrNull() ?: return null
        val host = uri.host?.lowercase() ?: return null
        val rawId =
            when {
                host == "youtu.be" -> uri.pathSegments.firstOrNull()
                host.endsWith("youtube.com") -> {
                    when {
                        uri.path == "/watch" -> uri.getQueryParameter("v")
                        uri.pathSegments.size >= 2 && uri.pathSegments[0] in setOf("shorts", "live", "embed") ->
                            uri.pathSegments[1]
                        else -> uri.getQueryParameter("v")
                    }
                }
                else -> null
            }
        return rawId?.takeIf { YOUTUBE_ID_REGEX.matches(it) }
    }

    fun sourceDisplayName(url: String): String {
        if (isYouTubeUrl(url)) {
            val host = runCatching { Uri.parse(url).host?.lowercase() }.getOrNull() ?: ""
            return if (host == "music.youtube.com") "YouTube Music" else "YouTube"
        }
        val host = runCatching { Uri.parse(url).host?.lowercase() }.getOrNull().orEmpty()
        return host.removePrefix("www.")
    }

    /**
     * Estimates resulting audio-only file size in bytes from track duration, format, and quality.
     * Uses standard CBR estimates (128/192/320 kbps) and typical 16-bit/44.1kHz FLAC average (~850 kbps).
     */
    fun estimateAudioSizeBytes(
        durationSeconds: Long,
        format: AudioLinkFormat,
        quality: AudioLinkQuality,
    ): Long {
        if (durationSeconds <= 0L) return 0L
        val kbps =
            when {
                format == AudioLinkFormat.FLAC && quality == AudioLinkQuality.LOSSLESS -> 850.0
                format == AudioLinkFormat.FLAC -> 720.0
                format == AudioLinkFormat.OPUS && quality == AudioLinkQuality.LOSSLESS -> 256.0
                quality == AudioLinkQuality.Q128 -> 128.0
                quality == AudioLinkQuality.Q192 -> 192.0
                quality == AudioLinkQuality.Q320 -> 320.0
                quality == AudioLinkQuality.LOSSLESS -> 850.0
                else -> 192.0
            }
        val audioBytes = (durationSeconds * kbps * 1000.0 / 8.0)
        // Small container/metadata overhead (~2%)
        return (audioBytes * 1.02).toLong()
    }

    fun formatEstimatedSize(bytes: Long): String {
        if (bytes <= 0L) return ""
        val kb = bytes / 1024.0
        val mb = kb / 1024.0
        return when {
            mb >= 100.0 -> String.format(java.util.Locale.US, "~%.0f MB", mb)
            mb >= 1.0 -> String.format(java.util.Locale.US, "~%.1f MB", mb)
            else -> String.format(java.util.Locale.US, "~%.0f KB", kb.coerceAtLeast(1.0))
        }
    }
}

class SharedAudioLinkStore(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadAll(): List<SharedAudioLink> {
        val raw = prefs.getString(KEY_LINKS, null) ?: return emptyList()
        val arr = runCatching { JSONArray(raw) }.getOrNull() ?: return emptyList()
        val items = mutableListOf<SharedAudioLink>()
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            val url = obj.optString("url", "")
            if (!SharedLinkParser.isSafeExternalUrl(url)) continue
            items.add(
                SharedAudioLink(
                    id = obj.optString("id", UUID.randomUUID().toString()),
                    url = url,
                    title = obj.optString("title", url),
                    author = obj.optString("author", ""),
                    thumbnailUrl = obj.optString("thumbnailUrl", ""),
                    sourceName = obj.optString("sourceName", SharedLinkParser.sourceDisplayName(url)),
                    format = AudioLinkFormat.entries.find { it.name == obj.optString("format") } ?: AudioLinkFormat.M4A,
                    quality = AudioLinkQuality.entries.find { it.name == obj.optString("quality") } ?: AudioLinkQuality.Q320,
                    savedAtMs = obj.optLong("savedAtMs", 0L),
                ),
            )
        }
        return items.sortedByDescending { it.savedAtMs }
    }

    fun save(link: SharedAudioLink): List<SharedAudioLink> {
        val current = loadAll().filterNot { it.url == link.url }
        val updated = (listOf(link) + current).take(MAX_SAVED_LINKS)
        persist(updated)
        return updated
    }

    fun remove(id: String): List<SharedAudioLink> {
        val updated = loadAll().filterNot { it.id == id }
        persist(updated)
        return updated
    }

    private fun persist(items: List<SharedAudioLink>) {
        val arr = JSONArray()
        items.forEach { item ->
            arr.put(
                JSONObject()
                    .put("id", item.id)
                    .put("url", item.url)
                    .put("title", item.title)
                    .put("author", item.author)
                    .put("thumbnailUrl", item.thumbnailUrl)
                    .put("sourceName", item.sourceName)
                    .put("format", item.format.name)
                    .put("quality", item.quality.name)
                    .put("savedAtMs", item.savedAtMs),
            )
        }
        prefs.edit().putString(KEY_LINKS, arr.toString()).apply()
    }

    suspend fun fetchMetadata(url: String): ResolvedLinkMetadata? =
        withContext(Dispatchers.IO) {
            if (!SharedLinkParser.isYouTubeUrl(url)) {
                return@withContext ResolvedLinkMetadata(
                    title = "",
                    author = "",
                    thumbnailUrl = "",
                    sourceName = SharedLinkParser.sourceDisplayName(url),
                    durationSeconds = 0L,
                )
            }
            val durationSec = fetchYouTubeDurationSeconds(url)
            runCatching {
                val encoded = URLEncoder.encode(url, Charsets.UTF_8.name())
                val endpoint = "https://www.youtube.com/oembed?url=$encoded&format=json"
                val conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 5_000
                    readTimeout = 5_000
                    setRequestProperty("User-Agent", "AudixMusicPlayer/1.0 (Android)")
                }
                try {
                    if (conn.responseCode in 200..299) {
                        val body = conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
                        val obj = JSONObject(body)
                        ResolvedLinkMetadata(
                            title = obj.optString("title", "").trim(),
                            author = obj.optString("author_name", "").trim(),
                            thumbnailUrl = obj.optString("thumbnail_url", "").trim().takeIf { SharedLinkParser.isSafeExternalUrl(it) }.orEmpty(),
                            sourceName = SharedLinkParser.sourceDisplayName(url),
                            durationSeconds = durationSec,
                        )
                    } else {
                        if (durationSec > 0L) {
                            ResolvedLinkMetadata("", "", "", SharedLinkParser.sourceDisplayName(url), durationSec)
                        } else null
                    }
                } finally {
                    conn.disconnect()
                }
            }.getOrNull()
        }

    private fun fetchYouTubeDurationSeconds(url: String): Long =
        runCatching {
            val videoId = SharedLinkParser.extractYouTubeVideoId(url) ?: return@runCatching 0L
            val watchUrl = "https://www.youtube.com/watch?v=$videoId"
            val conn = (URL(watchUrl).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 4_500
                readTimeout = 5_000
                setRequestProperty("User-Agent", "Mozilla/5.0 (Android)")
                setRequestProperty("Accept-Language", "en-US,en;q=0.9")
            }
            try {
                if (conn.responseCode !in 200..299) return@runCatching 0L
                val html = conn.inputStream.bufferedReader(Charsets.UTF_8).use { reader ->
                    val buf = CharArray(256_000)
                    val read = reader.read(buf)
                    if (read > 0) String(buf, 0, read) else ""
                }
                val match = LENGTH_SECONDS_REGEX.find(html) ?: approxDurationMsRegex.find(html)?.let {
                    return@runCatching (it.groupValues[1].toLongOrNull() ?: 0L) / 1000L
                }
                match?.groupValues?.getOrNull(1)?.toLongOrNull() ?: 0L
            } finally {
                conn.disconnect()
            }
        }.getOrDefault(0L)

    private val LENGTH_SECONDS_REGEX = Regex("\"lengthSeconds\"\\s*:\\s*\"(\\d+)\"")
    private val approxDurationMsRegex = Regex("\"approxDurationMs\"\\s*:\\s*\"(\\d+)\"")

    private companion object {
        const val PREFS_NAME = "audix_shared_links"
        const val KEY_LINKS = "saved_links_json"
        const val MAX_SAVED_LINKS = 50
    }
}
