package com.abdullah4xx.audix.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import com.abdullah4xx.audix.data.DownloadTaskStatus
import com.abdullah4xx.audix.data.SharedLinkParser
import com.abdullah4xx.audix.ui.components.AuxioTopBar
import com.abdullah4xx.audix.ui.components.InkStateMessage
import com.abdullah4xx.audix.ui.components.creativeItemEntrance
import com.abdullah4xx.audix.ui.theme.AdaptiveButton
import com.abdullah4xx.audix.ui.theme.AdaptiveCard
import com.abdullah4xx.audix.ui.theme.AppVisualStyle
import com.abdullah4xx.audix.ui.theme.AuxioButtonInkScope
import com.abdullah4xx.audix.ui.theme.AuxioRadius
import com.abdullah4xx.audix.ui.theme.AuxioSpace
import com.abdullah4xx.audix.ui.theme.BlurFloatingTopBarScaffold
import com.abdullah4xx.audix.ui.theme.LocalAppReduceMotion
import com.abdullah4xx.audix.ui.theme.LocalAppVisualStyle
import dev.ggoggam.inklet.material3.InkletVariant
import kotlin.math.PI
import kotlin.math.sin

@Composable
internal fun DownloadsSettingsPage(
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val tasks by AudioDownloadManager.tasks.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        AudioDownloadManager.ensureLoaded(context)
    }

    val hasFinished = tasks.any { !it.isActive }

    BlurFloatingTopBarScaffold(
        topBar = { haze ->
            AuxioTopBar(
                title = stringResource(R.string.dl_page_title),
                showBack = true,
                blurHazeStateOverride = haze,
                onBack = onBack,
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
                                    .creativeItemEntrance(0)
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
                        modifier = Modifier.fillMaxWidth().padding(vertical = 44.dp),
                    )
                }
            } else {
                itemsIndexed(tasks, key = { _, t -> t.id }) { idx, task ->
                    DownloadTaskCard(
                        task = task,
                        onCancel = { AudioDownloadManager.cancel(task.id) },
                        onRetry = { AudioDownloadManager.retry(context, task.id) },
                        onRemove = { AudioDownloadManager.remove(context, task.id) },
                        modifier = Modifier.animateItem().creativeItemEntrance(idx),
                    )
                }
            }
        }
    }
}

@Composable
private fun DownloadTaskCard(
    task: AudioDownloadTask,
    onCancel: () -> Unit,
    onRetry: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val reduceMotion = LocalAppReduceMotion.current
    val pulsePhase =
        if (task.isActive && !reduceMotion) {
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
    val statusText =
        when (task.status) {
            DownloadTaskStatus.QUEUED -> stringResource(R.string.dl_status_queued)
            DownloadTaskStatus.INITIALIZING -> stringResource(R.string.share_link_init_engine)
            DownloadTaskStatus.DOWNLOADING -> {
                val pct = task.progress.toInt().coerceIn(0, 100)
                if (task.etaSeconds > 0L) "$pct% · ${task.etaSeconds}s" else "$pct%"
            }
            DownloadTaskStatus.CONVERTING -> stringResource(R.string.share_link_converting)
            DownloadTaskStatus.SAVING -> stringResource(R.string.share_link_saving)
            DownloadTaskStatus.DONE -> stringResource(R.string.dl_status_done)
            DownloadTaskStatus.CANCELLED -> stringResource(R.string.share_link_download_cancelled)
            DownloadTaskStatus.FAILED ->
                task.errorMessage.ifBlank { stringResource(R.string.dl_status_failed) }
        }
    val sizeText = SharedLinkParser.formatEstimatedSize(task.estimatedBytes)
    val metaLine =
        listOf(task.format.label, task.quality.key.uppercase(), sizeText)
            .filter { it.isNotBlank() }
            .joinToString(" · ")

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
                if (task.isActive) {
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
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        },
                    maxLines = 1,
                )
            }

            if (task.isActive) {
                if (task.status == DownloadTaskStatus.DOWNLOADING) {
                    LinearProgressIndicator(
                        progress = { smoothProgress },
                        modifier = Modifier.fillMaxWidth(),
                    )
                } else {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (task.isActive) {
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
                } else {
                    if (task.status == DownloadTaskStatus.FAILED || task.status == DownloadTaskStatus.CANCELLED) {
                        Box(
                            modifier =
                                Modifier
                                    .heightIn(min = 48.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable(onClick = onRetry)
                                    .padding(horizontal = 12.dp)
                                    .testTag("dl_retry_${task.id}"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = stringResource(R.string.dl_retry),
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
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
            }
        }
    }
}
