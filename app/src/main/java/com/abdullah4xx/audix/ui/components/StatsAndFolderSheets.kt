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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.abdullah4xx.audix.R
import com.abdullah4xx.audix.data.AuxioSettings
import com.abdullah4xx.audix.data.LibraryLoadState
import com.abdullah4xx.audix.data.ListeningHistoryEntity
import com.abdullah4xx.audix.data.formatDuration
import com.abdullah4xx.audix.ui.AuxioViewModel
import com.abdullah4xx.audix.ui.theme.AdaptiveButton
import com.abdullah4xx.audix.ui.theme.AdaptiveCard
import com.abdullah4xx.audix.ui.theme.AdaptiveDivider
import com.abdullah4xx.audix.ui.theme.AdaptiveRadioButton
import com.abdullah4xx.audix.ui.theme.AuxioButtonInkScope
import com.abdullah4xx.audix.ui.theme.AuxioIcon
import com.abdullah4xx.audix.ui.theme.AuxioRadius
import com.abdullah4xx.audix.ui.theme.AuxioSpace
import com.abdullah4xx.audix.ui.theme.AuxioThemedIcon
import dev.ggoggam.inklet.material3.InkletVariant

@Composable
internal fun ListeningStatsSheet(
    libraryState: LibraryLoadState,
    historyEntries: List<ListeningHistoryEntity>,
    viewModel: AuxioViewModel,
    onDismiss: () -> Unit,
) {
    val library = (libraryState as? LibraryLoadState.Ready)?.library
    val songMap = remember(library?.songs) { library?.songs?.associateBy { it.id }.orEmpty() }
    val totalListenMs = remember(historyEntries) { historyEntries.sumOf { it.totalListenMs } }
    val totalPlays = remember(historyEntries) { historyEntries.sumOf { it.playCount } }
    val uniquePlayed = remember(historyEntries) { historyEntries.count { it.playCount > 0 || it.totalListenMs > 0L } }

    val topSongs =
        remember(historyEntries, songMap) {
            historyEntries
                .filter { it.songId in songMap && (it.playCount > 0 || it.totalListenMs > 0L) }
                .sortedWith(
                    compareByDescending<ListeningHistoryEntity> { it.totalListenMs }
                        .thenByDescending { it.playCount },
                )
                .mapNotNull { entry -> songMap[entry.songId]?.let { it to entry } }
                .take(5)
        }

    val topArtists =
        remember(historyEntries, songMap) {
            historyEntries
                .mapNotNull { entry -> songMap[entry.songId]?.let { it.artist to entry } }
                .groupBy({ it.first }, { it.second })
                .map { (artist, entries) ->
                    Triple(
                        artist,
                        entries.sumOf { it.playCount },
                        entries.sumOf { it.totalListenMs },
                    )
                }
                .sortedWith(compareByDescending<Triple<String, Int, Long>> { it.third }.thenByDescending { it.second })
                .take(5)
        }

    val topFolders =
        remember(historyEntries, songMap) {
            historyEntries
                .mapNotNull { entry ->
                    val song = songMap[entry.songId] ?: return@mapNotNull null
                    val parentName = java.io.File(song.path).parentFile?.name?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
                    parentName to entry
                }
                .groupBy({ it.first }, { it.second })
                .map { (folder, entries) ->
                    Triple(folder, entries.sumOf { it.playCount }, entries.sumOf { it.totalListenMs })
                }
                .sortedWith(compareByDescending<Triple<String, Int, Long>> { it.third }.thenByDescending { it.second })
                .take(5)
        }

    InkDialogShell(
        title = stringResource(R.string.lbl_listening_stats),
        onDismiss = onDismiss,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(AuxioSpace.sm)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(AuxioSpace.xs),
            ) {
                StatTile(
                    label = stringResource(R.string.lbl_total_listen_time),
                    value = formatDuration(totalListenMs),
                    seed = 4401,
                    modifier = Modifier.weight(1f),
                )
                StatTile(
                    label = stringResource(R.string.lbl_total_plays),
                    value = totalPlays.toString(),
                    seed = 4402,
                    modifier = Modifier.weight(1f),
                )
                StatTile(
                    label = stringResource(R.string.lbl_unique_tracks),
                    value = uniquePlayed.toString(),
                    seed = 4403,
                    modifier = Modifier.weight(1f),
                )
            }

            if (topSongs.isEmpty()) {
                Text(
                    text = stringResource(R.string.empty_recent_desc),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = AuxioSpace.sm),
                )
            } else {
                AdaptiveDivider(seed = 4410)
                Text(
                    text = stringResource(R.string.lbl_most_played),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                topSongs.forEachIndexed { idx, (song, entry) ->
                    Row(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(AuxioRadius.sm))
                                .clickable {
                                    viewModel.playSongs(listOf(song), 0)
                                    onDismiss()
                                }
                                .padding(horizontal = AuxioSpace.xs, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(AuxioSpace.sm),
                    ) {
                        Text(
                            text = "${idx + 1}",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = song.title,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "${song.artist} • ${stringResource(R.string.fmt_plays_count, entry.playCount)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        if (entry.totalListenMs > 0L) {
                            Text(
                                text = formatDuration(entry.totalListenMs),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            if (topArtists.isNotEmpty()) {
                AdaptiveDivider(seed = 4420)
                Text(
                    text = stringResource(R.string.lbl_top_artists),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                topArtists.forEach { (artist, plays, listenMs) ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = artist,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        Text(
                            text =
                                "${stringResource(R.string.fmt_plays_count, plays)} • ${formatDuration(listenMs)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            if (topFolders.isNotEmpty()) {
                AdaptiveDivider(seed = 4430)
                Text(
                    text = stringResource(R.string.lbl_top_folders),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                topFolders.forEach { (folder, plays, listenMs) ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = folder,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        Text(
                            text =
                                "${stringResource(R.string.fmt_plays_count, plays)} • ${formatDuration(listenMs)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            if (historyEntries.isNotEmpty()) {
                AuxioButtonInkScope {
                    AdaptiveButton(
                        onClick = { viewModel.clearListeningHistory() },
                        variant = InkletVariant.Outline,
                        cornerRadius = AuxioRadius.md,
                        modifier = Modifier.fillMaxWidth().testTag("stats_clear_history"),
                        seed = 4440,
                    ) {
                        Text(stringResource(R.string.lbl_clear_history))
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

@Composable
private fun StatTile(
    label: String,
    value: String,
    seed: Int,
    modifier: Modifier = Modifier,
) {
    AdaptiveCard(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.surface,
        cornerRadius = AuxioRadius.md,
        seed = seed,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(AuxioSpace.sm),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
internal fun FolderFilterSheet(
    libraryState: LibraryLoadState,
    settings: AuxioSettings,
    viewModel: AuxioViewModel,
    onDismiss: () -> Unit,
) {
    val library = (libraryState as? LibraryLoadState.Ready)?.library
    val discoveredFolders = library?.discoveredFolderPaths.orEmpty()
    val excluded = settings.excludedFolderPaths

    InkDialogShell(
        title = stringResource(R.string.set_excluded_folders),
        onDismiss = onDismiss,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(AuxioSpace.sm)) {
            if (excluded.isEmpty() && discoveredFolders.isEmpty()) {
                Text(
                    text = stringResource(R.string.lbl_excluded_folders_none),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                if (excluded.isNotEmpty()) {
                    AuxioButtonInkScope {
                        AdaptiveButton(
                            onClick = { viewModel.restoreAllFolders() },
                            variant = InkletVariant.Outline,
                            cornerRadius = AuxioRadius.md,
                            modifier = Modifier.fillMaxWidth().testTag("restore_all_folders"),
                            seed = 4501,
                        ) {
                            Text(stringResource(R.string.lbl_restore_folder))
                        }
                    }
                }

                val allPaths =
                    remember(discoveredFolders, excluded) {
                        (discoveredFolders.map { it.path } + excluded).distinct().sorted()
                    }
                val folderMap = remember(discoveredFolders) { discoveredFolders.associateBy { it.path } }

                allPaths.forEach { path ->
                    val isExcluded = path in excluded
                    val folder = folderMap[path]
                    val title = folder?.name ?: java.io.File(path).name.ifBlank { path }
                    Row(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(AuxioRadius.sm))
                                .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(AuxioSpace.sm),
                    ) {
                        AuxioThemedIcon(
                            icon = AuxioIcon.Folder,
                            contentDescription = null,
                            tint =
                                if (isExcluded) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                                else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp),
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.bodyMedium,
                                color =
                                    if (isExcluded) MaterialTheme.colorScheme.onSurfaceVariant
                                    else MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text =
                                    if (folder != null) {
                                        "${stringResource(R.string.fmt_song_count, folder.songs.size)} • $path"
                                    } else {
                                        path
                                    },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Spacer(modifier = Modifier.size(AuxioSpace.xs))
                        AuxioButtonInkScope {
                            AdaptiveButton(
                                onClick = {
                                    if (isExcluded) viewModel.restoreFolder(path)
                                    else viewModel.excludeFolder(path)
                                },
                                variant = if (isExcluded) InkletVariant.Solid else InkletVariant.Outline,
                                cornerRadius = AuxioRadius.sm,
                                seed = 4510,
                            ) {
                                Text(
                                    stringResource(
                                        if (isExcluded) R.string.lbl_restore_folder
                                        else R.string.lbl_exclude_folder,
                                    ),
                                    maxLines = 1,
                                )
                            }
                        }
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

@Composable
internal fun MinDurationPickerSheet(
    settings: AuxioSettings,
    viewModel: AuxioViewModel,
    onDismiss: () -> Unit,
) {
    val options = remember { listOf(0, 15, 30, 60, 120) }
    InkDialogShell(
        title = stringResource(R.string.set_min_duration),
        onDismiss = onDismiss,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(AuxioSpace.xs)) {
            options.forEachIndexed { idx, sec ->
                val label =
                    if (sec <= 0) stringResource(R.string.lbl_min_duration_off)
                    else stringResource(R.string.fmt_min_duration_sec, sec)
                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(AuxioRadius.sm))
                            .clickable {
                                viewModel.updateSettings { it.copy(minTrackDurationSec = sec) }
                                onDismiss()
                            }
                            .testTag("min_duration_option_$sec"),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    AdaptiveRadioButton(
                        selected = settings.minTrackDurationSec == sec,
                        onClick = {
                            viewModel.updateSettings { it.copy(minTrackDurationSec = sec) }
                            onDismiss()
                        },
                        seed = 4600 + idx,
                    )
                    Text(text = label, style = MaterialTheme.typography.bodyLarge)
                }
            }
            DialogButtons(
                cancelLabel = stringResource(R.string.lbl_cancel),
                onCancel = onDismiss,
            )
        }
    }
}
