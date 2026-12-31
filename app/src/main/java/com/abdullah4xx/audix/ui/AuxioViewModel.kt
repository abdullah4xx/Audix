package com.abdullah4xx.audix.ui

import android.app.Application
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.database.ContentObserver
import android.media.AudioManager
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.provider.MediaStore
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.abdullah4xx.audix.audio.bluetooth.BluetoothDeviceIntelligenceEngine
import com.abdullah4xx.audix.audio.bluetooth.BluetoothEngineState
import com.abdullah4xx.audix.audio.bluetooth.DeviceAutoResumeOverride
import com.abdullah4xx.audix.audio.bluetooth.SmartAudioSettings
import com.abdullah4xx.audix.audio.visual.AudioDeviceVisualCategory
import com.abdullah4xx.audix.data.AbLoopState
import com.abdullah4xx.audix.data.Album
import com.abdullah4xx.audix.data.Artist
import com.abdullah4xx.audix.data.AuxioDatabase
import com.abdullah4xx.audix.data.AuxioSettings
import com.abdullah4xx.audix.data.BookmarkItem
import com.abdullah4xx.audix.data.EqPreset
import com.abdullah4xx.audix.data.Genre
import com.abdullah4xx.audix.data.LibraryLoadState
import com.abdullah4xx.audix.data.LibraryTab
import com.abdullah4xx.audix.data.ListeningHistoryEntity
import com.abdullah4xx.audix.data.LyricsDocument
import com.abdullah4xx.audix.data.LyricsRepository
import com.abdullah4xx.audix.data.MediaStoreRepository
import com.abdullah4xx.audix.data.MusicFolder
import com.abdullah4xx.audix.data.MusicLibrary
import com.abdullah4xx.audix.data.PlaybackState
import com.abdullah4xx.audix.data.Playlist
import com.abdullah4xx.audix.data.PlaylistRepository
import com.abdullah4xx.audix.data.SearchFilter
import com.abdullah4xx.audix.data.SettingsRepository
import com.abdullah4xx.audix.data.SleepTimerMode
import com.abdullah4xx.audix.data.SleepTimerState
import com.abdullah4xx.audix.data.SmartPlaylistType
import com.abdullah4xx.audix.data.Song
import com.abdullah4xx.audix.data.SortField
import com.abdullah4xx.audix.data.SortOption
import com.abdullah4xx.audix.data.VolumeControlState
import com.abdullah4xx.audix.data.sortKey
import com.abdullah4xx.audix.playback.PlaybackController
import com.abdullah4xx.audix.playback.QuranRecitationGuard
import com.abdullah4xx.audix.widget.AuxioMusicWidgetProvider
import com.abdullah4xx.audix.widget.WidgetRenderState
import java.io.File
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class RootDestination {
    LIBRARY,
    SEARCH,
    SETTINGS,
}

sealed interface DetailRoute {
    data class AlbumDetail(val albumId: Long) : DetailRoute

    data class ArtistDetail(val artistId: Long) : DetailRoute

    data class GenreDetail(val genreName: String) : DetailRoute

    data class FolderDetail(val folderPath: String) : DetailRoute

    data class PlaylistDetail(val playlistId: Long) : DetailRoute

    data class SmartPlaylistDetail(val type: SmartPlaylistType) : DetailRoute
}

sealed interface ActiveSheet {
    data object NowPlaying : ActiveSheet

    data object Queue : ActiveSheet

    data class SongMenu(val song: Song, val fromPlaylistId: Long? = null) : ActiveSheet

    data class AddToPlaylist(val songs: List<Song>) : ActiveSheet

    data class SongDetail(val song: Song) : ActiveSheet

    data class DeleteSong(val song: Song) : ActiveSheet

    data object Sort : ActiveSheet

    data object NewPlaylist : ActiveSheet

    data class RenamePlaylist(val playlist: Playlist) : ActiveSheet

    data class DeletePlaylist(val playlist: Playlist) : ActiveSheet

    data object CustomizeTabs : ActiveSheet

    data object PreAmp : ActiveSheet

    data object Equalizer : ActiveSheet

    data object Separators : ActiveSheet

    data object ThemePicker : ActiveSheet

    data object VisualStylePicker : ActiveSheet

    data object LanguagePicker : ActiveSheet

    data object SleepTimer : ActiveSheet

    data object PlaybackSpeed : ActiveSheet

    data object Crossfade : ActiveSheet

    data object About : ActiveSheet

    data object AudioDevices : ActiveSheet

    data class Lyrics(val song: Song) : ActiveSheet

    data class BookmarksAndLoop(val song: Song) : ActiveSheet

    data object ListeningStats : ActiveSheet

    data class ShareCard(val song: Song) : ActiveSheet

    data object FolderFilter : ActiveSheet

    data object MinDurationPicker : ActiveSheet
}

enum class SettingsCategory {
    HUB,
    UI,
    PERSONALIZE,
    AUDIO,
    MUSIC,
    DOWNLOADS,
    ABOUT,
}

@OptIn(ExperimentalCoroutinesApi::class)
class AuxioViewModel(application: Application) : AndroidViewModel(application) {
    private val mediaStoreRepository = MediaStoreRepository(application)
    private val settingsRepository = SettingsRepository(application)
    private val db = AuxioDatabase.getInstance(application)
    private val playlistRepository =
        PlaylistRepository(
            dao = db.playlistDao(),
            favoriteDao = db.favoriteDao(),
            historyDao = db.historyDao(),
            bookmarkDao = db.bookmarkDao(),
            playbackMetaDao = db.playbackMetaDao(),
        )
    private val lyricsRepository = LyricsRepository(application, playlistRepository)
    private val playbackController = PlaybackController(application)
    private var autoPausedByBluetooth = false
    private val bluetoothEngine: BluetoothDeviceIntelligenceEngine =
        BluetoothDeviceIntelligenceEngine(
            context = application,
            onAutoPauseRequested = {
                if (playbackController.state.value.isPlaying) {
                    autoPausedByBluetooth = true
                    playbackController.pause()
                }
            },
            onAutoResumeRequested = {
                if (autoPausedByBluetooth && playbackController.state.value.currentSong != null) {
                    autoPausedByBluetooth = false
                    playbackController.resume()
                } else if (!playbackController.state.value.isPlaying && playbackController.state.value.currentSong != null) {
                    val activeOverride = bluetoothEngine.state.value.activeDevice?.autoResumeOverride
                    if (activeOverride == DeviceAutoResumeOverride.ALWAYS) {
                        playbackController.resume()
                    }
                }
            },
        )
    val bluetoothState: StateFlow<BluetoothEngineState> = bluetoothEngine.state
    private val audioManager = application.getSystemService(AudioManager::class.java)
    private var sleepTimerJob: Job? = null
    private var endOfTrackBaselineSongId: Long? = null
    private var endOfTrackArmed: Boolean = false
    private var volumeHudJob: Job? = null
    private var volumeReceiverRegistered = false
    private var lastVolumeOverrideAtMs = 0L
    private var volumeEventSeq = 0L

    private val _hasPermission = MutableStateFlow(false)
    val hasPermission: StateFlow<Boolean> = _hasPermission.asStateFlow()

    private var mediaObserver: ContentObserver? = null
    private var mediaRescanJob: Job? = null

    private val _rawLibrary = MutableStateFlow(MusicLibrary())
    private val _isScanning = MutableStateFlow(false)
    private val _scanError = MutableStateFlow<String?>(null)

    private val _rootDestination = MutableStateFlow(RootDestination.LIBRARY)
    val rootDestination: StateFlow<RootDestination> = _rootDestination.asStateFlow()

    private val _selectedTab = MutableStateFlow(LibraryTab.SONGS)
    val selectedTab: StateFlow<LibraryTab> = _selectedTab.asStateFlow()

    private val _detailStack = MutableStateFlow<List<DetailRoute>>(emptyList())
    val detailStack: StateFlow<List<DetailRoute>> = _detailStack.asStateFlow()

    private val _activeSheet = MutableStateFlow<ActiveSheet?>(null)
    val activeSheet: StateFlow<ActiveSheet?> = _activeSheet.asStateFlow()

    private val _pendingShareUrl = MutableStateFlow<String?>(null)
    val pendingShareUrl: StateFlow<String?> = _pendingShareUrl.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _searchFilter = MutableStateFlow(SearchFilter.ALL)
    val searchFilter: StateFlow<SearchFilter> = _searchFilter.asStateFlow()

    private val _showFavoritesOnly = MutableStateFlow(false)
    val showFavoritesOnly: StateFlow<Boolean> = _showFavoritesOnly.asStateFlow()

    private val _settingsCategory = MutableStateFlow(SettingsCategory.HUB)
    val settingsCategory: StateFlow<SettingsCategory> = _settingsCategory.asStateFlow()

    private val _sleepTimerState = MutableStateFlow(SleepTimerState())
    val sleepTimerState: StateFlow<SleepTimerState> = _sleepTimerState.asStateFlow()

    val sleepTimerRemainingSec: StateFlow<Long> =
        _sleepTimerState
            .map { state ->
                when (state.mode) {
                    SleepTimerMode.COUNTDOWN -> state.remainingSec.toLong()
                    SleepTimerMode.END_OF_TRACK -> -1L
                    SleepTimerMode.OFF -> 0L
                }
            }
            .stateIn(viewModelScope, SharingStarted.Eagerly, 0L)

    private val _abLoopState = MutableStateFlow(AbLoopState())
    val abLoopState: StateFlow<AbLoopState> = _abLoopState.asStateFlow()

    private val _currentLyrics = MutableStateFlow<LyricsDocument?>(null)
    val currentLyrics: StateFlow<LyricsDocument?> = _currentLyrics.asStateFlow()

    private val _volumeState = MutableStateFlow(readSystemVolumeSnapshot(boostPercent = 100, visible = false))
    val volumeState: StateFlow<VolumeControlState> = _volumeState.asStateFlow()

    private val volumeChangeReceiver =
        object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                if (intent?.action == "android.media.VOLUME_CHANGED_ACTION") {
                    syncVolumeStateFromSystem()
                }
            }
        }

    val favoriteIds: StateFlow<Set<Long>> =
        playlistRepository.favoriteIds.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptySet(),
        )

    private val _sortOptions =
        MutableStateFlow(
            mapOf(
                LibraryTab.SONGS to SortOption(SortField.NAME, true),
                LibraryTab.ALBUMS to SortOption(SortField.NAME, true),
                LibraryTab.ARTISTS to SortOption(SortField.NAME, true),
                LibraryTab.GENRES to SortOption(SortField.NAME, true),
                LibraryTab.FOLDERS to SortOption(SortField.NAME, true),
                LibraryTab.PLAYLISTS to SortOption(SortField.NAME, true),
            ),
        )
    val sortOptions: StateFlow<Map<LibraryTab, SortOption>> = _sortOptions.asStateFlow()

    private val _settingsLoaded = MutableStateFlow(false)
    val settingsLoaded: StateFlow<Boolean> = _settingsLoaded.asStateFlow()

    private val _onboardingDone = MutableStateFlow(settingsRepository.isFirstInstallOnboardingDone())
    val onboardingDone: StateFlow<Boolean> = _onboardingDone.asStateFlow()

    private val initialSettingsSnapshot = settingsRepository.readInitialSettingsSnapshot()

    val settings: StateFlow<AuxioSettings> =
        settingsRepository.settings.stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = initialSettingsSnapshot,
        )

    val playlists: StateFlow<List<Playlist>> =
        playlistRepository.playlists.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList(),
        )

    val historyEntries: StateFlow<List<ListeningHistoryEntity>> =
        playlistRepository.historyEntries.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList(),
        )

    val playbackState: StateFlow<PlaybackState> = playbackController.state

    val currentBookmarks: StateFlow<List<BookmarkItem>> =
        playbackState
            .map { it.currentSong?.id ?: -1L }
            .distinctUntilChanged()
            .flatMapLatest { songId ->
                if (songId >= 0L) playlistRepository.observeBookmarksForSong(songId)
                else flowOf(emptyList())
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = emptyList(),
            )

    val libraryState: StateFlow<LibraryLoadState> =
        combine(
            _hasPermission,
            _isScanning,
            _scanError,
            _rawLibrary,
            playlists,
        ) { hasPerm, scanning, error, raw, pls ->
            when {
                !hasPerm -> LibraryLoadState.NeedsPermission
                scanning && raw.songs.isEmpty() -> LibraryLoadState.Loading
                error != null && raw.songs.isEmpty() -> LibraryLoadState.Error(error)
                else -> LibraryLoadState.Ready(raw.copy(playlists = pls))
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = LibraryLoadState.NeedsPermission,
        )

    init {
        bluetoothEngine.start()
        viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) {
            runCatching { File(application.filesDir, "demo_audio").deleteRecursively() }
        }
        runCatching {
            ContextCompat.registerReceiver(
                application,
                volumeChangeReceiver,
                IntentFilter("android.media.VOLUME_CHANGED_ACTION"),
                ContextCompat.RECEIVER_EXPORTED,
            )
            volumeReceiverRegistered = true
        }
        viewModelScope.launch {
            val loaded = settingsRepository.settings.first()
            settingsRepository.saveAppearanceSnapshot(loaded)
            _settingsLoaded.value = true
        }
        viewModelScope.launch {
            settings.collect { current ->
                if (current.onboardingCompleted && !_onboardingDone.value) {
                    settingsRepository.markFirstInstallOnboardingDone()
                    _onboardingDone.value = true
                }
                playbackController.updateSettings(current)
                if (!current.volumeBoostEnabled && _volumeState.value.boostPercent > 100) {
                    applyBoostPercent(100, showHud = false)
                }
                if (_selectedTab.value !in current.visibleTabs) {
                    _selectedTab.value = current.visibleTabs.first()
                }
            }
        }
        // Track song transitions, play count, lyrics loading, A-B loop enforcement, end-of-track sleep timer,
        // listening duration accumulation, and long-track resume persistence.
        viewModelScope.launch {
            var lastRecordedSongId: Long? = null
            var lastLyricsSongId: Long? = null
            var lastFullWidgetSignature: String? = null
            var lastTrackedSongId: Long = -1L
            var lastTickAtMs: Long = 0L
            var accumulatedListenMs: Long = 0L
            var lastResumeSavedAtMs: Long = 0L
            var lastLoopSeekAtMs: Long = 0L

            combine(playbackState, favoriteIds) { pb, favs -> pb to favs }
                .collect { (pb, favs) ->
                    val current = pb.currentSong
                    val nowRealtime = android.os.SystemClock.elapsedRealtime()

                    if (current == null) {
                        lastRecordedSongId = null
                        if (lastLyricsSongId != null) {
                            lastLyricsSongId = null
                            _currentLyrics.value = null
                        }
                        if (_abLoopState.value.songId != -1L) {
                            _abLoopState.value = AbLoopState()
                        }
                    } else {
                        if (pb.isPlaying && current.id != lastRecordedSongId) {
                            lastRecordedSongId = current.id
                            playlistRepository.recordSongPlay(current.id)
                        }
                        if (current.id != lastLyricsSongId) {
                            lastLyricsSongId = current.id
                            loadLyricsForSong(current)
                            if (_abLoopState.value.songId != current.id) {
                                _abLoopState.value = AbLoopState()
                            }
                        }
                    }

                    // End-of-track sleep timer handler
                    val timer = _sleepTimerState.value
                    if (timer.mode == SleepTimerMode.END_OF_TRACK) {
                        val baselineId = endOfTrackBaselineSongId
                        if (current != null && baselineId != null && current.id != baselineId && endOfTrackArmed) {
                            endOfTrackArmed = false
                            endOfTrackBaselineSongId = null
                            playbackController.pause()
                            playbackController.setSleepFadeGain(1f)
                            _sleepTimerState.value = SleepTimerState()
                        } else if (current != null && current.id == baselineId && pb.durationMs > 0L) {
                            val remaining = pb.durationMs - pb.positionMs
                            if (remaining in 1L..15_000L && pb.isPlaying) {
                                val fade = (remaining.toFloat() / 15_000f).coerceIn(0.08f, 1f)
                                playbackController.setSleepFadeGain(fade)
                                _sleepTimerState.update { it.copy(isFadingOut = true) }
                            } else if (remaining <= 250L && pb.isPlaying) {
                                endOfTrackArmed = false
                                endOfTrackBaselineSongId = null
                                playbackController.pause()
                                playbackController.setSleepFadeGain(1f)
                                _sleepTimerState.value = SleepTimerState()
                            }
                        }
                    }

                    // A-B Loop enforcement
                    val loop = _abLoopState.value
                    if (
                        loop.enabled &&
                        current != null &&
                        loop.songId == current.id &&
                        loop.startMs != null &&
                        loop.endMs != null &&
                        loop.endMs > loop.startMs + 400L &&
                        nowRealtime - lastLoopSeekAtMs > 450L
                    ) {
                        if (pb.positionMs >= loop.endMs || pb.positionMs + 300L < loop.startMs) {
                            lastLoopSeekAtMs = nowRealtime
                            playbackController.seekTo(loop.startMs)
                        }
                    }

                    // Real listening duration & long-track resume point saving (tracks >= 5 min)
                    if (current != null && pb.isPlaying) {
                        if (lastTrackedSongId == current.id && lastTickAtMs > 0L) {
                            val delta = (nowRealtime - lastTickAtMs).coerceIn(0L, 2_000L)
                            accumulatedListenMs += delta
                            if (accumulatedListenMs >= 5_000L) {
                                val flushMs = accumulatedListenMs
                                accumulatedListenMs = 0L
                                viewModelScope.launch {
                                    playlistRepository.addListenDuration(current.id, flushMs)
                                }
                            }
                        } else {
                            if (accumulatedListenMs >= 1_000L && lastTrackedSongId >= 0L) {
                                val flushId = lastTrackedSongId
                                val flushMs = accumulatedListenMs
                                viewModelScope.launch {
                                    playlistRepository.addListenDuration(flushId, flushMs)
                                }
                            }
                            accumulatedListenMs = 0L
                        }
                        lastTrackedSongId = current.id
                        lastTickAtMs = nowRealtime

                        if (
                            settings.value.autoResumeLongTracks &&
                            pb.durationMs >= LONG_TRACK_THRESHOLD_MS &&
                            nowRealtime - lastResumeSavedAtMs >= 5_000L
                        ) {
                            lastResumeSavedAtMs = nowRealtime
                            val posToSave =
                                if (pb.positionMs > 5_000L && pb.positionMs < pb.durationMs - 10_000L) pb.positionMs
                                else 0L
                            viewModelScope.launch {
                                playlistRepository.saveResumePosition(current.id, posToSave)
                            }
                        }
                    } else {
                        if (accumulatedListenMs >= 1_000L && lastTrackedSongId >= 0L) {
                            val flushId = lastTrackedSongId
                            val flushMs = accumulatedListenMs
                            accumulatedListenMs = 0L
                            viewModelScope.launch {
                                playlistRepository.addListenDuration(flushId, flushMs)
                            }
                        }
                        lastTickAtMs = 0L
                    }

                    val signature =
                        "${current?.id ?: -1L}|${pb.isPlaying}|${current != null && current.id in favs}|${pb.durationMs}|${current?.title.orEmpty()}"
                    val fullUpdate = signature != lastFullWidgetSignature
                    lastFullWidgetSignature = signature
                    pushWidgetSnapshot(pb, favs, fullUpdate = fullUpdate)
                }
        }
    }

    private fun pushWidgetSnapshot(
        pb: PlaybackState,
        favs: Set<Long>,
        fullUpdate: Boolean,
    ) {
        val song = pb.currentSong
        val state =
            if (song != null) {
                WidgetRenderState(
                    songId = song.id,
                    title = song.title,
                    artist = song.artist,
                    album = song.album,
                    filePath = song.path,
                    formatLabel =
                        song.path.takeIf { it.isNotBlank() }?.let { File(it).extension.uppercase() }.orEmpty(),
                    albumArtUri = song.albumArtUri?.toString().orEmpty(),
                    positionMs = pb.positionMs,
                    durationMs = pb.durationMs,
                    isPlaying = pb.isPlaying,
                    isFavorite = song.id in favs,
                    isProtectedRecitation = QuranRecitationGuard.isProtectedRecitation(song),
                )
            } else {
                WidgetRenderState()
            }
        if (fullUpdate) {
            AuxioMusicWidgetProvider.updateAllWidgets(getApplication(), state)
        } else {
            AuxioMusicWidgetProvider.updatePlaybackProgress(getApplication(), state)
        }
    }

    fun onPermissionResult(granted: Boolean) {
        _hasPermission.value = granted
        if (granted) {
            startMediaObserver()
            scanLibrary()
        }
    }

    private fun startMediaObserver() {
        if (mediaObserver != null) return
        val resolver = getApplication<Application>().contentResolver
        val observer =
            object : ContentObserver(Handler(Looper.getMainLooper())) {
                override fun onChange(selfChange: Boolean, uri: Uri?) {
                    scheduleRescan()
                }
            }
        val registered =
            runCatching {
                resolver.registerContentObserver(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, true, observer)
                true
            }.getOrDefault(false)
        if (registered) mediaObserver = observer
    }

    private fun scheduleRescan() {
        mediaRescanJob?.cancel()
        mediaRescanJob =
            viewModelScope.launch {
                delay(1_500)
                scanLibrary(silent = true)
            }
    }

    fun scanLibrary(silent: Boolean = false) {
        if (!_hasPermission.value) return
        viewModelScope.launch {
            if (!silent) _isScanning.value = true
            _scanError.value = null
            runCatching { mediaStoreRepository.scanLibrary(settings.value) }
                .onSuccess { scanned -> _rawLibrary.value = scanned }
                .onFailure { err -> if (!silent) _scanError.value = err.message ?: "Scan failed" }
            if (!silent) _isScanning.value = false
        }
    }

    fun selectRoot(destination: RootDestination) {
        _rootDestination.value = destination
        if (destination != RootDestination.LIBRARY) {
            _detailStack.value = emptyList()
        }
        if (destination != RootDestination.SETTINGS) {
            _settingsCategory.value = SettingsCategory.HUB
        }
    }

    fun openSettingsCategory(category: SettingsCategory) {
        _settingsCategory.value = category
    }

    fun openSettings(category: SettingsCategory) {
        _rootDestination.value = RootDestination.SETTINGS
        _settingsCategory.value = category
    }

    fun setShowFavoritesOnly(favoritesOnly: Boolean) {
        _showFavoritesOnly.value = favoritesOnly
    }

    fun toggleFavorite(songId: Long) {
        val current = songId in favoriteIds.value
        viewModelScope.launch {
            playlistRepository.toggleFavorite(songId, current)
        }
    }

    // ---- Smart Sleep Timer (Countdown + 15s smooth fadeout + End-of-Track + +5m extend) ----

    fun setSleepTimerMinutes(minutes: Int) {
        sleepTimerJob?.cancel()
        sleepTimerJob = null
        endOfTrackArmed = false
        endOfTrackBaselineSongId = null
        playbackController.setSleepFadeGain(1f)
        if (minutes <= 0) {
            _sleepTimerState.value = SleepTimerState()
            return
        }
        startCountdownTimer(minutes * 60)
    }

    fun extendSleepTimerMinutes(extraMinutes: Int = 5) {
        val current = _sleepTimerState.value
        if (current.mode == SleepTimerMode.COUNTDOWN) {
            sleepTimerJob?.cancel()
            playbackController.setSleepFadeGain(1f)
            startCountdownTimer((current.remainingSec + extraMinutes * 60).coerceAtLeast(60))
        } else {
            setSleepTimerMinutes(extraMinutes)
        }
    }

    fun setSleepTimerEndOfTrack() {
        sleepTimerJob?.cancel()
        sleepTimerJob = null
        playbackController.setSleepFadeGain(1f)
        val song = playbackState.value.currentSong ?: return
        endOfTrackBaselineSongId = song.id
        endOfTrackArmed = true
        _sleepTimerState.value =
            SleepTimerState(
                mode = SleepTimerMode.END_OF_TRACK,
                remainingSec = 0,
                isFadingOut = false,
            )
    }

    private fun startCountdownTimer(totalSeconds: Int) {
        var remaining = totalSeconds
        _sleepTimerState.value =
            SleepTimerState(
                mode = SleepTimerMode.COUNTDOWN,
                remainingSec = remaining,
                isFadingOut = false,
            )
        sleepTimerJob =
            viewModelScope.launch {
                while (remaining > 0) {
                    delay(1_000L)
                    remaining -= 1
                    val fading = remaining in 1..15
                    if (fading) {
                        val fadeGain = (remaining.toFloat() / 15f).coerceIn(0.06f, 1f)
                        playbackController.setSleepFadeGain(fadeGain)
                    } else if (_sleepTimerState.value.isFadingOut) {
                        playbackController.setSleepFadeGain(1f)
                    }
                    _sleepTimerState.value =
                        SleepTimerState(
                            mode = SleepTimerMode.COUNTDOWN,
                            remainingSec = remaining,
                            isFadingOut = fading,
                        )
                }
                playbackController.pause()
                playbackController.setSleepFadeGain(1f)
                _sleepTimerState.value = SleepTimerState()
            }
    }

    // ---- Equalizer & ReplayGain ----

    fun setEqEnabled(enabled: Boolean) {
        updateSettings { it.copy(eqEnabled = enabled) }
        playbackController.setEqualizer(enabled, settings.value.eqBandLevelsMb)
    }

    fun selectEqPreset(preset: EqPreset) {
        val nextBands =
            if (preset == EqPreset.CUSTOM) settings.value.eqBandLevelsMb
            else preset.bandsMb
        updateSettings {
            it.copy(
                eqEnabled = true,
                eqPreset = preset,
                eqBandLevelsMb = nextBands,
            )
        }
        playbackController.setEqualizer(true, nextBands)
    }

    fun setEqBandLevel(bandIndex: Int, levelMb: Int) {
        if (bandIndex !in 0..4) return
        val updatedBands =
            settings.value.eqBandLevelsMb.toMutableList().apply {
                while (size < 5) add(0)
                this[bandIndex] = levelMb.coerceIn(-1200, 1200)
            }
        updateSettings {
            it.copy(
                eqEnabled = true,
                eqPreset = EqPreset.CUSTOM,
                eqBandLevelsMb = updatedBands,
            )
        }
        playbackController.setEqualizer(true, updatedBands)
    }

    fun resetEqualizer() {
        updateSettings {
            it.copy(
                eqEnabled = false,
                eqPreset = EqPreset.FLAT,
                eqBandLevelsMb = EqPreset.FLAT.bandsMb,
            )
        }
        playbackController.setEqualizer(false, EqPreset.FLAT.bandsMb)
    }

    // ---- Synced Lyrics ----

    private val _isSearchingLyrics = MutableStateFlow(false)
    val isSearchingLyrics: StateFlow<Boolean> = _isSearchingLyrics.asStateFlow()

    fun loadLyricsForSong(
        song: Song,
        forceRefreshOnline: Boolean = false,
    ) {
        viewModelScope.launch {
            _isSearchingLyrics.value = true
            try {
                _currentLyrics.value =
                    lyricsRepository.loadLyricsForSong(
                        song = song,
                        forceRefreshOnline = forceRefreshOnline,
                    )
            } finally {
                _isSearchingLyrics.value = false
            }
        }
    }

    fun setCustomLyricsUri(song: Song, uri: Uri) {
        viewModelScope.launch {
            runCatching {
                getApplication<Application>().contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION,
                )
            }
            playlistRepository.setCustomLrcUri(song.id, uri.toString())
            loadLyricsForSong(song)
        }
    }

    fun clearCustomLyrics(song: Song) {
        viewModelScope.launch {
            playlistRepository.setCustomLrcUri(song.id, null)
            loadLyricsForSong(song)
        }
    }

    fun nudgeLyricsOffset(song: Song, deltaMs: Long) {
        viewModelScope.launch {
            val current = (_currentLyrics.value?.offsetMs ?: 0L)
            val next = (current + deltaMs).coerceIn(-30_000L, 30_000L)
            playlistRepository.setLrcOffsetMs(song.id, next)
            _currentLyrics.update { doc -> doc?.copy(offsetMs = next) }
        }
    }

    // ---- A-B Loop & Bookmarks ----

    fun setAbLoopA() {
        val pb = playbackState.value
        val song = pb.currentSong ?: return
        val curPos = pb.positionMs.coerceAtLeast(0L)
        _abLoopState.update { prev ->
            val validEnd = prev.endMs?.takeIf { prev.songId == song.id && it > curPos + 500L }
            AbLoopState(
                songId = song.id,
                startMs = curPos,
                endMs = validEnd,
                enabled = validEnd != null,
            )
        }
    }

    fun setAbLoopB() {
        val pb = playbackState.value
        val song = pb.currentSong ?: return
        val curPos = pb.positionMs.coerceAtLeast(0L)
        _abLoopState.update { prev ->
            val start = prev.startMs?.takeIf { prev.songId == song.id } ?: 0L
            if (curPos <= start + 500L) {
                prev.copy(songId = song.id, startMs = start, endMs = null, enabled = false)
            } else {
                AbLoopState(
                    songId = song.id,
                    startMs = start,
                    endMs = curPos,
                    enabled = true,
                )
            }
        }
    }

    fun clearAbLoop() {
        _abLoopState.value = AbLoopState()
    }

    fun addBookmarkAtCurrentPosition(song: Song, customLabel: String = "") {
        val pos = playbackState.value.positionMs.coerceAtLeast(0L)
        val label =
            customLabel.trim().ifEmpty {
                com.abdullah4xx.audix.data.formatDuration(pos)
            }
        viewModelScope.launch {
            playlistRepository.addBookmark(song.id, pos, label)
        }
    }

    fun deleteBookmark(id: Long) {
        viewModelScope.launch {
            playlistRepository.deleteBookmark(id)
        }
    }

    // ---- Folder Exclusions & Smart Playlist Save ----

    fun excludeFolder(folderPath: String) {
        if (folderPath.isBlank()) return
        updateSettings { it.copy(excludedFolderPaths = it.excludedFolderPaths + folderPath) }
    }

    fun restoreFolder(folderPath: String) {
        updateSettings { it.copy(excludedFolderPaths = it.excludedFolderPaths - folderPath) }
    }

    fun restoreAllFolders() {
        updateSettings { it.copy(excludedFolderPaths = emptySet()) }
    }

    fun saveSmartPlaylist(name: String, songs: List<Song>) {
        if (songs.isEmpty()) return
        viewModelScope.launch {
            playlistRepository.createPlaylist(name, songs.map { it.id })
        }
    }

    fun setPlaybackSpeed(speed: Float) = playbackController.setPlaybackSpeed(speed)

    fun onHardwareVolumeUp(isRepeat: Boolean) {
        val beforeStep = audioManager?.getStreamVolume(AudioManager.STREAM_MUSIC) ?: 0
        val maxStep = (audioManager?.getStreamMaxVolume(AudioManager.STREAM_MUSIC) ?: 15).coerceAtLeast(1)
        val currentBoost = _volumeState.value.boostPercent
        val boostEnabled = settings.value.volumeBoostEnabled

        if (beforeStep < maxStep) {
            audioManager?.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_RAISE, 0)
            val afterStep = audioManager?.getStreamVolume(AudioManager.STREAM_MUSIC) ?: beforeStep
            val effectiveStep = if (afterStep > beforeStep) afterStep else (beforeStep + 1).coerceAtMost(maxStep)
            applyBoostPercent(100, showHud = true, overrideSystemStep = effectiveStep, direction = 1)
        } else if (boostEnabled) {
            if (isRepeat) {
                showVolumeHud(direction = if (currentBoost >= 400) 1 else 0)
                return
            }
            val nextBoost =
                when {
                    currentBoost < 150 -> 150
                    currentBoost < 200 -> 200
                    currentBoost < 300 -> 300
                    else -> 400
                }
            applyBoostPercent(nextBoost, showHud = true, overrideSystemStep = maxStep, direction = 1)
        } else {
            showVolumeHud(direction = 1)
        }
    }

    fun onHardwareVolumeDown(isRepeat: Boolean) {
        val currentBoost = _volumeState.value.boostPercent
        val maxStep = (audioManager?.getStreamMaxVolume(AudioManager.STREAM_MUSIC) ?: 15).coerceAtLeast(1)
        if (currentBoost > 100) {
            if (isRepeat) {
                showVolumeHud(direction = 0)
                return
            }
            val nextBoost =
                when {
                    currentBoost > 300 -> 300
                    currentBoost > 200 -> 200
                    currentBoost > 150 -> 150
                    else -> 100
                }
            applyBoostPercent(nextBoost, showHud = true, overrideSystemStep = maxStep, direction = -1)
        } else {
            val beforeStep = audioManager?.getStreamVolume(AudioManager.STREAM_MUSIC) ?: 0
            audioManager?.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_LOWER, 0)
            val afterStep = audioManager?.getStreamVolume(AudioManager.STREAM_MUSIC) ?: beforeStep
            val effectiveStep = if (afterStep < beforeStep) afterStep else (beforeStep - 1).coerceAtLeast(0)
            applyBoostPercent(100, showHud = true, overrideSystemStep = effectiveStep, direction = -1)
        }
    }

    fun setTargetVolumePercent(percent: Int) {
        val maxStep = (audioManager?.getStreamMaxVolume(AudioManager.STREAM_MUSIC) ?: 15).coerceAtLeast(1)
        val boostEnabled = settings.value.volumeBoostEnabled
        val maxAllowed = if (boostEnabled) 400 else 100
        val clamped = percent.coerceIn(0, maxAllowed)
        val prevEffective = _volumeState.value.effectivePercent
        val dir = if (clamped > prevEffective) 1 else if (clamped < prevEffective) -1 else 0

        if (clamped <= 100) {
            val targetStep = ((clamped / 100f) * maxStep).let { kotlin.math.round(it).toInt() }.coerceIn(0, maxStep)
            audioManager?.setStreamVolume(AudioManager.STREAM_MUSIC, targetStep, 0)
            applyBoostPercent(100, showHud = true, overrideSystemStep = targetStep, direction = dir)
        } else {
            audioManager?.setStreamVolume(AudioManager.STREAM_MUSIC, maxStep, 0)
            val snappedTier =
                when {
                    clamped < 175 -> 150
                    clamped < 250 -> 200
                    clamped < 350 -> 300
                    else -> 400
                }
            applyBoostPercent(snappedTier, showHud = true, overrideSystemStep = maxStep, direction = dir)
        }
    }

    fun showVolumeHud(direction: Int = 0) {
        volumeEventSeq += 1L
        _volumeState.value =
            readSystemVolumeSnapshot(
                boostPercent = _volumeState.value.boostPercent,
                visible = true,
                direction = direction,
                seq = volumeEventSeq,
            )
        scheduleVolumeHudAutoHide()
    }

    fun holdVolumeHudOpen() {
        volumeHudJob?.cancel()
        if (!_volumeState.value.hudVisible) {
            _volumeState.update { it.copy(hudVisible = true) }
        }
    }

    fun scheduleVolumeHudAutoHide() {
        volumeHudJob?.cancel()
        volumeHudJob =
            viewModelScope.launch {
                delay(2_600L)
                _volumeState.update { it.copy(hudVisible = false) }
            }
    }

    fun dismissVolumeHud() {
        volumeHudJob?.cancel()
        _volumeState.update { it.copy(hudVisible = false) }
    }

    private fun syncVolumeStateFromSystem() {
        if (android.os.SystemClock.elapsedRealtime() - lastVolumeOverrideAtMs < 180L) {
            return
        }
        val currentStep = audioManager?.getStreamVolume(AudioManager.STREAM_MUSIC) ?: 0
        val maxStep = (audioManager?.getStreamMaxVolume(AudioManager.STREAM_MUSIC) ?: 15).coerceAtLeast(1)
        val nextBoost =
            if (currentStep < maxStep && _volumeState.value.boostPercent > 100) {
                playbackController.setVolumeBoostPercent(100)
                100
            } else {
                _volumeState.value.boostPercent
            }
        val prevEffective = _volumeState.value.effectivePercent
        val snapshot =
            readSystemVolumeSnapshot(
                boostPercent = nextBoost,
                visible = _volumeState.value.hudVisible,
            )
        val dir =
            when {
                snapshot.effectivePercent > prevEffective -> 1
                snapshot.effectivePercent < prevEffective -> -1
                else -> _volumeState.value.lastDirection
            }
        if (snapshot.effectivePercent != prevEffective) {
            volumeEventSeq += 1L
        }
        _volumeState.value = snapshot.copy(eventSeq = volumeEventSeq, lastDirection = dir)
    }

    private fun applyBoostPercent(
        boostPercent: Int,
        showHud: Boolean,
        overrideSystemStep: Int? = null,
        direction: Int = 0,
    ) {
        if (overrideSystemStep != null) {
            lastVolumeOverrideAtMs = android.os.SystemClock.elapsedRealtime()
        }
        volumeEventSeq += 1L
        val safeBoost = if (settings.value.volumeBoostEnabled) boostPercent.coerceIn(100, 400) else 100
        playbackController.setVolumeBoostPercent(safeBoost)
        _volumeState.value =
            readSystemVolumeSnapshot(
                boostPercent = safeBoost,
                visible = showHud || _volumeState.value.hudVisible,
                overrideSystemStep = overrideSystemStep,
                direction = direction,
                seq = volumeEventSeq,
            )
        if (showHud) scheduleVolumeHudAutoHide()
    }

    private fun readSystemVolumeSnapshot(
        boostPercent: Int,
        visible: Boolean,
        overrideSystemStep: Int? = null,
        direction: Int = 0,
        seq: Long = volumeEventSeq,
    ): VolumeControlState {
        val maxStep = (audioManager?.getStreamMaxVolume(AudioManager.STREAM_MUSIC) ?: 15).coerceAtLeast(1)
        val step = (overrideSystemStep ?: audioManager?.getStreamVolume(AudioManager.STREAM_MUSIC) ?: 0).coerceIn(0, maxStep)
        val systemPercent = ((step.toFloat() / maxStep.toFloat()) * 100f).let { kotlin.math.round(it).toInt() }.coerceIn(0, 100)
        val activeBoost = if (step >= maxStep) boostPercent.coerceIn(100, 400) else 100
        val effective = if (step >= maxStep && activeBoost > 100) activeBoost else systemPercent
        return VolumeControlState(
            systemStep = step,
            systemMaxStep = maxStep,
            systemPercent = systemPercent,
            boostPercent = activeBoost,
            effectivePercent = effective,
            hudVisible = visible,
            eventSeq = seq,
            lastDirection = direction,
        )
    }

    fun selectTab(tab: LibraryTab) {
        _selectedTab.value = tab
    }

    fun openDetail(route: DetailRoute) {
        _detailStack.update { it + route }
    }

    fun popDetail(): Boolean {
        val current = _detailStack.value
        if (current.isEmpty()) return false
        _detailStack.value = current.dropLast(1)
        return true
    }

    fun navigateBack(): Boolean {
        if (_activeSheet.value != null) {
            _activeSheet.value = null
            return true
        }
        if (_rootDestination.value == RootDestination.SETTINGS && _settingsCategory.value != SettingsCategory.HUB) {
            _settingsCategory.value = SettingsCategory.HUB
            return true
        }
        if (popDetail()) return true
        if (_rootDestination.value != RootDestination.LIBRARY) {
            _rootDestination.value = RootDestination.LIBRARY
            return true
        }
        return false
    }

    fun openSheet(sheet: ActiveSheet) {
        _activeSheet.value = sheet
    }

    fun closeSheet() {
        _activeSheet.value = null
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun updateSearchFilter(filter: SearchFilter) {
        _searchFilter.value = filter
    }

    fun updateSortOption(tab: LibraryTab, option: SortOption) {
        _sortOptions.update { it + (tab to option) }
    }

    fun playSongs(
        songs: List<Song>,
        startIndex: Int = 0,
        shuffle: Boolean = false,
        startPositionMs: Long? = null,
    ) {
        if (songs.isEmpty()) return
        val safeIdx = startIndex.coerceIn(0, songs.lastIndex)
        val targetSong = songs[safeIdx]
        if (
            startPositionMs == null &&
            !shuffle &&
            settings.value.autoResumeLongTracks &&
            targetSong.durationMs >= LONG_TRACK_THRESHOLD_MS
        ) {
            viewModelScope.launch {
                val savedPos = playlistRepository.getPlaybackMeta(targetSong.id)?.resumePositionMs ?: 0L
                val resumeAt =
                    if (savedPos in 5_000L..(targetSong.durationMs - 10_000L)) savedPos else 0L
                playbackController.playSongs(songs, startIndex, false, startPositionMs = resumeAt)
            }
            return
        }
        playbackController.playSongs(songs, startIndex, shuffle, startPositionMs = startPositionMs ?: 0L)
    }

    fun togglePlayPause() = playbackController.togglePlayPause()

    fun seekTo(positionMs: Long) = playbackController.seekTo(positionMs)

    fun skipToNext() = playbackController.skipToNext()

    fun skipToPrevious() = playbackController.skipToPrevious()

    fun skipToQueueIndex(index: Int) = playbackController.skipToQueueIndex(index)

    fun playNext(song: Song) = playbackController.playNext(song)

    fun addToQueue(song: Song) = playbackController.addToQueue(song)

    fun moveQueueItem(fromIndex: Int, toIndex: Int) = playbackController.moveQueueItem(fromIndex, toIndex)

    fun removeQueueItem(index: Int) = playbackController.removeQueueItem(index)

    fun clearQueue() {
        clearAbLoop()
        playbackController.clearQueue()
        AuxioMusicWidgetProvider.updateAllWidgets(getApplication(), WidgetRenderState())
    }

    fun toggleShuffle() = playbackController.toggleShuffle()

    fun cycleRepeatMode() = playbackController.cycleRepeatMode()

    fun createPlaylist(name: String, initialSongs: List<Song> = emptyList()) {
        viewModelScope.launch {
            playlistRepository.createPlaylist(name, initialSongs.map { it.id })
        }
    }

    fun renamePlaylist(id: Long, newName: String) {
        viewModelScope.launch {
            playlistRepository.renamePlaylist(id, newName)
        }
    }

    fun deletePlaylist(id: Long) {
        viewModelScope.launch {
            playlistRepository.deletePlaylist(id)
        }
    }

    fun addSongsToPlaylist(playlistId: Long, songs: List<Song>) {
        viewModelScope.launch {
            playlistRepository.addSongsToPlaylist(playlistId, songs.map { it.id })
        }
    }

    fun removeSongFromPlaylist(playlistId: Long, songId: Long) {
        viewModelScope.launch {
            playlistRepository.removeSongFromPlaylist(playlistId, songId)
        }
    }

    fun clearListeningHistory() {
        viewModelScope.launch {
            playlistRepository.clearHistory()
        }
    }

    fun openShareLink(url: String) {
        if (com.abdullah4xx.audix.data.SharedLinkParser.isSafeExternalUrl(url)) {
            _pendingShareUrl.value = url
        }
    }

    fun dismissShareLink() {
        _pendingShareUrl.value = null
    }

    fun buildBackupData(): com.abdullah4xx.audix.data.AudixBackupData =
        com.abdullah4xx.audix.data.AudixBackupData(
            settings = settings.value,
            playlists =
                playlists.value.map { pl ->
                    com.abdullah4xx.audix.data.BackupPlaylistEntry(
                        name = pl.name,
                        songIds = pl.songIds,
                    )
                },
            favoriteIds = favoriteIds.value,
        )

    fun restoreBackup(data: com.abdullah4xx.audix.data.AudixBackupData) {
        viewModelScope.launch {
            updateSettings { current ->
                // Preserve local wallpaper file path on restore while applying all portable settings
                data.settings.copy(
                    customWallpaperPath = current.customWallpaperPath,
                    onboardingCompleted = true,
                )
            }
            val existingByName = playlists.value.associateBy { it.name.trim().lowercase() }
            data.playlists.forEach { entry ->
                val cleanName = entry.name.trim()
                if (cleanName.isNotEmpty()) {
                    val existing = existingByName[cleanName.lowercase()]
                    if (existing != null) {
                        if (entry.songIds.isNotEmpty()) {
                            playlistRepository.addSongsToPlaylist(existing.id, entry.songIds)
                        }
                    } else {
                        playlistRepository.createPlaylist(cleanName, entry.songIds)
                    }
                }
            }
            val currentFavs = favoriteIds.value
            data.favoriteIds.forEach { songId ->
                if (songId !in currentFavs) {
                    playlistRepository.toggleFavorite(songId, currentlyFavorite = false)
                }
            }
        }
    }

    fun onSongDeleted(song: Song) {
        val queue = playbackState.value.queue
        queue.indices.reversed().forEach { idx ->
            if (queue[idx].id == song.id) {
                playbackController.removeQueueItem(idx)
            }
        }
        if (song.id in favoriteIds.value) {
            toggleFavorite(song.id)
        }
        viewModelScope.launch {
            playlists.value.forEach { playlist ->
                if (song.id in playlist.songIds) {
                    playlistRepository.removeSongFromPlaylist(playlist.id, song.id)
                }
            }
        }
        val current = _rawLibrary.value
        val remainingSongs = current.songs.filterNot { it.id == song.id }
        val remainingAlbums =
            current.albums.mapNotNull { album ->
                val filtered = album.songs.filterNot { it.id == song.id }
                if (filtered.isEmpty()) null
                else album.copy(songs = filtered, songCount = filtered.size)
            }
        val remainingArtists =
            current.artists.mapNotNull { artist ->
                val filtered = artist.songs.filterNot { it.id == song.id }
                if (filtered.isEmpty()) null
                else artist.copy(songs = filtered)
            }
        val remainingGenres =
            current.genres.mapNotNull { genre ->
                val filtered = genre.songs.filterNot { it.id == song.id }
                if (filtered.isEmpty()) null
                else genre.copy(songs = filtered)
            }
        val remainingFolders =
            current.folders.mapNotNull { folder ->
                val filtered = folder.songs.filterNot { it.id == song.id }
                if (filtered.isEmpty()) null
                else folder.copy(songs = filtered, totalDurationMs = filtered.sumOf { it.durationMs })
            }
        _rawLibrary.value =
            current.copy(
                songs = remainingSongs,
                albums = remainingAlbums,
                artists = remainingArtists,
                genres = remainingGenres,
                folders = remainingFolders,
            )
        if (_hasPermission.value) {
            scanLibrary()
        }
    }

    fun updateSettings(transform: (AuxioSettings) -> AuxioSettings) {
        viewModelScope.launch {
            val prev = settings.value
            settingsRepository.update(transform)
            val updated = transform(prev)
            if (
                prev.excludeNonMusic != updated.excludeNonMusic ||
                prev.hideCallRecordings != updated.hideCallRecordings ||
                prev.minTrackDurationSec != updated.minTrackDurationSec ||
                prev.excludedFolderPaths != updated.excludedFolderPaths ||
                prev.hideCollaborators != updated.hideCollaborators ||
                prev.intelligentSorting != updated.intelligentSorting ||
                prev.sepComma != updated.sepComma ||
                prev.sepSlash != updated.sepSlash ||
                prev.sepAnd != updated.sepAnd ||
                prev.sepPlus != updated.sepPlus
            ) {
                if (_hasPermission.value) {
                    runCatching { mediaStoreRepository.scanLibrary(updated) }
                        .onSuccess { _rawLibrary.value = it }
                }
            }
        }
    }

    fun completeOnboarding() {
        _onboardingDone.value = true
        settingsRepository.markFirstInstallOnboardingDone()
        updateSettings { it.copy(onboardingCompleted = true) }
    }

    fun setCustomWallpaper(uri: Uri, onResult: (Boolean) -> Unit = {}) {
        viewModelScope.launch {
            val prevPath = settings.value.customWallpaperPath
            val savedPath =
                com.abdullah4xx.audix.data.CustomWallpaperStore.saveFromUri(
                    context = getApplication(),
                    uri = uri,
                    previousPath = prevPath,
                )
            if (savedPath != null) {
                settingsRepository.update {
                    it.copy(
                        customWallpaperPath = savedPath,
                        customWallpaperEnabled = true,
                    )
                }
                onResult(true)
            } else {
                onResult(false)
            }
        }
    }

    fun clearCustomWallpaper() {
        viewModelScope.launch {
            val prevPath = settings.value.customWallpaperPath
            settingsRepository.update { it.copy(customWallpaperPath = "") }
            com.abdullah4xx.audix.data.CustomWallpaperStore.clear(
                context = getApplication(),
                previousPath = prevPath,
            )
        }
    }

    fun setCustomWallpaperDim(dim: Float) {
        val clamped = dim.coerceIn(0f, 0.78f)
        updateSettings { it.copy(customWallpaperDim = clamped) }
    }

    fun sortedSongs(songs: List<Song>, option: SortOption, intelligent: Boolean): List<Song> {
        val comparator =
            when (option.field) {
                SortField.NAME -> compareBy<Song> { sortKey(it.title, intelligent) }
                SortField.ARTIST -> compareBy { sortKey(it.artist, intelligent) }
                SortField.ALBUM -> compareBy { sortKey(it.album, intelligent) }
                SortField.DATE -> compareBy { it.year }
                SortField.DURATION -> compareBy { it.durationMs }
                SortField.TRACK -> compareBy({ it.discNumber }, { it.trackNumber })
                SortField.DATE_ADDED -> compareBy { it.dateAddedSec }
                SortField.SONG_COUNT -> compareBy { sortKey(it.title, intelligent) }
            }
        return songs.sortedWith(if (option.ascending) comparator else comparator.reversed())
    }

    fun sortedAlbums(albums: List<Album>, option: SortOption, intelligent: Boolean): List<Album> {
        val comparator =
            when (option.field) {
                SortField.NAME -> compareBy<Album> { sortKey(it.title, intelligent) }
                SortField.ARTIST -> compareBy { sortKey(it.artist, intelligent) }
                SortField.DATE -> compareBy { it.year }
                SortField.DURATION -> compareBy { it.totalDurationMs }
                SortField.SONG_COUNT -> compareBy { it.songCount }
                else -> compareBy { sortKey(it.title, intelligent) }
            }
        return albums.sortedWith(if (option.ascending) comparator else comparator.reversed())
    }

    fun sortedArtists(artists: List<Artist>, option: SortOption, intelligent: Boolean): List<Artist> {
        val comparator =
            when (option.field) {
                SortField.NAME -> compareBy<Artist> { sortKey(it.name, intelligent) }
                SortField.SONG_COUNT -> compareBy { it.songs.size }
                SortField.DURATION -> compareBy { it.totalDurationMs }
                else -> compareBy { sortKey(it.name, intelligent) }
            }
        return artists.sortedWith(if (option.ascending) comparator else comparator.reversed())
    }

    fun sortedGenres(genres: List<Genre>, option: SortOption, intelligent: Boolean): List<Genre> {
        val comparator =
            when (option.field) {
                SortField.NAME -> compareBy<Genre> { sortKey(it.name, intelligent) }
                SortField.SONG_COUNT -> compareBy { it.songs.size }
                SortField.DURATION -> compareBy { it.totalDurationMs }
                else -> compareBy { sortKey(it.name, intelligent) }
            }
        return genres.sortedWith(if (option.ascending) comparator else comparator.reversed())
    }

    fun sortedFolders(folders: List<MusicFolder>, option: SortOption, intelligent: Boolean): List<MusicFolder> {
        val comparator =
            when (option.field) {
                SortField.NAME -> compareBy<MusicFolder> { sortKey(it.name, intelligent) }
                SortField.SONG_COUNT -> compareBy { it.songs.size }
                SortField.DURATION -> compareBy { it.totalDurationMs }
                else -> compareBy { sortKey(it.name, intelligent) }
            }
        return folders.sortedWith(if (option.ascending) comparator else comparator.reversed())
    }

    fun sortedPlaylists(
        items: List<Playlist>,
        option: SortOption,
        intelligent: Boolean,
    ): List<Playlist> {
        val comparator =
            when (option.field) {
                SortField.NAME -> compareBy<Playlist> { sortKey(it.name, intelligent) }
                SortField.SONG_COUNT -> compareBy { it.songIds.size }
                SortField.DATE_ADDED -> compareBy { it.createdAtMs }
                else -> compareBy { sortKey(it.name, intelligent) }
            }
        return items.sortedWith(if (option.ascending) comparator else comparator.reversed())
    }

    fun refreshBluetoothDevices(requestBleScan: Boolean = false) {
        bluetoothEngine.refresh(requestBleScan = requestBleScan)
    }

    fun onBluetoothPermissionsResult() {
        bluetoothEngine.onPermissionsUpdated()
    }

    fun toggleDeviceFavorite(address: String) {
        bluetoothEngine.toggleFavorite(address)
    }

    fun renameDevice(address: String, customName: String?) {
        bluetoothEngine.renameDevice(address, customName)
    }

    fun setDeviceVisualOverride(address: String, category: AudioDeviceVisualCategory?) {
        bluetoothEngine.setVisualOverride(address, category)
    }

    fun setDeviceAutoResumeOverride(address: String, override: DeviceAutoResumeOverride) {
        bluetoothEngine.setAutoResumeOverride(address, override)
    }

    fun updateSmartAudioSettings(transform: (SmartAudioSettings) -> SmartAudioSettings) {
        bluetoothEngine.updateSmartSettings(transform)
    }

    override fun onCleared() {
        sleepTimerJob?.cancel()
        mediaRescanJob?.cancel()
        mediaObserver?.let { observer ->
            runCatching { getApplication<Application>().contentResolver.unregisterContentObserver(observer) }
            mediaObserver = null
        }
        volumeHudJob?.cancel()
        if (volumeReceiverRegistered) {
            runCatching { getApplication<Application>().unregisterReceiver(volumeChangeReceiver) }
            volumeReceiverRegistered = false
        }
        bluetoothEngine.release()
        playbackController.release()
        super.onCleared()
    }

    companion object {
        const val LONG_TRACK_THRESHOLD_MS = 5L * 60L * 1000L
    }
}
