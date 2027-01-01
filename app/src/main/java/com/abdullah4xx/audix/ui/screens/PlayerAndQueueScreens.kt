package com.abdullah4xx.audix.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilledTonalIconToggleButton
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.abdullah4xx.audix.R
import com.abdullah4xx.audix.data.AuxioSettings
import com.abdullah4xx.audix.data.PlaybackState
import com.abdullah4xx.audix.data.RepeatModeState
import com.abdullah4xx.audix.data.Song
import com.abdullah4xx.audix.data.formatDuration
import com.abdullah4xx.audix.ui.ActiveSheet
import com.abdullah4xx.audix.ui.AuxioViewModel
import com.abdullah4xx.audix.ui.components.AuxioTopBar
import com.abdullah4xx.audix.ui.components.ChalkMiniEqualizer
import com.abdullah4xx.audix.ui.components.ChalkVinylStage
import com.abdullah4xx.audix.ui.components.ChalkWaveformRibbon
import com.abdullah4xx.audix.ui.components.DialogButtons
import com.abdullah4xx.audix.ui.components.InkCoverArt
import com.abdullah4xx.audix.ui.components.InkDialogShell
import com.abdullah4xx.audix.ui.components.InkStateMessage
import com.abdullah4xx.audix.ui.theme.AdaptiveBadge as InkletBadge
import com.abdullah4xx.audix.ui.theme.AdaptiveCard as InkletCard
import com.abdullah4xx.audix.ui.theme.AdaptiveIconButton as InkletIconButton
import com.abdullah4xx.audix.ui.theme.AdaptiveTextField
import com.abdullah4xx.audix.ui.theme.AppVisualStyle
import com.abdullah4xx.audix.ui.theme.AuxioIcon
import com.abdullah4xx.audix.ui.theme.AuxioRadius
import com.abdullah4xx.audix.ui.theme.AuxioSpace
import com.abdullah4xx.audix.ui.theme.AuxioThemedIcon
import com.abdullah4xx.audix.ui.theme.BlurAmbientBackdrop
import com.abdullah4xx.audix.ui.theme.LiquidGlassBackdropCanvas
import com.abdullah4xx.audix.ui.theme.LiquidGlassHaptics
import com.abdullah4xx.audix.ui.theme.LiquidGlassPreset
import com.abdullah4xx.audix.ui.theme.LocalAppVisualStyle
import com.abdullah4xx.audix.ui.theme.LocalBlurAmbientState
import com.abdullah4xx.audix.ui.theme.LocalBlurHazeState
import com.abdullah4xx.audix.ui.theme.LocalLiquidState
import com.abdullah4xx.audix.ui.theme.liquidGlass
import com.abdullah4xx.audix.ui.theme.liquidTouchPointTracker
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import dev.ggoggam.inklet.material3.InkletVariant
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import kotlin.math.roundToInt

@Composable
fun NowPlayingScreen(
    playbackState: PlaybackState,
    settings: AuxioSettings,
    favoriteIds: Set<Long>,
    sleepTimerRemainingSec: Long,
    viewModel: AuxioViewModel,
    onClose: () -> Unit,
    onOpenQueue: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onClose)
    val song = playbackState.currentSong
    val style = LocalAppVisualStyle.current
    val isM3 = style == AppVisualStyle.MATERIAL3
    val isLiquid = style == AppVisualStyle.LIQUID_GLASS
    val isBlur = false
    val playerLiquidState = if (isLiquid) rememberLayerBackdrop() else null

    if (isM3 && song != null) {
        M3NowPlayingScreen(
            song = song,
            playbackState = playbackState,
            roundCovers = settings.roundCovers,
            favoriteIds = favoriteIds,
            sleepTimerRemainingSec = sleepTimerRemainingSec,
            viewModel = viewModel,
            onClose = onClose,
            onOpenQueue = onOpenQueue,
            modifier = modifier,
        )
        return
    }

    if (isBlur && song != null) {
        BlurNowPlayingScreen(
            song = song,
            playbackState = playbackState,
            favoriteIds = favoriteIds,
            sleepTimerRemainingSec = sleepTimerRemainingSec,
            viewModel = viewModel,
            onClose = onClose,
            onOpenQueue = onOpenQueue,
            modifier = modifier,
        )
        return
    }

    if (isLiquid && song != null && playerLiquidState != null) {
        CompositionLocalProvider(LocalLiquidState provides playerLiquidState) {
            AppleLiquidNowPlayingScreen(
                song = song,
                playbackState = playbackState,
                favoriteIds = favoriteIds,
                sleepTimerRemainingSec = sleepTimerRemainingSec,
                viewModel = viewModel,
                liquidState = playerLiquidState,
                onClose = onClose,
                onOpenQueue = onOpenQueue,
                modifier = modifier,
            )
        }
        return
    }

    CompositionLocalProvider(LocalLiquidState provides (playerLiquidState ?: LocalLiquidState.current)) {
    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
    ) {
        androidx.compose.foundation.layout.Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.fillMaxSize().navigationBarsPadding(),
        ) {
            AuxioTopBar(
                title = stringResource(R.string.lbl_playback),
                showBack = true,
                borderlessInkletBack = !isM3 && !isLiquid && !isBlur,
                onBack = onClose,
                actions = {
                    if (song != null) {
                        InkletIconButton(
                            onClick = { viewModel.openSheet(ActiveSheet.SongDetail(song)) },
                            variant = InkletVariant.Outline,
                            modifier = Modifier.testTag("now_playing_info"),
                        ) {
                            AuxioThemedIcon(
                                icon = AuxioIcon.Info,
                                contentDescription = stringResource(R.string.lbl_details),
                            )
                        }
                    }
                    InkletIconButton(
                        onClick = onOpenQueue,
                        variant = InkletVariant.Outline,
                        modifier = Modifier.testTag("now_playing_queue_button"),
                    ) {
                        AuxioThemedIcon(
                            icon = AuxioIcon.QueueMusic,
                            contentDescription = stringResource(R.string.lbl_queue),
                        )
                    }
                },
            )

            if (song == null) {
                InkStateMessage(
                    title = stringResource(R.string.empty_queue_title),
                    description = stringResource(R.string.empty_queue_desc),
                    actionLabel = stringResource(R.string.lbl_cancel),
                    onAction = onClose,
                    modifier = Modifier.weight(1f),
                )
            } else if (!isM3) {
                EditorialInkletNowPlayingBody(
                    song = song,
                    playbackState = playbackState,
                    favoriteIds = favoriteIds,
                    sleepTimerRemainingSec = sleepTimerRemainingSec,
                    viewModel = viewModel,
                    onClose = onClose,
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                )
            } else {
                var isSeeking by remember { mutableStateOf(false) }
                var seekPosition by remember { mutableFloatStateOf(0f) }
                val durationMs = playbackState.durationMs.coerceAtLeast(1L)
                val sliderValue =
                    if (isSeeking) {
                        seekPosition
                    } else {
                        (playbackState.positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
                    }

                val contentReveal = remember { Animatable(0f) }
                LaunchedEffect(song.id) {
                    contentReveal.snapTo(0f)
                    contentReveal.animateTo(1f, tween(420, easing = FastOutSlowInEasing))
                }
                val bgInk = MaterialTheme.colorScheme.outlineVariant

                val ambientTop = MaterialTheme.colorScheme.primaryContainer
                val ambientBottom = MaterialTheme.colorScheme.tertiaryContainer
                androidx.compose.foundation.layout.Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    // Soft feathered radial aurora glow fading smoothly into background (zero hard edges)
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawRect(
                                brush =
                                    Brush.radialGradient(
                                        colors =
                                            listOf(
                                                ambientTop.copy(alpha = 0.28f),
                                                ambientBottom.copy(alpha = 0.08f),
                                                Color.Transparent,
                                            ),
                                        center = Offset(size.width * 0.5f, size.height * 0.26f),
                                        radius = size.width * 0.92f,
                                    ),
                            )
                        }

                    Column(
                        modifier =
                            Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(horizontal = AuxioSpace.lg, vertical = AuxioSpace.sm),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(AuxioSpace.lg),
                    ) {
                        ChalkVinylStage(
                            isPlaying = playbackState.isPlaying,
                            seed = song.id.hashCode(),
                            progress = sliderValue,
                            modifier =
                                Modifier
                                    .widthIn(max = 310.dp)
                                    .fillMaxWidth(0.84f)
                                    .aspectRatio(1f),
                        ) {
                            InkCoverArt(
                                uri = song.albumArtUri,
                                contentDescription = song.album,
                                seed = song.id.hashCode(),
                                round = true,
                                modifier = Modifier.fillMaxSize(),
                                cornerRadius = AuxioRadius.lg,
                            )
                        }

                        Column(
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .graphicsLayer {
                                        alpha = contentReveal.value
                                        translationY = (1f - contentReveal.value) * 18.dp.toPx()
                                    },
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(AuxioSpace.xs),
                        ) {
                            Text(
                                text = song.title,
                                style =
                                    if (isM3) MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.SemiBold)
                                    else MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onBackground,
                                textAlign = TextAlign.Center,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = song.artist,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }

                        // Unified interactive waveform / chalk wave + time seek bar
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                ChalkWaveformRibbon(
                                    progress = sliderValue,
                                    isPlaying = playbackState.isPlaying,
                                    seed = song.id.hashCode(),
                                    onSeek = { value ->
                                        isSeeking = true
                                        seekPosition = value
                                    },
                                    onSeekFinished = {
                                        viewModel.seekTo((seekPosition * durationMs).toLong())
                                        isSeeking = false
                                    },
                                    modifier = Modifier.fillMaxWidth().testTag("now_playing_slider"),
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = AuxioSpace.sm),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(
                                        text =
                                            formatDuration(
                                                if (isSeeking) (seekPosition * durationMs).toLong()
                                                else playbackState.positionMs,
                                            ),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Text(
                                        text = formatDuration(playbackState.durationMs),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }

                    // Primary transport controls
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        FilledTonalIconToggleButton(
                                checked = playbackState.shuffleEnabled,
                                onCheckedChange = { viewModel.toggleShuffle() },
                                colors =
                                    IconButtonDefaults.filledTonalIconToggleButtonColors(
                                        containerColor = Color.Transparent,
                                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        checkedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                                        checkedContentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                    ),
                                modifier = Modifier.size(48.dp).testTag("now_playing_shuffle"),
                            ) {
                                AuxioThemedIcon(
                                    icon = AuxioIcon.Shuffle,
                                    contentDescription = stringResource(R.string.lbl_shuffle),
                                )
                            }

                        val playCorner by
                            animateDpAsState(
                                targetValue = if (playbackState.isPlaying) 22.dp else 36.dp,
                                animationSpec = spring(dampingRatio = 0.62f, stiffness = Spring.StiffnessMediumLow),
                                label = "m3_play_corner",
                            )
                        val playWidth by
                            animateDpAsState(
                                targetValue = if (playbackState.isPlaying) 90.dp else 70.dp,
                                animationSpec = spring(dampingRatio = 0.64f, stiffness = Spring.StiffnessMediumLow),
                                label = "m3_play_width",
                            )

                        FilledTonalIconButton(
                                onClick = { viewModel.skipToPrevious() },
                                shape = CircleShape,
                                modifier = Modifier.size(56.dp).testTag("now_playing_prev"),
                            ) {
                                AuxioThemedIcon(
                                    icon = AuxioIcon.SkipPrevious,
                                    contentDescription = stringResource(R.string.cd_previous),
                                    modifier = Modifier.size(28.dp),
                                )
                            }

                            FilledIconButton(
                                onClick = { viewModel.togglePlayPause() },
                                shape = RoundedCornerShape(playCorner),
                                modifier = Modifier.size(width = playWidth, height = 70.dp).testTag("now_playing_play_pause"),
                            ) {
                                AuxioThemedIcon(
                                    icon =
                                        if (playbackState.isPlaying) AuxioIcon.Pause
                                        else AuxioIcon.Play,
                                    contentDescription =
                                        stringResource(
                                            if (playbackState.isPlaying) R.string.cd_pause
                                            else R.string.lbl_play,
                                        ),
                                    modifier = Modifier.size(34.dp),
                                )
                            }

                            FilledTonalIconButton(
                                onClick = { viewModel.skipToNext() },
                                shape = CircleShape,
                                modifier = Modifier.size(56.dp).testTag("now_playing_next"),
                            ) {
                                AuxioThemedIcon(
                                    icon = AuxioIcon.SkipNext,
                                    contentDescription = stringResource(R.string.cd_next),
                                    modifier = Modifier.size(28.dp),
                                )
                            }

                        FilledTonalIconToggleButton(
                                checked = playbackState.repeatMode != RepeatModeState.OFF,
                                onCheckedChange = { viewModel.cycleRepeatMode() },
                                colors =
                                    IconButtonDefaults.filledTonalIconToggleButtonColors(
                                        containerColor = Color.Transparent,
                                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        checkedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                                        checkedContentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                    ),
                                modifier = Modifier.size(48.dp).testTag("now_playing_repeat"),
                            ) {
                                AuxioThemedIcon(
                                    icon =
                                        if (playbackState.repeatMode == RepeatModeState.ONE) {
                                            AuxioIcon.RepeatOne
                                        } else {
                                            AuxioIcon.Repeat
                                        },
                                    contentDescription = stringResource(R.string.lbl_repeat),
                                )
                            }
                    }

                    // Secondary actions: floating Liquid Glass capsule, M3 tonal pill, or calm sketched trio
                    val isFavorite = song.id in favoriteIds
                    Surface(
                            shape = RoundedCornerShape(28.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            tonalElevation = 2.dp,
                            modifier = Modifier.padding(top = AuxioSpace.sm),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = AuxioSpace.md, vertical = AuxioSpace.xs),
                                horizontalArrangement = Arrangement.spacedBy(AuxioSpace.lg),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                FilledTonalIconToggleButton(
                                    checked = isFavorite,
                                    onCheckedChange = { viewModel.toggleFavorite(song.id) },
                                    colors =
                                        IconButtonDefaults.filledTonalIconToggleButtonColors(
                                            containerColor = Color.Transparent,
                                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                            checkedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                            checkedContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                        ),
                                    modifier = Modifier.size(48.dp).testTag("now_playing_favorite"),
                                ) {
                                    AuxioThemedIcon(
                                        icon = if (isFavorite) AuxioIcon.Favorite else AuxioIcon.FavoriteBorder,
                                        contentDescription = stringResource(R.string.lbl_favorites),
                                    )
                                }
                                FilledTonalIconToggleButton(
                                    checked = sleepTimerRemainingSec > 0L,
                                    onCheckedChange = { viewModel.openSheet(ActiveSheet.SleepTimer) },
                                    colors =
                                        IconButtonDefaults.filledTonalIconToggleButtonColors(
                                            containerColor = Color.Transparent,
                                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                            checkedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                            checkedContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                        ),
                                    modifier = Modifier.size(48.dp).testTag("now_playing_sleep_timer"),
                                ) {
                                    AuxioThemedIcon(
                                        icon = AuxioIcon.Timer,
                                        contentDescription = stringResource(R.string.lbl_sleep_timer),
                                    )
                                }
                                IconButton(
                                    onClick = { viewModel.openSheet(ActiveSheet.AddToPlaylist(listOf(song))) },
                                    modifier = Modifier.size(48.dp).testTag("now_playing_add_playlist"),
                                ) {
                                    AuxioThemedIcon(
                                        icon = AuxioIcon.PlaylistAdd,
                                        contentDescription = stringResource(R.string.lbl_playlist_add),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    if (sleepTimerRemainingSec > 0L || playbackState.playbackSpeed != 1.0f) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(AuxioSpace.sm),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            if (sleepTimerRemainingSec > 0L) {
                                InkletBadge(
                                    text =
                                        "${stringResource(R.string.lbl_sleep_timer)}: ${formatDuration(sleepTimerRemainingSec * 1000L)}",
                                    seed = 738,
                                )
                            }
                            if (playbackState.playbackSpeed != 1.0f) {
                                InkletBadge(
                                    text =
                                        String.format(
                                            java.util.Locale.getDefault(),
                                            "%.2gx",
                                            playbackState.playbackSpeed,
                                        ),
                                    seed = 739,
                                )
                            }
                        }
                    }
                }
            }
        }
        }
        }
    }
    }
}

internal fun buildQueueOccurrenceKeys(queue: List<Song>): List<String> {
    val counts = HashMap<Long, Int>(queue.size.coerceAtLeast(1))
    return queue.map { song ->
        val occ = counts.getOrDefault(song.id, 0)
        counts[song.id] = occ + 1
        "${song.id}#$occ"
    }
}

@Composable
fun QueueScreen(
    playbackState: PlaybackState,
    viewModel: AuxioViewModel,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onClose)
    val context = LocalContext.current
    val density = LocalDensity.current
    val view = LocalView.current
    val visualStyle = LocalAppVisualStyle.current
    val isLiquid = visualStyle == AppVisualStyle.LIQUID_GLASS
    val queueLiquidState = if (isLiquid) rememberLayerBackdrop() else null
    val rowStepPx = remember(density) { with(density) { 68.dp.toPx() } }
    var draggingIndex by remember { mutableIntStateOf(-1) }
    var dragOffsetY by remember { mutableFloatStateOf(0f) }
    var showSavePlaylistDialog by remember { mutableStateOf(false) }

    val queueKeys = remember(playbackState.queue) { buildQueueOccurrenceKeys(playbackState.queue) }
    val currentQueueSize by rememberUpdatedState(playbackState.queue.size)

    CompositionLocalProvider(
        LocalLiquidState provides (queueLiquidState ?: LocalLiquidState.current),
    ) {
        Surface(
            modifier = modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background,
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                if (isLiquid && queueLiquidState != null) {
                    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
                    LiquidGlassBackdropCanvas(
                        isDark = isDark,
                        phaseProvider = { 0.7f },
                        modifier =
                            Modifier
                                .fillMaxSize()
                                .layerBackdrop(queueLiquidState),
                    )
                }

                Column(modifier = Modifier.fillMaxSize().navigationBarsPadding()) {
                    AuxioTopBar(
                        title = stringResource(R.string.lbl_queue),
                        subtitle = stringResource(R.string.fmt_song_count, playbackState.queue.size),
                        showBack = true,
                        onBack = onClose,
                        actions = {
                            if (playbackState.queue.isNotEmpty()) {
                                InkletIconButton(
                                    onClick = { showSavePlaylistDialog = true },
                                    variant = InkletVariant.Outline,
                                    modifier = Modifier.testTag("queue_save_playlist_button"),
                                ) {
                                    AuxioThemedIcon(
                                        icon = AuxioIcon.PlaylistAdd,
                                        contentDescription = stringResource(R.string.lbl_save_queue_playlist),
                                    )
                                }
                                InkletIconButton(
                                    onClick = { viewModel.clearQueue() },
                                    variant = InkletVariant.Outline,
                                    modifier = Modifier.testTag("queue_clear_button"),
                                ) {
                                    AuxioThemedIcon(
                                        icon = AuxioIcon.DeleteSweep,
                                        contentDescription = stringResource(R.string.lbl_clear_queue),
                                    )
                                }
                            }
                        },
                    )

                    if (playbackState.queue.isEmpty()) {
                        InkStateMessage(
                            title = stringResource(R.string.empty_queue_title),
                            description = stringResource(R.string.empty_queue_desc),
                            modifier = Modifier.weight(1f),
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier.weight(1f).fillMaxWidth(),
                            contentPadding = PaddingValues(AuxioSpace.md),
                            verticalArrangement = Arrangement.spacedBy(AuxioSpace.sm),
                        ) {
                            itemsIndexed(
                                items = playbackState.queue,
                                key = { index, song -> queueKeys.getOrElse(index) { "${song.id}_$index" } },
                                contentType = { _, _ -> "queue_row" },
                            ) { index, song ->
                                val itemKey = queueKeys.getOrElse(index) { "${song.id}_$index" }
                                val latestIndex by rememberUpdatedState(index)
                                val isCurrent = index == playbackState.currentIndex
                                val isDragging = index == draggingIndex
                                val offsetY = if (isDragging) dragOffsetY.roundToInt() else 0
                                val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
                                var focalPoint by remember { mutableStateOf(Offset(0.5f, 0.5f)) }

                                val rowModifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .animateItem()
                                        .zIndex(if (isDragging) 2f else 0f)
                                        .offset { IntOffset(0, offsetY) }
                                        .then(
                                            if (isLiquid) {
                                                Modifier
                                                    .liquidTouchPointTracker { focalPoint = it }
                                                    .graphicsLayer {
                                                        if (isDragging) {
                                                            scaleX = 1.025f
                                                            scaleY = 1.025f
                                                            rotationZ = 1.2f
                                                        }
                                                    }
                                            } else {
                                                Modifier.graphicsLayer {
                                                    if (isDragging) {
                                                        scaleX = 1.02f
                                                        scaleY = 1.02f
                                                    }
                                                }
                                            },
                                        )
                                        .clip(RoundedCornerShape(if (isLiquid) 20.dp else AuxioRadius.md))
                                        .clickable {
                                            if (isLiquid) LiquidGlassHaptics.tap(view)
                                            viewModel.skipToQueueIndex(index)
                                        }
                                        .testTag("queue_item_$index")

                                val rowBody: @Composable () -> Unit = {
                                    Row(
                                        modifier =
                                            Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = AuxioSpace.sm, vertical = AuxioSpace.sm),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(AuxioSpace.sm),
                                    ) {
                                        Box(
                                            modifier =
                                                Modifier
                                                    .size(48.dp)
                                                    .pointerInput(itemKey) {
                                                        detectDragGestures(
                                                            onDragStart = {
                                                                if (isLiquid) LiquidGlassHaptics.snapThreshold(view)
                                                                draggingIndex = latestIndex
                                                                dragOffsetY = 0f
                                                            },
                                                            onDragEnd = {
                                                                if (isLiquid) LiquidGlassHaptics.tap(view)
                                                                draggingIndex = -1
                                                                dragOffsetY = 0f
                                                            },
                                                            onDragCancel = {
                                                                draggingIndex = -1
                                                                dragOffsetY = 0f
                                                            },
                                                            onDrag = { change, dragAmount ->
                                                                change.consume()
                                                                dragOffsetY += dragAmount.y
                                                                val steps = (dragOffsetY / rowStepPx).toInt()
                                                                if (steps != 0) {
                                                                    val from = draggingIndex
                                                                    val lastIdx = (currentQueueSize - 1).coerceAtLeast(0)
                                                                    val to = (from + steps).coerceIn(0, lastIdx)
                                                                    if (from != to && from in 0..lastIdx) {
                                                                        if (isLiquid) LiquidGlassHaptics.tick(view)
                                                                        viewModel.moveQueueItem(from, to)
                                                                        draggingIndex = to
                                                                        dragOffsetY -= steps * rowStepPx
                                                                    }
                                                                }
                                                            },
                                                        )
                                                    },
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            AuxioThemedIcon(
                                                icon = AuxioIcon.DragHandle,
                                                contentDescription = stringResource(R.string.cd_drag_reorder),
                                                tint =
                                                    if (isDragging) MaterialTheme.colorScheme.primary
                                                    else MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = song.title,
                                                style = MaterialTheme.typography.titleSmall,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            Text(
                                                text = "${song.artist} • ${formatDuration(song.durationMs)}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                        if (isCurrent) {
                                            ChalkMiniEqualizer(isPlaying = playbackState.isPlaying)
                                            InkletBadge(
                                                text = stringResource(R.string.lbl_now_playing_short),
                                                color = MaterialTheme.colorScheme.primary,
                                                scribble = false,
                                                seed = 755,
                                            )
                                        }
                                        InkletIconButton(
                                            onClick = {
                                                if (isLiquid) LiquidGlassHaptics.tap(view)
                                                viewModel.removeQueueItem(index)
                                            },
                                            variant = InkletVariant.Outline,
                                            modifier = Modifier.testTag("queue_remove_$index"),
                                        ) {
                                            AuxioThemedIcon(
                                                icon = AuxioIcon.Close,
                                                contentDescription = stringResource(R.string.lbl_delete),
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                    }
                                }

                                if (isLiquid) {
                                    val cardShape = RoundedCornerShape(20.dp)
                                    val activeTint =
                                        when {
                                            isDragging ->
                                                if (isDark) Color.White.copy(alpha = 0.24f)
                                                else Color.White.copy(alpha = 0.28f)
                                            isCurrent ->
                                                if (isDark) Color.White.copy(alpha = 0.16f)
                                                else Color.Black.copy(alpha = 0.09f)
                                            else -> null
                                        }
                                    Box(
                                        modifier =
                                            rowModifier.liquidGlass(
                                                shape = cardShape,
                                                preset = if (isDragging) LiquidGlassPreset.BAR else LiquidGlassPreset.CARD,
                                                tintOverride = activeTint,
                                                pressProgress = { if (isDragging) 0.9f else 0f },
                                                focalPoint = { focalPoint },
                                            ),
                                    ) {
                                        rowBody()
                                    }
                                } else {
                                    InkletCard(
                                        modifier = rowModifier,
                                        containerColor =
                                            if (isCurrent) MaterialTheme.colorScheme.secondaryContainer
                                            else MaterialTheme.colorScheme.surface,
                                        ink =
                                            if (isCurrent || isDragging) MaterialTheme.colorScheme.primary
                                            else MaterialTheme.colorScheme.outlineVariant,
                                        cornerRadius = AuxioRadius.md,
                                        seed = song.id.hashCode() + index,
                                    ) {
                                        rowBody()
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (showSavePlaylistDialog) {
                val defaultQueueName =
                    stringResource(
                        R.string.fmt_queue_default_name,
                        playbackState.queue.size,
                    )
                val savedMsg = stringResource(R.string.msg_queue_saved_playlist)
                var playlistName by remember { mutableStateOf(defaultQueueName) }
                InkDialogShell(
                    title = stringResource(R.string.lbl_save_queue_playlist),
                    onDismiss = { showSavePlaylistDialog = false },
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(AuxioSpace.md)) {
                        AdaptiveTextField(
                            value = playlistName,
                            onValueChange = { playlistName = it },
                            label = { Text(stringResource(R.string.lbl_name)) },
                            singleLine = true,
                            cornerRadius = AuxioRadius.md,
                            modifier = Modifier.fillMaxWidth().testTag("queue_playlist_name_input"),
                            seed = 7701,
                        )
                        DialogButtons(
                            cancelLabel = stringResource(R.string.lbl_cancel),
                            confirmLabel = stringResource(R.string.lbl_save),
                            onCancel = { showSavePlaylistDialog = false },
                            confirmEnabled = playlistName.isNotBlank(),
                            onConfirm = {
                                val songsCopy = playbackState.queue.toList()
                                if (songsCopy.isNotEmpty()) {
                                    viewModel.createPlaylist(playlistName.trim(), songsCopy)
                                    Toast.makeText(context, savedMsg, Toast.LENGTH_SHORT).show()
                                }
                                showSavePlaylistDialog = false
                            },
                        )
                    }
                }
            }
        }
    }
}
