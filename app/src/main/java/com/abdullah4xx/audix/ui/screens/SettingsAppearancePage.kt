package com.abdullah4xx.audix.ui.screens

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.abdullah4xx.audix.R
import com.abdullah4xx.audix.data.AuxioSettings
import com.abdullah4xx.audix.data.CustomWallpaperStore
import com.abdullah4xx.audix.ui.AuxioViewModel
import com.abdullah4xx.audix.ui.components.AuxioTopBar
import com.abdullah4xx.audix.ui.components.creativeItemEntrance
import com.abdullah4xx.audix.ui.theme.AdaptiveCard
import com.abdullah4xx.audix.ui.theme.AdaptiveSlider
import com.abdullah4xx.audix.ui.theme.AdaptiveToggle
import com.abdullah4xx.audix.ui.theme.AppBackground
import com.abdullah4xx.audix.ui.theme.AppVisualStyle
import com.abdullah4xx.audix.ui.theme.AuxioIcon
import com.abdullah4xx.audix.ui.theme.AuxioSpace
import com.abdullah4xx.audix.ui.theme.AuxioThemedIcon
import com.abdullah4xx.audix.ui.theme.BlurFloatingTopBarScaffold
import com.abdullah4xx.audix.ui.theme.LocalAppVisualStyle
import com.abdullah4xx.audix.ui.theme.LocalLiquidDarkProgress

@Composable
internal fun UiSettingsPage(
    settings: AuxioSettings,
    viewModel: AuxioViewModel,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    BlurFloatingTopBarScaffold(
        topBar = { haze ->
            AuxioTopBar(title = stringResource(R.string.set_ui), showBack = true, blurHazeStateOverride = haze, onBack = onBack)
        },
    ) { topPad ->
        val visualStyle = LocalAppVisualStyle.current
        val bottomPad =
            if (visualStyle == AppVisualStyle.LIQUID_GLASS) 128.dp
            else 96.dp
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = AuxioSpace.lg, end = AuxioSpace.lg, top = AuxioSpace.md + topPad, bottom = bottomPad),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(key = "sec_mode") {
                SettingSectionHeader(
                    title = stringResource(R.string.set_theme),
                    modifier = Modifier.creativeItemEntrance(0),
                )
            }
            item(key = "theme_selector") {
                Box(modifier = Modifier.creativeItemEntrance(1)) {
                    AppearanceModeSelector(
                        selectedMode = settings.themeMode,
                        onSelect = { chosen ->
                            viewModel.updateSettings { it.copy(themeMode = chosen) }
                        },
                    )
                }
            }
            item(key = "sec_visual_style") {
                SettingSectionHeader(
                    title = stringResource(R.string.set_visual_style),
                    modifier = Modifier.creativeItemEntrance(2),
                )
            }
            item(key = "visual_style_grid") {
                Box(modifier = Modifier.creativeItemEntrance(3)) {
                    VisualStylePreviewGrid(
                        selectedStyle = settings.visualStyle,
                        onSelect = { chosen ->
                            viewModel.updateSettings { it.copy(visualStyle = chosen) }
                        },
                    )
                }
            }
            item(key = "m3_accent_picker") {
                AnimatedVisibility(
                    visible = settings.visualStyle == AppVisualStyle.MATERIAL3,
                    enter = expandVertically() + fadeIn(tween(220)),
                    exit = shrinkVertically() + fadeOut(tween(150)),
                ) {
                    M3AccentColorCard(
                        accentKey = settings.m3AccentKey,
                        onSelectAccentKey = { key ->
                            viewModel.updateSettings { it.copy(m3AccentKey = key) }
                        },
                    )
                }
            }
            item(key = "custom_wallpaper_card") {
                WallpaperSettingsCard(
                    wallpaperPath = settings.customWallpaperPath,
                    wallpaperDim = settings.customWallpaperDim,
                    wallpaperEnabled = settings.customWallpaperEnabled,
                    applyAllThemes = settings.customWallpaperAllThemes,
                    onToggleEnabled = { enabled ->
                        viewModel.updateSettings { it.copy(customWallpaperEnabled = enabled) }
                    },
                    onToggleAllThemes = { allThemes ->
                        viewModel.updateSettings { it.copy(customWallpaperAllThemes = allThemes) }
                    },
                    onPickWallpaper = { uri ->
                        val errMsg = context.getString(R.string.set_wallpaper_error)
                        viewModel.setCustomWallpaper(uri) { ok ->
                            if (ok) {
                                AppBackground.remove(context)
                            } else {
                                Toast.makeText(context, errMsg, Toast.LENGTH_SHORT).show()
                            }
                        }
                    },
                    onRemoveWallpaper = {
                        AppBackground.remove(context)
                        viewModel.clearCustomWallpaper()
                    },
                    onDimChange = { dim -> viewModel.setCustomWallpaperDim(dim) },
                    modifier = Modifier.creativeItemEntrance(4),
                )
            }
            item(key = "display_toggles_card") {
                DisplayCompactTogglesCard(
                    roundCovers = settings.roundCovers,
                    reduceMotion = settings.reduceMotion,
                    onToggleRoundCovers = { checked ->
                        viewModel.updateSettings { it.copy(roundCovers = checked) }
                    },
                    onToggleReduceMotion = { checked ->
                        viewModel.updateSettings { it.copy(reduceMotion = checked) }
                    },
                    modifier = Modifier.creativeItemEntrance(5),
                )
            }
        }
    }
}

@Composable
private fun WallpaperSettingsCard(
    wallpaperPath: String,
    wallpaperDim: Float,
    wallpaperEnabled: Boolean,
    applyAllThemes: Boolean,
    onToggleEnabled: (Boolean) -> Unit,
    onToggleAllThemes: (Boolean) -> Unit,
    onPickWallpaper: (Uri) -> Unit,
    onRemoveWallpaper: () -> Unit,
    onDimChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val isDark = LocalLiquidDarkProgress.current >= 0.5f
    val primary = MaterialTheme.colorScheme.primary
    val photoPickerLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.PickVisualMedia(),
        ) { uri ->
            if (uri != null) {
                onPickWallpaper(uri)
            }
        }
    val documentFallbackLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.OpenDocument(),
        ) { uri ->
            if (uri != null) {
                onPickWallpaper(uri)
            }
        }
    val wallpaperModel =
        remember(wallpaperPath) {
            CustomWallpaperStore.resolveModel(wallpaperPath)
        }
    var localDim by remember(wallpaperDim) { mutableFloatStateOf(wallpaperDim.coerceIn(0f, 0.78f)) }
    val thumbShape = remember { RoundedCornerShape(12.dp) }
    val pickPhoto = {
        runCatching {
            photoPickerLauncher.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
            )
        }.onFailure {
            runCatching {
                documentFallbackLauncher.launch(arrayOf("image/*"))
            }.onFailure {
                Toast.makeText(context, context.getString(R.string.set_wallpaper_error), Toast.LENGTH_SHORT).show()
            }
        }
        Unit
    }

    AdaptiveCard(
        modifier = modifier.fillMaxWidth().testTag("settings_wallpaper_card"),
        containerColor = MaterialTheme.colorScheme.surface,
        ink = MaterialTheme.colorScheme.outlineVariant,
        cornerRadius = 20.dp,
        seed = 2048,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier =
                        Modifier
                            .size(44.dp)
                            .clip(thumbShape)
                            .background(primary.copy(alpha = if (isDark) 0.16f else 0.10f))
                            .border(
                                0.75.dp,
                                if (wallpaperModel != null) primary.copy(alpha = 0.55f)
                                else MaterialTheme.colorScheme.outlineVariant,
                                thumbShape,
                            )
                            .clickable(onClick = pickPhoto),
                    contentAlignment = Alignment.Center,
                ) {
                    if (wallpaperModel != null) {
                        AsyncImage(
                            model =
                                remember(wallpaperModel, context) {
                                    ImageRequest.Builder(context)
                                        .data(wallpaperModel)
                                        .crossfade(true)
                                        .build()
                                },
                            contentDescription = stringResource(R.string.cd_wallpaper_preview),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize().alpha(if (wallpaperEnabled) 1f else 0.45f),
                        )
                    } else {
                        AuxioThemedIcon(
                            icon = AuxioIcon.Palette,
                            contentDescription = null,
                            tint = primary,
                            modifier = Modifier.size(19.dp),
                        )
                    }
                }

                Text(
                    text = stringResource(R.string.set_wallpaper_title),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )

                // Compact inline Choose / Change pill button (replaces the tall full-width row)
                Box(
                    modifier =
                        Modifier
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .clickable(onClick = pickPhoto)
                            .testTag("wallpaper_pick_button"),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier =
                            Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(primary.copy(alpha = if (isDark) 0.16f else 0.10f))
                                .border(
                                    1.dp,
                                    primary.copy(alpha = 0.36f),
                                    RoundedCornerShape(999.dp),
                                )
                                .padding(horizontal = 12.dp, vertical = 7.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text =
                                stringResource(
                                    if (wallpaperModel != null) R.string.set_wallpaper_change
                                    else R.string.set_wallpaper_pick,
                                ),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Medium),
                            color = primary,
                            maxLines = 1,
                        )
                    }
                }

                AdaptiveToggle(
                    checked = wallpaperEnabled,
                    onCheckedChange = onToggleEnabled,
                    modifier = Modifier.testTag("wallpaper_enabled_toggle"),
                    seed = 2047,
                )
            }

            AnimatedVisibility(
                visible = wallpaperModel != null,
                enter = expandVertically() + fadeIn(tween(180)),
                exit = shrinkVertically() + fadeOut(tween(130)),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (wallpaperEnabled) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = stringResource(R.string.set_wallpaper_dim),
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Medium),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Text(
                                    text = "${(localDim * 100f).toInt()}%",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.SemiBold,
                                        fontFeatureSettings = "tnum",
                                    ),
                                    color = primary,
                                )
                            }
                            AdaptiveSlider(
                                value = localDim,
                                onValueChange = { localDim = it.coerceIn(0f, 0.78f) },
                                onValueChangeFinished = { onDimChange(localDim) },
                                valueRange = 0f..0.78f,
                                modifier = Modifier.fillMaxWidth().testTag("wallpaper_dim_slider"),
                            )
                        }
                    } else {
                        Text(
                            text = stringResource(R.string.set_wallpaper_remove),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f),
                        )
                    }

                    Box(
                        modifier =
                            Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable(onClick = onRemoveWallpaper)
                                .testTag("wallpaper_remove_button"),
                        contentAlignment = Alignment.Center,
                    ) {
                        AuxioThemedIcon(
                            icon = AuxioIcon.Delete,
                            contentDescription = stringResource(R.string.set_wallpaper_remove),
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(19.dp),
                        )
                    }
                }
            }

            Box(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
            )

            CompactToggleLine(
                title = stringResource(R.string.set_wallpaper_all_themes_title),
                checked = applyAllThemes,
                onCheckedChange = onToggleAllThemes,
                testTag = "setting_wallpaper_all_themes",
                seed = 2051,
            )
        }
    }
}

@Composable
private fun DisplayCompactTogglesCard(
    roundCovers: Boolean,
    reduceMotion: Boolean,
    onToggleRoundCovers: (Boolean) -> Unit,
    onToggleReduceMotion: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    AdaptiveCard(
        modifier = modifier.fillMaxWidth(),
        containerColor = MaterialTheme.colorScheme.surface,
        ink = MaterialTheme.colorScheme.outlineVariant,
        cornerRadius = 20.dp,
        seed = 2002,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp),
        ) {
            CompactToggleLine(
                title = stringResource(R.string.set_round_mode),
                checked = roundCovers,
                onCheckedChange = onToggleRoundCovers,
                testTag = "setting_round_covers",
                seed = 2002,
            )
            Box(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
            )
            CompactToggleLine(
                title = stringResource(R.string.set_reduce_motion),
                checked = reduceMotion,
                onCheckedChange = onToggleReduceMotion,
                testTag = "setting_reduce_motion",
                seed = 2003,
            )
        }
    }
}

@Composable
private fun CompactToggleLine(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String,
    seed: Int,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .heightIn(min = 50.dp)
                .clickable { onCheckedChange(!checked) }
                .testTag(testTag),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Medium),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f).padding(end = 12.dp),
        )
        AdaptiveToggle(
            checked = checked,
            onCheckedChange = onCheckedChange,
            seed = seed,
        )
    }
}
