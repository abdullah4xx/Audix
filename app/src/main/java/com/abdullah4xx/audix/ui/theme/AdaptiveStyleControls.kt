package com.abdullah4xx.audix.ui.theme

import android.view.HapticFeedbackConstants
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledIconToggleButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButtonColors
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.IconToggleButtonColors
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.OutlinedIconToggleButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.ProgressIndicatorDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderColors
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldColors
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.ggoggam.inklet.InkletDecoration
import dev.ggoggam.inklet.material3.InkletBadge as RawInkletBadge
import dev.ggoggam.inklet.material3.InkletButton as RawInkletButton
import dev.ggoggam.inklet.material3.InkletCard as RawInkletCard
import dev.ggoggam.inklet.material3.InkletCheckbox as RawInkletCheckbox
import dev.ggoggam.inklet.material3.InkletCircularProgressIndicator as RawInkletCircularProgressIndicator
import dev.ggoggam.inklet.material3.InkletDivider as RawInkletDivider
import dev.ggoggam.inklet.material3.InkletFilterChip as RawInkletFilterChip
import dev.ggoggam.inklet.material3.InkletIconButton as RawInkletIconButton
import dev.ggoggam.inklet.material3.InkletIconToggleButton as RawInkletIconToggleButton
import dev.ggoggam.inklet.material3.InkletLinearProgressIndicator as RawInkletLinearProgressIndicator
import dev.ggoggam.inklet.material3.InkletRadioButton as RawInkletRadioButton
import dev.ggoggam.inklet.material3.InkletSlider as RawInkletSlider
import dev.ggoggam.inklet.material3.InkletTextField as RawInkletTextField
import dev.ggoggam.inklet.material3.InkletToggle as RawInkletToggle
import dev.ggoggam.inklet.material3.InkletVariant
import dev.ggoggam.inklet.material3.inkletBorder as rawInkletBorder
import dev.ggoggam.inklet.material3.inkletDecoration as rawInkletDecoration
import dev.ggoggam.inklet.material3.inkletSurface as rawInkletSurface

/**
 * Adaptive Material 3 / Liquid Glass / Inklet controls.
 * Preserves strict independence across all three visual design systems.
 */

@Composable
fun Modifier.adaptiveSurface(
    containerColor: Color = MaterialTheme.colorScheme.surface,
    ink: Color = MaterialTheme.colorScheme.outline,
    cornerRadius: Dp = 12.dp,
    scribble: Boolean = false,
    seed: Int? = null,
): Modifier {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    return when (LocalAppVisualStyle.current) {
        AppVisualStyle.BLUR_THEME -> {
            this.blurGlassSurface(
                shape = RoundedCornerShape(cornerRadius),
                tier = BlurSurfaceTier.CARD,
            )
        }
        AppVisualStyle.LIQUID_GLASS -> {
            this.liquidGlass(
                shape = RoundedCornerShape(cornerRadius),
                preset = LiquidGlassPreset.CARD,
            )
        }
        AppVisualStyle.MATERIAL3 -> {
            val resolvedBg =
                if (containerColor == MaterialTheme.colorScheme.surface) {
                    MaterialTheme.colorScheme.surfaceContainerLow
                } else {
                    containerColor
                }
            this
                .clip(RoundedCornerShape(cornerRadius))
                .background(resolvedBg)
        }
        AppVisualStyle.INKLET -> {
            this.rawInkletSurface(
                containerColor = containerColor,
                ink = ink,
                cornerRadius = cornerRadius,
                scribble = scribble,
                seed = seed,
            )
        }
    }
}

@Composable
fun Modifier.adaptiveBorder(
    color: Color = MaterialTheme.colorScheme.outline,
    cornerRadius: Dp = 12.dp,
    seed: Int? = null,
): Modifier {
    return when (LocalAppVisualStyle.current) {
        AppVisualStyle.BLUR_THEME -> {
            this.border(0.8.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(cornerRadius))
        }
        AppVisualStyle.LIQUID_GLASS -> {
            this.border(0.8.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.14f), RoundedCornerShape(cornerRadius))
        }
        AppVisualStyle.MATERIAL3 -> {
            if (color == Color.Transparent) this
            else this.border(1.dp, color, RoundedCornerShape(cornerRadius))
        }
        AppVisualStyle.INKLET -> {
            this.rawInkletBorder(color = color, cornerRadius = cornerRadius, seed = seed)
        }
    }
}

@Composable
fun Modifier.adaptiveDecoration(
    decoration: InkletDecoration,
    color: Color = MaterialTheme.colorScheme.primary,
    seed: Int? = null,
): Modifier {
    return if (LocalAppVisualStyle.current != AppVisualStyle.INKLET) {
        this
    } else {
        this.rawInkletDecoration(decoration = decoration, color = color, seed = seed)
    }
}

@Composable
fun AdaptiveButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    variant: InkletVariant = InkletVariant.Solid,
    cornerRadius: Dp = 12.dp,
    colors: ButtonColors =
        if (variant == InkletVariant.Solid) ButtonDefaults.buttonColors()
        else ButtonDefaults.outlinedButtonColors(),
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
    seed: Int? = null,
    content: @Composable RowScope.() -> Unit,
) {
    when (LocalAppVisualStyle.current) {
        AppVisualStyle.BLUR_THEME -> {
            BlurButton(
                onClick = onClick,
                modifier = modifier,
                enabled = enabled,
                variant = variant,
                cornerRadius = cornerRadius,
                contentPadding = contentPadding,
                content = content,
            )
        }
        AppVisualStyle.LIQUID_GLASS -> {
            LiquidGlassButton(
                onClick = onClick,
                modifier = modifier,
                enabled = enabled,
                variant = variant,
                cornerRadius = cornerRadius,
                contentPadding = contentPadding,
                content = content,
            )
        }
        AppVisualStyle.MATERIAL3 -> {
            val view = LocalView.current
            val interactionSource = remember { MutableInteractionSource() }
            val pressed by interactionSource.collectIsPressedAsState()
            val morphRadius by rememberM3MorphCorner(if (pressed) 14.dp else 28.dp, "m3_btn_corner")
            val btnModifier =
                modifier
                    .m3ExpressivePressScale(interactionSource, pressedScale = 0.94f)
                    .defaultMinSize(minHeight = 48.dp)
            if (variant == InkletVariant.Solid) {
                Button(
                    onClick = {
                        M3Haptics.tap(view)
                        onClick()
                    },
                    modifier = btnModifier,
                    enabled = enabled,
                    shape = RoundedCornerShape(morphRadius),
                    colors = colors,
                    contentPadding = contentPadding,
                    interactionSource = interactionSource,
                    content = content,
                )
            } else {
                OutlinedButton(
                    onClick = {
                        M3Haptics.tap(view)
                        onClick()
                    },
                    modifier = btnModifier,
                    enabled = enabled,
                    shape = RoundedCornerShape(morphRadius),
                    colors = colors,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    contentPadding = contentPadding,
                    interactionSource = interactionSource,
                    content = content,
                )
            }
        }
        AppVisualStyle.INKLET -> {
            val view = LocalView.current
            val reduceMotion = LocalAppReduceMotion.current
            val pressedScale = remember { androidx.compose.runtime.mutableFloatStateOf(1f) }
            val btnTilt = if ((seed ?: 0) % 2 == 0) 1.4f else -1.4f
            val scaleAnim by animateFloatAsState(
                targetValue = pressedScale.floatValue,
                animationSpec = if (reduceMotion) tween(1) else spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessMediumLow),
                label = "ink_btn_scale",
            )
            RawInkletButton(
                onClick = {
                    view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                    pressedScale.floatValue = 0.92f
                    onClick()
                },
                modifier = modifier.graphicsLayer {
                    scaleX = scaleAnim
                    scaleY = scaleAnim
                    rotationZ = (1f - scaleAnim) * 14f * btnTilt
                },
                enabled = enabled,
                variant = variant,
                cornerRadius = cornerRadius,
                colors = colors,
                contentPadding = contentPadding,
                seed = seed,
                content = content,
            )
            if (pressedScale.floatValue != 1f) {
                androidx.compose.runtime.LaunchedEffect(pressedScale.floatValue) {
                    kotlinx.coroutines.delay(90)
                    pressedScale.floatValue = 1f
                }
            }
        }
    }
}

@Composable
fun AdaptiveCard(
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
    ink: Color = MaterialTheme.colorScheme.outlineVariant,
    cornerRadius: Dp = 12.dp,
    seed: Int? = null,
    onClick: (() -> Unit)? = null,
    enabled: Boolean = true,
    content: @Composable ColumnScope.() -> Unit,
) {
    when (LocalAppVisualStyle.current) {
        AppVisualStyle.BLUR_THEME -> {
            BlurCard(
                modifier = modifier,
                cornerRadius = cornerRadius,
                onClick = onClick,
                enabled = enabled,
                content = content,
            )
        }
        AppVisualStyle.LIQUID_GLASS -> {
            LiquidGlassCard(
                modifier = modifier,
                cornerRadius = cornerRadius,
                onClick = onClick,
                enabled = enabled,
                content = content,
            )
        }
        AppVisualStyle.MATERIAL3 -> {
            val view = LocalView.current
            val m3Container =
                if (containerColor == MaterialTheme.colorScheme.surface) {
                    MaterialTheme.colorScheme.surfaceContainerLow
                } else {
                    containerColor
                }
            if (onClick != null) {
                val interactionSource = remember { MutableInteractionSource() }
                val pressed by interactionSource.collectIsPressedAsState()
                val morphRadius by
                    rememberM3MorphCorner(
                        targetDp = if (pressed) (cornerRadius + 8.dp).coerceAtMost(28.dp) else cornerRadius,
                        label = "m3_card_corner",
                    )
                Card(
                    onClick = {
                        M3Haptics.tap(view)
                        onClick()
                    },
                    enabled = enabled,
                    modifier = modifier.m3ExpressivePressScale(interactionSource, pressedScale = 0.975f),
                    shape = RoundedCornerShape(morphRadius),
                    colors =
                        CardDefaults.cardColors(
                            containerColor = m3Container,
                            contentColor = contentColor,
                        ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp, pressedElevation = 3.dp),
                    interactionSource = interactionSource,
                    content = content,
                )
            } else {
                Card(
                    modifier = modifier,
                    shape = RoundedCornerShape(cornerRadius),
                    colors =
                        CardDefaults.cardColors(
                            containerColor = m3Container,
                            contentColor = contentColor,
                        ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.5.dp),
                    content = content,
                )
            }
        }
        AppVisualStyle.INKLET -> {
            val reduceMotion = LocalAppReduceMotion.current
            val cardInteraction = remember { MutableInteractionSource() }
            val cardPressed by cardInteraction.collectIsPressedAsState()
            val tiltDir = if ((seed ?: 0) % 2 == 0) 0.9f else -0.9f
            val cardScale by animateFloatAsState(
                targetValue = if (onClick != null && cardPressed && !reduceMotion) 0.968f else 1f,
                animationSpec = if (reduceMotion) tween(1) else spring(dampingRatio = 0.50f, stiffness = Spring.StiffnessMedium),
                label = "ink_card_scale",
            )
            val cardTilt by animateFloatAsState(
                targetValue = if (onClick != null && cardPressed && !reduceMotion) tiltDir else 0f,
                animationSpec = if (reduceMotion) tween(1) else spring(dampingRatio = 0.52f, stiffness = Spring.StiffnessMediumLow),
                label = "ink_card_tilt",
            )
            val clickableModifier =
                if (onClick != null) {
                    modifier
                        .graphicsLayer {
                            scaleX = cardScale
                            scaleY = cardScale
                            rotationZ = cardTilt
                        }
                        .clip(RoundedCornerShape(cornerRadius))
                        .clickable(
                            interactionSource = cardInteraction,
                            indication = null,
                            enabled = enabled,
                            onClick = onClick,
                        )
                } else {
                    modifier
                }
            RawInkletCard(
                modifier = clickableModifier,
                containerColor = containerColor,
                contentColor = contentColor,
                ink = ink,
                cornerRadius = cornerRadius,
                seed = seed,
                content = content,
            )
        }
    }
}

@Composable
fun AdaptiveBadge(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary,
    scribble: Boolean = false,
    seed: Int? = null,
) {
    when (LocalAppVisualStyle.current) {
        AppVisualStyle.BLUR_THEME -> {
            BlurBadge(text = text, modifier = modifier, accentColor = color)
        }
        AppVisualStyle.LIQUID_GLASS -> {
            LiquidGlassBadge(text = text, modifier = modifier)
        }
        AppVisualStyle.MATERIAL3 -> {
            Surface(
                modifier = modifier,
                shape = CircleShape,
                color = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
            ) {
                Text(
                    text = text,
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                )
            }
        }
        AppVisualStyle.INKLET -> {
            RawInkletBadge(
                text = text,
                modifier = modifier,
                color = color,
                scribble = scribble,
                seed = seed,
            )
        }
    }
}

@Composable
fun AdaptiveCheckbox(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    seed: Int? = null,
) {
    when (LocalAppVisualStyle.current) {
        AppVisualStyle.BLUR_THEME -> {
            BlurCheckbox(
                checked = checked,
                onCheckedChange = onCheckedChange,
                modifier = modifier,
                enabled = enabled,
            )
        }
        AppVisualStyle.INKLET -> {
            RawInkletCheckbox(
                checked = checked,
                onCheckedChange = onCheckedChange,
                modifier = modifier,
                enabled = enabled,
                seed = seed,
            )
        }
        else -> {
            Checkbox(
                checked = checked,
                onCheckedChange = onCheckedChange,
                modifier = modifier,
                enabled = enabled,
            )
        }
    }
}

@Composable
fun AdaptiveRadioButton(
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    seed: Int? = null,
) {
    when (LocalAppVisualStyle.current) {
        AppVisualStyle.BLUR_THEME -> {
            BlurRadioButton(
                selected = selected,
                onClick = onClick,
                modifier = modifier,
                enabled = enabled,
            )
        }
        AppVisualStyle.INKLET -> {
            RawInkletRadioButton(
                selected = selected,
                onClick = onClick,
                modifier = modifier,
                enabled = enabled,
                seed = seed,
            )
        }
        else -> {
            RadioButton(
                selected = selected,
                onClick = onClick,
                modifier = modifier,
                enabled = enabled,
            )
        }
    }
}

@Composable
fun AdaptiveToggle(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    seed: Int? = null,
) {
    when (LocalAppVisualStyle.current) {
        AppVisualStyle.BLUR_THEME -> {
            BlurSwitch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                modifier = modifier,
                enabled = enabled,
            )
        }
        AppVisualStyle.LIQUID_GLASS -> {
            LiquidGlassToggle(
                checked = checked,
                onCheckedChange = onCheckedChange,
                modifier = modifier,
                enabled = enabled,
            )
        }
        AppVisualStyle.MATERIAL3 -> {
            val view = LocalView.current
            Switch(
                checked = checked,
                onCheckedChange = { next ->
                    M3Haptics.toggle(view, next)
                    onCheckedChange(next)
                },
                modifier = modifier,
                enabled = enabled,
                thumbContent = {
                    M3ExpressiveToggleIconSwap(
                        checked = checked,
                        checkedContent = {
                            AuxioThemedIcon(
                                icon = AuxioIcon.Check,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(SwitchDefaults.IconSize),
                            )
                        },
                        uncheckedContent = {
                            AuxioThemedIcon(
                                icon = AuxioIcon.Close,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.surfaceContainerHighest,
                                modifier = Modifier.size(SwitchDefaults.IconSize),
                            )
                        },
                    )
                },
                colors =
                    SwitchDefaults.colors(
                        checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                        checkedTrackColor = MaterialTheme.colorScheme.primary,
                        checkedIconColor = MaterialTheme.colorScheme.primary,
                        uncheckedThumbColor = MaterialTheme.colorScheme.outline,
                        uncheckedTrackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                        uncheckedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                        uncheckedIconColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                    ),
            )
        }
        AppVisualStyle.INKLET -> {
            RawInkletToggle(
                checked = checked,
                onCheckedChange = onCheckedChange,
                modifier = modifier,
                enabled = enabled,
                seed = seed,
            )
        }
    }
}

@Composable
fun AdaptiveDivider(
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.outlineVariant,
    seed: Int? = null,
) {
    when (LocalAppVisualStyle.current) {
        AppVisualStyle.BLUR_THEME -> BlurDivider(modifier = modifier, color = color)
        AppVisualStyle.INKLET -> RawInkletDivider(modifier = modifier, color = color, seed = seed)
        else -> HorizontalDivider(modifier = modifier, color = color.copy(alpha = 0.45f))
    }
}

@Composable
fun AdaptiveIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    variant: InkletVariant = InkletVariant.Outline,
    colors: IconButtonColors =
        if (variant == InkletVariant.Solid) IconButtonDefaults.filledIconButtonColors()
        else IconButtonDefaults.outlinedIconButtonColors(),
    seed: Int? = null,
    content: @Composable () -> Unit,
) {
    when (LocalAppVisualStyle.current) {
        AppVisualStyle.BLUR_THEME -> {
            BlurIconButton(
                onClick = onClick,
                modifier = modifier,
                enabled = enabled,
                variant = variant,
                content = content,
            )
        }
        AppVisualStyle.LIQUID_GLASS -> {
            LiquidGlassIconButton(
                onClick = onClick,
                modifier = modifier,
                enabled = enabled,
                variant = variant,
                content = content,
            )
        }
        AppVisualStyle.MATERIAL3 -> {
            val view = LocalView.current
            val interactionSource = remember { MutableInteractionSource() }
            val pressed by interactionSource.collectIsPressedAsState()
            val morphRadius by rememberM3MorphCorner(if (pressed) 14.dp else 28.dp, "m3_ib_corner")
            val ibMod =
                modifier
                    .m3ExpressivePressScale(interactionSource, pressedScale = 0.90f)
                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            if (variant == InkletVariant.Solid) {
                FilledIconButton(
                    onClick = {
                        M3Haptics.tap(view)
                        onClick()
                    },
                    modifier = ibMod,
                    enabled = enabled,
                    shape = RoundedCornerShape(morphRadius),
                    colors =
                        IconButtonDefaults.filledIconButtonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                        ),
                    interactionSource = interactionSource,
                    content = content,
                )
            } else {
                OutlinedIconButton(
                    onClick = {
                        M3Haptics.tap(view)
                        onClick()
                    },
                    modifier = ibMod,
                    enabled = enabled,
                    shape = RoundedCornerShape(morphRadius),
                    colors =
                        IconButtonDefaults.outlinedIconButtonColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.65f),
                            contentColor = MaterialTheme.colorScheme.onSurface,
                        ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
                    interactionSource = interactionSource,
                    content = content,
                )
            }
        }
        AppVisualStyle.INKLET -> {
            val view = LocalView.current
            val reduceMotion = LocalAppReduceMotion.current
            val pop = remember { androidx.compose.runtime.mutableFloatStateOf(1f) }
            val tiltDir = if ((seed ?: 0) % 2 == 0) 1f else -1f
            val scaleAnim by animateFloatAsState(
                targetValue = pop.floatValue,
                animationSpec = if (reduceMotion) tween(1) else spring(dampingRatio = 0.42f, stiffness = Spring.StiffnessMedium),
                label = "ink_ib_scale",
            )
            RawInkletIconButton(
                onClick = {
                    view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                    pop.floatValue = 0.84f
                    onClick()
                },
                modifier = modifier.graphicsLayer {
                    scaleX = scaleAnim
                    scaleY = scaleAnim
                    rotationZ = (1f - scaleAnim) * 28f * tiltDir
                },
                enabled = enabled,
                variant = variant,
                colors = colors,
                seed = seed,
                content = content,
            )
            if (pop.floatValue != 1f) {
                androidx.compose.runtime.LaunchedEffect(pop.floatValue) {
                    kotlinx.coroutines.delay(90)
                    pop.floatValue = 1f
                }
            }
        }
    }
}

@Composable
fun AdaptiveIconToggleButton(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    variant: InkletVariant = InkletVariant.Outline,
    colors: IconToggleButtonColors =
        if (variant == InkletVariant.Solid) IconButtonDefaults.filledIconToggleButtonColors()
        else IconButtonDefaults.outlinedIconToggleButtonColors(),
    seed: Int? = null,
    content: @Composable () -> Unit,
) {
    when (LocalAppVisualStyle.current) {
        AppVisualStyle.BLUR_THEME -> {
            BlurIconToggleButton(
                checked = checked,
                onCheckedChange = onCheckedChange,
                modifier = modifier,
                enabled = enabled,
                content = content,
            )
        }
        AppVisualStyle.LIQUID_GLASS -> {
            LiquidGlassIconToggleButton(
                checked = checked,
                onCheckedChange = onCheckedChange,
                modifier = modifier,
                enabled = enabled,
                content = content,
            )
        }
        AppVisualStyle.MATERIAL3 -> {
            val view = LocalView.current
            val interactionSource = remember { MutableInteractionSource() }
            val pressed by interactionSource.collectIsPressedAsState()
            val morphRadius by
                rememberM3MorphCorner(
                    targetDp = if (pressed) 12.dp else if (checked) 16.dp else 28.dp,
                    label = "m3_itb_corner",
                )
            val itbMod =
                modifier
                    .m3ExpressivePressScale(interactionSource, pressedScale = 0.90f)
                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            if (checked || variant == InkletVariant.Solid) {
                FilledIconToggleButton(
                    checked = checked,
                    onCheckedChange = { next ->
                        M3Haptics.toggle(view, next)
                        onCheckedChange(next)
                    },
                    modifier = itbMod,
                    enabled = enabled,
                    shape = RoundedCornerShape(morphRadius),
                    colors =
                        IconButtonDefaults.filledIconToggleButtonColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            contentColor = MaterialTheme.colorScheme.onSurface,
                            checkedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            checkedContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        ),
                    interactionSource = interactionSource,
                    content = content,
                )
            } else {
                OutlinedIconToggleButton(
                    checked = checked,
                    onCheckedChange = { next ->
                        M3Haptics.toggle(view, next)
                        onCheckedChange(next)
                    },
                    modifier = itbMod,
                    enabled = enabled,
                    shape = RoundedCornerShape(morphRadius),
                    colors =
                        IconButtonDefaults.outlinedIconToggleButtonColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.55f),
                            contentColor = MaterialTheme.colorScheme.onSurface,
                            checkedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            checkedContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
                    interactionSource = interactionSource,
                    content = content,
                )
            }
        }
        AppVisualStyle.INKLET -> {
            RawInkletIconToggleButton(
                checked = checked,
                onCheckedChange = onCheckedChange,
                modifier = modifier,
                enabled = enabled,
                variant = variant,
                colors = colors,
                seed = seed,
                content = content,
            )
        }
    }
}

@Composable
fun AdaptiveFilterChip(
    selected: Boolean,
    onClick: () -> Unit,
    label: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
    cornerRadius: Dp = 8.dp,
    seed: Int? = null,
) {
    when (LocalAppVisualStyle.current) {
        AppVisualStyle.BLUR_THEME -> {
            BlurFilterChip(
                selected = selected,
                onClick = onClick,
                label = label,
                modifier = modifier,
                enabled = enabled,
                leadingIcon = leadingIcon,
                trailingIcon = trailingIcon,
            )
        }
        AppVisualStyle.LIQUID_GLASS -> {
            LiquidGlassFilterChip(
                selected = selected,
                onClick = onClick,
                label = label,
                modifier = modifier,
                enabled = enabled,
                leadingIcon = leadingIcon,
                trailingIcon = trailingIcon,
            )
        }
        AppVisualStyle.MATERIAL3 -> {
            val view = LocalView.current
            val reduceMotion = LocalAppReduceMotion.current
            val interactionSource = remember { MutableInteractionSource() }
            val pressed by interactionSource.collectIsPressedAsState()
            val morphRadius by
                rememberM3MorphCorner(
                    targetDp = if (pressed) 10.dp else if (selected) 12.dp else 22.dp,
                    label = "m3_chip_corner",
                )
            val colorSpec = if (reduceMotion) tween<Color>(1) else M3ExpressiveMotion.colorSpec(240)
            val containerCol by
                animateColorAsState(
                    targetValue =
                        if (selected) MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.surfaceContainerLow,
                    animationSpec = colorSpec,
                    label = "m3_chip_bg",
                )
            val labelCol by
                animateColorAsState(
                    targetValue =
                        if (selected) MaterialTheme.colorScheme.onPrimaryContainer
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                    animationSpec = colorSpec,
                    label = "m3_chip_fg",
                )
            FilterChip(
                selected = selected,
                onClick = {
                    M3Haptics.tap(view)
                    onClick()
                },
                label = label,
                modifier =
                    modifier
                        .m3ExpressivePressScale(interactionSource, pressedScale = 0.94f)
                        .defaultMinSize(minHeight = 48.dp),
                enabled = enabled,
                leadingIcon = leadingIcon,
                trailingIcon = trailingIcon,
                shape = RoundedCornerShape(morphRadius),
                border =
                    if (selected) null
                    else FilterChipDefaults.filterChipBorder(enabled = enabled, selected = false, borderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
                colors =
                    FilterChipDefaults.filterChipColors(
                        containerColor = containerCol,
                        selectedContainerColor = containerCol,
                        labelColor = labelCol,
                        selectedLabelColor = labelCol,
                        iconColor = labelCol,
                        selectedLeadingIconColor = labelCol,
                    ),
                interactionSource = interactionSource,
            )
        }
        AppVisualStyle.INKLET -> {
            val view = LocalView.current
            val reduceMotion = LocalAppReduceMotion.current
            val chipScale by animateFloatAsState(
                targetValue = if (selected) 1.03f else 1f,
                animationSpec = if (reduceMotion) tween(1) else spring(dampingRatio = 0.48f, stiffness = Spring.StiffnessMediumLow),
                label = "ink_chip_sel_scale",
            )
            val chipTilt by animateFloatAsState(
                targetValue = if (selected) (if ((seed ?: 0) % 2 == 0) 0.9f else -0.9f) else 0f,
                animationSpec = if (reduceMotion) tween(1) else spring(dampingRatio = 0.50f, stiffness = Spring.StiffnessMediumLow),
                label = "ink_chip_sel_tilt",
            )
            RawInkletFilterChip(
                selected = selected,
                onClick = {
                    view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                    onClick()
                },
                label = label,
                modifier = modifier.graphicsLayer {
                    scaleX = chipScale
                    scaleY = chipScale
                    rotationZ = chipTilt
                },
                enabled = enabled,
                leadingIcon = leadingIcon,
                trailingIcon = trailingIcon,
                cornerRadius = cornerRadius,
                seed = seed,
            )
        }
    }
}

@Composable
fun AdaptiveSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    onValueChangeFinished: (() -> Unit)? = null,
    colors: SliderColors = SliderDefaults.colors(),
    seed: Int? = null,
) {
    when (LocalAppVisualStyle.current) {
        AppVisualStyle.BLUR_THEME -> {
            BlurSlider(
                value = value,
                onValueChange = onValueChange,
                modifier = modifier,
                enabled = enabled,
                valueRange = valueRange,
                onValueChangeFinished = onValueChangeFinished,
            )
        }
        AppVisualStyle.LIQUID_GLASS -> {
            LiquidGlassSlider(
                value = value,
                onValueChange = onValueChange,
                modifier = modifier,
                enabled = enabled,
                valueRange = valueRange,
                onValueChangeFinished = onValueChangeFinished,
            )
        }
        AppVisualStyle.MATERIAL3 -> {
            Slider(
                value = value,
                onValueChange = onValueChange,
                modifier = modifier,
                enabled = enabled,
                valueRange = valueRange,
                onValueChangeFinished = onValueChangeFinished,
                colors = colors,
            )
        }
        AppVisualStyle.INKLET -> {
            RawInkletSlider(
                value = value,
                onValueChange = onValueChange,
                modifier = modifier,
                enabled = enabled,
                valueRange = valueRange,
                onValueChangeFinished = onValueChangeFinished,
                colors = colors,
                seed = seed,
            )
        }
    }
}

@Composable
fun AdaptiveTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isError: Boolean = false,
    singleLine: Boolean = true,
    placeholder: (@Composable () -> Unit)? = null,
    seed: Int? = null,
    readOnly: Boolean = false,
    textStyle: TextStyle = LocalTextStyle.current,
    label: (@Composable () -> Unit)? = null,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
    supportingText: (@Composable () -> Unit)? = null,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    minLines: Int = 1,
    colors: TextFieldColors = OutlinedTextFieldDefaults.colors(),
    cornerRadius: Dp = 12.dp,
) {
    when (LocalAppVisualStyle.current) {
        AppVisualStyle.BLUR_THEME -> {
            BlurTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = modifier,
                enabled = enabled,
                readOnly = readOnly,
                textStyle = textStyle,
                label = label,
                placeholder = placeholder,
                leadingIcon = leadingIcon,
                trailingIcon = trailingIcon,
                isError = isError,
                singleLine = singleLine,
                maxLines = maxLines,
                visualTransformation = visualTransformation,
                keyboardOptions = keyboardOptions,
                keyboardActions = keyboardActions,
                cornerRadius = cornerRadius,
            )
        }
        AppVisualStyle.LIQUID_GLASS -> {
            LiquidGlassTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = modifier,
                enabled = enabled,
                isError = isError,
                singleLine = singleLine,
                placeholder = placeholder,
                readOnly = readOnly,
                textStyle = textStyle,
                label = label,
                leadingIcon = leadingIcon,
                trailingIcon = trailingIcon,
                supportingText = supportingText,
                visualTransformation = visualTransformation,
                keyboardOptions = keyboardOptions,
                keyboardActions = keyboardActions,
                maxLines = maxLines,
                minLines = minLines,
            )
        }
        AppVisualStyle.MATERIAL3 -> {
            val fieldCorner = if (singleLine) 28.dp else 18.dp
            TextField(
                value = value,
                onValueChange = onValueChange,
                modifier = modifier,
                enabled = enabled,
                readOnly = readOnly,
                textStyle = textStyle,
                label = label,
                placeholder = placeholder,
                leadingIcon = leadingIcon,
                trailingIcon = trailingIcon,
                supportingText = supportingText,
                isError = isError,
                visualTransformation = visualTransformation,
                keyboardOptions = keyboardOptions,
                keyboardActions = keyboardActions,
                singleLine = singleLine,
                maxLines = maxLines,
                minLines = minLines,
                shape = RoundedCornerShape(fieldCorner),
                colors =
                    TextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.85f),
                        disabledContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        disabledIndicatorColor = Color.Transparent,
                        errorIndicatorColor = Color.Transparent,
                        focusedTextColor = MaterialTheme.colorScheme.onSurface,
                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                        cursorColor = MaterialTheme.colorScheme.primary,
                        focusedLeadingIconColor = MaterialTheme.colorScheme.primary,
                        unfocusedLeadingIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    ),
            )
        }
        AppVisualStyle.INKLET -> {
            RawInkletTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = modifier,
                enabled = enabled,
                isError = isError,
                singleLine = singleLine,
                placeholder = placeholder,
                seed = seed,
                readOnly = readOnly,
                textStyle = textStyle,
                label = label,
                leadingIcon = leadingIcon,
                trailingIcon = trailingIcon,
                supportingText = supportingText,
                visualTransformation = visualTransformation,
                keyboardOptions = keyboardOptions,
                keyboardActions = keyboardActions,
                maxLines = maxLines,
                minLines = minLines,
                colors = colors,
                cornerRadius = cornerRadius,
            )
        }
    }
}

@Composable
fun AdaptiveLinearProgressIndicator(
    progress: () -> Float,
    modifier: Modifier = Modifier,
    color: Color = ProgressIndicatorDefaults.linearColor,
    trackColor: Color = ProgressIndicatorDefaults.linearTrackColor,
    seed: Int? = null,
) {
    when (LocalAppVisualStyle.current) {
        AppVisualStyle.BLUR_THEME -> {
            BlurLinearProgressIndicator(
                progress = progress,
                modifier = modifier,
                color = color,
                trackColor = trackColor,
            )
        }
        AppVisualStyle.INKLET -> {
            RawInkletLinearProgressIndicator(
                progress = progress,
                modifier = modifier,
                color = color,
                trackColor = trackColor,
                seed = seed,
            )
        }
        AppVisualStyle.MATERIAL3 -> {
            val reduceMotion = LocalAppReduceMotion.current
            val animatedProgress by
                animateFloatAsState(
                    targetValue = progress().coerceIn(0f, 1f),
                    animationSpec = if (reduceMotion) tween(1) else M3ExpressiveMotion.effectsDefault(260),
                    label = "m3_linear_progress",
                )
            Box(modifier = modifier) {
                LinearProgressIndicator(
                    progress = { animatedProgress },
                    modifier = Modifier.fillMaxWidth().clip(CircleShape),
                    color = color,
                    trackColor = trackColor.copy(alpha = 0.55f),
                    strokeCap = StrokeCap.Round,
                )
            }
        }
        else -> {
            Box(modifier = modifier) {
                LinearProgressIndicator(
                    progress = progress,
                    modifier = Modifier.fillMaxWidth(),
                    color = color,
                    trackColor = trackColor,
                )
            }
        }
    }
}

@Composable
fun AdaptiveCircularProgressIndicator(
    modifier: Modifier = Modifier,
    color: Color = ProgressIndicatorDefaults.circularColor,
    trackColor: Color = ProgressIndicatorDefaults.circularIndeterminateTrackColor,
    seed: Int? = null,
) {
    when (LocalAppVisualStyle.current) {
        AppVisualStyle.INKLET -> {
            RawInkletCircularProgressIndicator(
                modifier = modifier,
                color = color,
                trackColor = trackColor,
                seed = seed,
            )
        }
        else -> {
            CircularProgressIndicator(
                modifier = modifier,
                color = color,
                trackColor = trackColor,
            )
        }
    }
}
