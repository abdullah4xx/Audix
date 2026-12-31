package com.abdullah4xx.audix.data

import android.net.Uri
import androidx.compose.runtime.Immutable

enum class LibraryTab(val key: String) {
    SONGS("songs"),
    ALBUMS("albums"),
    ARTISTS("artists"),
    GENRES("genres"),
    FOLDERS("folders"),
    PLAYLISTS("playlists"),
}

enum class SortField(val key: String) {
    NAME("name"),
    ARTIST("artist"),
    ALBUM("album"),
    DATE("date"),
    DURATION("duration"),
    TRACK("track"),
    SONG_COUNT("count"),
    DATE_ADDED("date_added"),
}

enum class RepeatModeState {
    OFF,
    ALL,
    ONE,
}

enum class SearchFilter {
    ALL,
    SONGS,
    ALBUMS,
    ARTISTS,
    GENRES,
    PLAYLISTS,
}

enum class EqPreset(
    val key: String,
    val bandsMb: List<Int>,
) {
    FLAT("flat", listOf(0, 0, 0, 0, 0)),
    BASS_BOOST("bass_boost", listOf(550, 350, 50, 0, 100)),
    VOCAL_CLARITY("vocal_clarity", listOf(-250, -50, 300, 450, 200)),
    ACOUSTIC("acoustic", listOf(200, 100, 150, 300, 250)),
    NIGHT("night", listOf(-300, 50, 250, 200, -150)),
    CUSTOM("custom", listOf(0, 0, 0, 0, 0)),
    ;

    companion object {
        val BAND_FREQUENCIES_LABELS = listOf("60Hz", "230Hz", "910Hz", "3.6kHz", "14kHz")

        fun fromKey(key: String?): EqPreset = entries.find { it.key == key } ?: FLAT
    }
}

enum class SleepTimerMode {
    OFF,
    COUNTDOWN,
    END_OF_TRACK,
}

@Immutable
data class SleepTimerState(
    val mode: SleepTimerMode = SleepTimerMode.OFF,
    val remainingSec: Int = 0,
    val isFadingOut: Boolean = false,
) {
    val isActive: Boolean
        get() = mode != SleepTimerMode.OFF
}

@Immutable
data class AbLoopState(
    val songId: Long = -1L,
    val startMs: Long? = null,
    val endMs: Long? = null,
    val enabled: Boolean = false,
)

@Immutable
data class BookmarkItem(
    val id: Long,
    val songId: Long,
    val positionMs: Long,
    val label: String,
    val createdAtMs: Long,
)

@Immutable
data class LyricLine(
    val timestampMs: Long,
    val text: String,
)

enum class LyricsSource {
    NONE,
    CUSTOM_FILE,
    LOCAL_SIDECAR,
    ONLINE_AUTO,
}

@Immutable
data class LyricsDocument(
    val songId: Long = -1L,
    val lines: List<LyricLine> = emptyList(),
    val plainText: String = "",
    val source: LyricsSource = LyricsSource.NONE,
    val offsetMs: Long = 0L,
    val customUri: String? = null,
) {
    val hasSyncedLines: Boolean
        get() = lines.isNotEmpty()
    val hasAnyLyrics: Boolean
        get() = lines.isNotEmpty() || plainText.isNotBlank()
}

@Immutable
data class SortOption(
    val field: SortField = SortField.NAME,
    val ascending: Boolean = true,
)

@Immutable
data class Song(
    val id: Long,
    val title: String,
    val artist: String,
    val artistId: Long,
    val album: String,
    val albumId: Long,
    val genre: String,
    val durationMs: Long,
    val trackNumber: Int,
    val discNumber: Int,
    val year: Int,
    val dateAddedSec: Long,
    val sizeBytes: Long,
    val mimeType: String,
    val path: String,
    val contentUri: Uri,
    val albumArtUri: Uri?,
)

@Immutable
data class Album(
    val id: Long,
    val title: String,
    val artist: String,
    val artistId: Long,
    val year: Int,
    val songCount: Int,
    val totalDurationMs: Long,
    val albumArtUri: Uri?,
    val songs: List<Song>,
)

@Immutable
data class Artist(
    val id: Long,
    val name: String,
    val albums: List<Album>,
    val songs: List<Song>,
    val albumArtUri: Uri?,
) {
    val totalDurationMs: Long
        get() = songs.sumOf { it.durationMs }
}

@Immutable
data class Genre(
    val name: String,
    val songs: List<Song>,
    val albumArtUri: Uri?,
) {
    val totalDurationMs: Long
        get() = songs.sumOf { it.durationMs }
}

@Immutable
data class MusicFolder(
    val path: String,
    val name: String,
    val songs: List<Song>,
    val totalDurationMs: Long,
    val albumArtUri: Uri?,
)

@Immutable
data class Playlist(
    val id: Long,
    val name: String,
    val songIds: List<Long>,
    val createdAtMs: Long,
)

@Immutable
data class AuxioSettings(
    val themeMode: com.abdullah4xx.audix.ui.theme.ThemeMode = com.abdullah4xx.audix.ui.theme.ThemeMode.DARK,
    val visualStyle: com.abdullah4xx.audix.ui.theme.AppVisualStyle = com.abdullah4xx.audix.ui.theme.AppVisualStyle.MATERIAL3,
    val roundCovers: Boolean = false,
    val hideCollaborators: Boolean = false,
    val intelligentSorting: Boolean = true,
    val excludeNonMusic: Boolean = true,
    val hideCallRecordings: Boolean = true,
    val minTrackDurationSec: Int = 15,
    val excludedFolderPaths: Set<String> = emptySet(),
    val keepShuffle: Boolean = true,
    val rememberPause: Boolean = false,
    val rewindBeforePrev: Boolean = true,
    val repeatPause: Boolean = false,
    val reduceMotion: Boolean = false,
    val preAmpDb: Float = 0f,
    val volumeBoostEnabled: Boolean = true,
    val eqEnabled: Boolean = false,
    val eqPreset: EqPreset = EqPreset.FLAT,
    val eqBandLevelsMb: List<Int> = EqPreset.FLAT.bandsMb,
    val replayGainEnabled: Boolean = false,
    val lyricsFontScale: Float = 1.0f,
    val autoResumeLongTracks: Boolean = true,
    val sepComma: Boolean = true,
    val sepSlash: Boolean = true,
    val sepAnd: Boolean = false,
    val sepPlus: Boolean = false,
    val visibleTabs: List<LibraryTab> = LibraryTab.entries,
    val crossfadeSec: Int = 0,
    val appLanguage: com.abdullah4xx.audix.ui.theme.AppLanguage = com.abdullah4xx.audix.ui.theme.AppLanguage.SYSTEM,
    val onboardingCompleted: Boolean = false,
    val customWallpaperPath: String = "",
    val customWallpaperDim: Float = 0.25f,
    val customWallpaperEnabled: Boolean = true,
    val customWallpaperAllThemes: Boolean = true,
    val m3AccentKey: String = "dynamic",
)

enum class SmartPlaylistType(val key: String) {
    RECENTLY_PLAYED("recently_played"),
    MOST_PLAYED("most_played"),
    RECENTLY_ADDED("recently_added"),
    FAVORITES("favorites"),
    RECITATIONS("recitations"),
}

@Immutable
data class VolumeControlState(
    val systemStep: Int = 0,
    val systemMaxStep: Int = 15,
    val systemPercent: Int = 50,
    val boostPercent: Int = 100,
    val effectivePercent: Int = 50,
    val hudVisible: Boolean = false,
    val eventSeq: Long = 0L,
    val lastDirection: Int = 0,
)

@Immutable
data class PlaybackState(
    val queue: List<Song> = emptyList(),
    val currentIndex: Int = -1,
    val isPlaying: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val shuffleEnabled: Boolean = false,
    val repeatMode: RepeatModeState = RepeatModeState.OFF,
    val playbackSpeed: Float = 1.0f,
) {
    val currentSong: Song?
        get() = queue.getOrNull(currentIndex)
}

@Immutable
data class MusicLibrary(
    val songs: List<Song> = emptyList(),
    val albums: List<Album> = emptyList(),
    val artists: List<Artist> = emptyList(),
    val genres: List<Genre> = emptyList(),
    val folders: List<MusicFolder> = emptyList(),
    val discoveredFolderPaths: List<MusicFolder> = emptyList(),
    val playlists: List<Playlist> = emptyList(),
)

sealed interface LibraryLoadState {
    data object NeedsPermission : LibraryLoadState

    data object Loading : LibraryLoadState

    data class Ready(val library: MusicLibrary) : LibraryLoadState

    data class Error(val message: String) : LibraryLoadState
}

fun formatDuration(ms: Long): String {
    val totalSeconds = (ms / 1000L).coerceAtLeast(0L)
    val hours = totalSeconds / 3600L
    val minutes = (totalSeconds % 3600L) / 60L
    val seconds = totalSeconds % 60L
    return if (hours > 0L) {
        String.format(java.util.Locale.getDefault(), "%d:%02d:%02d", hours, minutes, seconds)
    } else {
        String.format(java.util.Locale.getDefault(), "%d:%02d", minutes, seconds)
    }
}
