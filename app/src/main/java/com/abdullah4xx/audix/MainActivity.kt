package com.abdullah4xx.audix

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.absolutePadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.abdullah4xx.audix.data.LibraryLoadState
import com.abdullah4xx.audix.data.MusicLibrary
import com.abdullah4xx.audix.ui.ActiveSheet
import com.abdullah4xx.audix.ui.AuxioViewModel
import com.abdullah4xx.audix.ui.RootDestination
import com.abdullah4xx.audix.ui.SettingsCategory
import com.abdullah4xx.audix.ui.components.AuxioDialogsHost
import com.abdullah4xx.audix.ui.components.CornerDockMenu
import com.abdullah4xx.audix.ui.components.LaunchIntroOverlay
import com.abdullah4xx.audix.ui.components.MiniPlaybackBar
import com.abdullah4xx.audix.ui.components.OnboardingTourOverlay
import com.abdullah4xx.audix.ui.components.TabletNavigationRail
import com.abdullah4xx.audix.ui.components.TabletNowPlayingPane
import com.abdullah4xx.audix.data.SharedLinkParser
import com.abdullah4xx.audix.ui.components.ShareLinkSheet
import com.abdullah4xx.audix.ui.components.VolumeBoostOverlay
import com.abdullah4xx.audix.ui.screens.AudioDevicesScreen
import com.abdullah4xx.audix.ui.screens.DetailRouteScreen
import com.abdullah4xx.audix.ui.screens.LibraryScreen
import com.abdullah4xx.audix.ui.screens.NowPlayingScreen
import com.abdullah4xx.audix.ui.screens.QueueScreen
import com.abdullah4xx.audix.ui.screens.SearchScreen
import com.abdullah4xx.audix.ui.screens.SettingsScreen
import com.abdullah4xx.audix.update.EXTRA_OPEN_UPDATES
import com.abdullah4xx.audix.update.UpdateWorker
import com.abdullah4xx.audix.update.Updater
import com.abdullah4xx.audix.ui.theme.AppBackground
import com.abdullah4xx.audix.ui.theme.AppBackgroundLayer
import com.abdullah4xx.audix.ui.theme.AppIconSwitcher
import com.abdullah4xx.audix.ui.theme.AppLanguageManager
import com.abdullah4xx.audix.ui.theme.AppVisualStyle
import com.abdullah4xx.audix.ui.theme.AuxioInkTheme
import com.abdullah4xx.audix.ui.theme.AuxioMotion
import com.abdullah4xx.audix.ui.theme.AuxioSpace
import com.abdullah4xx.audix.ui.theme.BlurAmbientBackdrop
import com.abdullah4xx.audix.ui.theme.BlurMotion
import com.abdullah4xx.audix.ui.theme.LiquidGlassBackdropCanvas
import com.abdullah4xx.audix.ui.theme.LiquidGlassMotion
import com.abdullah4xx.audix.ui.theme.LocalBlurAmbientState
import com.abdullah4xx.audix.ui.theme.LocalBlurHazeState
import com.abdullah4xx.audix.ui.theme.LocalLiquidDarkProgress
import com.abdullah4xx.audix.ui.theme.LocalLiquidState
import com.abdullah4xx.audix.ui.theme.LocalOverlayBlurHazeState
import com.abdullah4xx.audix.ui.theme.LocalOverlayLiquidState
import com.abdullah4xx.audix.ui.theme.M3ExpressiveBackdrop
import com.abdullah4xx.audix.ui.theme.M3ExpressiveMotion
import com.abdullah4xx.audix.ui.theme.ThemeMode
import com.abdullah4xx.audix.ui.theme.rememberLiquidSurfacePhase
import dev.chrisbanes.haze.hazeSource
import com.kyant.backdrop.backdrops.layerBackdrop

class MainActivity : ComponentActivity() {
    private var desiredDarkIcon: Boolean? = null
    private var desiredVisualStyle: AppVisualStyle? = null
    private var volumeKeyInterceptor: ((KeyEvent) -> Boolean)? = null
    private var openNowPlayingRequest = mutableStateOf(0)
    private var openUpdatesRequest = mutableStateOf(0)
    private var sharedAudioUrl = mutableStateOf<String?>(null)

    override fun attachBaseContext(newBase: Context) {
        val savedLanguage = AppLanguageManager.getSavedLanguage(newBase)
        super.attachBaseContext(AppLanguageManager.wrapBaseContext(newBase, savedLanguage))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        handleIncomingIntent(intent)
        Updater.adoptDownloaded(applicationContext)
        AppBackground.load(applicationContext)
        Updater.maybeCheck(applicationContext)
        UpdateWorker.schedule(applicationContext)
        setContent {
            AuxioInkApp(
                openNowPlayingSignal = openNowPlayingRequest.value,
                openUpdatesSignal = openUpdatesRequest.value,
                sharedAudioUrl = sharedAudioUrl.value,
                onDismissSharedAudioUrl = { sharedAudioUrl.value = null },
                onResolvedIconStateChanged = { style, isDark ->
                    desiredVisualStyle = style
                    desiredDarkIcon = isDark
                },
                onRegisterVolumeKeyHandler = { handler -> volumeKeyInterceptor = handler },
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIncomingIntent(intent)
    }

    private fun handleIncomingIntent(intent: Intent?) {
        if (intent == null) return
        if (intent.getBooleanExtra(com.abdullah4xx.audix.widget.AuxioMusicWidgetProvider.EXTRA_OPEN_NOW_PLAYING, false)) {
            openNowPlayingRequest.value += 1
        }
        if (intent.getBooleanExtra(EXTRA_OPEN_UPDATES, false)) {
            openUpdatesRequest.value += 1
        }
        if (intent.action == Intent.ACTION_SEND && intent.type?.startsWith("text/") == true) {
            val sharedText = intent.getStringExtra(Intent.EXTRA_TEXT)
            val extracted = SharedLinkParser.extractFirstSafeUrl(sharedText)
            if (extracted != null) {
                sharedAudioUrl.value = extracted
            } else {
                android.widget.Toast.makeText(
                    applicationContext,
                    getString(R.string.share_link_invalid),
                    android.widget.Toast.LENGTH_SHORT,
                ).show()
            }
        }
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (volumeKeyInterceptor?.invoke(event) == true) {
            return true
        }
        return super.dispatchKeyEvent(event)
    }

    override fun onStop() {
        super.onStop()
        if (!isChangingConfigurations) {
            val useDark = desiredDarkIcon
            val style = desiredVisualStyle
            if (useDark != null && style != null) {
                AppIconSwitcher.applyAppIcon(applicationContext, style, useDark)
            }
        }
    }
}

@Composable
private fun AuxioInkApp(
    openNowPlayingSignal: Int,
    openUpdatesSignal: Int = 0,
    sharedAudioUrl: String? = null,
    onDismissSharedAudioUrl: () -> Unit = {},
    onResolvedIconStateChanged: (AppVisualStyle, Boolean) -> Unit,
    onRegisterVolumeKeyHandler: (((KeyEvent) -> Boolean)?) -> Unit,
    viewModel: AuxioViewModel = viewModel(),
) {
    val context = LocalContext.current
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val settingsLoaded by viewModel.settingsLoaded.collectAsStateWithLifecycle()
    val onboardingDone by viewModel.onboardingDone.collectAsStateWithLifecycle()
    val libraryState by viewModel.libraryState.collectAsStateWithLifecycle()
    val playbackState by viewModel.playbackState.collectAsStateWithLifecycle()
    val rootDestination by viewModel.rootDestination.collectAsStateWithLifecycle()
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val detailStack by viewModel.detailStack.collectAsStateWithLifecycle()
    val activeSheet by viewModel.activeSheet.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val searchFilter by viewModel.searchFilter.collectAsStateWithLifecycle()
    val sortOptions by viewModel.sortOptions.collectAsStateWithLifecycle()
    val playlists by viewModel.playlists.collectAsStateWithLifecycle()
    val historyEntries by viewModel.historyEntries.collectAsStateWithLifecycle()
    val favoriteIds by viewModel.favoriteIds.collectAsStateWithLifecycle()
    val showFavoritesOnly by viewModel.showFavoritesOnly.collectAsStateWithLifecycle()
    val settingsCategory by viewModel.settingsCategory.collectAsStateWithLifecycle()
    val sleepTimerRemainingSec by viewModel.sleepTimerRemainingSec.collectAsStateWithLifecycle()
    val volumeState by viewModel.volumeState.collectAsStateWithLifecycle()

    DisposableEffect(viewModel, settings.volumeBoostEnabled) {
        if (!settings.volumeBoostEnabled) {
            onRegisterVolumeKeyHandler(null)
        } else {
            val handler: (KeyEvent) -> Boolean = { event ->
                when (event.keyCode) {
                    KeyEvent.KEYCODE_VOLUME_UP -> {
                        if (event.action == KeyEvent.ACTION_DOWN) {
                            viewModel.onHardwareVolumeUp(isRepeat = event.repeatCount > 0)
                        }
                        true
                    }
                    KeyEvent.KEYCODE_VOLUME_DOWN -> {
                        if (event.action == KeyEvent.ACTION_DOWN) {
                            viewModel.onHardwareVolumeDown(isRepeat = event.repeatCount > 0)
                        }
                        true
                    }
                    else -> false
                }
            }
            onRegisterVolumeKeyHandler(handler)
        }
        onDispose { onRegisterVolumeKeyHandler(null) }
    }

    var touching by remember { mutableStateOf(false) }
    var showIntro by rememberSaveable { mutableStateOf(openNowPlayingSignal == 0 && sharedAudioUrl == null) }
    var dockMenuExpanded by remember { mutableStateOf(false) }
    var pendingWidgetOpen by remember { mutableStateOf(openNowPlayingSignal > 0) }

    LaunchedEffect(sharedAudioUrl) {
        if (sharedAudioUrl != null) {
            showIntro = false
            dockMenuExpanded = false
        }
    }

    val downloadCompletedSeq by com.abdullah4xx.audix.data.AudioDownloadManager.completedSeq.collectAsStateWithLifecycle()
    val pendingShareUrl by viewModel.pendingShareUrl.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) {
        com.abdullah4xx.audix.data.AudioDownloadManager.ensureLoaded(context)
        com.abdullah4xx.audix.data.YtDlpAutoUpdateWorker.schedule(context)
    }
    LaunchedEffect(downloadCompletedSeq) {
        if (downloadCompletedSeq > 0) {
            viewModel.scanLibrary()
        }
    }

    LaunchedEffect(openNowPlayingSignal) {
        if (openNowPlayingSignal > 0) {
            showIntro = false
            pendingWidgetOpen = true
        }
    }

    LaunchedEffect(openUpdatesSignal) {
        if (openUpdatesSignal > 0) {
            showIntro = false
            dockMenuExpanded = false
            viewModel.openSettings(SettingsCategory.ABOUT)
        }
    }

    LaunchedEffect(pendingWidgetOpen, playbackState.currentSong) {
        if (pendingWidgetOpen && playbackState.currentSong != null) {
            pendingWidgetOpen = false
            dockMenuExpanded = false
            viewModel.openSheet(ActiveSheet.NowPlaying)
        }
    }

    val audioPermission = remember { StartupPermissions.audioPermission() }

    val permissionLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { results ->
            val audioGranted = results[audioPermission] ?: StartupPermissions.hasAudioPermission(context)
            viewModel.onPermissionResult(audioGranted)
            viewModel.onBluetoothPermissionsResult()
        }

    LaunchedEffect(Unit) {
        viewModel.onPermissionResult(StartupPermissions.hasAudioPermission(context))
    }

    var startupPermissionsPrompted by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(settingsLoaded, showIntro, onboardingDone, settings.onboardingCompleted) {
        if (settingsLoaded && !showIntro && (onboardingDone || settings.onboardingCompleted) && !startupPermissionsPrompted) {
            startupPermissionsPrompted = true
            val missing = StartupPermissions.missingPermissions(context)
            if (missing.isNotEmpty()) {
                permissionLauncher.launch(missing.toTypedArray())
            }
        }
    }

    val library = (libraryState as? LibraryLoadState.Ready)?.library ?: MusicLibrary()

    BackHandler(
        enabled =
            detailStack.isNotEmpty() ||
                (rootDestination == RootDestination.SETTINGS && settingsCategory != SettingsCategory.HUB) ||
                rootDestination != RootDestination.LIBRARY,
    ) {
        viewModel.navigateBack()
    }

    val systemDark = isSystemInDarkTheme()
    val resolvedDark =
        when (settings.themeMode) {
            ThemeMode.LIGHT -> false
            ThemeMode.DARK -> true
            ThemeMode.SYSTEM -> systemDark
        }
    LaunchedEffect(settings.visualStyle, resolvedDark) {
        onResolvedIconStateChanged(settings.visualStyle, resolvedDark)
    }

    if (!settingsLoaded) {
        val bootBg = if (resolvedDark) Color(0xFF08090C) else Color(0xFFF6F7FA)
        Box(modifier = Modifier.fillMaxSize().background(bootBg))
        return
    }

    var themeSettled by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        themeSettled = true
    }

    AuxioInkTheme(
        themeMode = settings.themeMode,
        visualStyle = settings.visualStyle,
        reduceMotion = settings.reduceMotion,
        animateThemeChanges = themeSettled,
        customWallpaperPath = settings.customWallpaperPath,
        customWallpaperDim = settings.customWallpaperDim,
        customWallpaperEnabled = settings.customWallpaperEnabled,
        customWallpaperAllThemes = settings.customWallpaperAllThemes,
        m3AccentKey = settings.m3AccentKey,
        holdBoil = { touching },
    ) {
        val liquidState = LocalLiquidState.current
        val overlayLiquidState = LocalOverlayLiquidState.current
        val isLiquidStyle = settings.visualStyle == AppVisualStyle.LIQUID_GLASS
        val isBlurStyle = false
        val causticPhase = rememberLiquidSurfacePhase(active = isLiquidStyle, periodMillis = 7200)
        val hasManagedWallpaper =
            settings.customWallpaperEnabled &&
                com.abdullah4xx.audix.data.CustomWallpaperStore.resolveModel(settings.customWallpaperPath) != null
        val showLegacyAppBackground = !hasManagedWallpaper && AppBackground.uri != null
        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .pointerInput(Unit) {
                        awaitPointerEventScope {
                            while (true) {
                                val event = awaitPointerEvent(PointerEventPass.Initial)
                                touching = event.changes.any { it.pressed }
                            }
                        }
                    },
        ) {
            Crossfade(
                targetState = settings.visualStyle,
                animationSpec =
                    if (!themeSettled || settings.reduceMotion) tween(durationMillis = 1)
                    else tween(durationMillis = 380, easing = FastOutSlowInEasing),
                label = "backdrop_style_crossfade",
                modifier = Modifier.fillMaxSize(),
            ) { activeStyle ->
                if (showLegacyAppBackground) {
                    // A photo the user picked is the backdrop itself, tagged as the haze and liquid
                    // source, so the blur and glass surfaces refract the photo instead of covering it.
                    AppBackgroundLayer(
                        style = activeStyle,
                        modifier =
                            Modifier
                                .fillMaxSize()
                                .then(
                                    when {
                                        activeStyle == AppVisualStyle.LIQUID_GLASS && liquidState != null ->
                                            Modifier.layerBackdrop(liquidState)
                                        else -> Modifier
                                    },
                                ),
                    )
                } else {
                when (activeStyle) {
                    AppVisualStyle.LIQUID_GLASS -> {
                        if (liquidState != null) {
                            LiquidGlassBackdropCanvas(
                                isDark = resolvedDark,
                                phaseProvider = { causticPhase?.value ?: 0.8f },
                                modifier =
                                    Modifier
                                        .fillMaxSize()
                                        .layerBackdrop(liquidState),
                            )
                        }
                    }
                    AppVisualStyle.MATERIAL3 -> {
                        M3ExpressiveBackdrop(
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                    else -> {
                        com.abdullah4xx.audix.ui.theme.CustomWallpaperBackdrop(
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                }
                }
            }

            // Container-based responsive breakpoint (Expanded tablet / landscape >= 840.dp)
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val isExpandedTablet = maxWidth >= 840.dp

                // Layer 1: Scrolling UI content tagged ONLY for floating MiniPlaybackBar, CornerDockMenu & In-Window Dialogs
                Box(
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .then(
                                when {
                                    isLiquidStyle && overlayLiquidState != null ->
                                        Modifier.layerBackdrop(overlayLiquidState)
                                    else -> Modifier
                                },
                            ),
                ) {
                Row(modifier = Modifier.fillMaxSize()) {
                    if (isExpandedTablet) {
                        TabletNavigationRail(
                            selected = rootDestination,
                            isDark = resolvedDark,
                            onSelectDestination = { viewModel.selectRoot(it) },
                            onOpenAudioDevices = { viewModel.openSheet(ActiveSheet.AudioDevices) },
                            onToggleTheme = {
                                viewModel.updateSettings { current ->
                                    current.copy(themeMode = if (resolvedDark) ThemeMode.LIGHT else ThemeMode.DARK)
                                }
                            },
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Box(modifier = Modifier.weight(1f)) {
                            val activeDetail = detailStack.lastOrNull()
                            val effectiveDetail =
                                if (rootDestination == RootDestination.LIBRARY) activeDetail else null
                        val isM3Style = settings.visualStyle == AppVisualStyle.MATERIAL3
                        AnimatedContent(
                            targetState = rootDestination to effectiveDetail,
                            transitionSpec = {
                                val enteringDetail = targetState.second != null && initialState.second == null
                                val leavingDetail = targetState.second == null && initialState.second != null
                                val decelerateOut = CubicBezierEasing(0.16f, 1f, 0.3f, 1f)
                                val accelerateExit = CubicBezierEasing(0.4f, 0f, 1f, 1f)
                                val glideSpec =
                                    when {
                                        isBlurStyle -> BlurMotion.screenSpring()
                                        isLiquidStyle -> LiquidGlassMotion.screenSpring()
                                        isM3Style -> M3ExpressiveMotion.spatialDefault()
                                        else -> spring(dampingRatio = 0.84f, stiffness = 300f)
                                    }

                                if (settings.reduceMotion) {
                                    fadeIn(tween(1)) togetherWith fadeOut(tween(1))
                                } else if (enteringDetail) {
                                    (fadeIn(if (isM3Style) M3ExpressiveMotion.effectsDefault(300) else tween(280, easing = decelerateOut)) +
                                        slideInHorizontally(glideSpec) { (it * 0.38f).toInt() } +
                                        scaleIn(
                                            if (isM3Style) M3ExpressiveMotion.spatialBouncy() else spring(dampingRatio = 0.82f, stiffness = 320f),
                                            initialScale = if (isM3Style) 0.92f else 0.95f,
                                        )) togetherWith
                                        (fadeOut(tween(190, easing = accelerateExit)) +
                                            slideOutHorizontally(tween(210, easing = accelerateExit)) { -(it * 0.16f).toInt() } +
                                            scaleOut(tween(200, easing = accelerateExit), targetScale = 0.96f))
                                } else if (leavingDetail) {
                                    (fadeIn(if (isM3Style) M3ExpressiveMotion.effectsDefault(300) else tween(280, easing = decelerateOut)) +
                                        slideInHorizontally(glideSpec) { -(it * 0.20f).toInt() } +
                                        scaleIn(tween(300, easing = decelerateOut), initialScale = 0.96f)) togetherWith
                                        (fadeOut(tween(190, easing = accelerateExit)) +
                                            slideOutHorizontally(tween(210, easing = accelerateExit)) { (it * 0.36f).toInt() } +
                                            scaleOut(tween(200, easing = accelerateExit), targetScale = 0.95f))
                                } else {
                                    // Vertical directional glide matching vertical menu hierarchy (Library -> Search -> Settings)
                                    val dir = if (targetState.first.ordinal >= initialState.first.ordinal) 1 else -1
                                    (fadeIn(if (isM3Style) M3ExpressiveMotion.effectsDefault(320) else tween(320, easing = decelerateOut)) +
                                        slideInVertically(
                                            if (isM3Style) M3ExpressiveMotion.spatialDefault() else tween(360, easing = decelerateOut),
                                        ) { (it * 0.32f).toInt() * dir } +
                                        scaleIn(
                                            if (isM3Style) M3ExpressiveMotion.spatialBouncy() else tween(340, easing = decelerateOut),
                                            initialScale = if (isM3Style) 0.93f else 0.95f,
                                        )) togetherWith
                                        (fadeOut(tween(200, easing = accelerateExit)) +
                                            slideOutVertically(tween(220, easing = accelerateExit)) { -(it * 0.20f).toInt() * dir } +
                                            scaleOut(tween(210, easing = accelerateExit), targetScale = 0.96f))
                                }
                            },
                            label = "root_and_detail_destination",
                        ) { (destination, detail) ->
                            val playbackMeta =
                                remember(
                                    playbackState.currentSong,
                                    playbackState.isPlaying,
                                    playbackState.queue.size,
                                    playbackState.repeatMode,
                                    playbackState.shuffleEnabled,
                                    playbackState.playbackSpeed,
                                ) {
                                    playbackState.copy(positionMs = 0L)
                                }
                            if (detail != null && destination == RootDestination.LIBRARY) {
                                DetailRouteScreen(
                                    route = detail,
                                    library = library,
                                    settings = settings,
                                    playbackState = playbackMeta,
                                    favoriteIds = favoriteIds,
                                    historyEntries = historyEntries,
                                    viewModel = viewModel,
                                )
                            } else {
                                when (destination) {
                                    RootDestination.LIBRARY -> {
                                        LibraryScreen(
                                            loadState = libraryState,
                                            selectedTab = selectedTab,
                                            settings = settings,
                                            playbackState = playbackMeta,
                                            sortOptions = sortOptions,
                                            favoriteIds = favoriteIds,
                                            historyEntries = historyEntries,
                                            showFavoritesOnly = showFavoritesOnly,
                                            viewModel = viewModel,
                                            onRequestPermission = {
                                                val missing = StartupPermissions.missingPermissions(context)
                                                val targets =
                                                    if (missing.isNotEmpty()) missing.toTypedArray()
                                                    else arrayOf(audioPermission)
                                                permissionLauncher.launch(targets)
                                            },
                                        )
                                    }
                                    RootDestination.SEARCH -> {
                                        SearchScreen(
                                            library = library,
                                            query = searchQuery,
                                            filter = searchFilter,
                                            settings = settings,
                                            playbackState = playbackMeta,
                                            viewModel = viewModel,
                                        )
                                    }
                                    RootDestination.SETTINGS -> {
                                        SettingsScreen(
                                            settings = settings,
                                            category = settingsCategory,
                                            playbackSpeed = playbackState.playbackSpeed,
                                            sleepTimerRemainingSec = sleepTimerRemainingSec,
                                            viewModel = viewModel,
                                        )
                                    }
                                }
                            }
                        }
                    }
                    // In BLUR_THEME and LIQUID_GLASS, let scrolling rows glide directly beneath the floating
                    // mini player & corner dock so Haze/Liquid genuinely blur & refract live items underneath.
                    if (!isExpandedTablet && !isBlurStyle && !isLiquidStyle) {
                        if (playbackState.currentSong != null) {
                            Spacer(modifier = Modifier.navigationBarsPadding().padding(bottom = 84.dp))
                        } else {
                            Spacer(modifier = Modifier.navigationBarsPadding())
                        }
                    }
                }
                if (isExpandedTablet) {
                    val activeSong = playbackState.currentSong
                    TabletNowPlayingPane(
                        playbackState = playbackState,
                        roundCovers = settings.roundCovers,
                        isFavorite = activeSong != null && activeSong.id in favoriteIds,
                        canShuffleAll = library.songs.isNotEmpty(),
                        onShuffleAll = {
                            if (library.songs.isNotEmpty()) {
                                viewModel.playSongs(library.songs, startIndex = 0, shuffle = true)
                            }
                        },
                        onTogglePlay = { viewModel.togglePlayPause() },
                        onPrevious = { viewModel.skipToPrevious() },
                        onNext = { viewModel.skipToNext() },
                        onSeekTo = { viewModel.seekTo(it) },
                        onToggleShuffle = { viewModel.toggleShuffle() },
                        onCycleRepeat = { viewModel.cycleRepeatMode() },
                        onToggleFavorite = {
                            activeSong?.let { viewModel.toggleFavorite(it.id) }
                        },
                        onOpenQueue = { viewModel.openSheet(ActiveSheet.Queue) },
                        onExpandNowPlaying = { viewModel.openSheet(ActiveSheet.NowPlaying) },
                    )
                }
                }
                }

                // Phone-only floating MiniPlaybackBar & CornerDockMenu (outside layerBackdrop/hazeSource for real refraction!)
                if (!isExpandedTablet) {
                    if (playbackState.currentSong != null) {
                        MiniPlaybackBar(
                            playbackState = playbackState,
                            roundCovers = settings.roundCovers,
                            onExpand = {
                                dockMenuExpanded = false
                                viewModel.openSheet(ActiveSheet.NowPlaying)
                            },
                            onTogglePlay = { viewModel.togglePlayPause() },
                            onNext = { viewModel.skipToNext() },
                            modifier =
                                Modifier
                                    .align(androidx.compose.ui.Alignment.BottomCenter)
                                    .navigationBarsPadding()
                                    .absolutePadding(right = 76.dp)
                                    .padding(bottom = AuxioSpace.md),
                        )
                    }

                    CornerDockMenu(
                        selected = rootDestination,
                        selectedSettingsCategory = settingsCategory,
                        isDark = resolvedDark,
                        isPlaying = playbackState.isPlaying,
                        expanded = dockMenuExpanded,
                        onExpandedChange = { dockMenuExpanded = it },
                        onSelectDestination = { viewModel.selectRoot(it) },
                        onOpenSettingsCategory = { viewModel.openSettings(it) },
                        onToggleTheme = {
                            viewModel.updateSettings { current ->
                                current.copy(themeMode = if (resolvedDark) ThemeMode.LIGHT else ThemeMode.DARK)
                            }
                        },
                        onSelectVisualStyle = { chosen ->
                            viewModel.updateSettings { current ->
                                current.copy(visualStyle = chosen)
                            }
                        },
                        onOpenAudioDevices = {
                            dockMenuExpanded = false
                            viewModel.openSheet(ActiveSheet.AudioDevices)
                        },
                    )
                }
            }

            // Full-screen Now Playing overlay with asymmetric Decelerate-Enter / Accelerate-Exit curves
            val isM3NowPlaying = settings.visualStyle == AppVisualStyle.MATERIAL3
            AnimatedVisibility(
                visible = activeSheet == ActiveSheet.NowPlaying,
                enter =
                    when {
                        settings.reduceMotion -> fadeIn(tween(1))
                        isLiquidStyle ->
                            slideInVertically(AuxioMotion.screenSlideSpring(AppVisualStyle.LIQUID_GLASS)) { (it * 0.45f).toInt() } +
                                scaleIn(AuxioMotion.smoothSpring(), initialScale = 0.92f) +
                                fadeIn(AuxioMotion.enterTween(280))
                        isM3NowPlaying ->
                            slideInVertically(M3ExpressiveMotion.spatialDefault()) { (it * 0.38f).toInt() } +
                                scaleIn(M3ExpressiveMotion.spatialBouncy(), initialScale = 0.88f) +
                                fadeIn(M3ExpressiveMotion.effectsDefault(280))
                        else ->
                            slideInVertically(AuxioMotion.screenSlideSpring(AppVisualStyle.INKLET)) { it / 2 } +
                                scaleIn(AuxioMotion.enterTween(280), initialScale = 0.94f) +
                                fadeIn(AuxioMotion.enterTween(240))
                    },
                exit =
                    when {
                        settings.reduceMotion -> fadeOut(tween(1))
                        else ->
                            slideOutVertically(AuxioMotion.exitTween(AuxioMotion.SCREEN_EXIT_MS)) { it / 3 } +
                                scaleOut(AuxioMotion.exitTween(200), targetScale = 0.94f) +
                                fadeOut(AuxioMotion.exitTween(180))
                    },
            ) {
                NowPlayingScreen(
                    playbackState = playbackState,
                    settings = settings,
                    favoriteIds = favoriteIds,
                    sleepTimerRemainingSec = sleepTimerRemainingSec,
                    viewModel = viewModel,
                    onClose = { viewModel.closeSheet() },
                    onOpenQueue = { viewModel.openSheet(ActiveSheet.Queue) },
                )
            }

            // Full-screen Queue overlay
            AnimatedVisibility(
                visible = activeSheet == ActiveSheet.Queue,
                enter =
                    if (settings.reduceMotion) {
                        fadeIn(tween(1))
                    } else {
                        slideInVertically(AuxioMotion.screenSlideSpring(settings.visualStyle)) { it / 3 } +
                            scaleIn(AuxioMotion.enterTween(300), initialScale = 0.95f) +
                            fadeIn(AuxioMotion.enterTween(240))
                    },
                exit =
                    if (settings.reduceMotion) {
                        fadeOut(tween(1))
                    } else {
                        slideOutVertically(AuxioMotion.exitTween(200)) { it / 3 } +
                            scaleOut(AuxioMotion.exitTween(190), targetScale = 0.95f) +
                            fadeOut(AuxioMotion.exitTween(170))
                    },
            ) {
                QueueScreen(
                    playbackState = playbackState,
                    viewModel = viewModel,
                    onClose = { viewModel.openSheet(ActiveSheet.NowPlaying) },
                )
            }

            // Full-screen Audio Device Intelligence & Visual Library overlay
            AnimatedVisibility(
                visible = activeSheet == ActiveSheet.AudioDevices,
                enter =
                    if (settings.reduceMotion) {
                        fadeIn(tween(1))
                    } else {
                        slideInVertically(AuxioMotion.screenSlideSpring(settings.visualStyle)) { it / 3 } +
                            scaleIn(AuxioMotion.enterTween(300), initialScale = 0.95f) +
                            fadeIn(AuxioMotion.enterTween(240))
                    },
                exit =
                    if (settings.reduceMotion) {
                        fadeOut(tween(1))
                    } else {
                        slideOutVertically(AuxioMotion.exitTween(200)) { it / 3 } +
                            scaleOut(AuxioMotion.exitTween(190), targetScale = 0.95f) +
                            fadeOut(AuxioMotion.exitTween(170))
                    },
            ) {
                AudioDevicesScreen(
                    viewModel = viewModel,
                    onClose = { viewModel.closeSheet() },
                )
            }

            // All dialogs and bottom sheets
            AuxioDialogsHost(
                activeSheet = activeSheet,
                selectedTab = selectedTab,
                sortOptions = sortOptions,
                settings = settings,
                playlists = playlists,
                favoriteIds = favoriteIds,
                playbackSpeed = playbackState.playbackSpeed,
                sleepTimerRemainingSec = sleepTimerRemainingSec,
                viewModel = viewModel,
            )

            // Share-to-Audix audio-only format & quality picker sheet (intent share or pasted link)
            val activeShareUrl = sharedAudioUrl ?: pendingShareUrl
            if (activeShareUrl != null) {
                ShareLinkSheet(
                    sharedUrl = activeShareUrl,
                    onDownloadComplete = { viewModel.scanLibrary() },
                    onDismiss = {
                        if (sharedAudioUrl != null) onDismissSharedAudioUrl()
                        viewModel.dismissShareLink()
                    },
                )
            }

            // Animated per-theme launch intro locked to the saved style & light/dark mode
            if (showIntro && settingsLoaded) {
                LaunchIntroOverlay(
                    style = settings.visualStyle,
                    isDark = resolvedDark,
                    reduceMotion = settings.reduceMotion,
                    onFinished = { showIntro = false },
                )
            }

            // First-install onboarding setup (shown once on initial install)
            AnimatedVisibility(
                visible = settingsLoaded && !showIntro && !onboardingDone && !settings.onboardingCompleted,
                enter = fadeIn(if (settings.reduceMotion) tween(1) else tween(320)),
                exit = fadeOut(if (settings.reduceMotion) tween(1) else tween(220)),
                modifier = Modifier.zIndex(40f),
            ) {
                OnboardingTourOverlay(
                    settings = settings,
                    onSelectLanguage = { chosen ->
                        viewModel.updateSettings { it.copy(appLanguage = chosen) }
                        AppLanguageManager.applyLanguage(context, chosen)
                    },
                    onSelectStyle = { chosen ->
                        viewModel.updateSettings { it.copy(visualStyle = chosen) }
                    },
                    onSelectThemeMode = { chosen ->
                        viewModel.updateSettings { it.copy(themeMode = chosen) }
                    },
                    onFinish = { viewModel.completeOnboarding() },
                )
            }

            // Top Oppo-style stepped Volume & 300% Boost pill HUD
            VolumeBoostOverlay(
                volumeState = volumeState,
                boostFeatureEnabled = settings.volumeBoostEnabled,
                reduceMotion = settings.reduceMotion,
                onSelectPercent = { viewModel.setTargetVolumePercent(it) },
                onHoldOpen = { viewModel.holdVolumeHudOpen() },
                onReleaseHold = { viewModel.scheduleVolumeHudAutoHide() },
                modifier = Modifier.align(androidx.compose.ui.Alignment.TopCenter).zIndex(50f),
            )
        }
    }
}
