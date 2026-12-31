package com.abdullah4xx.audix.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.abdullah4xx.audix.R
import com.abdullah4xx.audix.data.AbLoopState
import com.abdullah4xx.audix.data.AuxioSettings
import com.abdullah4xx.audix.data.BookmarkItem
import com.abdullah4xx.audix.data.PlaybackState
import com.abdullah4xx.audix.data.Song
import com.abdullah4xx.audix.data.formatDuration
import com.abdullah4xx.audix.ui.AuxioViewModel
import com.abdullah4xx.audix.ui.theme.AdaptiveButton
import com.abdullah4xx.audix.ui.theme.AdaptiveCard
import com.abdullah4xx.audix.ui.theme.AdaptiveDivider
import com.abdullah4xx.audix.ui.theme.AdaptiveToggle
import com.abdullah4xx.audix.ui.theme.AuxioButtonInkScope
import com.abdullah4xx.audix.ui.theme.AuxioIcon
import com.abdullah4xx.audix.ui.theme.AuxioRadius
import com.abdullah4xx.audix.ui.theme.AuxioSpace
import com.abdullah4xx.audix.ui.theme.AuxioThemedIcon
import dev.ggoggam.inklet.material3.InkletVariant

@Composable
internal fun LoopBookmarksModalSheet(
    song: Song,
    abLoopState: AbLoopState,
    bookmarks: List<BookmarkItem>,
    playbackState: PlaybackState,
    settings: AuxioSettings,
    viewModel: AuxioViewModel,
    onDismiss: () -> Unit,
) {
    val isCurrentSong = playbackState.currentSong?.id == song.id
    val currentPosMs = if (isCurrentSong) playbackState.positionMs else 0L
    val loopForSong = abLoopState.takeIf { it.songId == song.id }

    InkDialogShell(
        title = stringResource(R.string.lbl_ab_bookmarks),
        onDismiss = onDismiss,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(AuxioSpace.sm)) {
            Text(
                text = song.title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            // A-B Repeat Loop section
            AdaptiveCard(
                modifier = Modifier.fillMaxWidth(),
                containerColor = MaterialTheme.colorScheme.surface,
                cornerRadius = AuxioRadius.md,
                seed = 4301,
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(AuxioSpace.md),
                    verticalArrangement = Arrangement.spacedBy(AuxioSpace.sm),
                ) {
                    Text(
                        text = stringResource(R.string.lbl_ab_loop),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    if (loopForSong != null && loopForSong.enabled && loopForSong.startMs != null && loopForSong.endMs != null) {
                        Text(
                            text =
                                stringResource(
                                    R.string.fmt_ab_range,
                                    formatDuration(loopForSong.startMs),
                                    formatDuration(loopForSong.endMs),
                                ),
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                            color = MaterialTheme.colorScheme.primary,
                        )
                    } else if (loopForSong?.startMs != null) {
                        Text(
                            text = stringResource(R.string.lbl_ab_waiting_b, formatDuration(loopForSong.startMs)),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    AuxioButtonInkScope {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(AuxioSpace.xs),
                        ) {
                            AdaptiveButton(
                                onClick = {
                                    if (!isCurrentSong) viewModel.playSongs(listOf(song), 0)
                                    viewModel.setAbLoopA()
                                },
                                variant = if (loopForSong?.startMs != null) InkletVariant.Solid else InkletVariant.Outline,
                                cornerRadius = AuxioRadius.md,
                                modifier = Modifier.weight(1f).testTag("ab_loop_set_a"),
                                seed = 4302,
                            ) {
                                Text(stringResource(R.string.lbl_ab_set_a), maxLines = 1)
                            }
                            AdaptiveButton(
                                onClick = {
                                    if (!isCurrentSong) viewModel.playSongs(listOf(song), 0)
                                    viewModel.setAbLoopB()
                                },
                                variant = if (loopForSong?.enabled == true) InkletVariant.Solid else InkletVariant.Outline,
                                cornerRadius = AuxioRadius.md,
                                modifier = Modifier.weight(1f).testTag("ab_loop_set_b"),
                                seed = 4303,
                            ) {
                                Text(stringResource(R.string.lbl_ab_set_b), maxLines = 1)
                            }
                            AdaptiveButton(
                                onClick = { viewModel.clearAbLoop() },
                                variant = InkletVariant.Outline,
                                cornerRadius = AuxioRadius.md,
                                enabled = loopForSong != null && (loopForSong.startMs != null || loopForSong.endMs != null),
                                modifier = Modifier.testTag("ab_loop_clear"),
                                seed = 4304,
                            ) {
                                Text(stringResource(R.string.lbl_clear), maxLines = 1)
                            }
                        }
                    }
                }
            }

            AdaptiveDivider(seed = 4310)

            // Bookmarks section
            Text(
                text = stringResource(R.string.lbl_bookmarks),
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
            )

            AuxioButtonInkScope {
                AdaptiveButton(
                    onClick = { viewModel.addBookmarkAtCurrentPosition(song) },
                    variant = InkletVariant.Solid,
                    cornerRadius = AuxioRadius.md,
                    modifier = Modifier.fillMaxWidth().testTag("bookmark_add_current"),
                    seed = 4311,
                ) {
                    AuxioThemedIcon(
                        icon = AuxioIcon.Bookmark,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.size(AuxioSpace.xs))
                    Text(stringResource(R.string.lbl_add_bookmark, formatDuration(currentPosMs)))
                }
            }

            val songBookmarks = bookmarks.filter { it.songId == song.id }
            if (songBookmarks.isEmpty()) {
                Text(
                    text = stringResource(R.string.empty_bookmarks_desc),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                songBookmarks.forEach { item ->
                    Row(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(AuxioRadius.sm))
                                .clickable {
                                    if (!isCurrentSong) {
                                        viewModel.playSongs(listOf(song), 0, startPositionMs = item.positionMs)
                                    } else {
                                        viewModel.seekTo(item.positionMs)
                                    }
                                    onDismiss()
                                }
                                .padding(horizontal = AuxioSpace.sm, vertical = 4.dp)
                                .testTag("bookmark_item_${item.id}"),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        AuxioThemedIcon(
                            icon = AuxioIcon.Bookmark,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.size(AuxioSpace.sm))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.label,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = formatDuration(item.positionMs),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        IconButton(
                            onClick = { viewModel.deleteBookmark(item.id) },
                            modifier = Modifier.testTag("bookmark_delete_${item.id}"),
                        ) {
                            AuxioThemedIcon(
                                icon = AuxioIcon.Delete,
                                contentDescription = stringResource(R.string.lbl_delete),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }

            AdaptiveDivider(seed = 4320)

            Row(
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.set_auto_resume_long),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = stringResource(R.string.set_auto_resume_long_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                AdaptiveToggle(
                    checked = settings.autoResumeLongTracks,
                    onCheckedChange = { enabled ->
                        viewModel.updateSettings { it.copy(autoResumeLongTracks = enabled) }
                    },
                    modifier = Modifier.testTag("auto_resume_long_switch"),
                    seed = 4321,
                )
            }

            DialogButtons(
                cancelLabel = stringResource(R.string.lbl_cancel),
                onCancel = onDismiss,
            )
        }
    }
}
