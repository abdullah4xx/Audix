package com.abdullah4xx.audix.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.abdullah4xx.audix.R
import com.abdullah4xx.audix.data.PlaybackState
import com.abdullah4xx.audix.data.RepeatModeState
import com.abdullah4xx.audix.data.Song
import com.abdullah4xx.audix.data.formatDuration
import com.abdullah4xx.audix.ui.ActiveSheet
import com.abdullah4xx.audix.ui.AuxioViewModel
import com.abdullah4xx.audix.ui.components.InkCoverArt
import com.abdullah4xx.audix.ui.theme.AuxioIcon
import com.abdullah4xx.audix.ui.theme.AuxioSpace
import com.abdullah4xx.audix.ui.theme.AuxioThemedIcon
import com.abdullah4xx.audix.ui.theme.BlurAmbientBackdrop
import com.abdullah4xx.audix.ui.theme.BlurBadge
import com.abdullah4xx.audix.ui.theme.BlurCard
import com.abdullah4xx.audix.ui.theme.BlurDivider
import com.abdullah4xx.audix.ui.theme.BlurHaptics
import com.abdullah4xx.audix.ui.theme.BlurIconButton
import com.abdullah4xx.audix.ui.theme.BlurIconToggleButton
import com.abdullah4xx.audix.ui.theme.BlurMotion
import com.abdullah4xx.audix.ui.theme.BlurSlider
import com.abdullah4xx.audix.ui.theme.BlurSurfaceTier
import com.abdullah4xx.audix.ui.theme.LocalAppReduceMotion
import com.abdullah4xx.audix.ui.theme.LocalBlurAmbientState
import com.abdullah4xx.audix.ui.theme.LocalBlurHazeState
import com.abdullah4xx.audix.ui.theme.blurGlassSurface
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import dev.ggoggam.inklet.material3.InkletVariant
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

/**
 * Flagship frosted-acrylic Gaussian Blur Now Playing experience for [com.abdullah4xx.audix.ui.theme.AppVisualStyle.BLUR_THEME].
 *
 * Features genuine real-time Haze Gaussian blur: album artwork and ambient studio lighting live inside
 * `hazeSource(playerHazeState)`, while the floating top bar and control console card dynamically blur
 * the imagery directly beneath. Supports swipe-down dismiss, 3D tilt swipe-to-skip cover art, smooth
 * track text transitions, favorite bounce, play/pause icon morph, and tactile haptic ticks.
 */
@Composable
fun BlurNowPlayingScreen(
    song: Song,
    playbackState: PlaybackState,
    favoriteIds: Set<Long>,
    sleepTimerRemainingSec: Long,
    viewModel: AuxioViewModel,
    onClose: () -> Unit,
    onOpenQueue: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val playerHazeState = rememberHazeState()
    val view = LocalView.current
    val scope = rememberCoroutineScope()
    val reduceMotion = LocalAppReduceMotion.current
    val onBg = MaterialTheme.colorScheme.onBackground
    val secondary = MaterialTheme.colorScheme.onSurfaceVariant
    val primary = MaterialTheme.colorScheme.primary
    val isFavorite = song.id in favoriteIds
    val currentOnClose by rememberUpdatedState(onClose)
    val abLoopState by viewModel.abLoopState.collectAsStateWithLifecycle()
    val settingsState by viewModel.settings.collectAsStateWithLifecycle()
    val isAbActive = abLoopState.enabled && abLoopState.songId == song.id

    var isSeeking by remember { mutableStateOf(false) }
    var seekPosition by remember { mutableFloatStateOf(0f) }
    val durationMs = playbackState.durationMs.coerceAtLeast(1L)
    val sliderValue =
        if (isSeeking) seekPosition
        else (playbackState.positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)

    // Swipe-down dismiss state
    val dismissOffsetY = remember { Animatable(0f) }

    // Cover art scale spring + 3D horizontal tilt / swipe-to-skip
    val artScale by animateFloatAsState(
        targetValue = if (playbackState.isPlaying) 1f else 0.90f,
        animationSpec = if (reduceMotion) tween(1) else BlurMotion.gentleSpring(),
        label = "blur_art_scale",
    )
    val artTiltX = remember { Animatable(0f) }
    val artTiltY = remember { Animatable(0f) }
    val artDragX = remember { Animatable(0f) }

    // Favorite heart bounce pop
    val favPop = remember { Animatable(1f) }
    var firstFavRender by remember { mutableStateOf(true) }
    LaunchedEffect(isFavorite) {
        if (firstFavRender) {
            firstFavRender = false
            return@LaunchedEffect
        }
        if (reduceMotion) return@LaunchedEffect
        favPop.snapTo(if (isFavorite) 0.72f else 0.88f)
        favPop.animateTo(1f, spring(dampingRatio = 0.42f, stiffness = 460f))
    }

    val isCustomSpeed = abs(playbackState.playbackSpeed - 1f) > 0.01f
    val ambientState = LocalBlurAmbientState.current

    CompositionLocalProvider(LocalBlurHazeState provides playerHazeState) {
        Box(
            modifier =
                modifier
                    .fillMaxSize()
                    .offset { IntOffset(0, dismissOffsetY.value.roundToInt().coerceAtLeast(0)) }
                    .background(MaterialTheme.colorScheme.background),
        ) {
            // Scrollable stage inside hazeSource so floating TopBar and overlapping control deck
            // genuinely Gaussian-blur the album artwork, studio backdrop & metadata underneath.
            Box(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .hazeSource(playerHazeState),
            ) {
                BlurAmbientBackdrop(
                    ambientState = ambientState,
                    modifier = Modifier.fillMaxSize(),
                )
                Column(
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .statusBarsPadding()
                            .navigationBarsPadding()
                            .padding(top = 72.dp, bottom = AuxioSpace.lg, start = AuxioSpace.md, end = AuxioSpace.md),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        modifier =
                            Modifier
                                .fillMaxWidth(0.92f)
                                .widthIn(max = 368.dp)
                                .aspectRatio(1f)
                                .pointerInput(song.id) {
                                    var crossedSkip = false
                                    val skipThresholdPx = 78.dp.toPx()
                                    detectDragGestures(
                                        onDragStart = { crossedSkip = false },
                                        onDrag = { change, dragAmount ->
                                            change.consume()
                                            scope.launch {
                                                val nextDragX = (artDragX.value + dragAmount.x * 0.72f).coerceIn(-120.dp.toPx(), 120.dp.toPx())
                                                artDragX.snapTo(nextDragX)
                                                artTiltX.snapTo((artTiltX.value + dragAmount.x * 0.06f).coerceIn(-10f, 10f))
                                                artTiltY.snapTo((artTiltY.value - dragAmount.y * 0.05f).coerceIn(-8f, 8f))
                                                if (!crossedSkip && abs(nextDragX) > skipThresholdPx) {
                                                    crossedSkip = true
                                                    BlurHaptics.tick(view)
                                                }
                                            }
                                        },
                                        onDragEnd = {
                                            val dx = artDragX.value
                                            if (dx < -skipThresholdPx) {
                                                BlurHaptics.tap(view)
                                                viewModel.skipToNext()
                                            } else if (dx > skipThresholdPx) {
                                                BlurHaptics.tap(view)
                                                viewModel.skipToPrevious()
                                            }
                                            scope.launch { artDragX.animateTo(0f, BlurMotion.gentleSpring()) }
                                            scope.launch { artTiltX.animateTo(0f, BlurMotion.gentleSpring()) }
                                            scope.launch { artTiltY.animateTo(0f, BlurMotion.gentleSpring()) }
                                        },
                                        onDragCancel = {
                                            scope.launch { artDragX.animateTo(0f, BlurMotion.gentleSpring()) }
                                            scope.launch { artTiltX.animateTo(0f, BlurMotion.gentleSpring()) }
                                            scope.launch { artTiltY.animateTo(0f, BlurMotion.gentleSpring()) }
                                        },
                                    )
                                }
                                .graphicsLayer {
                                    scaleX = artScale
                                    scaleY = artScale
                                    translationX = artDragX.value * 0.42f
                                    rotationY = artTiltX.value
                                    rotationX = artTiltY.value
                                    cameraDistance = 15f * density
                                }
                                .clip(RoundedCornerShape(28.dp)),
                    ) {
                        InkCoverArt(
                            uri = song.albumArtUri,
                            contentDescription = song.album,
                            seed = song.id.hashCode(),
                            round = false,
                            cornerRadius = 28.dp,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    AnimatedContent(
                        targetState = song,
                        contentKey = { it.id },
                        transitionSpec = {
                            if (reduceMotion) {
                                fadeIn(tween(1)) togetherWith fadeOut(tween(1))
                            } else {
                                (fadeIn(BlurMotion.fadeSpec(260)) + slideInVertically(tween(280)) { it / 3 }) togetherWith
                                    (fadeOut(BlurMotion.fadeSpec(180)) + slideOutVertically(tween(200)) { -it / 4 })
                            }
                        },
                        label = "blur_track_meta",
                    ) { currentSong ->
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = AuxioSpace.sm, vertical = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = currentSong.title,
                                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                                color = onBg,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "${currentSong.artist} • ${currentSong.album}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = secondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(216.dp))
                }
            }

            // Floating Top Bar (supports drag-down to dismiss) blurring the scrolling stage underneath
            Column(
                modifier =
                    Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .pointerInput(Unit) {
                            detectVerticalDragGestures(
                                onVerticalDrag = { change, dragAmount ->
                                    val next = (dismissOffsetY.value + dragAmount).coerceAtLeast(0f)
                                    if (next > 0f) {
                                        change.consume()
                                        scope.launch { dismissOffsetY.snapTo(next) }
                                    }
                                },
                                onDragEnd = {
                                    if (dismissOffsetY.value > 110.dp.toPx()) {
                                        BlurHaptics.tap(view)
                                        currentOnClose()
                                    } else {
                                        scope.launch { dismissOffsetY.animateTo(0f, BlurMotion.gentleSpring()) }
                                    }
                                },
                                onDragCancel = {
                                    scope.launch { dismissOffsetY.animateTo(0f, BlurMotion.gentleSpring()) }
                                },
                            )
                        },
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    modifier =
                        Modifier
                            .padding(top = 6.dp)
                            .width(36.dp)
                            .height(4.dp)
                            .clip(CircleShape)
                            .background(onBg.copy(alpha = 0.24f)),
                )
                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = AuxioSpace.md, vertical = AuxioSpace.xs)
                            .blurGlassSurface(
                                shape = RoundedCornerShape(22.dp),
                                tier = BlurSurfaceTier.BAR,
                                hazeStateOverride = playerHazeState,
                            )
                            .padding(horizontal = AuxioSpace.sm, vertical = AuxioSpace.xs),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(AuxioSpace.sm),
                ) {
                    BlurIconButton(
                        onClick = onClose,
                        modifier = Modifier.testTag("topbar_back_button"),
                    ) {
                        AuxioThemedIcon(
                            icon = AuxioIcon.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back),
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    Text(
                        text = stringResource(R.string.lbl_playback),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = onBg,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    BlurIconButton(
                        onClick = { viewModel.openSheet(ActiveSheet.SongDetail(song)) },
                        modifier = Modifier.testTag("now_playing_info"),
                    ) {
                        AuxioThemedIcon(
                            icon = AuxioIcon.Info,
                            contentDescription = stringResource(R.string.lbl_details),
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    BlurIconButton(
                        onClick = onOpenQueue,
                        modifier = Modifier.testTag("now_playing_queue_button"),
                    ) {
                        AuxioThemedIcon(
                            icon = AuxioIcon.QueueMusic,
                            contentDescription = stringResource(R.string.lbl_queue),
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }

            // Floating Frosted Control Deck anchored near bottom, blurring album cover & metadata underneath
            Column(
                modifier =
                    Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = AuxioSpace.md, vertical = AuxioSpace.md),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(AuxioSpace.sm),
            ) {
                AnimatedVisibility(
                    visible = sleepTimerRemainingSec != 0L || isAbActive,
                    enter = fadeIn(BlurMotion.fadeSpec(200)) + scaleIn(initialScale = 0.85f),
                    exit = fadeOut(BlurMotion.fadeSpec(160)) + scaleOut(targetScale = 0.85f),
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(AuxioSpace.xs),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (sleepTimerRemainingSec != 0L) {
                            BlurBadge(
                                text =
                                    if (sleepTimerRemainingSec > 0L) {
                                        "${stringResource(R.string.lbl_sleep_timer)}: ${formatDuration(sleepTimerRemainingSec * 1000L)}"
                                    } else {
                                        stringResource(R.string.lbl_sleep_end_of_track_active)
                                    },
                            )
                        }
                        if (isAbActive && abLoopState.startMs != null && abLoopState.endMs != null) {
                            BlurBadge(
                                text = "A-B ${formatDuration(abLoopState.startMs!!)}→${formatDuration(abLoopState.endMs!!)}",
                            )
                        }
                    }
                }
                BlurCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 24.dp,
                    tier = BlurSurfaceTier.ELEVATED,
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(AuxioSpace.lg),
                        verticalArrangement = Arrangement.spacedBy(AuxioSpace.md),
                    ) {
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                BlurSlider(
                                    value = sliderValue,
                                    onValueChange = { value ->
                                        isSeeking = true
                                        seekPosition = value
                                    },
                                    onValueChangeFinished = {
                                        viewModel.seekTo((seekPosition * durationMs).toLong())
                                        isSeeking = false
                                    },
                                    modifier = Modifier.fillMaxWidth().testTag("now_playing_slider"),
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(
                                        text =
                                            formatDuration(
                                                if (isSeeking) (seekPosition * durationMs).toLong()
                                                else playbackState.positionMs,
                                            ),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = secondary,
                                    )
                                    Text(
                                        text = formatDuration(playbackState.durationMs),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = secondary,
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            BlurIconToggleButton(
                                checked = playbackState.shuffleEnabled,
                                onCheckedChange = { viewModel.toggleShuffle() },
                                modifier = Modifier.testTag("now_playing_shuffle"),
                            ) {
                                AuxioThemedIcon(
                                    icon = AuxioIcon.Shuffle,
                                    contentDescription = stringResource(R.string.lbl_shuffle),
                                    modifier = Modifier.size(20.dp),
                                )
                            }

                            BlurIconButton(
                                onClick = { viewModel.skipToPrevious() },
                                modifier = Modifier.size(52.dp).testTag("now_playing_prev"),
                            ) {
                                AuxioThemedIcon(
                                    icon = AuxioIcon.SkipPrevious,
                                    contentDescription = stringResource(R.string.cd_previous),
                                    modifier = Modifier.size(22.dp),
                                )
                            }

                            BlurIconButton(
                                onClick = { viewModel.togglePlayPause() },
                                variant = InkletVariant.Solid,
                                modifier = Modifier.size(68.dp).testTag("now_playing_play_pause"),
                            ) {
                                AnimatedContent(
                                    targetState = playbackState.isPlaying,
                                    transitionSpec = {
                                        if (reduceMotion) {
                                            fadeIn(tween(1)) togetherWith fadeOut(tween(1))
                                        } else {
                                            (fadeIn(tween(180)) + scaleIn(initialScale = 0.65f)) togetherWith
                                                (fadeOut(tween(120)) + scaleOut(targetScale = 0.65f))
                                        }
                                    },
                                    label = "blur_play_icon_swap",
                                ) { playing ->
                                    AuxioThemedIcon(
                                        icon = if (playing) AuxioIcon.Pause else AuxioIcon.Play,
                                        contentDescription =
                                            stringResource(
                                                if (playing) R.string.cd_pause else R.string.lbl_play,
                                            ),
                                        modifier = Modifier.size(28.dp),
                                    )
                                }
                            }

                            BlurIconButton(
                                onClick = { viewModel.skipToNext() },
                                modifier = Modifier.size(52.dp).testTag("now_playing_next"),
                            ) {
                                AuxioThemedIcon(
                                    icon = AuxioIcon.SkipNext,
                                    contentDescription = stringResource(R.string.cd_next),
                                    modifier = Modifier.size(22.dp),
                                )
                            }

                            BlurIconToggleButton(
                                checked = playbackState.repeatMode != RepeatModeState.OFF,
                                onCheckedChange = { viewModel.cycleRepeatMode() },
                                modifier = Modifier.testTag("now_playing_repeat"),
                            ) {
                                AuxioThemedIcon(
                                    icon =
                                        if (playbackState.repeatMode == RepeatModeState.ONE) {
                                            AuxioIcon.RepeatOne
                                        } else {
                                            AuxioIcon.Repeat
                                        },
                                    contentDescription = stringResource(R.string.lbl_repeat),
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }

                        BlurDivider()

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(AuxioSpace.xs),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                val favTint by animateColorAsState(
                                    targetValue =
                                        if (isFavorite) primary
                                        else MaterialTheme.colorScheme.onSurfaceVariant,
                                    animationSpec = tween(260),
                                    label = "blur_fav_tint",
                                )
                                BlurIconToggleButton(
                                    checked = isFavorite,
                                    onCheckedChange = { viewModel.toggleFavorite(song.id) },
                                    modifier = Modifier.testTag("now_playing_favorite"),
                                ) {
                                    AuxioThemedIcon(
                                        icon =
                                            if (isFavorite) AuxioIcon.Favorite
                                            else AuxioIcon.FavoriteBorder,
                                        contentDescription = stringResource(R.string.lbl_favorites),
                                        tint = favTint,
                                        modifier =
                                            Modifier
                                                .size(20.dp)
                                                .graphicsLayer {
                                                    scaleX = favPop.value
                                                    scaleY = favPop.value
                                                },
                                    )
                                }
                                BlurIconToggleButton(
                                    checked = sleepTimerRemainingSec != 0L,
                                    onCheckedChange = { viewModel.openSheet(ActiveSheet.SleepTimer) },
                                    modifier = Modifier.testTag("now_playing_sleep_timer"),
                                ) {
                                    AuxioThemedIcon(
                                        icon = AuxioIcon.Timer,
                                        contentDescription = stringResource(R.string.lbl_sleep_timer),
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                                BlurIconButton(
                                    onClick = { viewModel.openSheet(ActiveSheet.AddToPlaylist(listOf(song))) },
                                    modifier = Modifier.testTag("now_playing_add_playlist"),
                                ) {
                                    AuxioThemedIcon(
                                        icon = AuxioIcon.PlaylistAdd,
                                        contentDescription = stringResource(R.string.lbl_playlist_add),
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                            }
                            BlurIconToggleButton(
                                checked = isCustomSpeed,
                                onCheckedChange = { viewModel.openSheet(ActiveSheet.PlaybackSpeed) },
                                modifier = Modifier.testTag("now_playing_speed"),
                            ) {
                                Text(
                                    text = String.format(Locale.getDefault(), "%.2gx", playbackState.playbackSpeed),
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = if (isCustomSpeed) primary else onBg,
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            BlurIconButton(
                                onClick = {
                                    viewModel.loadLyricsForSong(song)
                                    viewModel.openSheet(ActiveSheet.Lyrics(song))
                                },
                                modifier = Modifier.testTag("now_playing_lyrics"),
                            ) {
                                AuxioThemedIcon(
                                    icon = AuxioIcon.Lyrics,
                                    contentDescription = stringResource(R.string.lbl_lyrics),
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                            BlurIconToggleButton(
                                checked = settingsState.eqEnabled,
                                onCheckedChange = { viewModel.openSheet(ActiveSheet.Equalizer) },
                                modifier = Modifier.testTag("now_playing_equalizer"),
                            ) {
                                AuxioThemedIcon(
                                    icon = AuxioIcon.Equalizer,
                                    contentDescription = stringResource(R.string.lbl_equalizer),
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                            BlurIconToggleButton(
                                checked = isAbActive,
                                onCheckedChange = { viewModel.openSheet(ActiveSheet.BookmarksAndLoop(song)) },
                                modifier = Modifier.testTag("now_playing_ab_bookmarks"),
                            ) {
                                AuxioThemedIcon(
                                    icon = AuxioIcon.RepeatAb,
                                    contentDescription = stringResource(R.string.lbl_ab_bookmarks),
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                            BlurIconButton(
                                onClick = { viewModel.openSheet(ActiveSheet.ShareCard(song)) },
                                modifier = Modifier.testTag("now_playing_share_card"),
                            ) {
                                AuxioThemedIcon(
                                    icon = AuxioIcon.Share,
                                    contentDescription = stringResource(R.string.lbl_share_card),
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

