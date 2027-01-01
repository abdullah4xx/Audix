package com.abdullah4xx.audix.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.abdullah4xx.audix.R
import com.abdullah4xx.audix.data.AuxioSettings
import com.abdullah4xx.audix.data.ListeningHistoryEntity
import com.abdullah4xx.audix.data.MusicLibrary
import com.abdullah4xx.audix.data.PlaybackState
import com.abdullah4xx.audix.data.SmartPlaylistType
import com.abdullah4xx.audix.data.Song
import com.abdullah4xx.audix.data.formatDuration
import com.abdullah4xx.audix.ui.ActiveSheet
import com.abdullah4xx.audix.ui.AuxioViewModel
import com.abdullah4xx.audix.ui.DetailRoute
import com.abdullah4xx.audix.ui.components.AuxioTopBar
import com.abdullah4xx.audix.ui.components.InkCoverArt
import com.abdullah4xx.audix.ui.components.InkStateMessage
import com.abdullah4xx.audix.ui.components.SongCardRow
import com.abdullah4xx.audix.ui.components.creativeItemEntrance
import com.abdullah4xx.audix.ui.theme.AdaptiveButton as InkletButton
import com.abdullah4xx.audix.ui.theme.AdaptiveIconButton as InkletIconButton
import com.abdullah4xx.audix.ui.theme.AppVisualStyle
import com.abdullah4xx.audix.ui.theme.AuxioButtonInkScope
import com.abdullah4xx.audix.ui.theme.AuxioIcon
import com.abdullah4xx.audix.ui.theme.AuxioRadius
import com.abdullah4xx.audix.ui.theme.AuxioSpace
import com.abdullah4xx.audix.ui.theme.AuxioThemedIcon
import com.abdullah4xx.audix.ui.theme.BlurFloatingTopBarScaffold
import com.abdullah4xx.audix.ui.theme.LocalAppVisualStyle
import dev.ggoggam.inklet.material3.InkletVariant

@Composable
fun DetailRouteScreen(
    route: DetailRoute,
    library: MusicLibrary,
    settings: AuxioSettings,
    playbackState: PlaybackState,
    favoriteIds: Set<Long>,
    historyEntries: List<ListeningHistoryEntity>,
    viewModel: AuxioViewModel,
    modifier: Modifier = Modifier,
) {
    BackHandler { viewModel.popDetail() }

    when (route) {
        is DetailRoute.AlbumDetail -> {
            val album = library.albums.find { it.id == route.albumId }
            if (album == null) {
                EmptyDetail(onBack = { viewModel.popDetail() }, modifier = modifier)
            } else {
                AlbumDetailContent(
                    title = album.title,
                    subtitle = album.artist,
                    meta =
                        buildString {
                            if (album.year > 0) append("${album.year} • ")
                            append(stringResource(R.string.fmt_song_count, album.songCount))
                            append(" • ${formatDuration(album.totalDurationMs)}")
                        },
                    coverUri = album.albumArtUri,
                    coverSeed = album.id.hashCode(),
                    songs = album.songs,
                    roundCovers = settings.roundCovers,
                    playbackState = playbackState,
                    onBack = { viewModel.popDetail() },
                    onPlayAll = { viewModel.playSongs(album.songs, 0) },
                    onShuffleAll = { viewModel.playSongs(album.songs, 0, shuffle = true) },
                    onSongClick = { idx -> viewModel.playSongs(album.songs, idx) },
                    onSongMore = { song -> viewModel.openSheet(ActiveSheet.SongMenu(song)) },
                    showTrackIndex = true,
                    modifier = modifier,
                )
            }
        }

        is DetailRoute.ArtistDetail -> {
            val artist = library.artists.find { it.id == route.artistId }
            if (artist == null) {
                EmptyDetail(onBack = { viewModel.popDetail() }, modifier = modifier)
            } else {
                BlurFloatingTopBarScaffold(
                    modifier = modifier,
                    topBar = { haze ->
                        AuxioTopBar(
                            title = artist.name,
                            subtitle =
                                stringResource(
                                    R.string.fmt_artist_meta,
                                    artist.albums.size,
                                    artist.songs.size,
                                ),
                            showBack = true,
                            blurHazeStateOverride = haze,
                            onBack = { viewModel.popDetail() },
                        )
                    },
                ) { topPad ->
                    val blurBottomPad = if (LocalAppVisualStyle.current == AppVisualStyle.LIQUID_GLASS) 128.dp else AuxioSpace.md
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = AuxioSpace.md, end = AuxioSpace.md, top = AuxioSpace.md + topPad, bottom = blurBottomPad),
                        verticalArrangement = Arrangement.spacedBy(AuxioSpace.sm),
                    ) {
                        item(key = "artist_header") {
                            Row(
                                modifier = Modifier.fillMaxWidth().creativeItemEntrance(0).padding(bottom = AuxioSpace.sm),
                                horizontalArrangement = Arrangement.spacedBy(AuxioSpace.md),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                InkCoverArt(
                                    uri = artist.albumArtUri,
                                    contentDescription = artist.name,
                                    seed = artist.id.hashCode(),
                                    round = settings.roundCovers,
                                    modifier = Modifier.size(96.dp).aspectRatio(1f),
                                )
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(AuxioSpace.sm),
                                ) {
                                    Text(
                                        text = artist.name,
                                        style = MaterialTheme.typography.headlineSmall,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    PlayShuffleRow(
                                        onPlay = { viewModel.playSongs(artist.songs, 0) },
                                        onShuffle = {
                                            viewModel.playSongs(artist.songs, 0, shuffle = true)
                                        },
                                    )
                                }
                            }
                        }

                        if (artist.albums.isNotEmpty()) {
                            item(key = "artist_albums_title") {
                                Text(
                                    text = stringResource(R.string.lbl_artist_albums),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    modifier = Modifier.creativeItemEntrance(1).padding(vertical = AuxioSpace.xs),
                                )
                            }
                            item(key = "artist_albums_row") {
                                LazyRow(
                                    horizontalArrangement = Arrangement.spacedBy(AuxioSpace.md),
                                    contentPadding = PaddingValues(vertical = AuxioSpace.xs),
                                ) {
                                    itemsIndexed(artist.albums, key = { _, album -> album.id }, contentType = { _, _ -> "album_card" }) { aIdx, album ->
                                        AlbumGridCard(
                                            album = album,
                                            roundCovers = settings.roundCovers,
                                            onClick = {
                                                viewModel.openDetail(DetailRoute.AlbumDetail(album.id))
                                            },
                                            modifier = Modifier.width(156.dp).animateItem().creativeItemEntrance(aIdx),
                                        )
                                    }
                                }
                            }
                        }

                        item(key = "artist_songs_title") {
                            Text(
                                text = stringResource(R.string.lbl_songs),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.creativeItemEntrance(2).padding(top = AuxioSpace.sm),
                            )
                        }
                        itemsIndexed(artist.songs, key = { _, song -> song.id }, contentType = { _, _ -> "song_row" }) { idx, song ->
                            Box(modifier = Modifier.animateItem().creativeItemEntrance(idx)) {
                                SongCardRow(
                                    song = song,
                                    isCurrent = playbackState.currentSong?.id == song.id,
                                    isPlaying = playbackState.isPlaying,
                                    roundCovers = settings.roundCovers,
                                    onClick = { viewModel.playSongs(artist.songs, idx) },
                                    onMoreClick = { viewModel.openSheet(ActiveSheet.SongMenu(song)) },
                                )
                            }
                        }
                    }
                }
            }
        }

        is DetailRoute.GenreDetail -> {
            val genre = library.genres.find { it.name == route.genreName }
            if (genre == null) {
                EmptyDetail(onBack = { viewModel.popDetail() }, modifier = modifier)
            } else {
                AlbumDetailContent(
                    title = genre.name,
                    subtitle = stringResource(R.string.lbl_genre),
                    meta =
                        "${stringResource(R.string.fmt_song_count, genre.songs.size)} • ${formatDuration(genre.totalDurationMs)}",
                    coverUri = genre.albumArtUri,
                    coverSeed = genre.name.hashCode(),
                    songs = genre.songs,
                    roundCovers = settings.roundCovers,
                    playbackState = playbackState,
                    onBack = { viewModel.popDetail() },
                    onPlayAll = { viewModel.playSongs(genre.songs, 0) },
                    onShuffleAll = { viewModel.playSongs(genre.songs, 0, shuffle = true) },
                    onSongClick = { idx -> viewModel.playSongs(genre.songs, idx) },
                    onSongMore = { song -> viewModel.openSheet(ActiveSheet.SongMenu(song)) },
                    showTrackIndex = false,
                    modifier = modifier,
                )
            }
        }

        is DetailRoute.FolderDetail -> {
            val folder = library.folders.find { it.path == route.folderPath }
            if (folder == null) {
                EmptyDetail(onBack = { viewModel.popDetail() }, modifier = modifier)
            } else {
                val context = LocalContext.current
                val excludedMsg = stringResource(R.string.msg_folder_excluded)
                BlurFloatingTopBarScaffold(
                    modifier = modifier,
                    topBar = { haze ->
                        AuxioTopBar(
                            title = folder.name,
                            subtitle = "${stringResource(R.string.fmt_song_count, folder.songs.size)} • ${formatDuration(folder.totalDurationMs)}",
                            showBack = true,
                            blurHazeStateOverride = haze,
                            onBack = { viewModel.popDetail() },
                            actions = {
                                InkletIconButton(
                                    onClick = {
                                        viewModel.excludeFolder(folder.path)
                                        Toast.makeText(context, excludedMsg, Toast.LENGTH_SHORT).show()
                                        viewModel.popDetail()
                                    },
                                    variant = InkletVariant.Outline,
                                    modifier = Modifier.testTag("folder_hide_button"),
                                ) {
                                    AuxioThemedIcon(
                                        icon = AuxioIcon.DeleteSweep,
                                        contentDescription = stringResource(R.string.lbl_exclude_folder),
                                    )
                                }
                            },
                        )
                    },
                ) { topPad ->
                    val blurBottomPad = if (LocalAppVisualStyle.current == AppVisualStyle.LIQUID_GLASS) 128.dp else AuxioSpace.md
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = AuxioSpace.md, end = AuxioSpace.md, top = AuxioSpace.md + topPad, bottom = blurBottomPad),
                        verticalArrangement = Arrangement.spacedBy(AuxioSpace.sm),
                    ) {
                        item(key = "folder_header") {
                            Column(
                                modifier = Modifier.fillMaxWidth().creativeItemEntrance(0).padding(bottom = AuxioSpace.sm),
                                verticalArrangement = Arrangement.spacedBy(AuxioSpace.xs),
                            ) {
                                Text(
                                    text = folder.path,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                PlayShuffleRow(
                                    onPlay = { viewModel.playSongs(folder.songs, 0) },
                                    onShuffle = { viewModel.playSongs(folder.songs, 0, shuffle = true) },
                                )
                            }
                        }
                        itemsIndexed(folder.songs, key = { _, song -> song.id }, contentType = { _, _ -> "song_row" }) { idx, song ->
                            Box(modifier = Modifier.animateItem().creativeItemEntrance(idx)) {
                                SongCardRow(
                                    song = song,
                                    isCurrent = playbackState.currentSong?.id == song.id,
                                    isPlaying = playbackState.isPlaying,
                                    roundCovers = settings.roundCovers,
                                    onClick = { viewModel.playSongs(folder.songs, idx) },
                                    onMoreClick = { viewModel.openSheet(ActiveSheet.SongMenu(song)) },
                                )
                            }
                        }
                    }
                }
            }
        }

        is DetailRoute.PlaylistDetail -> {
            val playlist = library.playlists.find { it.id == route.playlistId }
            if (playlist == null) {
                EmptyDetail(onBack = { viewModel.popDetail() }, modifier = modifier)
            } else {
                val songMap = remember(library.songs) { library.songs.associateBy { it.id } }
                val songs =
                    remember(playlist.songIds, songMap) {
                        playlist.songIds.mapNotNull { songMap[it] }
                    }
                BlurFloatingTopBarScaffold(
                    modifier = modifier,
                    topBar = { haze ->
                        AuxioTopBar(
                            title = playlist.name,
                            subtitle = stringResource(R.string.fmt_song_count, songs.size),
                            showBack = true,
                            blurHazeStateOverride = haze,
                            onBack = { viewModel.popDetail() },
                            actions = {
                                InkletIconButton(
                                    onClick = {
                                        viewModel.openSheet(ActiveSheet.RenamePlaylist(playlist))
                                    },
                                    variant = InkletVariant.Outline,
                                    modifier = Modifier.testTag("playlist_rename_button"),
                                ) {
                                    AuxioThemedIcon(
                                        icon = AuxioIcon.Edit,
                                        contentDescription = stringResource(R.string.lbl_rename),
                                    )
                                }
                                InkletIconButton(
                                    onClick = {
                                        viewModel.openSheet(ActiveSheet.DeletePlaylist(playlist))
                                    },
                                    variant = InkletVariant.Outline,
                                    modifier = Modifier.testTag("playlist_delete_button"),
                                ) {
                                    AuxioThemedIcon(
                                        icon = AuxioIcon.Delete,
                                        contentDescription = stringResource(R.string.lbl_delete),
                                    )
                                }
                            },
                        )
                    },
                ) { topPad ->
                    if (songs.isEmpty()) {
                        InkStateMessage(
                            title = stringResource(R.string.lbl_empty_playlist),
                            description = stringResource(R.string.empty_playlists_desc),
                            modifier = Modifier.fillMaxSize().padding(top = topPad),
                        )
                    } else {
                        val blurBottomPad = if (LocalAppVisualStyle.current == AppVisualStyle.LIQUID_GLASS) 128.dp else AuxioSpace.md
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(start = AuxioSpace.md, end = AuxioSpace.md, top = AuxioSpace.md + topPad, bottom = blurBottomPad),
                            verticalArrangement = Arrangement.spacedBy(AuxioSpace.sm),
                        ) {
                            item(key = "playlist_actions") {
                                PlayShuffleRow(
                                    onPlay = { viewModel.playSongs(songs, 0) },
                                    onShuffle = { viewModel.playSongs(songs, 0, shuffle = true) },
                                    modifier = Modifier.creativeItemEntrance(0).padding(bottom = AuxioSpace.sm),
                                )
                            }
                            itemsIndexed(songs, key = { _, song -> song.id }, contentType = { _, _ -> "song_row" }) { idx, song ->
                                Box(modifier = Modifier.animateItem().creativeItemEntrance(idx)) {
                                    SongCardRow(
                                        song = song,
                                        isCurrent = playbackState.currentSong?.id == song.id,
                                        isPlaying = playbackState.isPlaying,
                                        roundCovers = settings.roundCovers,
                                        onClick = { viewModel.playSongs(songs, idx) },
                                        onMoreClick = {
                                            viewModel.openSheet(
                                                ActiveSheet.SongMenu(song, fromPlaylistId = playlist.id),
                                            )
                                        },
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        is DetailRoute.SmartPlaylistDetail -> {
            val songMap = remember(library.songs) { library.songs.associateBy { it.id } }
            val smartSongs =
                remember(route.type, library.songs, favoriteIds, historyEntries, songMap) {
                    when (route.type) {
                        SmartPlaylistType.RECENTLY_PLAYED ->
                            historyEntries
                                .sortedByDescending { it.lastPlayedAtMs }
                                .mapNotNull { songMap[it.songId] }
                                .take(50)
                        SmartPlaylistType.MOST_PLAYED ->
                            historyEntries
                                .filter { it.playCount > 0 }
                                .sortedWith(
                                    compareByDescending<ListeningHistoryEntity> { it.playCount }
                                        .thenByDescending { it.lastPlayedAtMs },
                                )
                                .mapNotNull { songMap[it.songId] }
                                .take(50)
                        SmartPlaylistType.RECENTLY_ADDED ->
                            library.songs.sortedByDescending { it.dateAddedSec }.take(50)
                        SmartPlaylistType.FAVORITES ->
                            library.songs.filter { it.id in favoriteIds }
                        SmartPlaylistType.RECITATIONS ->
                            library.songs.filter { com.abdullah4xx.audix.playback.QuranRecitationGuard.isProtectedRecitation(it) }
                    }
                }
            val title =
                when (route.type) {
                    SmartPlaylistType.RECENTLY_PLAYED -> stringResource(R.string.lbl_recently_played)
                    SmartPlaylistType.MOST_PLAYED -> stringResource(R.string.lbl_most_played)
                    SmartPlaylistType.RECENTLY_ADDED -> stringResource(R.string.lbl_recently_added)
                    SmartPlaylistType.FAVORITES -> stringResource(R.string.lbl_favorites)
                    SmartPlaylistType.RECITATIONS -> stringResource(R.string.lbl_recitations)
                }
            val emptyTitle =
                when (route.type) {
                    SmartPlaylistType.RECENTLY_PLAYED -> stringResource(R.string.empty_recent_title)
                    SmartPlaylistType.MOST_PLAYED -> stringResource(R.string.empty_most_played_title)
                    SmartPlaylistType.RECENTLY_ADDED -> stringResource(R.string.empty_songs_title)
                    SmartPlaylistType.FAVORITES -> stringResource(R.string.empty_favorites_title)
                    SmartPlaylistType.RECITATIONS -> stringResource(R.string.empty_recitations_title)
                }
            val emptyDesc =
                when (route.type) {
                    SmartPlaylistType.RECENTLY_PLAYED -> stringResource(R.string.empty_recent_desc)
                    SmartPlaylistType.MOST_PLAYED -> stringResource(R.string.empty_most_played_desc)
                    SmartPlaylistType.RECENTLY_ADDED -> stringResource(R.string.empty_songs_desc)
                    SmartPlaylistType.FAVORITES -> stringResource(R.string.empty_favorites_desc)
                    SmartPlaylistType.RECITATIONS -> stringResource(R.string.empty_recitations_desc)
                }
            val showClearHistory =
                (route.type == SmartPlaylistType.RECENTLY_PLAYED || route.type == SmartPlaylistType.MOST_PLAYED) &&
                    smartSongs.isNotEmpty()
            BlurFloatingTopBarScaffold(
                modifier = modifier,
                topBar = { haze ->
                    AuxioTopBar(
                        title = title,
                        subtitle = stringResource(R.string.fmt_song_count, smartSongs.size),
                        showBack = true,
                        blurHazeStateOverride = haze,
                        onBack = { viewModel.popDetail() },
                        actions = {
                            if (showClearHistory) {
                                InkletIconButton(
                                    onClick = { viewModel.clearListeningHistory() },
                                    variant = InkletVariant.Outline,
                                    modifier = Modifier.testTag("smart_playlist_clear_history"),
                                ) {
                                    AuxioThemedIcon(
                                        icon = AuxioIcon.DeleteSweep,
                                        contentDescription = stringResource(R.string.lbl_clear_history),
                                    )
                                }
                            }
                        },
                    )
                },
            ) { topPad ->
                if (smartSongs.isEmpty()) {
                    InkStateMessage(
                        title = emptyTitle,
                        description = emptyDesc,
                        modifier = Modifier.fillMaxSize().padding(top = topPad),
                    )
                } else {
                    val blurBottomPad = if (LocalAppVisualStyle.current == AppVisualStyle.LIQUID_GLASS) 128.dp else AuxioSpace.md
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = AuxioSpace.md, end = AuxioSpace.md, top = AuxioSpace.md + topPad, bottom = blurBottomPad),
                        verticalArrangement = Arrangement.spacedBy(AuxioSpace.sm),
                    ) {
                        item(key = "smart_playlist_actions") {
                            val context = LocalContext.current
                            val savedMsg = stringResource(R.string.msg_smart_saved_playlist, title)
                            Column(
                                modifier = Modifier.creativeItemEntrance(0).padding(bottom = AuxioSpace.sm),
                                verticalArrangement = Arrangement.spacedBy(AuxioSpace.sm),
                            ) {
                                PlayShuffleRow(
                                    onPlay = { viewModel.playSongs(smartSongs, 0) },
                                    onShuffle = { viewModel.playSongs(smartSongs, 0, shuffle = true) },
                                )
                                AuxioButtonInkScope {
                                    InkletButton(
                                        onClick = {
                                            viewModel.saveSmartPlaylist(title, smartSongs)
                                            Toast.makeText(context, savedMsg, Toast.LENGTH_SHORT).show()
                                        },
                                        variant = InkletVariant.Outline,
                                        cornerRadius = AuxioRadius.md,
                                        modifier = Modifier.fillMaxWidth().testTag("smart_playlist_save_button"),
                                        seed = 610,
                                    ) {
                                        AuxioThemedIcon(
                                            icon = AuxioIcon.PlaylistAdd,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp),
                                        )
                                        Spacer(modifier = Modifier.width(AuxioSpace.xs))
                                        Text(stringResource(R.string.lbl_save_as_playlist))
                                    }
                                }
                            }
                        }
                        itemsIndexed(smartSongs, key = { _, song -> song.id }, contentType = { _, _ -> "song_row" }) { idx, song ->
                            Box(modifier = Modifier.animateItem().creativeItemEntrance(idx)) {
                                SongCardRow(
                                    song = song,
                                    isCurrent = playbackState.currentSong?.id == song.id,
                                    isPlaying = playbackState.isPlaying,
                                    roundCovers = settings.roundCovers,
                                    leadingIndex = if (route.type == SmartPlaylistType.MOST_PLAYED) idx + 1 else null,
                                    onClick = { viewModel.playSongs(smartSongs, idx) },
                                    onMoreClick = { viewModel.openSheet(ActiveSheet.SongMenu(song)) },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AlbumDetailContent(
    title: String,
    subtitle: String,
    meta: String,
    coverUri: android.net.Uri?,
    coverSeed: Int,
    songs: List<Song>,
    roundCovers: Boolean,
    playbackState: PlaybackState,
    onBack: () -> Unit,
    onPlayAll: () -> Unit,
    onShuffleAll: () -> Unit,
    onSongClick: (Int) -> Unit,
    onSongMore: (Song) -> Unit,
    showTrackIndex: Boolean,
    modifier: Modifier = Modifier,
) {
    BlurFloatingTopBarScaffold(
        modifier = modifier,
        topBar = { haze ->
            AuxioTopBar(
                title = title,
                subtitle = subtitle,
                showBack = true,
                blurHazeStateOverride = haze,
                onBack = onBack,
            )
        },
    ) { topPad ->
        val blurBottomPad = if (LocalAppVisualStyle.current == AppVisualStyle.LIQUID_GLASS) 128.dp else AuxioSpace.md
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = AuxioSpace.md, end = AuxioSpace.md, top = AuxioSpace.md + topPad, bottom = blurBottomPad),
            verticalArrangement = Arrangement.spacedBy(AuxioSpace.sm),
        ) {
            item(key = "detail_hero") {
                Row(
                    modifier = Modifier.fillMaxWidth().creativeItemEntrance(0).padding(bottom = AuxioSpace.sm),
                    horizontalArrangement = Arrangement.spacedBy(AuxioSpace.md),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    InkCoverArt(
                        uri = coverUri,
                        contentDescription = title,
                        seed = coverSeed,
                        round = roundCovers,
                        modifier = Modifier.size(112.dp).aspectRatio(1f),
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(AuxioSpace.xs),
                    ) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = meta,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(modifier = Modifier.height(AuxioSpace.xs))
                        PlayShuffleRow(onPlay = onPlayAll, onShuffle = onShuffleAll)
                    }
                }
            }
            itemsIndexed(songs, key = { _, song -> song.id }, contentType = { _, _ -> "song_row" }) { idx, song ->
                Box(modifier = Modifier.animateItem().creativeItemEntrance(idx)) {
                    SongCardRow(
                        song = song,
                        isCurrent = playbackState.currentSong?.id == song.id,
                        isPlaying = playbackState.isPlaying,
                        roundCovers = roundCovers,
                        leadingIndex = if (showTrackIndex && song.trackNumber > 0) song.trackNumber else null,
                        onClick = { onSongClick(idx) },
                        onMoreClick = { onSongMore(song) },
                    )
                }
            }
        }
    }
}

@Composable
private fun PlayShuffleRow(
    onPlay: () -> Unit,
    onShuffle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AuxioButtonInkScope {
        Row(
            modifier = modifier,
            horizontalArrangement = Arrangement.spacedBy(AuxioSpace.sm),
        ) {
            InkletButton(
                onClick = onPlay,
                variant = InkletVariant.Solid,
                cornerRadius = AuxioRadius.md,
                modifier = Modifier.testTag("detail_play_all"),
                seed = 601,
            ) {
                AuxioThemedIcon(
                    icon = AuxioIcon.Play,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(AuxioSpace.xs))
                Text(stringResource(R.string.lbl_play_all))
            }
            InkletButton(
                onClick = onShuffle,
                variant = InkletVariant.Outline,
                cornerRadius = AuxioRadius.md,
                modifier = Modifier.testTag("detail_shuffle_all"),
                seed = 602,
            ) {
                AuxioThemedIcon(
                    icon = AuxioIcon.Shuffle,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(AuxioSpace.xs))
                Text(stringResource(R.string.lbl_shuffle))
            }
        }
    }
}

@Composable
private fun EmptyDetail(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize()) {
        AuxioTopBar(title = stringResource(R.string.app_name), showBack = true, onBack = onBack)
        InkStateMessage(
            title = stringResource(R.string.empty_songs_title),
            description = stringResource(R.string.empty_songs_desc),
            modifier = Modifier.weight(1f),
        )
    }
}
