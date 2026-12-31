package com.abdullah4xx.audix.ui.components

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.abdullah4xx.audix.R
import com.abdullah4xx.audix.data.AuxioSettings
import com.abdullah4xx.audix.data.LrcParser
import com.abdullah4xx.audix.data.LyricsDocument
import com.abdullah4xx.audix.data.LyricsSource
import com.abdullah4xx.audix.data.PlaybackState
import com.abdullah4xx.audix.data.Song
import com.abdullah4xx.audix.data.formatDuration
import com.abdullah4xx.audix.ui.AuxioViewModel
import com.abdullah4xx.audix.ui.theme.AdaptiveButton
import com.abdullah4xx.audix.ui.theme.AdaptiveDivider
import com.abdullah4xx.audix.ui.theme.AdaptiveFilterChip
import com.abdullah4xx.audix.ui.theme.AuxioButtonInkScope
import com.abdullah4xx.audix.ui.theme.AuxioIcon
import com.abdullah4xx.audix.ui.theme.AuxioRadius
import com.abdullah4xx.audix.ui.theme.AuxioSpace
import com.abdullah4xx.audix.ui.theme.AuxioThemedIcon
import dev.ggoggam.inklet.material3.InkletVariant

@Composable
internal fun LyricsModalSheet(
    song: Song,
    lyricsDoc: LyricsDocument?,
    playbackState: PlaybackState,
    settings: AuxioSettings,
    viewModel: AuxioViewModel,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val loadedMsg = stringResource(R.string.msg_lrc_loaded)
    val failedMsg = stringResource(R.string.msg_lrc_failed)

    val lrcPicker =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.OpenDocument(),
        ) { uri ->
            if (uri != null) {
                val readable =
                    runCatching {
                        context.contentResolver.openInputStream(uri)?.use { it.read() } != null
                    }.getOrDefault(false)
                if (readable) {
                    viewModel.setCustomLyricsUri(song, uri)
                    Toast.makeText(context, loadedMsg, Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(context, failedMsg, Toast.LENGTH_SHORT).show()
                }
            }
        }

    val isCurrentSong = playbackState.currentSong?.id == song.id
    val positionMs = if (isCurrentSong) playbackState.positionMs else 0L
    val doc = lyricsDoc?.takeIf { it.songId == song.id }
    val isSearching by viewModel.isSearchingLyrics.collectAsStateWithLifecycle()
    val activeIdx =
        remember(doc?.lines, positionMs, doc?.offsetMs) {
            if (doc != null && doc.hasSyncedLines) {
                LrcParser.activeLineIndex(doc.lines, positionMs, doc.offsetMs)
            } else {
                -1
            }
        }

    val listState = rememberLazyListState()
    LaunchedEffect(activeIdx) {
        if (activeIdx >= 0) {
            runCatching {
                listState.animateScrollToItem((activeIdx - 2).coerceAtLeast(0))
            }
        }
    }

    InkDialogShell(
        title = stringResource(R.string.lbl_lyrics),
        onDismiss = onDismiss,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(AuxioSpace.sm)) {
            Text(
                text = "${song.title} — ${song.artist}",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (doc != null && doc.source != LyricsSource.NONE && doc.hasAnyLyrics) {
                val badgeText =
                    when (doc.source) {
                        LyricsSource.ONLINE_AUTO -> stringResource(R.string.lbl_lyrics_auto_badge)
                        LyricsSource.LOCAL_SIDECAR -> stringResource(R.string.lbl_lyrics_source_local)
                        LyricsSource.CUSTOM_FILE -> stringResource(R.string.lbl_lyrics_source_custom)
                        LyricsSource.NONE -> ""
                    }
                if (badgeText.isNotEmpty()) {
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }

            // Sync offset & text size controls when lyrics exist
            if (doc != null && doc.hasAnyLyrics) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.lbl_lyrics_offset),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(AuxioSpace.xs),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        AuxioButtonInkScope {
                            AdaptiveButton(
                                onClick = { viewModel.nudgeLyricsOffset(song, -500L) },
                                variant = InkletVariant.Outline,
                                cornerRadius = AuxioRadius.sm,
                                modifier = Modifier.testTag("lyrics_offset_minus"),
                                seed = 4101,
                            ) {
                                Text("-0.5s")
                            }
                            Text(
                                text =
                                    stringResource(
                                        R.string.fmt_lyrics_offset,
                                        (doc.offsetMs / 1000f),
                                    ),
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 4.dp),
                            )
                            AdaptiveButton(
                                onClick = { viewModel.nudgeLyricsOffset(song, 500L) },
                                variant = InkletVariant.Outline,
                                cornerRadius = AuxioRadius.sm,
                                modifier = Modifier.testTag("lyrics_offset_plus"),
                                seed = 4102,
                            ) {
                                Text("+0.5s")
                            }
                        }
                    }
                }

                // Font scale selector (Compact / Medium / Large)
                val scales =
                    remember {
                        listOf(
                            0.88f to R.string.lbl_lyrics_size_small,
                            1.0f to R.string.lbl_lyrics_size_medium,
                            1.22f to R.string.lbl_lyrics_size_large,
                        )
                    }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(AuxioSpace.xs),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    scales.forEachIndexed { idx, (scaleVal, labelRes) ->
                        AdaptiveFilterChip(
                            selected = kotlin.math.abs(settings.lyricsFontScale - scaleVal) < 0.05f,
                            onClick = { viewModel.updateSettings { it.copy(lyricsFontScale = scaleVal) } },
                            label = { Text(stringResource(labelRes), maxLines = 1) },
                            cornerRadius = AuxioRadius.md,
                            modifier = Modifier.weight(1f).testTag("lyrics_size_$idx"),
                            seed = 4110 + idx,
                        )
                    }
                }
            }

            AdaptiveDivider(seed = 4120)

            val scale = settings.lyricsFontScale.coerceIn(0.8f, 1.4f)
            if (isSearching && (doc == null || !doc.hasAnyLyrics)) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(vertical = AuxioSpace.lg),
                    verticalArrangement = Arrangement.spacedBy(AuxioSpace.sm),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(28.dp),
                        strokeWidth = 2.5.dp,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = stringResource(R.string.lbl_lyrics_searching),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else if (doc == null || !doc.hasAnyLyrics) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(vertical = AuxioSpace.md),
                    verticalArrangement = Arrangement.spacedBy(AuxioSpace.xs),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    AuxioThemedIcon(
                        icon = AuxioIcon.Lyrics,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(32.dp),
                    )
                    Text(
                        text = stringResource(R.string.empty_lyrics_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = stringResource(R.string.empty_lyrics_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else if (doc.hasSyncedLines) {
                Text(
                    text = stringResource(R.string.lbl_lyrics_synced_hint),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 160.dp, max = 300.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    itemsIndexed(doc.lines, key = { idx, line -> "${idx}_${line.timestampMs}" }) { idx, line ->
                        val isActive = idx == activeIdx
                        Row(
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .clip(RoundedCornerShape(AuxioRadius.sm))
                                    .background(
                                        if (isActive) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                                        else MaterialTheme.colorScheme.surface.copy(alpha = 0.0f),
                                    )
                                    .clickable {
                                        val seekTarget = (line.timestampMs - doc.offsetMs).coerceAtLeast(0L)
                                        if (!isCurrentSong) {
                                            viewModel.playSongs(listOf(song), 0, startPositionMs = seekTarget)
                                        } else {
                                            viewModel.seekTo(seekTarget)
                                        }
                                    }
                                    .padding(horizontal = AuxioSpace.sm, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(AuxioSpace.sm),
                        ) {
                            Text(
                                text = formatDuration(line.timestampMs),
                                style = MaterialTheme.typography.labelSmall,
                                color =
                                    if (isActive) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                            )
                            Text(
                                text = line.text,
                                style =
                                    MaterialTheme.typography.bodyLarge.copy(
                                        fontSize = (16f * scale).sp,
                                        lineHeight = (22f * scale).sp,
                                        fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal,
                                    ),
                                color =
                                    if (isActive) MaterialTheme.colorScheme.onPrimaryContainer
                                    else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().heightIn(min = 140.dp, max = 300.dp),
                ) {
                    item(key = "plain_lyrics") {
                        Text(
                            text = doc.plainText,
                            style =
                                MaterialTheme.typography.bodyLarge.copy(
                                    fontSize = (15f * scale).sp,
                                    lineHeight = (22f * scale).sp,
                                ),
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(vertical = AuxioSpace.xs),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(AuxioSpace.xs))

            AuxioButtonInkScope {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(AuxioSpace.sm),
                ) {
                    AdaptiveButton(
                        onClick = { viewModel.loadLyricsForSong(song, forceRefreshOnline = true) },
                        variant = InkletVariant.Outline,
                        cornerRadius = AuxioRadius.md,
                        modifier = Modifier.weight(1f).testTag("lyrics_search_online_button"),
                        seed = 4129,
                    ) {
                        Text(stringResource(R.string.lbl_lyrics_retry_auto), maxLines = 1)
                    }
                    AdaptiveButton(
                        onClick = { lrcPicker.launch(arrayOf("*/*")) },
                        variant = InkletVariant.Solid,
                        cornerRadius = AuxioRadius.md,
                        modifier = Modifier.weight(1f).testTag("lyrics_pick_lrc_button"),
                        seed = 4130,
                    ) {
                        Text(stringResource(R.string.lbl_pick_lrc), maxLines = 1)
                    }
                }
                if (doc?.source == LyricsSource.CUSTOM_FILE) {
                    Spacer(modifier = Modifier.height(AuxioSpace.xs))
                    AdaptiveButton(
                        onClick = { viewModel.clearCustomLyrics(song) },
                        variant = InkletVariant.Outline,
                        cornerRadius = AuxioRadius.md,
                        modifier = Modifier.fillMaxWidth().testTag("lyrics_clear_lrc_button"),
                        seed = 4131,
                    ) {
                        Text(stringResource(R.string.lbl_clear_lrc), maxLines = 1)
                    }
                }
            }

            DialogButtons(
                cancelLabel = stringResource(R.string.lbl_cancel),
                onCancel = onDismiss,
            )
        }
    }
}
