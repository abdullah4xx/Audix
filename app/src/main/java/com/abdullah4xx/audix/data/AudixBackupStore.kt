package com.abdullah4xx.audix.data

import android.content.Context
import android.net.Uri
import com.abdullah4xx.audix.ui.theme.AppLanguage
import com.abdullah4xx.audix.ui.theme.AppVisualStyle
import com.abdullah4xx.audix.ui.theme.ThemeMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

data class BackupPlaylistEntry(
    val name: String,
    val songIds: List<Long>,
)

data class AudixBackupData(
    val version: Int = BACKUP_VERSION,
    val createdAtMs: Long = System.currentTimeMillis(),
    val settings: AuxioSettings,
    val playlists: List<BackupPlaylistEntry>,
    val favoriteIds: Set<Long>,
) {
    companion object {
        const val BACKUP_VERSION = 1
    }
}

/**
 * Single-file JSON backup & restore for user settings, playlists, and favorites.
 * Uses zero-permission SAF URIs via CreateDocument / OpenDocument.
 * Device-local wallpaper file paths are intentionally excluded so restores stay clean across devices.
 */
object AudixBackupStore {
    private const val MAX_BACKUP_BYTES = 2 * 1024 * 1024

    fun encode(data: AudixBackupData): String {
        val s = data.settings
        val settingsObj =
            JSONObject()
                .put("themeMode", s.themeMode.name)
                .put("visualStyle", s.visualStyle.name)
                .put("roundCovers", s.roundCovers)
                .put("reduceMotion", s.reduceMotion)
                .put("hideCollaborators", s.hideCollaborators)
                .put("intelligentSorting", s.intelligentSorting)
                .put("excludeNonMusic", s.excludeNonMusic)
                .put("hideCallRecordings", s.hideCallRecordings)
                .put("minTrackDurationSec", s.minTrackDurationSec)
                .put("excludedFolderPaths", JSONArray(s.excludedFolderPaths.toList()))
                .put("keepShuffle", s.keepShuffle)
                .put("rememberPause", s.rememberPause)
                .put("rewindBeforePrev", s.rewindBeforePrev)
                .put("repeatPause", s.repeatPause)
                .put("volumeBoostEnabled", s.volumeBoostEnabled)
                .put("eqEnabled", s.eqEnabled)
                .put("eqPreset", s.eqPreset.key)
                .put("eqBandLevelsMb", JSONArray(s.eqBandLevelsMb))
                .put("replayGainEnabled", s.replayGainEnabled)
                .put("lyricsFontScale", s.lyricsFontScale.toDouble())
                .put("autoResumeLongTracks", s.autoResumeLongTracks)
                .put("sepComma", s.sepComma)
                .put("sepSlash", s.sepSlash)
                .put("sepAnd", s.sepAnd)
                .put("sepPlus", s.sepPlus)
                .put("visibleTabs", JSONArray(s.visibleTabs.map { it.key }))
                .put("crossfadeSec", s.crossfadeSec)
                .put("appLanguage", s.appLanguage.name)
                .put("customWallpaperDim", s.customWallpaperDim.toDouble())
                .put("customWallpaperEnabled", s.customWallpaperEnabled)
                .put("customWallpaperAllThemes", s.customWallpaperAllThemes)
                .put("m3AccentKey", s.m3AccentKey)

        val playlistsArr = JSONArray()
        data.playlists.forEach { pl ->
            if (pl.name.isNotBlank()) {
                playlistsArr.put(
                    JSONObject()
                        .put("name", pl.name.trim())
                        .put("songIds", JSONArray(pl.songIds)),
                )
            }
        }

        val favArr = JSONArray()
        data.favoriteIds.forEach { favArr.put(it) }

        return JSONObject()
            .put("app", "Audix")
            .put("version", data.version)
            .put("createdAtMs", data.createdAtMs)
            .put("settings", settingsObj)
            .put("playlists", playlistsArr)
            .put("favoriteIds", favArr)
            .toString(2)
    }

    fun decode(rawJson: String, fallbackSettings: AuxioSettings): AudixBackupData? =
        runCatching {
            val root = JSONObject(rawJson)
            if (root.optString("app") != "Audix") return@runCatching null
            val sObj = root.optJSONObject("settings") ?: JSONObject()

            val excludedFolders = mutableSetOf<String>()
            sObj.optJSONArray("excludedFolderPaths")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val p = arr.optString(i).trim()
                    if (p.isNotEmpty()) excludedFolders.add(p)
                }
            }

            val eqBands = mutableListOf<Int>()
            sObj.optJSONArray("eqBandLevelsMb")?.let { arr ->
                for (i in 0 until arr.length()) {
                    eqBands.add(arr.optInt(i, 0).coerceIn(-1200, 1200))
                }
            }

            val tabs = mutableListOf<LibraryTab>()
            sObj.optJSONArray("visibleTabs")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val key = arr.optString(i)
                    LibraryTab.entries.find { it.key == key }?.let { if (it !in tabs) tabs.add(it) }
                }
            }

            val restoredSettings =
                fallbackSettings.copy(
                    themeMode =
                        ThemeMode.entries.find { it.name == sObj.optString("themeMode") }
                            ?: fallbackSettings.themeMode,
                    visualStyle =
                        AppVisualStyle.entries.find { it.name == sObj.optString("visualStyle") }
                            ?: fallbackSettings.visualStyle,
                    roundCovers = sObj.optBoolean("roundCovers", fallbackSettings.roundCovers),
                    reduceMotion = sObj.optBoolean("reduceMotion", fallbackSettings.reduceMotion),
                    hideCollaborators = sObj.optBoolean("hideCollaborators", fallbackSettings.hideCollaborators),
                    intelligentSorting = sObj.optBoolean("intelligentSorting", fallbackSettings.intelligentSorting),
                    excludeNonMusic = sObj.optBoolean("excludeNonMusic", fallbackSettings.excludeNonMusic),
                    hideCallRecordings = sObj.optBoolean("hideCallRecordings", fallbackSettings.hideCallRecordings),
                    minTrackDurationSec = sObj.optInt("minTrackDurationSec", fallbackSettings.minTrackDurationSec).coerceIn(0, 300),
                    excludedFolderPaths = if (sObj.has("excludedFolderPaths")) excludedFolders else fallbackSettings.excludedFolderPaths,
                    keepShuffle = sObj.optBoolean("keepShuffle", fallbackSettings.keepShuffle),
                    rememberPause = sObj.optBoolean("rememberPause", fallbackSettings.rememberPause),
                    rewindBeforePrev = sObj.optBoolean("rewindBeforePrev", fallbackSettings.rewindBeforePrev),
                    repeatPause = sObj.optBoolean("repeatPause", fallbackSettings.repeatPause),
                    volumeBoostEnabled = sObj.optBoolean("volumeBoostEnabled", fallbackSettings.volumeBoostEnabled),
                    eqEnabled = sObj.optBoolean("eqEnabled", fallbackSettings.eqEnabled),
                    eqPreset = EqPreset.fromKey(sObj.optString("eqPreset", fallbackSettings.eqPreset.key)),
                    eqBandLevelsMb = if (eqBands.size == 5) eqBands else fallbackSettings.eqBandLevelsMb,
                    replayGainEnabled = sObj.optBoolean("replayGainEnabled", fallbackSettings.replayGainEnabled),
                    lyricsFontScale = sObj.optDouble("lyricsFontScale", fallbackSettings.lyricsFontScale.toDouble()).toFloat().coerceIn(0.85f, 1.4f),
                    autoResumeLongTracks = sObj.optBoolean("autoResumeLongTracks", fallbackSettings.autoResumeLongTracks),
                    sepComma = sObj.optBoolean("sepComma", fallbackSettings.sepComma),
                    sepSlash = sObj.optBoolean("sepSlash", fallbackSettings.sepSlash),
                    sepAnd = sObj.optBoolean("sepAnd", fallbackSettings.sepAnd),
                    sepPlus = sObj.optBoolean("sepPlus", fallbackSettings.sepPlus),
                    visibleTabs = tabs.ifEmpty { fallbackSettings.visibleTabs },
                    crossfadeSec = sObj.optInt("crossfadeSec", fallbackSettings.crossfadeSec).coerceIn(0, 10),
                    appLanguage =
                        AppLanguage.entries.find { it.name == sObj.optString("appLanguage") }
                            ?: fallbackSettings.appLanguage,
                    customWallpaperDim = sObj.optDouble("customWallpaperDim", fallbackSettings.customWallpaperDim.toDouble()).toFloat().coerceIn(0f, 0.78f),
                    customWallpaperEnabled = sObj.optBoolean("customWallpaperEnabled", fallbackSettings.customWallpaperEnabled),
                    customWallpaperAllThemes = sObj.optBoolean("customWallpaperAllThemes", fallbackSettings.customWallpaperAllThemes),
                    m3AccentKey = sObj.optString("m3AccentKey", fallbackSettings.m3AccentKey).ifBlank { "dynamic" },
                )

            val playlists = mutableListOf<BackupPlaylistEntry>()
            root.optJSONArray("playlists")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val name = obj.optString("name").trim()
                    if (name.isEmpty()) continue
                    val ids = mutableListOf<Long>()
                    obj.optJSONArray("songIds")?.let { idArr ->
                        for (j in 0 until idArr.length()) {
                            val id = idArr.optLong(j, -1L)
                            if (id > 0L) ids.add(id)
                        }
                    }
                    playlists.add(BackupPlaylistEntry(name = name, songIds = ids.distinct()))
                }
            }

            val favIds = mutableSetOf<Long>()
            root.optJSONArray("favoriteIds")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val id = arr.optLong(i, -1L)
                    if (id > 0L) favIds.add(id)
                }
            }

            AudixBackupData(
                version = root.optInt("version", AudixBackupData.BACKUP_VERSION),
                createdAtMs = root.optLong("createdAtMs", 0L),
                settings = restoredSettings,
                playlists = playlists,
                favoriteIds = favIds,
            )
        }.getOrNull()

    suspend fun writeToUri(context: Context, uri: Uri, data: AudixBackupData): Boolean =
        withContext(Dispatchers.IO) {
            runCatching {
                val payload = encode(data).toByteArray(Charsets.UTF_8)
                context.contentResolver.openOutputStream(uri, "wt")?.use { out ->
                    out.write(payload)
                    out.flush()
                    true
                } ?: false
            }.getOrDefault(false)
        }

    suspend fun readFromUri(context: Context, uri: Uri, fallbackSettings: AuxioSettings): AudixBackupData? =
        withContext(Dispatchers.IO) {
            runCatching {
                context.contentResolver.openInputStream(uri)?.use { input ->
                    val bytes = input.readBytes()
                    if (bytes.isEmpty() || bytes.size > MAX_BACKUP_BYTES) return@use null
                    decode(bytes.toString(Charsets.UTF_8), fallbackSettings)
                }
            }.getOrNull()
        }
}
