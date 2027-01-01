package com.abdullah4xx.audix.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.abdullah4xx.audix.R
import com.abdullah4xx.audix.data.AudioDownloadManager
import com.abdullah4xx.audix.data.AudioDownloadTask
import com.abdullah4xx.audix.data.AudioLinkFormat
import com.abdullah4xx.audix.data.AudioLinkQuality
import com.abdullah4xx.audix.data.DownloadNetworkMode
import com.abdullah4xx.audix.data.DownloadSettings
import com.abdullah4xx.audix.data.DownloadTaskStatus
import com.abdullah4xx.audix.ui.components.AuxioTopBar
import com.abdullah4xx.audix.ui.components.DialogButtons
import com.abdullah4xx.audix.ui.components.InkDialogShell
import com.abdullah4xx.audix.ui.components.InkStateMessage
import com.abdullah4xx.audix.ui.components.creativeItemEntrance
import com.abdullah4xx.audix.ui.theme.AdaptiveButton
import com.abdullah4xx.audix.ui.theme.AdaptiveCard
import com.abdullah4xx.audix.ui.theme.AdaptiveDivider
import com.abdullah4xx.audix.ui.theme.AdaptiveFilterChip
import com.abdullah4xx.audix.ui.theme.AdaptiveIconButton
import com.abdullah4xx.audix.ui.theme.AdaptiveRadioButton
import com.abdullah4xx.audix.ui.theme.AppVisualStyle
import com.abdullah4xx.audix.ui.theme.AuxioButtonInkScope
import com.abdullah4xx.audix.ui.theme.AuxioIcon
import com.abdullah4xx.audix.ui.theme.AuxioRadius
import com.abdullah4xx.audix.ui.theme.AuxioSpace
import com.abdullah4xx.audix.ui.theme.AuxioThemedIcon
import com.abdullah4xx.audix.ui.theme.BlurFloatingTopBarScaffold
import com.abdullah4xx.audix.ui.theme.LocalAppReduceMotion
import com.abdullah4xx.audix.ui.theme.LocalAppVisualStyle
import com.abdullah4xx.audix.ui.theme.LocalLiquidDarkProgress
import dev.ggoggam.inklet.material3.InkletVariant
import kotlin.math.PI
import kotlin.math.sin

@Composable
internal fun DownloadsSettingsPage(
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val tasks by AudioDownloadManager.tasks.collectAsStateWithLifecycle()
    val dlSettings by AudioDownloadManager.settings.collectAsStateWithLifecycle()
    var showSettingsDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        AudioDownloadManager.ensureLoaded(context)
    }

    val hasFinished = tasks.any { it.status == DownloadTaskStatus.DONE || it.status == DownloadTaskStatus.CANCELLED }

    val networkLabel =
        when (dlSettings.networkMode) {
            DownloadNetworkMode.WIFI_ONLY -> stringResource(R.string.dl_net_wifi_only)
            DownloadNetworkMode.WIFI_AND_DATA -> stringResource(R.string.dl_net_wifi_and_data)
            DownloadNetworkMode.DATA_ONLY -> stringResource(R.string.dl_net_data_only)
        }

    BlurFloatingTopBarScaffold(
        topBar = { haze ->
            AuxioTopBar(
                title = stringResource(R.string.dl_page_title),
                showBack = true,
                blurHazeStateOverride = haze,
                onBack = onBack,
                actions = {
                    AdaptiveIconButton(
                        onClick = { showSettingsDialog = true },
                        variant = InkletVariant.Outline,
                        modifier = Modifier.testTag("downloads_settings_button"),
                    ) {
                        AuxioThemedIcon(
                            icon = AuxioIcon.Settings,
                            contentDescription = stringResource(R.string.dl_settings_title),
                        )
                    }
                },
            )
        },
    ) { topPad ->
        val visualStyle = LocalAppVisualStyle.current
        val bottomPad = if (visualStyle == AppVisualStyle.LIQUID_GLASS) 128.dp else AuxioSpace.lg

        LazyColumn(
            modifier = Modifier.fillMaxSize().testTag("downloads_settings_list"),
            contentPadding = PaddingValues(
                start = AuxioSpace.lg,
                end = AuxioSpace.lg,
                top = AuxioSpace.md + topPad,
                bottom = bottomPad,
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (hasFinished) {
                item(key = "dl_actions") {
                    AuxioButtonInkScope {
                        AdaptiveButton(
                            onClick = { AudioDownloadManager.clearFinished(context) },
                            variant = InkletVariant.Outline,
                            cornerRadius = AuxioRadius.md,
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .creativeItemEntrance(1)
                                    .testTag("downloads_clear_button"),
                            seed = 6101,
                        ) {
                            Text(stringResource(R.string.dl_clear_finished), maxLines = 1)
                        }
                    }
                }
            }

            if (tasks.isEmpty()) {
                item(key = "dl_empty") {
                    InkStateMessage(
                        title = stringResource(R.string.dl_empty_title),
                        description = stringResource(R.string.dl_empty_desc),
                        isDownloads = true,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 44.dp),
                    )
                }
            } else {
                itemsIndexed(tasks, key = { _, t -> t.id }) { idx, task ->
                    DownloadTaskCard(
                        task = task,
                        onPause = { AudioDownloadManager.pause(context, task.id) },
                        onResume = { AudioDownloadManager.resume(context, task.id) },
                        onCancel = { AudioDownloadManager.cancel(task.id) },
                        onRemove = { AudioDownloadManager.remove(context, task.id) },
                        modifier = Modifier.animateItem().creativeItemEntrance(idx + 2),
                    )
                }
            }
        }
    }

    if (showSettingsDialog) {
        DownloadSettingsDialog(
            settings = dlSettings,
            onUpdate = { transform -> AudioDownloadManager.updateSettings(context, transform) },
            onDismiss = { showSettingsDialog = false },
        )
    }
}

@Composable
private fun DownloadSettingsDialog(
    settings: DownloadSettings,
    onUpdate: ((DownloadSettings) -> DownloadSettings) -> Unit,
    onDismiss: () -> Unit,
) {
    InkDialogShell(
        title = stringResource(R.string.dl_settings_title),
        onDismiss = onDismiss,
    ) {
        Text(
            text = stringResource(R.string.dl_settings_network_title),
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Column(
            modifier = Modifier.fillMaxWidth().selectableGroup(),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            val options =
                listOf(
                    DownloadNetworkMode.WIFI_AND_DATA to stringResource(R.string.dl_net_wifi_and_data),
                    DownloadNetworkMode.WIFI_ONLY to stringResource(R.string.dl_net_wifi_only),
                    DownloadNetworkMode.DATA_ONLY to stringResource(R.string.dl_net_data_only),
                )
            options.forEach { (mode, label) ->
                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(AuxioRadius.sm))
                            .clickable { onUpdate { it.copy(networkMode = mode) } }
                            .padding(horizontal = 6.dp)
                            .testTag("dl_net_${mode.name.lowercase()}"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    AdaptiveRadioButton(
                        selected = settings.networkMode == mode,
                        onClick = { onUpdate { it.copy(networkMode = mode) } },
                    )
                    Text(
                        text = label,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        AdaptiveDivider(color = MaterialTheme.colorScheme.outlineVariant)

        Text(
            text = stringResource(R.string.dl_settings_concurrent_title),
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = stringResource(R.string.dl_settings_concurrent_desc),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            (AudioDownloadManager.MIN_CONCURRENT..AudioDownloadManager.MAX_CONCURRENT).forEach { count ->
                AdaptiveFilterChip(
                    selected = settings.maxConcurrent == count,
                    onClick = { onUpdate { it.copy(maxConcurrent = count) } },
                    label = { Text(count.toString(), maxLines = 1) },
                    cornerRadius = AuxioRadius.md,
                    modifier = Modifier.weight(1f).testTag("dl_conc_$count"),
                    seed = 6500 + count,
                )
            }
        }

        DialogButtons(
            cancelLabel = stringResource(R.string.lbl_done),
            onCancel = onDismiss,
        )
    }
}

/**
 * The downloader reports its failures as raw English text from yt-dlp. Show the
 * reason in the app's language instead; the original message stays on the task.
 */
@Composable
private fun downloadErrorText(raw: String): String {
    val text = raw.lowercase()
    return when {
        text.isBlank() -> stringResource(R.string.dl_status_failed)
        text.contains("unable to resolve host") ||
            text.contains("no address associated") ||
            text.contains("network is unreachable") ||
            text.contains("timed out") ||
            text.contains("connection") -> stringResource(R.string.dl_error_network)
        text.contains("unsupported url") ||
            text.contains("no video") ||
            text.contains("invalid url") -> stringResource(R.string.dl_error_unsupported)
        text.contains("sign in") ||
            text.contains("not a bot") ||
            text.contains("confirm you") -> stringResource(R.string.dl_error_blocked)
        text.contains("no space") ||
            text.contains("enospc") -> stringResource(R.string.dl_error_storage)
        text.contains("private") ||
            text.contains("unavailable") ||
            text.contains("removed") -> stringResource(R.string.dl_error_unavailable)
        else -> stringResource(R.string.dl_status_failed)
    }
}

@Composable
private fun DownloadTaskCard(
    task: AudioDownloadTask,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onCancel: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val visualStyle = LocalAppVisualStyle.current
    val reduceMotion = LocalAppReduceMotion.current
    val pulsePhase =
        if (task.isRunningProcess && !reduceMotion) {
            val inf = rememberInfiniteTransition(label = "dl_active_pulse")
            inf.animateFloat(
                initialValue = 0f,
                targetValue = (2f * PI).toFloat(),
                animationSpec = infiniteRepeatable(tween(1400, easing = LinearEasing), RepeatMode.Restart),
                label = "dl_pulse_phase",
            ).value
        } else {
            0f
        }
    val smoothProgress by
        animateFloatAsState(
            targetValue = (task.progress / 100f).coerceIn(0f, 1f),
            animationSpec = tween(if (reduceMotion) 1 else 260),
            label = "dl_progress",
        )
    val pctInt = task.progress.toInt().coerceIn(0, 100)
    val statusText =
        when (task.status) {
            DownloadTaskStatus.QUEUED -> stringResource(R.string.dl_status_queued)
            DownloadTaskStatus.WAITING_NETWORK -> stringResource(R.string.dl_status_waiting_network)
            DownloadTaskStatus.INITIALIZING -> stringResource(R.string.share_link_init_engine)
            DownloadTaskStatus.DOWNLOADING -> {
                if (task.etaSeconds > 0L) "$pctInt% · ${task.etaSeconds}s" else "$pctInt%"
            }
            DownloadTaskStatus.CONVERTING -> stringResource(R.string.share_link_converting)
            DownloadTaskStatus.SAVING -> stringResource(R.string.share_link_saving)
            DownloadTaskStatus.PAUSED -> stringResource(R.string.dl_status_paused)
            DownloadTaskStatus.DONE -> stringResource(R.string.dl_status_done)
            DownloadTaskStatus.CANCELLED -> stringResource(R.string.share_link_download_cancelled)
            DownloadTaskStatus.FAILED -> downloadErrorText(task.errorMessage)
        }

    val effectiveTotal = task.effectiveTotalBytes
    val dlSizeStr = AudioDownloadManager.formatBytesMb(task.downloadedBytes)
    val totalSizeStr = AudioDownloadManager.formatBytesMb(effectiveTotal)
    val sizeProgressText =
        when {
            task.status == DownloadTaskStatus.DONE -> {
                totalSizeStr.ifBlank { dlSizeStr }.ifBlank { stringResource(R.string.dl_status_done) }
            }
            dlSizeStr.isNotEmpty() && totalSizeStr.isNotEmpty() -> "$dlSizeStr / $totalSizeStr"
            dlSizeStr.isNotEmpty() -> dlSizeStr
            totalSizeStr.isNotEmpty() -> "~$totalSizeStr"
            else -> ""
        }

    val metaLine =
        listOf(task.format.label, task.quality.key.uppercase())
            .filter { it.isNotBlank() }
            .joinToString(" · ")

    val showProgressBar =
        task.isActive || task.status == DownloadTaskStatus.PAUSED ||
            ((task.status == DownloadTaskStatus.CANCELLED || task.status == DownloadTaskStatus.FAILED) &&
                (task.progress > 0f || task.downloadedBytes > 0L))

    AdaptiveCard(
        modifier = modifier.fillMaxWidth().testTag("dl_task_${task.id}"),
        containerColor = MaterialTheme.colorScheme.surface,
        ink = MaterialTheme.colorScheme.outlineVariant,
        cornerRadius = 20.dp,
        seed = (task.id.hashCode() and 0x7FFF) % 5000 + 6200,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (task.isRunningProcess) {
                    val pulseScale = if (reduceMotion) 1f else 0.85f + 0.35f * ((sin(pulsePhase) + 1f) * 0.5f)
                    Box(
                        modifier =
                            Modifier
                                .size(9.dp)
                                .graphicsLayer {
                                    scaleX = pulseScale
                                    scaleY = pulseScale
                                }
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary),
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = task.title,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = metaLine,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                    )
                }
                Text(
                    text = statusText,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color =
                        when (task.status) {
                            DownloadTaskStatus.FAILED -> MaterialTheme.colorScheme.error
                            DownloadTaskStatus.DONE -> MaterialTheme.colorScheme.primary
                            DownloadTaskStatus.PAUSED,
                            DownloadTaskStatus.WAITING_NETWORK,
                            -> MaterialTheme.colorScheme.secondary
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        },
                    maxLines = 1,
                )
            }

            if (sizeProgressText.isNotEmpty() || showProgressBar) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = sizeProgressText.ifEmpty { "0.0 MB" },
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Medium,
                            fontFeatureSettings = "tnum",
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.testTag("dl_size_${task.id}"),
                    )
                    Text(
                        text = "$pctInt%",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontFeatureSettings = "tnum",
                        ),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.testTag("dl_pct_${task.id}"),
                    )
                }
            }

            if (showProgressBar) {
                ThemedDownloadProgressBar(
                    progress = smoothProgress,
                    indeterminate = task.status == DownloadTaskStatus.INITIALIZING ||
                        task.status == DownloadTaskStatus.CONVERTING ||
                        task.status == DownloadTaskStatus.SAVING,
                    active = task.isRunningProcess,
                    paused = task.status == DownloadTaskStatus.PAUSED || task.status == DownloadTaskStatus.WAITING_NETWORK,
                    visualStyle = visualStyle,
                    reduceMotion = reduceMotion,
                    seed = (task.id.hashCode() and 0x7FFF),
                    modifier = Modifier.fillMaxWidth().testTag("dl_progress_${task.id}"),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                when {
                    task.isActive -> {
                        Box(
                            modifier =
                                Modifier
                                    .heightIn(min = 48.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable(onClick = onPause)
                                    .padding(horizontal = 12.dp)
                                    .testTag("dl_pause_${task.id}"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = stringResource(R.string.dl_pause),
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                        Box(
                            modifier =
                                Modifier
                                    .heightIn(min = 48.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable(onClick = onCancel)
                                    .padding(horizontal = 12.dp)
                                    .testTag("dl_cancel_${task.id}"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = stringResource(R.string.share_link_cancel_download),
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.error,
                            )
                        }
                    }
                    task.canResume -> {
                        Box(
                            modifier =
                                Modifier
                                    .heightIn(min = 48.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable(onClick = onResume)
                                    .padding(horizontal = 12.dp)
                                    .testTag("dl_resume_${task.id}"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = stringResource(R.string.dl_resume),
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                        Box(
                            modifier =
                                Modifier
                                    .heightIn(min = 48.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable(onClick = onRemove)
                                    .padding(horizontal = 12.dp)
                                    .testTag("dl_remove_${task.id}"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = stringResource(R.string.share_link_remove),
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    else -> {
                        Box(
                            modifier =
                                Modifier
                                    .heightIn(min = 48.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable(onClick = onRemove)
                                    .padding(horizontal = 12.dp)
                                    .testTag("dl_remove_${task.id}"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = stringResource(R.string.share_link_remove),
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Custom progress bar styled uniquely per theme:
 * - MATERIAL3: Expressive thick capsule with animated sinusoidal wave inside the active fill.
 * - INKLET: Hand-inked editorial double-stroke frame with chalk-wash fill & fountain nib mark.
 * - LIQUID_GLASS: Luminous frosted pill track with specular rim and flowing caustic sheen.
 */
@Composable
private fun ThemedDownloadProgressBar(
    progress: Float,
    indeterminate: Boolean,
    active: Boolean,
    paused: Boolean,
    visualStyle: AppVisualStyle,
    reduceMotion: Boolean,
    seed: Int,
    modifier: Modifier = Modifier,
) {
    val phase =
        if ((active || indeterminate) && !reduceMotion) {
            val inf = rememberInfiniteTransition(label = "themed_dl_bar")
            inf.animateFloat(
                initialValue = 0f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(tween(1500, easing = LinearEasing), RepeatMode.Restart),
                label = "themed_dl_phase",
            ).value
        } else {
            0.35f
        }

    val primary = MaterialTheme.colorScheme.primary
    val tertiary = MaterialTheme.colorScheme.tertiary
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    val outline = MaterialTheme.colorScheme.outline
    val isDark = LocalLiquidDarkProgress.current >= 0.5f
    val fillAlpha = if (paused) 0.58f else 1f
    val clamped = progress.coerceIn(0f, 1f)

    when (visualStyle) {
        AppVisualStyle.MATERIAL3 -> {
            Canvas(
                modifier = modifier.height(11.dp),
            ) {
                val w = size.width
                val h = size.height
                val r = h / 2f
                drawRoundRect(
                    color = trackColor.copy(alpha = 0.72f),
                    topLeft = Offset.Zero,
                    size = Size(w, h),
                    cornerRadius = CornerRadius(r, r),
                )
                val startX = if (indeterminate) ((phase * 1.4f - 0.35f).coerceIn(0f, 1f)) * w else 0f
                val endX =
                    if (indeterminate) ((phase * 1.4f).coerceIn(0.08f, 1f)) * w
                    else (w * clamped).coerceAtLeast(if (clamped > 0f) h else 0f)
                if (endX > startX + 1f) {
                    clipRect(left = startX, top = 0f, right = endX, bottom = h) {
                        val path = Path()
                        val cy = h / 2f
                        val amp = if (paused || reduceMotion) 0f else h * 0.22f
                        val wavePeriod = (h * 2.8f).coerceAtLeast(18f)
                        val wavePath = Path().apply {
                            moveTo(startX, h)
                            var x = startX
                            while (x <= endX + 4f) {
                                val wy = cy - h * 0.12f + sin(((x / wavePeriod) + phase * 2f) * (2f * PI)).toFloat() * amp
                                lineTo(x, wy.coerceIn(1f, h - 1f))
                                x += 4f
                            }
                            lineTo(endX, h)
                            close()
                        }
                        drawRoundRect(
                            color = primary.copy(alpha = 0.28f * fillAlpha),
                            topLeft = Offset(startX, 0f),
                            size = Size(endX - startX, h),
                            cornerRadius = CornerRadius(r, r),
                        )
                        drawPath(wavePath, color = primary.copy(alpha = fillAlpha))
                    }
                    if (!indeterminate) {
                        drawCircle(
                            color = primary.copy(alpha = fillAlpha),
                            radius = r * 0.78f,
                            center = Offset((endX - r * 0.6f).coerceIn(r, w - r), h / 2f),
                        )
                    }
                }
            }
        }

        AppVisualStyle.INKLET -> {
            Canvas(
                modifier = modifier.height(13.dp),
            ) {
                val w = size.width
                val h = size.height
                val jitter = ((seed % 7) - 3) * 0.25f
                val corner = h * 0.42f
                // Hand-inked paper track
                drawRoundRect(
                    color = trackColor.copy(alpha = 0.42f),
                    topLeft = Offset(1f, 1.5f),
                    size = Size(w - 2f, h - 3f),
                    cornerRadius = CornerRadius(corner, corner),
                )
                val fillLeft = if (indeterminate) ((phase * 1.4f - 0.35f).coerceIn(0f, 1f)) * w else 2f
                val fillRight =
                    if (indeterminate) ((phase * 1.4f).coerceIn(0.08f, 1f)) * w
                    else (2f + (w - 4f) * clamped)
                if (fillRight > fillLeft + 2f) {
                    clipRect(left = fillLeft, top = 2f, right = fillRight, bottom = h - 2f) {
                        drawRoundRect(
                            color = primary.copy(alpha = 0.85f * fillAlpha),
                            topLeft = Offset(fillLeft, 2f),
                            size = Size((fillRight - fillLeft).coerceAtLeast(1f), h - 4f),
                            cornerRadius = CornerRadius(corner * 0.7f, corner * 0.7f),
                        )
                        // Diagonal ink hatching texture
                        val step = 10.dp.toPx()
                        var sx = fillLeft - h
                        while (sx < fillRight + h) {
                            drawLine(
                                color = Color.White.copy(alpha = 0.22f),
                                start = Offset(sx, h),
                                end = Offset(sx + h * 0.85f, 0f),
                                strokeWidth = 1.1.dp.toPx(),
                            )
                            sx += step
                        }
                    }
                    // Fountain-pen nib tip mark
                    drawLine(
                        color = outline.copy(alpha = 0.9f),
                        start = Offset(fillRight.coerceAtMost(w - 2f), 1.5f),
                        end = Offset(fillRight.coerceAtMost(w - 2f), h - 1.5f),
                        strokeWidth = 2.dp.toPx(),
                        cap = StrokeCap.Round,
                    )
                }
                // Double organic ink stroke outline
                drawRoundRect(
                    color = outline.copy(alpha = 0.75f),
                    topLeft = Offset(1f, 1.2f),
                    size = Size(w - 2f, h - 2.4f),
                    cornerRadius = CornerRadius(corner, corner),
                    style = Stroke(width = 1.35.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
                )
                drawRoundRect(
                    color = outline.copy(alpha = 0.28f),
                    topLeft = Offset(1.8f, 1.8f + jitter * 0.2f),
                    size = Size(w - 3.6f, h - 3.6f),
                    cornerRadius = CornerRadius(corner, corner),
                    style = Stroke(width = 0.85.dp.toPx()),
                )
            }
        }

        AppVisualStyle.LIQUID_GLASS -> {
            val outerShape = RoundedCornerShape(999.dp)
            val glassTrackBg =
                if (isDark) Color.White.copy(alpha = 0.11f) else Color.Black.copy(alpha = 0.08f)
            val rimColor =
                if (isDark) Color.White.copy(alpha = 0.34f) else Color.White.copy(alpha = 0.85f)
            Box(
                modifier =
                    modifier
                        .height(11.dp)
                        .clip(outerShape)
                        .background(glassTrackBg)
                        .border(0.75.dp, rimColor, outerShape),
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    val r = h / 2f
                    val startX = if (indeterminate) ((phase * 1.4f - 0.35f).coerceIn(0f, 1f)) * w else 0f
                    val endX =
                        if (indeterminate) ((phase * 1.4f).coerceIn(0.10f, 1f)) * w
                        else (w * clamped).coerceAtLeast(if (clamped > 0f) h else 0f)
                    if (endX > startX + 1f) {
                        val grad =
                            Brush.horizontalGradient(
                                colors = listOf(
                                    primary.copy(alpha = 0.82f * fillAlpha),
                                    tertiary.copy(alpha = 0.88f * fillAlpha),
                                    primary.copy(alpha = 0.96f * fillAlpha),
                                ),
                                startX = startX,
                                endX = endX,
                            )
                        drawRoundRect(
                            brush = grad,
                            topLeft = Offset(startX, 1f),
                            size = Size((endX - startX).coerceAtLeast(1f), h - 2f),
                            cornerRadius = CornerRadius(r, r),
                        )
                        // Luminous specular sheen ribbon along top glass curve
                        drawLine(
                            color = Color.White.copy(alpha = 0.56f * fillAlpha),
                            start = Offset(startX + r * 0.5f, h * 0.28f),
                            end = Offset((endX - r * 0.5f).coerceAtLeast(startX + r * 0.5f), h * 0.28f),
                            strokeWidth = 1.6.dp.toPx(),
                            cap = StrokeCap.Round,
                        )
                        // Travelling caustic highlight droplet
                        if ((active || indeterminate) && !reduceMotion && endX - startX > h * 1.5f) {
                            val shimmerX = startX + ((endX - startX) * phase)
                            drawCircle(
                                color = Color.White.copy(alpha = 0.45f),
                                radius = h * 0.34f,
                                center = Offset(shimmerX, h * 0.45f),
                            )
                        }
                    }
                }
            }
        }
    }
}
