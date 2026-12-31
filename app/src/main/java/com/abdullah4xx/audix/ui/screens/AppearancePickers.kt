package com.abdullah4xx.audix.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.abdullah4xx.audix.R
import com.abdullah4xx.audix.ui.components.ThemeOrbAvatar
import com.abdullah4xx.audix.ui.theme.AdaptiveCard
import com.abdullah4xx.audix.ui.theme.AdaptiveSlider
import com.abdullah4xx.audix.ui.theme.AppVisualStyle
import com.abdullah4xx.audix.ui.theme.AuxioIcon
import com.abdullah4xx.audix.ui.theme.AuxioThemedIcon
import com.abdullah4xx.audix.ui.theme.LiquidGlassHaptics
import com.abdullah4xx.audix.ui.theme.LocalLiquidDarkProgress
import com.abdullah4xx.audix.ui.theme.M3AccentPalettes
import com.abdullah4xx.audix.ui.theme.ThemeMode
import com.abdullah4xx.audix.ui.theme.m3ExpressivePressScale

/**
 * Symmetrical 3-column segmented selector matching [AppearanceModeSelector] so
 * Material 3, Liquid Glass, and Inklet share equal width and clean rhythm.
 */
@Composable
fun VisualStylePreviewGrid(
    selectedStyle: AppVisualStyle,
    onSelect: (AppVisualStyle) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isDark = LocalLiquidDarkProgress.current >= 0.5f
    AdaptiveCard(
        modifier = modifier.fillMaxWidth(),
        containerColor = MaterialTheme.colorScheme.surface,
        ink = MaterialTheme.colorScheme.outlineVariant,
        cornerRadius = 20.dp,
        seed = 2401,
    ) {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            StyleSegmentTile(
                style = AppVisualStyle.MATERIAL3,
                title = stringResource(R.string.set_style_m3),
                selected = selectedStyle == AppVisualStyle.MATERIAL3,
                isDark = isDark,
                onClick = { onSelect(AppVisualStyle.MATERIAL3) },
                modifier = Modifier.weight(1f),
            )
            StyleSegmentTile(
                style = AppVisualStyle.LIQUID_GLASS,
                title = stringResource(R.string.set_style_liquid),
                selected = selectedStyle == AppVisualStyle.LIQUID_GLASS,
                isDark = isDark,
                onClick = { onSelect(AppVisualStyle.LIQUID_GLASS) },
                modifier = Modifier.weight(1f),
            )
            StyleSegmentTile(
                style = AppVisualStyle.INKLET,
                title = stringResource(R.string.set_style_inklet),
                selected = selectedStyle == AppVisualStyle.INKLET,
                isDark = isDark,
                onClick = { onSelect(AppVisualStyle.INKLET) },
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun StyleSegmentTile(
    style: AppVisualStyle,
    title: String,
    selected: Boolean,
    isDark: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val view = LocalView.current
    val primary = MaterialTheme.colorScheme.primary
    val bg by animateColorAsState(
        targetValue =
            if (selected) primary.copy(alpha = if (isDark) 0.22f else 0.13f)
            else Color.Transparent,
        animationSpec = tween(180),
        label = "style_seg_bg",
    )
    val contentColor by animateColorAsState(
        targetValue =
            if (selected) primary
            else MaterialTheme.colorScheme.onSurfaceVariant,
        animationSpec = tween(180),
        label = "style_seg_fg",
    )
    val shape = remember { RoundedCornerShape(14.dp) }
    val interaction = remember { MutableInteractionSource() }

    Column(
        modifier =
            modifier
                .m3ExpressivePressScale(interaction, pressedScale = 0.94f)
                .heightIn(min = 68.dp)
                .clip(shape)
                .background(bg)
                .then(
                    if (selected) Modifier.border(1.dp, primary.copy(alpha = 0.42f), shape)
                    else Modifier,
                )
                .clickable(
                    interactionSource = interaction,
                    indication = null,
                    role = Role.RadioButton,
                    onClick = {
                        LiquidGlassHaptics.tap(view)
                        onClick()
                    },
                )
                .semantics { this.selected = selected }
                .padding(horizontal = 6.dp, vertical = 10.dp)
                .testTag("style_option_${style.name.lowercase()}"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterVertically),
    ) {
        ThemeOrbAvatar(
            orbStyle = style,
            isDark = isDark,
            isCurrent = false,
            sizeDp = 26.dp,
        )
        Text(
            text = title,
            style =
                MaterialTheme.typography.labelMedium.copy(
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                ),
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
        )
    }
}

/**
 * Compact Material 3 color card:
 * - Single header row with title + Dynamic chip
 * - Clean swatch row (8 curated presets + 1 rainbow dot that expands the hue slider on demand)
 */
@Composable
fun M3AccentColorCard(
    accentKey: String,
    onSelectAccentKey: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val view = LocalView.current
    val isDark = LocalLiquidDarkProgress.current >= 0.5f
    val primary = MaterialTheme.colorScheme.primary
    val isDynamicSelected = accentKey == M3AccentPalettes.KEY_DYNAMIC || accentKey.isBlank()
    val isCustomSelected = M3AccentPalettes.isCustomKey(accentKey)
    val customSeed = remember(accentKey) {
        if (isCustomSelected) M3AccentPalettes.resolveSeedColor(accentKey) else null
    }
    var customExpanded by remember(isCustomSelected) { mutableStateOf(isCustomSelected) }
    var customHue by remember(accentKey) {
        mutableFloatStateOf(customSeed?.let { M3AccentPalettes.hueFromColor(it) } ?: 182f)
    }
    val previewCustomColor = remember(customHue) { M3AccentPalettes.colorFromHue(customHue) }
    val spectrumBrush = remember {
        Brush.horizontalGradient(
            listOf(
                M3AccentPalettes.colorFromHue(0f, 0.72f, 0.52f),
                M3AccentPalettes.colorFromHue(60f, 0.72f, 0.50f),
                M3AccentPalettes.colorFromHue(120f, 0.64f, 0.44f),
                M3AccentPalettes.colorFromHue(180f, 0.68f, 0.44f),
                M3AccentPalettes.colorFromHue(240f, 0.70f, 0.56f),
                M3AccentPalettes.colorFromHue(300f, 0.68f, 0.52f),
                M3AccentPalettes.colorFromHue(360f, 0.72f, 0.52f),
            ),
        )
    }
    val sweepSpectrum = remember {
        Brush.sweepGradient(
            listOf(
                M3AccentPalettes.colorFromHue(0f, 0.76f, 0.56f),
                M3AccentPalettes.colorFromHue(90f, 0.70f, 0.48f),
                M3AccentPalettes.colorFromHue(180f, 0.70f, 0.48f),
                M3AccentPalettes.colorFromHue(270f, 0.72f, 0.58f),
                M3AccentPalettes.colorFromHue(360f, 0.76f, 0.56f),
            ),
        )
    }

    AdaptiveCard(
        modifier = modifier.fillMaxWidth().testTag("m3_accent_card"),
        containerColor = MaterialTheme.colorScheme.surface,
        ink = MaterialTheme.colorScheme.outlineVariant,
        cornerRadius = 20.dp,
        seed = 2440,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = stringResource(R.string.set_m3_accent_title),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Box(
                    modifier =
                        Modifier
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .clickable(role = Role.RadioButton) {
                                LiquidGlassHaptics.tap(view)
                                customExpanded = false
                                onSelectAccentKey(M3AccentPalettes.KEY_DYNAMIC)
                            }
                            .semantics { selected = isDynamicSelected }
                            .testTag("m3_accent_dynamic"),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier =
                            Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(
                                    if (isDynamicSelected) primary.copy(alpha = if (isDark) 0.22f else 0.13f)
                                    else Color.Transparent,
                                )
                                .border(
                                    1.dp,
                                    if (isDynamicSelected) primary.copy(alpha = 0.55f)
                                    else MaterialTheme.colorScheme.outlineVariant,
                                    RoundedCornerShape(999.dp),
                                )
                                .padding(horizontal = 14.dp, vertical = 7.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = stringResource(R.string.set_m3_accent_dynamic),
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = if (isDynamicSelected) FontWeight.SemiBold else FontWeight.Medium,
                            ),
                            color = if (isDynamicSelected) primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                        )
                    }
                }
            }

            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val swatchCd = stringResource(R.string.cd_m3_accent_swatch)
                M3AccentPalettes.presets.forEach { preset ->
                    val isSelected = accentKey == preset.key
                    Box(
                        modifier =
                            Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .clickable(role = Role.RadioButton) {
                                    LiquidGlassHaptics.tap(view)
                                    customExpanded = false
                                    onSelectAccentKey(preset.key)
                                }
                                .semantics {
                                    selected = isSelected
                                    contentDescription = "$swatchCd ${preset.labelEn}"
                                }
                                .testTag("m3_accent_${preset.key}"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(
                            modifier =
                                Modifier
                                    .size(if (isSelected) 34.dp else 28.dp)
                                    .border(
                                        width = if (isSelected) 2.dp else 1.dp,
                                        color =
                                            if (isSelected) MaterialTheme.colorScheme.onSurface
                                            else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
                                        shape = CircleShape,
                                    )
                                    .padding(if (isSelected) 3.dp else 0.dp)
                                    .clip(CircleShape)
                                    .background(preset.seed),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (isSelected) {
                                AuxioThemedIcon(
                                    icon = AuxioIcon.Check,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp),
                                )
                            }
                        }
                    }
                }

                // Trailing rainbow dot to expand/collapse the custom hue slider on demand
                val customLabel = stringResource(R.string.set_m3_accent_custom)
                Box(
                    modifier =
                        Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .clickable(role = Role.Button) {
                                LiquidGlassHaptics.tap(view)
                                customExpanded = !customExpanded
                            }
                            .semantics {
                                selected = isCustomSelected
                                contentDescription = customLabel
                            }
                            .testTag("m3_accent_custom_toggle"),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier =
                            Modifier
                                .size(if (isCustomSelected || customExpanded) 34.dp else 28.dp)
                                .border(
                                    width = if (isCustomSelected || customExpanded) 2.dp else 1.dp,
                                    color =
                                        if (isCustomSelected || customExpanded) MaterialTheme.colorScheme.onSurface
                                        else Color.Transparent,
                                    shape = CircleShape,
                                )
                                .padding(if (isCustomSelected || customExpanded) 3.dp else 0.dp)
                                .clip(CircleShape)
                                .background(if (isCustomSelected) previewCustomColor else Color.Transparent)
                                .then(
                                    if (!isCustomSelected) Modifier.background(sweepSpectrum)
                                    else Modifier,
                                ),
                        contentAlignment = Alignment.Center,
                    ) {
                        AuxioThemedIcon(
                            icon = if (isCustomSelected) AuxioIcon.Check else AuxioIcon.Tune,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(14.dp),
                        )
                    }
                }
            }

            AnimatedVisibility(
                visible = customExpanded,
                enter = expandVertically() + fadeIn(tween(180)),
                exit = shrinkVertically() + fadeOut(tween(130)),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Box(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(spectrumBrush),
                    )
                    AdaptiveSlider(
                        value = customHue,
                        onValueChange = { customHue = it.coerceIn(0f, 360f) },
                        onValueChangeFinished = {
                            onSelectAccentKey(M3AccentPalettes.customKeyFor(M3AccentPalettes.colorFromHue(customHue)))
                        },
                        valueRange = 0f..360f,
                        colors =
                            SliderDefaults.colors(
                                thumbColor = previewCustomColor,
                                activeTrackColor = previewCustomColor,
                                inactiveTrackColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
                            ),
                        modifier = Modifier.fillMaxWidth().testTag("m3_accent_hue_slider"),
                    )
                }
            }
        }
    }
}

/**
 * Clean segmented pill bar for switching between Light, Dark, and System theme modes.
 */
@Composable
fun AppearanceModeSelector(
    selectedMode: ThemeMode,
    onSelect: (ThemeMode) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isDark = LocalLiquidDarkProgress.current >= 0.5f
    AdaptiveCard(
        modifier = modifier.fillMaxWidth(),
        containerColor = MaterialTheme.colorScheme.surface,
        ink = MaterialTheme.colorScheme.outlineVariant,
        cornerRadius = 20.dp,
        seed = 2420,
    ) {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ThemeModePill(
                mode = ThemeMode.LIGHT,
                label = stringResource(R.string.set_theme_light),
                icon = AuxioIcon.LightMode,
                selected = selectedMode == ThemeMode.LIGHT,
                isDark = isDark,
                onClick = { onSelect(ThemeMode.LIGHT) },
                modifier = Modifier.weight(1f),
            )
            ThemeModePill(
                mode = ThemeMode.DARK,
                label = stringResource(R.string.set_theme_dark),
                icon = AuxioIcon.DarkMode,
                selected = selectedMode == ThemeMode.DARK,
                isDark = isDark,
                onClick = { onSelect(ThemeMode.DARK) },
                modifier = Modifier.weight(1f),
            )
            ThemeModePill(
                mode = ThemeMode.SYSTEM,
                label = stringResource(R.string.set_theme_auto),
                icon = AuxioIcon.Tune,
                selected = selectedMode == ThemeMode.SYSTEM,
                isDark = isDark,
                onClick = { onSelect(ThemeMode.SYSTEM) },
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun ThemeModePill(
    mode: ThemeMode,
    label: String,
    icon: AuxioIcon,
    selected: Boolean,
    isDark: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val view = LocalView.current
    val primary = MaterialTheme.colorScheme.primary
    val bg by animateColorAsState(
        targetValue =
            if (selected) primary.copy(alpha = if (isDark) 0.22f else 0.13f)
            else Color.Transparent,
        animationSpec = tween(180),
        label = "mode_pill_bg",
    )
    val contentColor by animateColorAsState(
        targetValue =
            if (selected) primary
            else MaterialTheme.colorScheme.onSurfaceVariant,
        animationSpec = tween(180),
        label = "mode_pill_fg",
    )
    val shape = remember { RoundedCornerShape(14.dp) }

    val modeInteraction = remember { MutableInteractionSource() }
    Row(
        modifier =
            modifier
                .m3ExpressivePressScale(modeInteraction, pressedScale = 0.94f)
                .heightIn(min = 48.dp)
                .clip(shape)
                .background(bg)
                .then(
                    if (selected) Modifier.border(1.dp, primary.copy(alpha = 0.42f), shape)
                    else Modifier,
                )
                .clickable(
                    interactionSource = modeInteraction,
                    indication = null,
                    role = Role.RadioButton,
                    onClick = {
                        LiquidGlassHaptics.tap(view)
                        onClick()
                    },
                )
                .semantics { this.selected = selected }
                .padding(horizontal = 8.dp, vertical = 10.dp)
                .testTag("theme_mode_${mode.name.lowercase()}"),
        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AuxioThemedIcon(
            icon = icon,
            contentDescription = null,
            tint = contentColor,
            modifier = Modifier.size(16.dp),
        )
        Text(
            text = label,
            style =
                MaterialTheme.typography.labelLarge.copy(
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                ),
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
