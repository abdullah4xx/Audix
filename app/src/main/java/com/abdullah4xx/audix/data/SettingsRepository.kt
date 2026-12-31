package com.abdullah4xx.audix.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.abdullah4xx.audix.ui.theme.AppLanguage
import com.abdullah4xx.audix.ui.theme.AppLanguageManager
import com.abdullah4xx.audix.ui.theme.AppVisualStyle
import com.abdullah4xx.audix.ui.theme.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.auxioDataStore: DataStore<Preferences> by preferencesDataStore(name = "auxio_settings")

class SettingsRepository(private val context: Context) {
    private val installPrefs by lazy {
        context.getSharedPreferences("audix_install_state", Context.MODE_PRIVATE)
    }

    fun isFirstInstallOnboardingDone(): Boolean =
        installPrefs.getBoolean("first_install_onboarding_done", false)

    fun markFirstInstallOnboardingDone() {
        installPrefs.edit().putBoolean("first_install_onboarding_done", true).commit()
    }

    fun readInitialSettingsSnapshot(): AuxioSettings {
        val themeName = installPrefs.getString("snap_theme_mode", null)
        val styleName = installPrefs.getString("snap_visual_style", null)
        val reduceMotion = installPrefs.getBoolean("snap_reduce_motion", false)
        val roundCovers = installPrefs.getBoolean("snap_round_covers", false)
        val onboarding = isFirstInstallOnboardingDone()
        val themeMode = ThemeMode.entries.find { it.name == themeName } ?: ThemeMode.DARK
        val visualStyle =
            when (styleName) {
                "NOTHING_OS", "BLUR_THEME" -> AppVisualStyle.MATERIAL3
                else -> AppVisualStyle.entries.find { it.name == styleName } ?: AppVisualStyle.MATERIAL3
            }
        val m3AccentKey = installPrefs.getString("snap_m3_accent", "dynamic") ?: "dynamic"
        return AuxioSettings(
            themeMode = themeMode,
            visualStyle = visualStyle,
            reduceMotion = reduceMotion,
            roundCovers = roundCovers,
            onboardingCompleted = onboarding,
            m3AccentKey = m3AccentKey,
        )
    }

    fun saveAppearanceSnapshot(settings: AuxioSettings) {
        installPrefs.edit()
            .putString("snap_theme_mode", settings.themeMode.name)
            .putString("snap_visual_style", settings.visualStyle.name)
            .putBoolean("snap_reduce_motion", settings.reduceMotion)
            .putBoolean("snap_round_covers", settings.roundCovers)
            .putString("snap_m3_accent", settings.m3AccentKey)
            .apply()
    }

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val VISUAL_STYLE = stringPreferencesKey("visual_style")
        val ROUND_COVERS = booleanPreferencesKey("round_covers")
        val HIDE_COLLABORATORS = booleanPreferencesKey("hide_collaborators")
        val INTELLIGENT_SORTING = booleanPreferencesKey("intelligent_sorting")
        val EXCLUDE_NON_MUSIC = booleanPreferencesKey("exclude_non_music")
        val HIDE_CALL_RECORDINGS = booleanPreferencesKey("hide_call_recordings")
        val MIN_TRACK_DURATION_SEC = intPreferencesKey("min_track_duration_sec")
        val EXCLUDED_FOLDER_PATHS = stringPreferencesKey("excluded_folder_paths")
        val KEEP_SHUFFLE = booleanPreferencesKey("keep_shuffle")
        val REMEMBER_PAUSE = booleanPreferencesKey("remember_pause")
        val REWIND_BEFORE_PREV = booleanPreferencesKey("rewind_before_prev")
        val REPEAT_PAUSE = booleanPreferencesKey("repeat_pause")
        val REDUCE_MOTION = booleanPreferencesKey("reduce_motion")
        val PRE_AMP_DB = floatPreferencesKey("pre_amp_db")
        val VOLUME_BOOST_ENABLED = booleanPreferencesKey("volume_boost_enabled")
        val EQ_ENABLED = booleanPreferencesKey("eq_enabled")
        val EQ_PRESET = stringPreferencesKey("eq_preset")
        val EQ_BANDS_MB = stringPreferencesKey("eq_bands_mb")
        val REPLAY_GAIN_ENABLED = booleanPreferencesKey("replay_gain_enabled")
        val LYRICS_FONT_SCALE = floatPreferencesKey("lyrics_font_scale")
        val AUTO_RESUME_LONG = booleanPreferencesKey("auto_resume_long_tracks")
        val SEP_COMMA = booleanPreferencesKey("sep_comma")
        val SEP_SLASH = booleanPreferencesKey("sep_slash")
        val SEP_AND = booleanPreferencesKey("sep_and")
        val SEP_PLUS = booleanPreferencesKey("sep_plus")
        val VISIBLE_TABS = stringPreferencesKey("visible_tabs")
        val FOLDERS_TAB_MIGRATED = booleanPreferencesKey("folders_tab_migrated")
        val CROSSFADE_SEC = intPreferencesKey("crossfade_sec")
        val APP_LANGUAGE = stringPreferencesKey("app_language")
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val CUSTOM_WALLPAPER_PATH = stringPreferencesKey("custom_wallpaper_path")
        val CUSTOM_WALLPAPER_DIM = floatPreferencesKey("custom_wallpaper_dim")
        val CUSTOM_WALLPAPER_ENABLED = booleanPreferencesKey("custom_wallpaper_enabled")
        val CUSTOM_WALLPAPER_ALL_THEMES = booleanPreferencesKey("custom_wallpaper_all_themes")
        val M3_ACCENT_KEY = stringPreferencesKey("m3_accent_key")
    }

    private fun resolveWallpaperPreference(prefs: Preferences): String =
        prefs[Keys.CUSTOM_WALLPAPER_PATH]?.takeUnless { it == "bundled://cosmic_nebula" } ?: ""

    private fun parseVisibleTabs(prefs: Preferences): List<LibraryTab> {
        val rawTabs = prefs[Keys.VISIBLE_TABS]
        val parsed =
            rawTabs
                ?.split(",")
                ?.mapNotNull { key -> LibraryTab.entries.find { it.key == key } }
                ?.distinct()
                ?.ifEmpty { LibraryTab.entries }
                ?: LibraryTab.entries
        val migrated = prefs[Keys.FOLDERS_TAB_MIGRATED] ?: false
        return if (!migrated && LibraryTab.FOLDERS !in parsed) {
            val playlistIdx = parsed.indexOf(LibraryTab.PLAYLISTS)
            if (playlistIdx >= 0) {
                parsed.toMutableList().apply { add(playlistIdx, LibraryTab.FOLDERS) }
            } else {
                parsed + LibraryTab.FOLDERS
            }
        } else {
            parsed
        }
    }

    private fun parseEqBands(raw: String?): List<Int> {
        val parsed =
            raw?.split(",")
                ?.mapNotNull { it.trim().toIntOrNull()?.coerceIn(-1200, 1200) }
                ?: emptyList()
        return if (parsed.size == 5) parsed else EqPreset.FLAT.bandsMb
    }

    private fun parseExcludedFolders(raw: String?): Set<String> =
        raw?.split("\n")
            ?.map { it.trim() }
            ?.filter { it.isNotEmpty() }
            ?.toSet()
            ?: emptySet()

    private fun buildFromPrefs(prefs: Preferences): AuxioSettings {
        val themeName = prefs[Keys.THEME_MODE] ?: ThemeMode.DARK.name
        val styleName = prefs[Keys.VISUAL_STYLE] ?: AppVisualStyle.MATERIAL3.name
        val excludeNonMusic = prefs[Keys.EXCLUDE_NON_MUSIC] ?: true
        val minDur = prefs[Keys.MIN_TRACK_DURATION_SEC] ?: if (excludeNonMusic) 15 else 0
        return AuxioSettings(
            themeMode = ThemeMode.entries.find { it.name == themeName } ?: ThemeMode.DARK,
            visualStyle =
                if (styleName == "NOTHING_OS" || styleName == "BLUR_THEME") AppVisualStyle.MATERIAL3
                else AppVisualStyle.entries.find { it.name == styleName } ?: AppVisualStyle.MATERIAL3,
            roundCovers = prefs[Keys.ROUND_COVERS] ?: false,
            hideCollaborators = prefs[Keys.HIDE_COLLABORATORS] ?: false,
            intelligentSorting = prefs[Keys.INTELLIGENT_SORTING] ?: true,
            excludeNonMusic = excludeNonMusic,
            hideCallRecordings = prefs[Keys.HIDE_CALL_RECORDINGS] ?: true,
            minTrackDurationSec = minDur.coerceIn(0, 300),
            excludedFolderPaths = parseExcludedFolders(prefs[Keys.EXCLUDED_FOLDER_PATHS]),
            keepShuffle = prefs[Keys.KEEP_SHUFFLE] ?: true,
            rememberPause = prefs[Keys.REMEMBER_PAUSE] ?: false,
            rewindBeforePrev = prefs[Keys.REWIND_BEFORE_PREV] ?: true,
            repeatPause = prefs[Keys.REPEAT_PAUSE] ?: false,
            reduceMotion = prefs[Keys.REDUCE_MOTION] ?: false,
            preAmpDb = prefs[Keys.PRE_AMP_DB] ?: 0f,
            volumeBoostEnabled = prefs[Keys.VOLUME_BOOST_ENABLED] ?: true,
            eqEnabled = prefs[Keys.EQ_ENABLED] ?: false,
            eqPreset = EqPreset.fromKey(prefs[Keys.EQ_PRESET]),
            eqBandLevelsMb = parseEqBands(prefs[Keys.EQ_BANDS_MB]),
            replayGainEnabled = prefs[Keys.REPLAY_GAIN_ENABLED] ?: false,
            lyricsFontScale = (prefs[Keys.LYRICS_FONT_SCALE] ?: 1.0f).coerceIn(0.85f, 1.4f),
            autoResumeLongTracks = prefs[Keys.AUTO_RESUME_LONG] ?: true,
            sepComma = prefs[Keys.SEP_COMMA] ?: true,
            sepSlash = prefs[Keys.SEP_SLASH] ?: true,
            sepAnd = prefs[Keys.SEP_AND] ?: false,
            sepPlus = prefs[Keys.SEP_PLUS] ?: false,
            visibleTabs = parseVisibleTabs(prefs),
            crossfadeSec = (prefs[Keys.CROSSFADE_SEC] ?: 0).coerceIn(0, 10),
            appLanguage =
                prefs[Keys.APP_LANGUAGE]
                    ?.let { name -> AppLanguage.entries.find { it.name == name } }
                    ?: AppLanguageManager.getSavedLanguage(context),
            onboardingCompleted =
                (prefs[Keys.ONBOARDING_COMPLETED] ?: false) || isFirstInstallOnboardingDone(),
            customWallpaperPath = resolveWallpaperPreference(prefs),
            customWallpaperDim = (prefs[Keys.CUSTOM_WALLPAPER_DIM] ?: 0.25f).coerceIn(0f, 0.78f),
            customWallpaperEnabled = prefs[Keys.CUSTOM_WALLPAPER_ENABLED] ?: true,
            customWallpaperAllThemes = prefs[Keys.CUSTOM_WALLPAPER_ALL_THEMES] ?: true,
            m3AccentKey = prefs[Keys.M3_ACCENT_KEY] ?: "dynamic",
        )
    }

    val settings: Flow<AuxioSettings> =
        context.auxioDataStore.data.map { prefs ->
            buildFromPrefs(prefs).also { resolved ->
                saveAppearanceSnapshot(resolved)
            }
        }

    suspend fun update(transform: (AuxioSettings) -> AuxioSettings) {
        context.auxioDataStore.edit { prefs ->
            val current = buildFromPrefs(prefs)
            val next = transform(current)
            prefs[Keys.THEME_MODE] = next.themeMode.name
            prefs[Keys.VISUAL_STYLE] = next.visualStyle.name
            prefs[Keys.ROUND_COVERS] = next.roundCovers
            prefs[Keys.HIDE_COLLABORATORS] = next.hideCollaborators
            prefs[Keys.INTELLIGENT_SORTING] = next.intelligentSorting
            prefs[Keys.EXCLUDE_NON_MUSIC] = next.excludeNonMusic
            prefs[Keys.HIDE_CALL_RECORDINGS] = next.hideCallRecordings
            prefs[Keys.MIN_TRACK_DURATION_SEC] = next.minTrackDurationSec.coerceIn(0, 300)
            prefs[Keys.EXCLUDED_FOLDER_PATHS] =
                next.excludedFolderPaths.map { it.trim() }.filter { it.isNotEmpty() }.joinToString("\n")
            prefs[Keys.KEEP_SHUFFLE] = next.keepShuffle
            prefs[Keys.REMEMBER_PAUSE] = next.rememberPause
            prefs[Keys.REWIND_BEFORE_PREV] = next.rewindBeforePrev
            prefs[Keys.REPEAT_PAUSE] = next.repeatPause
            prefs[Keys.REDUCE_MOTION] = next.reduceMotion
            prefs[Keys.PRE_AMP_DB] = next.preAmpDb
            prefs[Keys.VOLUME_BOOST_ENABLED] = next.volumeBoostEnabled
            prefs[Keys.EQ_ENABLED] = next.eqEnabled
            prefs[Keys.EQ_PRESET] = next.eqPreset.key
            prefs[Keys.EQ_BANDS_MB] =
                next.eqBandLevelsMb.take(5).let { if (it.size == 5) it else EqPreset.FLAT.bandsMb }
                    .joinToString(",")
            prefs[Keys.REPLAY_GAIN_ENABLED] = next.replayGainEnabled
            prefs[Keys.LYRICS_FONT_SCALE] = next.lyricsFontScale.coerceIn(0.85f, 1.4f)
            prefs[Keys.AUTO_RESUME_LONG] = next.autoResumeLongTracks
            prefs[Keys.SEP_COMMA] = next.sepComma
            prefs[Keys.SEP_SLASH] = next.sepSlash
            prefs[Keys.SEP_AND] = next.sepAnd
            prefs[Keys.SEP_PLUS] = next.sepPlus
            prefs[Keys.VISIBLE_TABS] =
                next.visibleTabs.ifEmpty { LibraryTab.entries }.joinToString(",") { it.key }
            prefs[Keys.FOLDERS_TAB_MIGRATED] = true
            prefs[Keys.CROSSFADE_SEC] = next.crossfadeSec.coerceIn(0, 10)
            prefs[Keys.APP_LANGUAGE] = next.appLanguage.name
            prefs[Keys.ONBOARDING_COMPLETED] = next.onboardingCompleted
            prefs[Keys.CUSTOM_WALLPAPER_PATH] = next.customWallpaperPath
            prefs[Keys.CUSTOM_WALLPAPER_DIM] = next.customWallpaperDim.coerceIn(0f, 0.78f)
            prefs[Keys.CUSTOM_WALLPAPER_ENABLED] = next.customWallpaperEnabled
            prefs[Keys.CUSTOM_WALLPAPER_ALL_THEMES] = next.customWallpaperAllThemes
            prefs[Keys.M3_ACCENT_KEY] = next.m3AccentKey
            saveAppearanceSnapshot(next)
        }
    }
}
