package com.abdullah4xx.audix.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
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
import com.abdullah4xx.audix.ui.theme.LocalAppReduceMotion
import com.abdullah4xx.audix.ui.theme.M3ExpressiveBackdrop
import com.abdullah4xx.audix.ui.theme.M3ExpressiveMotion
import com.abdullah4xx.audix.ui.theme.M3ExpressiveToggleIconSwap
import com.abdullah4xx.audix.ui.theme.M3ExpressiveWaveScrubber
import com.abdullah4xx.audix.ui.theme.M3Haptics
import com.abdullah4xx.audix.ui.theme.M3ScallopedAura
import com.abdullah4xx.audix.ui.theme.M3TrackTextTransition
import com.abdullah4xx.audix.ui.theme.m3ExpressivePressScale
import com.abdullah4xx.audix.ui.theme.rememberM3MorphCorner
import java.util.Locale
import kotlin.math.abs
import kotlinx.coroutines.launch

/**
 * Flagship Material 3 Expressive Now Playing screen.
 * Designed for calm eye comfort, tactile spring motion, effortless hierarchy, and pure musical focus:
 * - Soft drifting tonal wash backdrop responding to playback state.
 * - Rotating scalloped halo behind the interactive 3D-tilting hero cover (swipe left/right to skip).
 * - Wavy sinusoidal playback scrubber with pill thumb bloom and floating drag timestamp badge.
 * - Morphing central play/pause pill/squircle transport control and serene utility capsule.
 */
@Composable
fun M3NowPlayingScreen(
    song: Song,
    playbackState: PlaybackState,
    roundCovers: Boolean,
    favoriteIds: Set<Long>,
    sleepTimerRemainingSec: Long,
    viewModel: AuxioViewModel,
    onClose: () -> Unit,
    onOpenQueue: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val view = LocalView.current
    val reduceMotion = LocalAppReduceMotion.current
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val isPlaying = playbackState.isPlaying
    val isFavorite = song.id in favoriteIds
    val abLoopState by viewModel.abLoopState.collectAsStateWithLifecycle()
    val settingsState by viewModel.settings.collectAsStateWithLifecycle()
    val isAbActive = abLoopState.enabled && abLoopState.songId == song.id

    var isSeeking by remember { mutableStateOf(false) }
    var seekFraction by remember { mutableFloatStateOf(0f) }
    val durationMs = playbackState.durationMs.coerceAtLeast(1L)
    val effectiveFraction =
        if (isSeeking) seekFraction
        else (playbackState.positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
    val displayPosMs =
        if (isSeeking) (seekFraction * durationMs).toLong() else playbackState.positionMs

    val dismissOffsetY = remember { Animatable(0f) }
    val dismissThresholdPx = with(density) { 120.dp.toPx() }
    val backdropIntensity by animateFloatAsState(
        targetValue = if (isPlaying) 1.15f else 0.78f,
        animationSpec = if (reduceMotion) tween(1) else M3ExpressiveMotion.spatialSlow(),
        label = "m3_np_bg_intensity",
    )

    val favPopScale = remember { Animatable(1f) }
    LaunchedEffect(isFavorite) {
        if (!reduceMotion && isFavorite) {
            favPopScale.snapTo(1f)
            favPopScale.animateTo(1.28f, M3ExpressiveMotion.spatialBouncy())
            favPopScale.animateTo(1f, M3ExpressiveMotion.spatialDefault())
        }
    }

    Box(
        modifier =
            modifier
                .fillMaxSize()
                .graphicsLayer {
                    val dy = dismissOffsetY.value.coerceAtLeast(0f)
                    val shrink = 1f - (dy / 2200f).coerceIn(0f, 0.06f)
                    translationY = dy
                    scaleX = shrink
                    scaleY = shrink
                },
    ) {
        M3ExpressiveBackdrop(
            modifier = Modifier.fillMaxSize(),
            accentIntensity = backdropIntensity,
        )

        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = AuxioSpace.lg, vertical = AuxioSpace.sm),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Swipe-down grabber handle + top header unified dismiss gesture band
            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .pointerInput(Unit) {
                            detectVerticalDragGestures(
                                onDragEnd = {
                                    if (dismissOffsetY.value > dismissThresholdPx) {
                                        M3Haptics.tap(view)
                                        onClose()
                                    } else {
                                        scope.launch {
                                            dismissOffsetY.animateTo(0f, M3ExpressiveMotion.spatialBouncy())
                                        }
                                    }
                                },
                                onDragCancel = {
                                    scope.launch {
                                        dismissOffsetY.animateTo(0f, M3ExpressiveMotion.spatialDefault())
                                    }
                                },
                                onVerticalDrag = { _, dragAmount ->
                                    val next = (dismissOffsetY.value + dragAmount).coerceAtLeast(0f)
                                    scope.launch { dismissOffsetY.snapTo(next) }
                                },
                            )
                        },
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    modifier =
                        Modifier
                            .padding(top = 4.dp, bottom = 12.dp)
                            .size(width = 44.dp, height = 4.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.34f)),
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(AuxioSpace.sm),
                ) {
                    M3TonalCircleButton(
                        onClick = onClose,
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.testTag("topbar_back_button"),
                    ) {
                        AuxioThemedIcon(
                            icon = AuxioIcon.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back),
                            modifier = Modifier.size(20.dp),
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = stringResource(R.string.lbl_playback),
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    M3TonalCircleButton(
                        onClick = { viewModel.openSheet(ActiveSheet.SongDetail(song)) },
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.testTag("now_playing_info"),
                    ) {
                        AuxioThemedIcon(
                            icon = AuxioIcon.Info,
                            contentDescription = stringResource(R.string.lbl_details),
                            modifier = Modifier.size(20.dp),
                        )
                    }

                    M3TonalCircleButton(
                        onClick = onOpenQueue,
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        contentColor = MaterialTheme.colorScheme.onSurface,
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

            Spacer(modifier = Modifier.height(14.dp))

            // Hero Artwork Stage with Scalloped Aura + Play/Pause Scale + Swipe-to-Skip 3D Tilt
            M3HeroArtStage(
                song = song,
                isPlaying = isPlaying,
                roundCovers = roundCovers,
                reduceMotion = reduceMotion,
                onSkipNext = { viewModel.skipToNext() },
                onSkipPrevious = { viewModel.skipToPrevious() },
                modifier = Modifier.fillMaxWidth(0.92f).widthIn(max = 356.dp),
            )

            Spacer(modifier = Modifier.height(18.dp))

            // Track Metadata with animated vertical crossfade on track change
            M3TrackTextTransition(
                trackKey = song.id,
                modifier = Modifier.fillMaxWidth().padding(horizontal = AuxioSpace.xs),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = song.title,
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "${song.artist} • ${song.album}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            // Active status pills (sleep timer / A-B loop / non-1x speed)
            AnimatedVisibility(
                visible = sleepTimerRemainingSec != 0L || isAbActive || abs(playbackState.playbackSpeed - 1f) > 0.01f,
                enter = fadeIn(M3ExpressiveMotion.effectsFast(180)) + scaleIn(M3ExpressiveMotion.spatialBouncy(), initialScale = 0.8f),
                exit = fadeOut(M3ExpressiveMotion.effectsFast(140)) + scaleOut(M3ExpressiveMotion.effectsFast(140), targetScale = 0.8f),
            ) {
                Row(
                    modifier = Modifier.padding(top = AuxioSpace.sm),
                    horizontalArrangement = Arrangement.spacedBy(AuxioSpace.sm),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (sleepTimerRemainingSec != 0L) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.tertiaryContainer,
                            contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                AuxioThemedIcon(
                                    icon = AuxioIcon.Timer,
                                    contentDescription = null,
                                    modifier = Modifier.size(14.dp),
                                )
                                Text(
                                    text =
                                        if (sleepTimerRemainingSec > 0L) formatDuration(sleepTimerRemainingSec * 1000L)
                                        else stringResource(R.string.lbl_sleep_end_of_track_active),
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                )
                            }
                        }
                    }
                    if (isAbActive && abLoopState.startMs != null && abLoopState.endMs != null) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        ) {
                            Text(
                                text = "A-B ${formatDuration(abLoopState.startMs!!)}→${formatDuration(abLoopState.endMs!!)}",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                            )
                        }
                    }
                    if (abs(playbackState.playbackSpeed - 1f) > 0.01f) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        ) {
                            Text(
                                text = String.format(Locale.getDefault(), "%.2gx", playbackState.playbackSpeed),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f, fill = true))
            Spacer(modifier = Modifier.height(14.dp))

            // Wavy Material 3 Expressive Scrubber (always LTR for natural timeline progression)
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                M3ExpressiveWaveScrubber(
                    progress = effectiveFraction,
                    isPlaying = isPlaying,
                    positionText = formatDuration(displayPosMs),
                    durationText = formatDuration(playbackState.durationMs),
                    onSeek = { frac ->
                        isSeeking = true
                        seekFraction = frac
                    },
                    onSeekFinished = {
                        viewModel.seekTo((seekFraction * durationMs).toLong())
                        isSeeking = false
                    },
                    modifier = Modifier.fillMaxWidth().testTag("now_playing_slider"),
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Expressive Morphing Transport Row
            M3TransportRow(
                isPlaying = isPlaying,
                shuffleEnabled = playbackState.shuffleEnabled,
                repeatMode = playbackState.repeatMode,
                reduceMotion = reduceMotion,
                onToggleShuffle = { viewModel.toggleShuffle() },
                onPrevious = { viewModel.skipToPrevious() },
                onTogglePlay = { viewModel.togglePlayPause() },
                onNext = { viewModel.skipToNext() },
                onCycleRepeat = { viewModel.cycleRepeatMode() },
            )

            Spacer(modifier = Modifier.height(22.dp))

            // Serene floating tonal utility capsule
            Surface(
                modifier = Modifier.fillMaxWidth().widthIn(max = 360.dp),
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.92f),
                tonalElevation = 2.dp,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val favTint by animateColorAsState(
                        targetValue =
                            if (isFavorite) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                        animationSpec = if (reduceMotion) tween(1) else M3ExpressiveMotion.colorSpec(220),
                        label = "m3_fav_tint",
                    )
                    M3TonalCircleButton(
                        onClick = {
                            M3Haptics.toggle(view, !isFavorite)
                            viewModel.toggleFavorite(song.id)
                        },
                        containerColor =
                            if (isFavorite) MaterialTheme.colorScheme.primaryContainer
                            else Color.Transparent,
                        contentColor = favTint,
                        modifier = Modifier.testTag("now_playing_favorite"),
                    ) {
                        AuxioThemedIcon(
                            icon = if (isFavorite) AuxioIcon.Favorite else AuxioIcon.FavoriteBorder,
                            contentDescription = stringResource(R.string.lbl_favorites),
                            tint = favTint,
                            modifier =
                                Modifier
                                    .size(21.dp)
                                    .graphicsLayer {
                                        scaleX = favPopScale.value
                                        scaleY = favPopScale.value
                                    },
                        )
                    }

                    M3TonalCircleButton(
                        onClick = { viewModel.openSheet(ActiveSheet.SleepTimer) },
                        containerColor =
                            if (sleepTimerRemainingSec != 0L) MaterialTheme.colorScheme.tertiaryContainer
                            else Color.Transparent,
                        contentColor =
                            if (sleepTimerRemainingSec != 0L) MaterialTheme.colorScheme.onTertiaryContainer
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.testTag("now_playing_sleep_timer"),
                    ) {
                        AuxioThemedIcon(
                            icon = AuxioIcon.Timer,
                            contentDescription = stringResource(R.string.lbl_sleep_timer),
                            modifier = Modifier.size(21.dp),
                        )
                    }

                    M3TonalCircleButton(
                        onClick = { viewModel.openSheet(ActiveSheet.AddToPlaylist(listOf(song))) },
                        containerColor = Color.Transparent,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.testTag("now_playing_add_playlist"),
                    ) {
                        AuxioThemedIcon(
                            icon = AuxioIcon.PlaylistAdd,
                            contentDescription = stringResource(R.string.lbl_playlist_add),
                            modifier = Modifier.size(21.dp),
                        )
                    }

                    val speedActive = abs(playbackState.playbackSpeed - 1f) > 0.01f
                    M3TonalCircleButton(
                        onClick = { viewModel.openSheet(ActiveSheet.PlaybackSpeed) },
                        containerColor =
                            if (speedActive) MaterialTheme.colorScheme.secondaryContainer
                            else Color.Transparent,
                        contentColor =
                            if (speedActive) MaterialTheme.colorScheme.onSecondaryContainer
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.testTag("now_playing_speed"),
                    ) {
                        Text(
                            text = String.format(Locale.getDefault(), "%.2gx", playbackState.playbackSpeed),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            maxLines = 1,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Secondary pro audio tools capsule (Lyrics / Equalizer / A-B & Bookmarks / Share Card)
            Surface(
                modifier = Modifier.fillMaxWidth().widthIn(max = 360.dp),
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.85f),
                tonalElevation = 1.dp,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    M3TonalCircleButton(
                        onClick = {
                            viewModel.loadLyricsForSong(song)
                            viewModel.openSheet(ActiveSheet.Lyrics(song))
                        },
                        containerColor = Color.Transparent,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.testTag("now_playing_lyrics"),
                    ) {
                        AuxioThemedIcon(
                            icon = AuxioIcon.Lyrics,
                            contentDescription = stringResource(R.string.lbl_lyrics),
                            modifier = Modifier.size(20.dp),
                        )
                    }

                    M3TonalCircleButton(
                        onClick = { viewModel.openSheet(ActiveSheet.Equalizer) },
                        containerColor =
                            if (settingsState.eqEnabled) MaterialTheme.colorScheme.secondaryContainer
                            else Color.Transparent,
                        contentColor =
                            if (settingsState.eqEnabled) MaterialTheme.colorScheme.onSecondaryContainer
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.testTag("now_playing_equalizer"),
                    ) {
                        AuxioThemedIcon(
                            icon = AuxioIcon.Equalizer,
                            contentDescription = stringResource(R.string.lbl_equalizer),
                            modifier = Modifier.size(20.dp),
                        )
                    }

                    M3TonalCircleButton(
                        onClick = { viewModel.openSheet(ActiveSheet.BookmarksAndLoop(song)) },
                        containerColor =
                            if (isAbActive) MaterialTheme.colorScheme.primaryContainer
                            else Color.Transparent,
                        contentColor =
                            if (isAbActive) MaterialTheme.colorScheme.onPrimaryContainer
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.testTag("now_playing_ab_bookmarks"),
                    ) {
                        AuxioThemedIcon(
                            icon = AuxioIcon.RepeatAb,
                            contentDescription = stringResource(R.string.lbl_ab_bookmarks),
                            modifier = Modifier.size(20.dp),
                        )
                    }

                    M3TonalCircleButton(
                        onClick = { viewModel.openSheet(ActiveSheet.ShareCard(song)) },
                        containerColor = Color.Transparent,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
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

            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

@Composable
private fun M3HeroArtStage(
    song: Song,
    isPlaying: Boolean,
    roundCovers: Boolean,
    reduceMotion: Boolean,
    onSkipNext: () -> Unit,
    onSkipPrevious: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val view = LocalView.current
    val scope = rememberCoroutineScope()
    val dragX = remember { Animatable(0f) }
    val dragY = remember { Animatable(0f) }
    val thresholdPx = with(LocalDensity.current) { 78.dp.toPx() }

    val artScale by animateFloatAsState(
        targetValue = if (isPlaying) 1f else 0.91f,
        animationSpec = if (reduceMotion) tween(1) else M3ExpressiveMotion.spatialBouncy(),
        label = "m3_art_play_scale",
    )
    val artCorner: Dp by animateDpAsState(
        targetValue =
            when {
                roundCovers -> 180.dp
                isPlaying -> 30.dp
                else -> 22.dp
            },
        animationSpec = if (reduceMotion) tween(1) else M3ExpressiveMotion.spatialDefault(),
        label = "m3_art_corner",
    )

    Box(
        modifier = modifier.aspectRatio(1f),
        contentAlignment = Alignment.Center,
    ) {
        // Rotating & breathing scalloped Expressive aura behind cover art
        M3ScallopedAura(
            isPlaying = isPlaying,
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
            lobes = 10,
            strokeOnly = false,
            modifier = Modifier.fillMaxSize(1.04f),
        )
        M3ScallopedAura(
            isPlaying = isPlaying,
            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.22f),
            lobes = 10,
            strokeOnly = true,
            modifier = Modifier.fillMaxSize(0.99f),
        )

        Box(
            modifier =
                Modifier
                    .fillMaxSize(0.82f)
                    .graphicsLayer {
                        scaleX = artScale
                        scaleY = artScale
                        translationX = if (reduceMotion) 0f else dragX.value * 0.42f
                        translationY = if (reduceMotion) 0f else dragY.value * 0.20f
                        rotationY = if (reduceMotion) 0f else (dragX.value / 14f).coerceIn(-12f, 12f)
                        rotationX = if (reduceMotion) 0f else (-dragY.value / 24f).coerceIn(-8f, 8f)
                        cameraDistance = 12f * density
                        shadowElevation = if (isPlaying) 24f else 10f
                        shape = RoundedCornerShape(artCorner)
                        clip = true
                    }
                    .pointerInput(song.id) {
                        detectDragGestures(
                            onDragEnd = {
                                val dx = dragX.value
                                if (dx < -thresholdPx) {
                                    M3Haptics.tap(view)
                                    onSkipNext()
                                } else if (dx > thresholdPx) {
                                    M3Haptics.tap(view)
                                    onSkipPrevious()
                                }
                                scope.launch { dragX.animateTo(0f, M3ExpressiveMotion.spatialBouncy()) }
                                scope.launch { dragY.animateTo(0f, M3ExpressiveMotion.spatialBouncy()) }
                            },
                            onDragCancel = {
                                scope.launch { dragX.animateTo(0f, M3ExpressiveMotion.spatialDefault()) }
                                scope.launch { dragY.animateTo(0f, M3ExpressiveMotion.spatialDefault()) }
                            },
                            onDrag = { change, amount ->
                                change.consume()
                                scope.launch {
                                    dragX.snapTo((dragX.value + amount.x).coerceIn(-220f, 220f))
                                    dragY.snapTo((dragY.value + amount.y).coerceIn(-120f, 120f))
                                }
                            },
                        )
                    },
        ) {
            InkCoverArt(
                uri = song.albumArtUri,
                contentDescription = song.album,
                seed = song.id.hashCode(),
                round = roundCovers,
                cornerRadius = artCorner,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

@Composable
private fun M3TransportRow(
    isPlaying: Boolean,
    shuffleEnabled: Boolean,
    repeatMode: RepeatModeState,
    reduceMotion: Boolean,
    onToggleShuffle: () -> Unit,
    onPrevious: () -> Unit,
    onTogglePlay: () -> Unit,
    onNext: () -> Unit,
    onCycleRepeat: () -> Unit,
) {
    val view = LocalView.current

    val playInteraction = remember { MutableInteractionSource() }
    val playPressed by playInteraction.collectIsPressedAsState()
    val playCorner by animateDpAsState(
        targetValue =
            when {
                playPressed -> 18.dp
                isPlaying -> 24.dp
                else -> 40.dp
            },
        animationSpec = if (reduceMotion) tween(1) else M3ExpressiveMotion.spatialBouncy(),
        label = "m3_play_corner",
    )
    val playWidth by animateDpAsState(
        targetValue = if (isPlaying) 92.dp else 76.dp,
        animationSpec = if (reduceMotion) tween(1) else M3ExpressiveMotion.spatialBouncy(),
        label = "m3_play_width",
    )
    val playBg by animateColorAsState(
        targetValue =
            if (isPlaying) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.primaryContainer,
        animationSpec = if (reduceMotion) tween(1) else M3ExpressiveMotion.colorSpec(240),
        label = "m3_play_bg",
    )
    val playFg by animateColorAsState(
        targetValue =
            if (isPlaying) MaterialTheme.colorScheme.onPrimary
            else MaterialTheme.colorScheme.onPrimaryContainer,
        animationSpec = if (reduceMotion) tween(1) else M3ExpressiveMotion.colorSpec(240),
        label = "m3_play_fg",
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Shuffle toggle
        val shuffleBg by animateColorAsState(
            targetValue =
                if (shuffleEnabled) MaterialTheme.colorScheme.secondaryContainer
                else MaterialTheme.colorScheme.surfaceContainerHigh,
            animationSpec = if (reduceMotion) tween(1) else M3ExpressiveMotion.colorSpec(220),
            label = "m3_shuffle_bg",
        )
        val shuffleFg by animateColorAsState(
            targetValue =
                if (shuffleEnabled) MaterialTheme.colorScheme.onSecondaryContainer
                else MaterialTheme.colorScheme.onSurfaceVariant,
            animationSpec = if (reduceMotion) tween(1) else M3ExpressiveMotion.colorSpec(220),
            label = "m3_shuffle_fg",
        )
        M3TonalCircleButton(
            onClick = {
                M3Haptics.toggle(view, !shuffleEnabled)
                onToggleShuffle()
            },
            containerColor = shuffleBg,
            contentColor = shuffleFg,
            size = 48.dp,
            corner = if (shuffleEnabled) 16.dp else 24.dp,
            haptic = false,
            modifier = Modifier.testTag("now_playing_shuffle"),
        ) {
            AuxioThemedIcon(
                icon = AuxioIcon.Shuffle,
                contentDescription = stringResource(R.string.lbl_shuffle),
                tint = shuffleFg,
                modifier = Modifier.size(20.dp),
            )
        }

        // Previous
        M3TonalCircleButton(
            onClick = onPrevious,
            containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.72f),
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
            size = 56.dp,
            corner = 20.dp,
            modifier = Modifier.testTag("now_playing_prev"),
        ) {
            AuxioThemedIcon(
                icon = AuxioIcon.SkipPrevious,
                contentDescription = stringResource(R.string.cd_previous),
                modifier = Modifier.size(26.dp),
            )
        }

        // Hero morphing Play/Pause pill/squircle
        Surface(
            modifier =
                Modifier
                    .m3ExpressivePressScale(playInteraction, pressedScale = 0.90f)
                    .size(width = playWidth, height = 74.dp)
                    .clip(RoundedCornerShape(playCorner))
                    .clickable(
                        interactionSource = playInteraction,
                        indication = null,
                        role = Role.Button,
                        onClick = {
                            M3Haptics.toggle(view, !isPlaying)
                            onTogglePlay()
                        },
                    )
                    .testTag("now_playing_play_pause"),
            shape = RoundedCornerShape(playCorner),
            color = playBg,
            contentColor = playFg,
            tonalElevation = 4.dp,
            shadowElevation = if (isPlaying) 6.dp else 2.dp,
        ) {
            Box(contentAlignment = Alignment.Center) {
                M3ExpressiveToggleIconSwap(
                    checked = isPlaying,
                    checkedContent = {
                        AuxioThemedIcon(
                            icon = AuxioIcon.Pause,
                            contentDescription = stringResource(R.string.cd_pause),
                            tint = playFg,
                            modifier = Modifier.size(34.dp),
                        )
                    },
                    uncheckedContent = {
                        AuxioThemedIcon(
                            icon = AuxioIcon.Play,
                            contentDescription = stringResource(R.string.lbl_play),
                            tint = playFg,
                            modifier = Modifier.size(34.dp),
                        )
                    },
                )
            }
        }

        // Next
        M3TonalCircleButton(
            onClick = onNext,
            containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.72f),
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
            size = 56.dp,
            corner = 20.dp,
            modifier = Modifier.testTag("now_playing_next"),
        ) {
            AuxioThemedIcon(
                icon = AuxioIcon.SkipNext,
                contentDescription = stringResource(R.string.cd_next),
                modifier = Modifier.size(26.dp),
            )
        }

        // Repeat toggle
        val repeatActive = repeatMode != RepeatModeState.OFF
        val repeatBg by animateColorAsState(
            targetValue =
                if (repeatActive) MaterialTheme.colorScheme.secondaryContainer
                else MaterialTheme.colorScheme.surfaceContainerHigh,
            animationSpec = if (reduceMotion) tween(1) else M3ExpressiveMotion.colorSpec(220),
            label = "m3_repeat_bg",
        )
        val repeatFg by animateColorAsState(
            targetValue =
                if (repeatActive) MaterialTheme.colorScheme.onSecondaryContainer
                else MaterialTheme.colorScheme.onSurfaceVariant,
            animationSpec = if (reduceMotion) tween(1) else M3ExpressiveMotion.colorSpec(220),
            label = "m3_repeat_fg",
        )
        M3TonalCircleButton(
            onClick = {
                M3Haptics.toggle(view, !repeatActive)
                onCycleRepeat()
            },
            containerColor = repeatBg,
            contentColor = repeatFg,
            size = 48.dp,
            corner = if (repeatActive) 16.dp else 24.dp,
            haptic = false,
            modifier = Modifier.testTag("now_playing_repeat"),
        ) {
            AuxioThemedIcon(
                icon = if (repeatMode == RepeatModeState.ONE) AuxioIcon.RepeatOne else AuxioIcon.Repeat,
                contentDescription = stringResource(R.string.lbl_repeat),
                tint = repeatFg,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
private fun M3TonalCircleButton(
    onClick: () -> Unit,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
    corner: Dp = 24.dp,
    haptic: Boolean = true,
    content: @Composable () -> Unit,
) {
    val view = LocalView.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val morphCorner by rememberM3MorphCorner(if (pressed) 13.dp else corner, "m3_tonal_btn_corner")

    Surface(
        modifier =
            modifier
                .m3ExpressivePressScale(interactionSource, pressedScale = 0.89f)
                .size(size.coerceAtLeast(48.dp))
                .clip(RoundedCornerShape(morphCorner))
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    role = Role.Button,
                    onClick = {
                        if (haptic) M3Haptics.tap(view)
                        onClick()
                    },
                ),
        shape = RoundedCornerShape(morphCorner),
        color = containerColor,
        contentColor = contentColor,
    ) {
        Box(contentAlignment = Alignment.Center) {
            content()
        }
    }
}
