package com.abdullah4xx.audix.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import com.abdullah4xx.audix.ui.theme.LiquidGlassMotion
import com.abdullah4xx.audix.ui.theme.M3ExpressiveMotion
import com.abdullah4xx.audix.ui.theme.M3SegmentedTabBar
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.abdullah4xx.audix.R
import com.abdullah4xx.audix.data.Album
import com.abdullah4xx.audix.data.Artist
import com.abdullah4xx.audix.data.AuxioSettings
import com.abdullah4xx.audix.data.Genre
import com.abdullah4xx.audix.data.LibraryLoadState
import com.abdullah4xx.audix.data.LibraryTab
import com.abdullah4xx.audix.data.ListeningHistoryEntity
import com.abdullah4xx.audix.data.MusicFolder
import com.abdullah4xx.audix.data.MusicLibrary
import com.abdullah4xx.audix.data.PlaybackState
import com.abdullah4xx.audix.data.Playlist
import com.abdullah4xx.audix.data.SmartPlaylistType
import com.abdullah4xx.audix.data.Song
import com.abdullah4xx.audix.data.SortOption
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
import com.abdullah4xx.audix.ui.theme.AdaptiveCard as InkletCard
import com.abdullah4xx.audix.ui.theme.AdaptiveFilterChip as InkletFilterChip
import com.abdullah4xx.audix.ui.theme.AdaptiveIconButton as InkletIconButton
import com.abdullah4xx.audix.ui.theme.AppVisualStyle
import com.abdullah4xx.audix.ui.theme.AuxioButtonInkScope
import com.abdullah4xx.audix.ui.theme.AuxioIcon
import com.abdullah4xx.audix.ui.theme.AuxioMotion
import com.abdullah4xx.audix.ui.theme.AuxioRadius
import com.abdullah4xx.audix.ui.theme.AuxioSpace
import com.abdullah4xx.audix.ui.theme.AuxioThemedIcon
import com.abdullah4xx.audix.ui.theme.BlurAmbientBackdrop
import com.abdullah4xx.audix.ui.theme.LiquidGlassBackdropCanvas
import com.abdullah4xx.audix.ui.theme.LiquidGlassSegmentedTabBar
import com.abdullah4xx.audix.ui.theme.LocalAppVisualStyle
import com.abdullah4xx.audix.ui.theme.LocalBlurAmbientState
import com.abdullah4xx.audix.ui.theme.LocalBlurHazeState
import com.abdullah4xx.audix.ui.theme.LocalLiquidDarkProgress
import com.abdullah4xx.audix.ui.theme.LocalLiquidState
import com.abdullah4xx.audix.ui.theme.rememberLiquidSurfacePhase
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import com.abdullah4xx.audix.ui.theme.LocalAppReduceMotion
import dev.ggoggam.inklet.material3.InkletVariant

@Composable
fun LibraryScreen(
    loadState: LibraryLoadState,
    selectedTab: LibraryTab,
    settings: AuxioSettings,
    playbackState: PlaybackState,
    sortOptions: Map<LibraryTab, SortOption>,
    favoriteIds: Set<Long>,
    historyEntries: List<ListeningHistoryEntity>,
    showFavoritesOnly: Boolean,
    viewModel: AuxioViewModel,
    onRequestPermission: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val visibleTabs = settings.visibleTabs.ifEmpty { LibraryTab.entries }
    val visualStyle = LocalAppVisualStyle.current
    val isLiquid = visualStyle == AppVisualStyle.LIQUID_GLASS
    val isBlur = false

    if (isBlur) {
        val libraryHazeState = rememberHazeState()
        val blurAmbientState = LocalBlurAmbientState.current
        val density = LocalDensity.current
        var headerHeightPx by remember { mutableIntStateOf(0) }
        val headerHeightDp = with(density) { headerHeightPx.toDp() }

        Box(modifier = modifier.fillMaxSize()) {
            // Scrollable library content inside hazeSource so floating TopBar & TabBar genuinely blur items behind them
            Box(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .hazeSource(libraryHazeState),
            ) {
                BlurAmbientBackdrop(
                    ambientState = blurAmbientState,
                    modifier = Modifier.fillMaxSize(),
                )
                when (loadState) {
                    is LibraryLoadState.NeedsPermission -> {
                        InkStateMessage(
                            title = stringResource(R.string.empty_permission_title),
                            description = stringResource(R.string.empty_permission_desc),
                            actionLabel = stringResource(R.string.lbl_grant_permission),
                            onAction = onRequestPermission,
                            modifier = Modifier.fillMaxSize().padding(top = headerHeightDp, bottom = 128.dp),
                        )
                    }
                    is LibraryLoadState.Loading -> {
                        InkStateMessage(
                            title = stringResource(R.string.lbl_indexing),
                            description = stringResource(R.string.empty_loading_desc),
                            isLoading = true,
                            modifier = Modifier.fillMaxSize().padding(top = headerHeightDp, bottom = 128.dp),
                        )
                    }
                    is LibraryLoadState.Error -> {
                        InkStateMessage(
                            title = stringResource(R.string.empty_error_title),
                            description = loadState.message,
                            actionLabel = stringResource(R.string.lbl_retry),
                            onAction = { viewModel.scanLibrary() },
                            modifier = Modifier.fillMaxSize().padding(top = headerHeightDp, bottom = 128.dp),
                        )
                    }
                    is LibraryLoadState.Ready -> {
                        val library = loadState.library
                        val currentSort = sortOptions[selectedTab] ?: SortOption()
                        LibraryTabContent(
                            tab = selectedTab,
                            library = library,
                            sortOption = currentSort,
                            settings = settings,
                            playbackState = playbackState,
                            favoriteIds = favoriteIds,
                            historyEntries = historyEntries,
                            showFavoritesOnly = showFavoritesOnly,
                            viewModel = viewModel,
                            topExtraPadding = headerHeightDp,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                }
            }

            // Floating Frosted TopBar + TabBar anchored at top over scrolling content
            CompositionLocalProvider(LocalBlurHazeState provides libraryHazeState) {
                Column(
                    modifier =
                        Modifier
                            .align(Alignment.TopCenter)
                            .fillMaxWidth()
                            .onGloballyPositioned { headerHeightPx = it.size.height },
                ) {
                    AuxioTopBar(
                        title = stringResource(R.string.app_name),
                        subtitle =
                            when (loadState) {
                                is LibraryLoadState.Ready ->
                                    stringResource(R.string.fmt_song_count, loadState.library.songs.size)
                                else -> null
                            },
                        showBrandMark = true,
                        blurHazeStateOverride = libraryHazeState,
                        actions = {
                            InkletIconButton(
                                onClick = { viewModel.openSheet(ActiveSheet.Sort) },
                                variant = InkletVariant.Outline,
                                modifier = Modifier.testTag("library_sort_button"),
                                seed = 201,
                            ) {
                                AuxioThemedIcon(
                                    icon = AuxioIcon.Sort,
                                    contentDescription = stringResource(R.string.lbl_sort),
                                )
                            }
                            InkletIconButton(
                                onClick = { viewModel.scanLibrary() },
                                variant = InkletVariant.Outline,
                                modifier = Modifier.testTag("library_refresh_button"),
                                seed = 202,
                            ) {
                                AuxioThemedIcon(
                                    icon = AuxioIcon.Refresh,
                                    contentDescription = stringResource(R.string.set_reindex),
                                )
                            }
                        },
                    )
                    com.abdullah4xx.audix.ui.theme.BlurSegmentedTabBar(
                        items = visibleTabs.map { stringResource(tabLabelRes(it)) },
                        selectedIndex = visibleTabs.indexOf(selectedTab).coerceAtLeast(0),
                        onSelect = { idx -> viewModel.selectTab(visibleTabs[idx]) },
                        scrollable = visibleTabs.size > 4,
                        hazeStateOverride = libraryHazeState,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = AuxioSpace.md, vertical = AuxioSpace.xs),
                    )
                }
            }
        }
        return
    }

    if (isLiquid) {
        val libraryLiquidState = rememberLayerBackdrop()
        val d = LocalLiquidDarkProgress.current.coerceIn(0f, 1f)
        val density = LocalDensity.current
        var headerHeightPx by remember { mutableIntStateOf(0) }
        val headerHeightDp = with(density) { headerHeightPx.toDp() }
        val causticPhase = rememberLiquidSurfacePhase(active = true, periodMillis = 7600)

        Box(modifier = modifier.fillMaxSize()) {
            // Scrollable library content captured by layerBackdrop so floating TopBar & TabBar refract live items!
            Box(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .layerBackdrop(libraryLiquidState),
            ) {
                LiquidGlassBackdropCanvas(
                    isDark = d >= 0.5f,
                    phaseProvider = { causticPhase?.value ?: 0.7f },
                    modifier = Modifier.fillMaxSize(),
                )
                when (loadState) {
                    is LibraryLoadState.NeedsPermission -> {
                        InkStateMessage(
                            title = stringResource(R.string.empty_permission_title),
                            description = stringResource(R.string.empty_permission_desc),
                            actionLabel = stringResource(R.string.lbl_grant_permission),
                            onAction = onRequestPermission,
                            modifier = Modifier.fillMaxSize().padding(top = headerHeightDp, bottom = 128.dp),
                        )
                    }
                    is LibraryLoadState.Loading -> {
                        InkStateMessage(
                            title = stringResource(R.string.lbl_indexing),
                            description = stringResource(R.string.empty_loading_desc),
                            isLoading = true,
                            modifier = Modifier.fillMaxSize().padding(top = headerHeightDp, bottom = 128.dp),
                        )
                    }
                    is LibraryLoadState.Error -> {
                        InkStateMessage(
                            title = stringResource(R.string.empty_error_title),
                            description = loadState.message,
                            actionLabel = stringResource(R.string.lbl_retry),
                            onAction = { viewModel.scanLibrary() },
                            modifier = Modifier.fillMaxSize().padding(top = headerHeightDp, bottom = 128.dp),
                        )
                    }
                    is LibraryLoadState.Ready -> {
                        val library = loadState.library
                        val currentSort = sortOptions[selectedTab] ?: SortOption()
                        LibraryTabContent(
                            tab = selectedTab,
                            library = library,
                            sortOption = currentSort,
                            settings = settings,
                            playbackState = playbackState,
                            favoriteIds = favoriteIds,
                            historyEntries = historyEntries,
                            showFavoritesOnly = showFavoritesOnly,
                            viewModel = viewModel,
                            topExtraPadding = headerHeightDp,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                }
            }

            // Floating Liquid Glass TopBar + Segmented TabBar anchored at top over scrolling content
            CompositionLocalProvider(LocalLiquidState provides libraryLiquidState) {
                Column(
                    modifier =
                        Modifier
                            .align(Alignment.TopCenter)
                            .fillMaxWidth()
                            .onGloballyPositioned { headerHeightPx = it.size.height },
                ) {
                    AuxioTopBar(
                        title = stringResource(R.string.app_name),
                        subtitle =
                            when (loadState) {
                                is LibraryLoadState.Ready ->
                                    stringResource(R.string.fmt_song_count, loadState.library.songs.size)
                                else -> null
                            },
                        showBrandMark = true,
                        actions = {
                            InkletIconButton(
                                onClick = { viewModel.openSheet(ActiveSheet.Sort) },
                                variant = InkletVariant.Outline,
                                modifier = Modifier.testTag("library_sort_button"),
                                seed = 201,
                            ) {
                                AuxioThemedIcon(
                                    icon = AuxioIcon.Sort,
                                    contentDescription = stringResource(R.string.lbl_sort),
                                )
                            }
                            InkletIconButton(
                                onClick = { viewModel.scanLibrary() },
                                variant = InkletVariant.Outline,
                                modifier = Modifier.testTag("library_refresh_button"),
                                seed = 202,
                            ) {
                                AuxioThemedIcon(
                                    icon = AuxioIcon.Refresh,
                                    contentDescription = stringResource(R.string.set_reindex),
                                )
                            }
                        },
                    )
                    LiquidGlassSegmentedTabBar(
                        items = visibleTabs,
                        selectedItem = selectedTab,
                        labelProvider = { stringResource(tabLabelRes(it)) },
                        testTagProvider = { "tab_${it.name.lowercase()}" },
                        onSelect = { viewModel.selectTab(it) },
                    )
                }
            }
        }
        return
    }

    Column(modifier = modifier.fillMaxSize()) {
        AuxioTopBar(
            title = stringResource(R.string.app_name),
            subtitle =
                when (loadState) {
                    is LibraryLoadState.Ready ->
                        stringResource(R.string.fmt_song_count, loadState.library.songs.size)
                    else -> null
                },
            showBrandMark = true,
            actions = {
                InkletIconButton(
                    onClick = { viewModel.openSheet(ActiveSheet.Sort) },
                    variant = InkletVariant.Outline,
                    modifier = Modifier.testTag("library_sort_button"),
                    seed = 201,
                ) {
                    AuxioThemedIcon(
                        icon = AuxioIcon.Sort,
                        contentDescription = stringResource(R.string.lbl_sort),
                        tint = MaterialTheme.colorScheme.onSurface,
                    )
                }
                InkletIconButton(
                    onClick = { viewModel.scanLibrary() },
                    variant = InkletVariant.Outline,
                    modifier = Modifier.testTag("library_refresh_button"),
                    seed = 202,
                ) {
                    AuxioThemedIcon(
                        icon = AuxioIcon.Refresh,
                        contentDescription = stringResource(R.string.set_reindex),
                        tint = MaterialTheme.colorScheme.onSurface,
                    )
                }
            },
        )

        if (isLiquid) {
            LiquidGlassSegmentedTabBar(
                items = visibleTabs,
                selectedItem = selectedTab,
                labelProvider = { tab -> stringResource(tabLabelRes(tab)) },
                testTagProvider = { tab -> "tab_${tab.key}" },
                onSelect = { tab -> viewModel.selectTab(tab) },
                modifier = Modifier.padding(vertical = AuxioSpace.xs),
            )
        } else if (LocalAppVisualStyle.current == AppVisualStyle.MATERIAL3) {
            M3SegmentedTabBar(
                items = visibleTabs,
                selectedItem = selectedTab,
                labelProvider = { tab -> stringResource(tabLabelRes(tab)) },
                testTagProvider = { tab -> "tab_${tab.key}" },
                onSelect = { tab -> viewModel.selectTab(tab) },
                modifier = Modifier.padding(vertical = AuxioSpace.xs),
            )
        } else {
            // Library tabs built with InkletFilterChip
            LazyRow(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(vertical = AuxioSpace.sm)
                        .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
                        .drawWithContent {
                            drawContent()
                            drawRect(
                                brush =
                                    Brush.horizontalGradient(
                                        0f to Color.Transparent,
                                        0.04f to Color.Black,
                                        0.90f to Color.Black,
                                        1f to Color.Transparent,
                                    ),
                                blendMode = BlendMode.DstIn,
                            )
                        },
                contentPadding = PaddingValues(horizontal = AuxioSpace.md),
                horizontalArrangement = Arrangement.spacedBy(AuxioSpace.sm),
            ) {
                items(visibleTabs, key = { it.key }) { tab ->
                    InkletFilterChip(
                        selected = tab == selectedTab,
                        onClick = { viewModel.selectTab(tab) },
                        label = {
                            Text(
                                text = stringResource(tabLabelRes(tab)),
                                maxLines = 1,
                            )
                        },
                        cornerRadius = AuxioRadius.md,
                        modifier = Modifier.testTag("tab_${tab.key}"),
                        seed = tab.ordinal + 300,
                    )
                }
            }
        }

        when (loadState) {
            is LibraryLoadState.NeedsPermission -> {
                InkStateMessage(
                    title = stringResource(R.string.empty_permission_title),
                    description = stringResource(R.string.empty_permission_desc),
                    actionLabel = stringResource(R.string.lbl_grant_permission),
                    onAction = onRequestPermission,
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                )
            }

            is LibraryLoadState.Loading -> {
                InkStateMessage(
                    title = stringResource(R.string.lbl_indexing),
                    description = stringResource(R.string.empty_loading_desc),
                    isLoading = true,
                    modifier = Modifier.weight(1f),
                )
            }

            is LibraryLoadState.Error -> {
                InkStateMessage(
                    title = stringResource(R.string.empty_error_title),
                    description = loadState.message,
                    actionLabel = stringResource(R.string.lbl_retry),
                    onAction = { viewModel.scanLibrary() },
                    modifier = Modifier.weight(1f),
                )
            }

            is LibraryLoadState.Ready -> {
                val library = loadState.library
                val currentSort = sortOptions[selectedTab] ?: SortOption()
                LibraryTabContent(
                    tab = selectedTab,
                    library = library,
                    sortOption = currentSort,
                    settings = settings,
                    playbackState = playbackState,
                    favoriteIds = favoriteIds,
                    historyEntries = historyEntries,
                    showFavoritesOnly = showFavoritesOnly,
                    viewModel = viewModel,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun LibraryTabContent(
    tab: LibraryTab,
    library: MusicLibrary,
    sortOption: SortOption,
    settings: AuxioSettings,
    playbackState: PlaybackState,
    favoriteIds: Set<Long>,
    historyEntries: List<ListeningHistoryEntity>,
    showFavoritesOnly: Boolean,
    viewModel: AuxioViewModel,
    topExtraPadding: Dp = 0.dp,
    modifier: Modifier = Modifier,
) {
    val reduceMotion = LocalAppReduceMotion.current
    val style = LocalAppVisualStyle.current
    val isLiquid = style == AppVisualStyle.LIQUID_GLASS
    val isBlur = false
    val emptyBottomPad = if (isBlur || isLiquid) 128.dp else 0.dp
    AnimatedContent(
        targetState = tab,
        transitionSpec = {
            if (reduceMotion) {
                fadeIn(tween(1)) togetherWith fadeOut(tween(1))
            } else {
                val forward = targetState.ordinal >= initialState.ordinal
                val dir = if (forward) 1 else -1
                val isM3 = style == AppVisualStyle.MATERIAL3
                val slideSpec = if (isM3) M3ExpressiveMotion.spatialDefault() else AuxioMotion.screenSlideSpring(style)
                (fadeIn(if (isM3) M3ExpressiveMotion.effectsDefault(280) else AuxioMotion.enterTween(290)) +
                    slideInHorizontally(slideSpec) { (it * 0.28f).toInt() * dir } +
                    scaleIn(
                        if (isM3) M3ExpressiveMotion.spatialBouncy() else AuxioMotion.enterTween(290),
                        initialScale = if (isM3) 0.94f else 0.96f,
                    )) togetherWith
                    (fadeOut(AuxioMotion.exitTween(180)) +
                        slideOutHorizontally(AuxioMotion.exitTween(195)) { -(it * 0.14f).toInt() * dir } +
                        scaleOut(AuxioMotion.exitTween(180), targetScale = 0.97f))
            }
        },
        modifier = modifier,
        label = "library_tab_transition",
    ) { activeTab ->
        when (activeTab) {
        LibraryTab.SONGS -> {
            val baseSongs by
                remember(library.songs, sortOption, settings.intelligentSorting) {
                    derivedStateOf {
                        viewModel.sortedSongs(library.songs, sortOption, settings.intelligentSorting)
                    }
                }
            val songs by
                remember(baseSongs, favoriteIds, showFavoritesOnly) {
                    derivedStateOf {
                        if (showFavoritesOnly) baseSongs.filter { it.id in favoriteIds }
                        else baseSongs
                    }
                }
            if (baseSongs.isEmpty()) {
                val context = LocalContext.current
                val noLinkMsg = stringResource(R.string.msg_no_link_clipboard)
                Column(
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .padding(horizontal = AuxioSpace.lg)
                            .padding(top = topExtraPadding, bottom = emptyBottomPad),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    InkStateMessage(
                        title = stringResource(R.string.empty_songs_title),
                        description = stringResource(R.string.empty_songs_desc),
                    )
                    Spacer(modifier = Modifier.height(AuxioSpace.sm))
                    AuxioButtonInkScope {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(AuxioSpace.sm),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            InkletButton(
                                onClick = { viewModel.scanLibrary() },
                                variant = InkletVariant.Outline,
                                cornerRadius = AuxioRadius.md,
                                modifier = Modifier.testTag("empty_rescan_button"),
                                seed = 430,
                            ) {
                                AuxioThemedIcon(
                                    icon = AuxioIcon.Refresh,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.size(AuxioSpace.xs))
                                Text(stringResource(R.string.lbl_retry), maxLines = 1)
                            }
                            InkletButton(
                                onClick = {
                                    val cm = context.getSystemService(android.content.ClipboardManager::class.java)
                                    val clipText = cm?.primaryClip?.getItemAt(0)?.coerceToText(context)?.toString().orEmpty()
                                    val extracted = com.abdullah4xx.audix.data.SharedLinkParser.extractFirstSafeUrl(clipText)
                                    if (extracted != null) {
                                        viewModel.openShareLink(extracted)
                                    } else {
                                        android.widget.Toast.makeText(context, noLinkMsg, android.widget.Toast.LENGTH_SHORT).show()
                                    }
                                },
                                variant = InkletVariant.Solid,
                                cornerRadius = AuxioRadius.md,
                                modifier = Modifier.testTag("empty_paste_link_button"),
                                seed = 431,
                            ) {
                                AuxioThemedIcon(
                                    icon = AuxioIcon.Add,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.size(AuxioSpace.xs))
                                Text(stringResource(R.string.lbl_paste_link), maxLines = 1)
                            }
                        }
                    }
                }
            } else {
                val recentThree by
                    remember(historyEntries, library.songs) {
                        derivedStateOf {
                            val map = library.songs.associateBy { it.id }
                            historyEntries
                                .sortedByDescending { it.lastPlayedAtMs }
                                .mapNotNull { map[it.songId] }
                                .distinctBy { it.id }
                                .take(3)
                        }
                    }
                val blurBottomPad = if (LocalAppVisualStyle.current == AppVisualStyle.LIQUID_GLASS) 128.dp else AuxioSpace.md
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = AuxioSpace.md, end = AuxioSpace.md, top = AuxioSpace.md + topExtraPadding, bottom = blurBottomPad),
                    verticalArrangement = Arrangement.spacedBy(AuxioSpace.sm),
                ) {
                    if (!showFavoritesOnly && recentThree.isNotEmpty()) {
                        item(key = "recent_three_strip") {
                            Column(
                                modifier = Modifier.fillMaxWidth().creativeItemEntrance(0).padding(bottom = AuxioSpace.xs),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text(
                                    text = stringResource(R.string.lbl_recently_played),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 2.dp),
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(AuxioSpace.xs),
                                ) {
                                    recentThree.forEachIndexed { idx, recentSong ->
                                        InkletCard(
                                            onClick = { viewModel.playSongs(recentThree, idx, shuffle = false) },
                                            containerColor = MaterialTheme.colorScheme.surface,
                                            ink = MaterialTheme.colorScheme.outlineVariant,
                                            cornerRadius = AuxioRadius.md,
                                            seed = 450 + idx,
                                            modifier = Modifier.weight(1f).testTag("recent_quick_${recentSong.id}"),
                                        ) {
                                            Column(
                                                modifier = Modifier.fillMaxWidth().padding(8.dp),
                                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                            ) {
                                                InkCoverArt(
                                                    uri = recentSong.albumArtUri,
                                                    contentDescription = recentSong.title,
                                                    seed = 450 + idx,
                                                    round = settings.roundCovers,
                                                    modifier = Modifier.fillMaxWidth().aspectRatio(1f),
                                                    cornerRadius = AuxioRadius.sm,
                                                )
                                                Text(
                                                    text = recentSong.title,
                                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                            }
                                        }
                                    }
                                    repeat((3 - recentThree.size).coerceAtLeast(0)) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                    item(key = "songs_header_actions") {
                        Row(
                            modifier = Modifier.fillMaxWidth().creativeItemEntrance(1).padding(bottom = AuxioSpace.xs),
                            horizontalArrangement = Arrangement.spacedBy(AuxioSpace.sm),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            InkletFilterChip(
                                selected = !showFavoritesOnly,
                                onClick = { viewModel.setShowFavoritesOnly(false) },
                                label = { Text(stringResource(R.string.lbl_filter_all)) },
                                cornerRadius = AuxioRadius.md,
                                modifier = Modifier.testTag("filter_all_songs"),
                                seed = 420,
                            )
                            InkletFilterChip(
                                selected = showFavoritesOnly,
                                onClick = { viewModel.setShowFavoritesOnly(true) },
                                label = { Text(stringResource(R.string.lbl_favorites)) },
                                cornerRadius = AuxioRadius.md,
                                modifier = Modifier.testTag("filter_favorites_only"),
                                seed = 421,
                            )
                            Spacer(modifier = Modifier.weight(1f))
                            AuxioButtonInkScope {
                                InkletButton(
                                    onClick = { viewModel.playSongs(songs, 0, shuffle = true) },
                                    enabled = songs.isNotEmpty(),
                                    variant = InkletVariant.Outline,
                                    cornerRadius = AuxioRadius.md,
                                    modifier = Modifier.testTag("songs_shuffle_all"),
                                    seed = 401,
                                ) {
                                    AuxioThemedIcon(
                                        icon = AuxioIcon.Shuffle,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(modifier = Modifier.size(AuxioSpace.xs))
                                    Text(stringResource(R.string.lbl_shuffle))
                                }
                            }
                        }
                    }
                    if (songs.isEmpty()) {
                        item(key = "empty_favorites") {
                            InkStateMessage(
                                title = stringResource(R.string.empty_favorites_title),
                                description = stringResource(R.string.empty_favorites_desc),
                            )
                        }
                    } else {
                        itemsIndexed(songs, key = { _, song -> song.id }, contentType = { _, _ -> "song_row" }) { index, song ->
                            Box(
                                modifier =
                                    Modifier
                                        .animateItem()
                                        .creativeItemEntrance(index = index),
                            ) {
                                SongCardRow(
                                    song = song,
                                    isCurrent = playbackState.currentSong?.id == song.id,
                                    isPlaying = playbackState.isPlaying,
                                    roundCovers = settings.roundCovers,
                                    onClick = {
                                        viewModel.playSongs(songs, index)
                                    },
                                    onMoreClick = { viewModel.openSheet(ActiveSheet.SongMenu(song)) },
                                )
                            }
                        }
                    }
                }
            }
        }

        LibraryTab.ALBUMS -> {
            val albums by
                remember(library.albums, sortOption, settings.intelligentSorting) {
                    derivedStateOf {
                        viewModel.sortedAlbums(library.albums, sortOption, settings.intelligentSorting)
                    }
                }
            if (albums.isEmpty()) {
                InkStateMessage(
                    title = stringResource(R.string.empty_albums_title),
                    description = stringResource(R.string.empty_songs_desc),
                    modifier = Modifier.fillMaxSize().padding(top = topExtraPadding, bottom = emptyBottomPad),
                )
            } else {
                val blurBottomPad = if (LocalAppVisualStyle.current == AppVisualStyle.LIQUID_GLASS) 128.dp else AuxioSpace.md
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 156.dp),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = AuxioSpace.md, end = AuxioSpace.md, top = AuxioSpace.md + topExtraPadding, bottom = blurBottomPad),
                    horizontalArrangement = Arrangement.spacedBy(AuxioSpace.md),
                    verticalArrangement = Arrangement.spacedBy(AuxioSpace.md),
                ) {
                    itemsIndexed(albums, key = { _, album -> album.id }, contentType = { _, _ -> "album_card" }) { idx, album ->
                        Box(modifier = Modifier.animateItem().creativeItemEntrance(idx)) {
                            AlbumGridCard(
                                album = album,
                                roundCovers = settings.roundCovers,
                                onClick = { viewModel.openDetail(DetailRoute.AlbumDetail(album.id)) },
                            )
                        }
                    }
                }
            }
        }

        LibraryTab.ARTISTS -> {
            val artists by
                remember(library.artists, sortOption, settings.intelligentSorting) {
                    derivedStateOf {
                        viewModel.sortedArtists(library.artists, sortOption, settings.intelligentSorting)
                    }
                }
            if (artists.isEmpty()) {
                InkStateMessage(
                    title = stringResource(R.string.empty_artists_title),
                    description = stringResource(R.string.empty_songs_desc),
                    modifier = Modifier.fillMaxSize().padding(top = topExtraPadding, bottom = emptyBottomPad),
                )
            } else {
                val blurBottomPad = if (LocalAppVisualStyle.current == AppVisualStyle.LIQUID_GLASS) 128.dp else AuxioSpace.md
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = AuxioSpace.md, end = AuxioSpace.md, top = AuxioSpace.md + topExtraPadding, bottom = blurBottomPad),
                    verticalArrangement = Arrangement.spacedBy(AuxioSpace.sm),
                ) {
                    itemsIndexed(artists, key = { _, artist -> artist.id }, contentType = { _, _ -> "artist_row" }) { idx, artist ->
                        Box(modifier = Modifier.animateItem().creativeItemEntrance(idx)) {
                            ArtistCardRow(
                                artist = artist,
                                roundCovers = settings.roundCovers,
                                onClick = { viewModel.openDetail(DetailRoute.ArtistDetail(artist.id)) },
                            )
                        }
                    }
                }
            }
        }

        LibraryTab.GENRES -> {
            val genres by
                remember(library.genres, sortOption, settings.intelligentSorting) {
                    derivedStateOf {
                        viewModel.sortedGenres(library.genres, sortOption, settings.intelligentSorting)
                    }
                }
            if (genres.isEmpty()) {
                InkStateMessage(
                    title = stringResource(R.string.empty_genres_title),
                    description = stringResource(R.string.empty_songs_desc),
                    modifier = Modifier.fillMaxSize().padding(top = topExtraPadding, bottom = emptyBottomPad),
                )
            } else {
                val blurBottomPad = if (LocalAppVisualStyle.current == AppVisualStyle.LIQUID_GLASS) 128.dp else AuxioSpace.md
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = AuxioSpace.md, end = AuxioSpace.md, top = AuxioSpace.md + topExtraPadding, bottom = blurBottomPad),
                    verticalArrangement = Arrangement.spacedBy(AuxioSpace.sm),
                ) {
                    itemsIndexed(genres, key = { _, genre -> genre.name }, contentType = { _, _ -> "genre_row" }) { idx, genre ->
                        Box(modifier = Modifier.animateItem().creativeItemEntrance(idx)) {
                            GenreCardRow(
                                genre = genre,
                                onClick = { viewModel.openDetail(DetailRoute.GenreDetail(genre.name)) },
                            )
                        }
                    }
                }
            }
        }

        LibraryTab.FOLDERS -> {
            val folders by
                remember(library.folders, sortOption, settings.intelligentSorting) {
                    derivedStateOf {
                        viewModel.sortedFolders(library.folders, sortOption, settings.intelligentSorting)
                    }
                }
            if (folders.isEmpty()) {
                InkStateMessage(
                    title = stringResource(R.string.empty_folders_title),
                    description = stringResource(R.string.empty_folders_desc),
                    modifier = Modifier.fillMaxSize().padding(top = topExtraPadding, bottom = emptyBottomPad),
                )
            } else {
                val blurBottomPad = if (LocalAppVisualStyle.current == AppVisualStyle.LIQUID_GLASS) 128.dp else AuxioSpace.md
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = AuxioSpace.md, end = AuxioSpace.md, top = AuxioSpace.md + topExtraPadding, bottom = blurBottomPad),
                    verticalArrangement = Arrangement.spacedBy(AuxioSpace.sm),
                ) {
                    itemsIndexed(folders, key = { _, folder -> folder.path }, contentType = { _, _ -> "folder_row" }) { idx, folder ->
                        Box(modifier = Modifier.animateItem().creativeItemEntrance(idx)) {
                            FolderCardRow(
                                folder = folder,
                                roundCovers = settings.roundCovers,
                                onClick = { viewModel.openDetail(DetailRoute.FolderDetail(folder.path)) },
                            )
                        }
                    }
                }
            }
        }

        LibraryTab.PLAYLISTS -> {
            val playlists by
                remember(library.playlists, sortOption, settings.intelligentSorting) {
                    derivedStateOf {
                        viewModel.sortedPlaylists(library.playlists, sortOption, settings.intelligentSorting)
                    }
                }
            val songIdSet = remember(library.songs) { library.songs.map { it.id }.toHashSet() }
            val recentCount = remember(historyEntries, songIdSet) { historyEntries.count { it.songId in songIdSet }.coerceAtMost(50) }
            val mostPlayedCount = remember(historyEntries, songIdSet) { historyEntries.count { it.playCount > 0 && it.songId in songIdSet }.coerceAtMost(50) }
            val recentAddedCount = remember(library.songs) { library.songs.size.coerceAtMost(50) }
            val favCount = remember(favoriteIds, songIdSet) { favoriteIds.count { it in songIdSet } }
            val recitationsCount =
                remember(library.songs) {
                    library.songs.count { com.abdullah4xx.audix.playback.QuranRecitationGuard.isProtectedRecitation(it) }
                }
            val blurBottomPad = if (LocalAppVisualStyle.current == AppVisualStyle.LIQUID_GLASS) 128.dp else AuxioSpace.md
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = AuxioSpace.md, end = AuxioSpace.md, top = AuxioSpace.md + topExtraPadding, bottom = blurBottomPad),
                verticalArrangement = Arrangement.spacedBy(AuxioSpace.sm),
            ) {
                item(key = "smart_lists_header") {
                    Text(
                        text = stringResource(R.string.lbl_smart_lists),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.creativeItemEntrance(0).padding(horizontal = AuxioSpace.xs, vertical = AuxioSpace.xs),
                    )
                }
                item(key = "smart_lists_row_1") {
                    Row(
                        modifier = Modifier.fillMaxWidth().creativeItemEntrance(1),
                        horizontalArrangement = Arrangement.spacedBy(AuxioSpace.sm),
                    ) {
                        SmartListTile(
                            title = stringResource(R.string.lbl_recently_played),
                            count = recentCount,
                            icon = AuxioIcon.Timer,
                            seed = 510,
                            testTag = "smart_playlist_${SmartPlaylistType.RECENTLY_PLAYED.key}",
                            onClick = {
                                viewModel.openDetail(DetailRoute.SmartPlaylistDetail(SmartPlaylistType.RECENTLY_PLAYED))
                            },
                            modifier = Modifier.weight(1f),
                        )
                        SmartListTile(
                            title = stringResource(R.string.lbl_most_played),
                            count = mostPlayedCount,
                            icon = AuxioIcon.GraphicEq,
                            seed = 511,
                            testTag = "smart_playlist_${SmartPlaylistType.MOST_PLAYED.key}",
                            onClick = {
                                viewModel.openDetail(DetailRoute.SmartPlaylistDetail(SmartPlaylistType.MOST_PLAYED))
                            },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
                item(key = "smart_lists_row_2") {
                    Row(
                        modifier = Modifier.fillMaxWidth().creativeItemEntrance(2),
                        horizontalArrangement = Arrangement.spacedBy(AuxioSpace.sm),
                    ) {
                        SmartListTile(
                            title = stringResource(R.string.lbl_recently_added),
                            count = recentAddedCount,
                            icon = AuxioIcon.LibraryMusic,
                            seed = 512,
                            testTag = "smart_playlist_${SmartPlaylistType.RECENTLY_ADDED.key}",
                            onClick = {
                                viewModel.openDetail(DetailRoute.SmartPlaylistDetail(SmartPlaylistType.RECENTLY_ADDED))
                            },
                            modifier = Modifier.weight(1f),
                        )
                        SmartListTile(
                            title = stringResource(R.string.lbl_favorites),
                            count = favCount,
                            icon = AuxioIcon.Favorite,
                            seed = 513,
                            testTag = "smart_playlist_${SmartPlaylistType.FAVORITES.key}",
                            onClick = {
                                viewModel.openDetail(DetailRoute.SmartPlaylistDetail(SmartPlaylistType.FAVORITES))
                            },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
                if (recitationsCount > 0) {
                    item(key = "smart_lists_recitations") {
                        SmartListTile(
                            title = stringResource(R.string.lbl_recitations),
                            count = recitationsCount,
                            icon = AuxioIcon.MusicNote,
                            seed = 515,
                            testTag = "smart_playlist_${SmartPlaylistType.RECITATIONS.key}",
                            onClick = {
                                viewModel.openDetail(DetailRoute.SmartPlaylistDetail(SmartPlaylistType.RECITATIONS))
                            },
                            modifier = Modifier.fillMaxWidth().creativeItemEntrance(3),
                        )
                    }
                }
                item(key = "listening_stats_entry") {
                    val totalListenMs = remember(historyEntries) { historyEntries.sumOf { it.totalListenMs } }
                    val totalPlays = remember(historyEntries) { historyEntries.sumOf { it.playCount } }
                    InkletCard(
                        modifier = Modifier.fillMaxWidth().creativeItemEntrance(4).testTag("listening_stats_card"),
                        onClick = { viewModel.openSheet(ActiveSheet.ListeningStats) },
                        containerColor = MaterialTheme.colorScheme.surface,
                        ink = MaterialTheme.colorScheme.outlineVariant,
                        cornerRadius = AuxioRadius.md,
                        seed = 514,
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = AuxioSpace.md, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(AuxioSpace.md),
                        ) {
                            AuxioThemedIcon(
                                icon = AuxioIcon.Stats,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp),
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.lbl_listening_stats),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = "${formatDuration(totalListenMs)} • ${stringResource(R.string.fmt_plays_count, totalPlays)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                )
                            }
                            AuxioThemedIcon(
                                icon = AuxioIcon.ChevronRight,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
                item(key = "create_playlist_action") {
                    Spacer(modifier = Modifier.height(AuxioSpace.xs))
                    AuxioButtonInkScope {
                        InkletButton(
                            onClick = { viewModel.openSheet(ActiveSheet.NewPlaylist) },
                            variant = InkletVariant.Solid,
                            cornerRadius = AuxioRadius.md,
                            modifier = Modifier.fillMaxWidth().creativeItemEntrance(5).testTag("create_playlist_button"),
                            seed = 501,
                        ) {
                            AuxioThemedIcon(
                                icon = AuxioIcon.Add,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.size(AuxioSpace.xs))
                            Text(stringResource(R.string.lbl_new_playlist))
                        }
                    }
                }
                if (playlists.isEmpty()) {
                    item(key = "empty_playlists") {
                        InkStateMessage(
                            title = stringResource(R.string.empty_playlists_title),
                            description = stringResource(R.string.empty_playlists_desc),
                        )
                    }
                } else {
                    itemsIndexed(playlists, key = { _, playlist -> playlist.id }, contentType = { _, _ -> "playlist_row" }) { idx, playlist ->
                        Box(modifier = Modifier.animateItem().creativeItemEntrance(idx)) {
                            PlaylistCardRow(
                                playlist = playlist,
                                onClick = {
                                    viewModel.openDetail(DetailRoute.PlaylistDetail(playlist.id))
                                },
                                onMoreClick = {
                                    viewModel.openSheet(ActiveSheet.RenamePlaylist(playlist))
                                },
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
private fun SmartListTile(
    title: String,
    count: Int,
    icon: AuxioIcon,
    seed: Int,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    InkletCard(
        modifier = modifier.testTag(testTag),
        onClick = onClick,
        containerColor = MaterialTheme.colorScheme.surface,
        ink = MaterialTheme.colorScheme.outlineVariant,
        cornerRadius = AuxioRadius.md,
        seed = seed,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = AuxioSpace.md, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AuxioSpace.sm),
        ) {
            AuxioThemedIcon(
                icon = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp),
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = stringResource(R.string.fmt_song_count, count),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
fun AlbumGridCard(
    album: Album,
    roundCovers: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val seed = remember(album.id) { album.id.hashCode() + 17 }
    InkletCard(
        modifier = modifier.fillMaxWidth().testTag("album_card_${album.id}"),
        onClick = onClick,
        containerColor = MaterialTheme.colorScheme.surface,
        ink = MaterialTheme.colorScheme.outlineVariant,
        cornerRadius = AuxioRadius.md,
        seed = seed,
    ) {
        Column(modifier = Modifier.padding(AuxioSpace.sm)) {
            InkCoverArt(
                uri = album.albumArtUri,
                contentDescription = album.title,
                seed = seed,
                round = roundCovers,
                modifier = Modifier.fillMaxWidth().aspectRatio(1f),
                cornerRadius = AuxioRadius.sm,
            )
            Spacer(modifier = Modifier.height(AuxioSpace.sm))
            Text(
                text = album.title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = album.artist,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text =
                    if (album.year > 0) {
                        "${album.year} • ${stringResource(R.string.fmt_song_count, album.songCount)}"
                    } else {
                        stringResource(R.string.fmt_song_count, album.songCount)
                    },
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
        }
    }
}

@Composable
fun ArtistCardRow(
    artist: Artist,
    roundCovers: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val seed = remember(artist.id) { artist.id.hashCode() + 29 }
    InkletCard(
        modifier = modifier.fillMaxWidth().testTag("artist_card_${artist.id}"),
        onClick = onClick,
        containerColor = MaterialTheme.colorScheme.surface,
        ink = MaterialTheme.colorScheme.outlineVariant,
        cornerRadius = AuxioRadius.md,
        seed = seed,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(AuxioSpace.md),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AuxioSpace.md),
        ) {
            InkCoverArt(
                uri = artist.albumArtUri,
                contentDescription = artist.name,
                seed = seed,
                round = roundCovers,
                modifier = Modifier.size(48.dp),
                cornerRadius = AuxioRadius.lg,
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = artist.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text =
                        stringResource(
                            R.string.fmt_artist_meta,
                            artist.albums.size,
                            artist.songs.size,
                        ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                )
            }
            Text(
                text = formatDuration(artist.totalDurationMs),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
fun GenreCardRow(
    genre: Genre,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val seed = remember(genre.name) { genre.name.hashCode() }
    InkletCard(
        modifier = modifier.fillMaxWidth().testTag("genre_card_${genre.name}"),
        onClick = onClick,
        containerColor = MaterialTheme.colorScheme.surface,
        ink = MaterialTheme.colorScheme.outlineVariant,
        cornerRadius = AuxioRadius.md,
        seed = seed,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(AuxioSpace.md),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = genre.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = stringResource(R.string.fmt_song_count, genre.songs.size),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(
                text = formatDuration(genre.totalDurationMs),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
fun PlaylistCardRow(
    playlist: Playlist,
    onClick: () -> Unit,
    onMoreClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val seed = remember(playlist.id) { playlist.id.hashCode() + 41 }
    InkletCard(
        modifier = modifier.fillMaxWidth().testTag("playlist_card_${playlist.id}"),
        onClick = onClick,
        containerColor = MaterialTheme.colorScheme.surface,
        ink = MaterialTheme.colorScheme.outlineVariant,
        cornerRadius = AuxioRadius.md,
        seed = seed,
    ) {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = AuxioSpace.md, vertical = AuxioSpace.sm),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AuxioSpace.md),
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = playlist.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = stringResource(R.string.fmt_song_count, playlist.songIds.size),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            InkletIconButton(
                onClick = onMoreClick,
                variant = InkletVariant.Outline,
                modifier = Modifier.testTag("playlist_edit_${playlist.id}"),
            ) {
                AuxioThemedIcon(
                    icon = AuxioIcon.MoreVert,
                    contentDescription = stringResource(R.string.cd_more_options),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
fun FolderCardRow(
    folder: MusicFolder,
    roundCovers: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val seed = remember(folder.path) { folder.path.hashCode() }
    InkletCard(
        modifier = modifier.fillMaxWidth().testTag("folder_card_${folder.name}"),
        onClick = onClick,
        containerColor = MaterialTheme.colorScheme.surface,
        ink = MaterialTheme.colorScheme.outlineVariant,
        cornerRadius = AuxioRadius.md,
        seed = seed,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(AuxioSpace.md),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AuxioSpace.md),
        ) {
            InkCoverArt(
                uri = folder.albumArtUri,
                contentDescription = folder.name,
                seed = seed,
                round = roundCovers,
                modifier = Modifier.size(48.dp),
                cornerRadius = AuxioRadius.sm,
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = folder.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${stringResource(R.string.fmt_song_count, folder.songs.size)} • ${folder.path}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text(
                text = formatDuration(folder.totalDurationMs),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

fun tabLabelRes(tab: LibraryTab): Int =
    when (tab) {
        LibraryTab.SONGS -> R.string.lbl_songs
        LibraryTab.ALBUMS -> R.string.lbl_albums
        LibraryTab.ARTISTS -> R.string.lbl_artists
        LibraryTab.GENRES -> R.string.lbl_genres
        LibraryTab.FOLDERS -> R.string.lbl_folders
        LibraryTab.PLAYLISTS -> R.string.lbl_playlists
    }
