package com.abdullah4xx.audix.ui.theme

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import dev.chrisbanes.haze.rememberHazeState
import dev.ggoggam.inklet.InkletMotion
import dev.ggoggam.inklet.InkletStyle
import dev.ggoggam.inklet.InkletTheme
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import io.github.thelacspace.lucide.LocalLucideIconConfig
import io.github.thelacspace.lucide.LucideIconConfig

// Single source of truth for spacing on a clean 4.dp grid.
object AuxioSpace {
    val xs = 4.dp
    val sm = 8.dp
    val md = 12.dp
    val lg = 16.dp
    val xl = 20.dp
    val xxl = 24.dp
}

// Single source of truth for corner radii: strictly 4 / 12 / 20 dp.
object AuxioRadius {
    val sm = 4.dp
    val md = 12.dp
    val lg = 20.dp
}

// Single stroke width for cards and one for buttons.
object AuxioStroke {
    val card = 1.2.dp
    val button = 1.6.dp
}

enum class ThemeMode {
    LIGHT,
    DARK,
    SYSTEM,
}

enum class AppVisualStyle {
    INKLET,
    MATERIAL3,
    LIQUID_GLASS,
    BLUR_THEME,
}

val LocalAppVisualStyle = compositionLocalOf { AppVisualStyle.BLUR_THEME }
val LocalAppReduceMotion = compositionLocalOf { false }
val LocalCustomWallpaperPath = compositionLocalOf { "" }
val LocalCustomWallpaperDim = compositionLocalOf { 0.25f }

private val AuxioShapes =
    Shapes(
        small = RoundedCornerShape(AuxioRadius.sm),
        medium = RoundedCornerShape(AuxioRadius.md),
        large = RoundedCornerShape(AuxioRadius.lg),
    )

private val LightColors =
    lightColorScheme(
        primary = InkPrimary,
        onPrimary = PaperBackground,
        primaryContainer = InkHighlight,
        onPrimaryContainer = InkPrimary,
        secondary = InkSecondary,
        onSecondary = PaperBackground,
        secondaryContainer = InkHighlight,
        onSecondaryContainer = InkPrimary,
        background = PaperBackground,
        onBackground = InkPrimary,
        surface = PaperSurface,
        onSurface = InkPrimary,
        surfaceVariant = PaperSurfaceMuted,
        onSurfaceVariant = InkSecondary,
        outline = InkOutline,
        outlineVariant = InkOutlineMuted,
        error = InkPrimary,
        onError = PaperBackground,
        surfaceContainerLowest = PaperBackground,
        surfaceContainerLow = PaperBackground,
        surfaceContainer = PaperSurfaceMuted,
        surfaceContainerHigh = PaperSurfaceMuted,
        surfaceContainerHighest = InkHighlight,
    )

private val DarkColors =
    darkColorScheme(
        primary = DarkInkPrimary,
        onPrimary = DarkPaperBackground,
        primaryContainer = DarkInkHighlight,
        onPrimaryContainer = DarkInkPrimary,
        secondary = DarkInkSecondary,
        onSecondary = DarkPaperBackground,
        secondaryContainer = DarkInkHighlight,
        onSecondaryContainer = DarkInkPrimary,
        background = DarkPaperBackground,
        onBackground = DarkInkPrimary,
        surface = DarkPaperSurface,
        onSurface = DarkInkPrimary,
        surfaceVariant = DarkPaperSurfaceMuted,
        onSurfaceVariant = DarkInkSecondary,
        outline = DarkInkOutline,
        outlineVariant = DarkInkOutlineMuted,
        error = DarkInkPrimary,
        onError = DarkPaperBackground,
        surfaceContainerLowest = DarkPaperBackground,
        surfaceContainerLow = DarkPaperSurface,
        surfaceContainer = DarkPaperSurfaceMuted,
        surfaceContainerHigh = DarkPaperSurfaceMuted,
        surfaceContainerHighest = DarkInkHighlight,
    )

@Composable
fun AuxioInkTheme(
    themeMode: ThemeMode = ThemeMode.DARK,
    visualStyle: AppVisualStyle = AppVisualStyle.BLUR_THEME,
    reduceMotion: Boolean = false,
    animateThemeChanges: Boolean = true,
    customWallpaperPath: String = "",
    customWallpaperDim: Float = 0.25f,
    customWallpaperEnabled: Boolean = true,
    customWallpaperAllThemes: Boolean = true,
    holdBoil: () -> Boolean = { false },
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val isDark =
        when (themeMode) {
            ThemeMode.LIGHT -> false
            ThemeMode.DARK -> true
            ThemeMode.SYSTEM -> isSystemInDarkTheme()
        }
    val isM3 = visualStyle == AppVisualStyle.MATERIAL3
    val isLiquid = visualStyle == AppVisualStyle.LIQUID_GLASS
    val isBlur = visualStyle == AppVisualStyle.BLUR_THEME
    val isCleanStyle = isM3 || isLiquid || isBlur
    val colors =
        when (visualStyle) {
            AppVisualStyle.BLUR_THEME -> {
                if (isDark) LiquidSilverDarkColors else LiquidSilverLightColors
            }
            AppVisualStyle.LIQUID_GLASS -> {
                if (isDark) LiquidGlassDarkColors else LiquidGlassLightColors
            }
            AppVisualStyle.MATERIAL3 -> resolveM3ExpressiveColors(context, isDark)
            AppVisualStyle.INKLET -> {
                if (isDark) DarkColors else LightColors
            }
        }
    val typography =
        when (visualStyle) {
            AppVisualStyle.BLUR_THEME -> LiquidSilverTypography
            AppVisualStyle.LIQUID_GLASS -> LiquidGlassTypography
            AppVisualStyle.MATERIAL3 -> M3ExpressiveTypography
            AppVisualStyle.INKLET -> AuxioTypography
        }
    val shapes =
        when (visualStyle) {
            AppVisualStyle.BLUR_THEME -> LiquidSilverShapes
            AppVisualStyle.LIQUID_GLASS -> LiquidGlassShapes
            AppVisualStyle.MATERIAL3 -> M3ExpressiveShapes
            AppVisualStyle.INKLET -> AuxioShapes
        }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = context.findActivity()?.window ?: return@SideEffect
            val insetsController = WindowCompat.getInsetsController(window, view)
            insetsController.isAppearanceLightStatusBars = !isDark
            insetsController.isAppearanceLightNavigationBars = !isDark
        }
    }

    val liquidState = if (isLiquid || isBlur) rememberLayerBackdrop() else null
    val overlayLiquidState = if (isLiquid || isBlur) rememberLayerBackdrop() else null
    val chromePhaseProvider = rememberContinuousChromePhase(active = isBlur && !reduceMotion)
    val blurHazeState = if (isBlur) rememberHazeState() else null
    val overlayBlurHazeState = if (isBlur) rememberHazeState() else null
    val blurAmbientState = rememberBlurAmbientState(active = isBlur && !reduceMotion)
    val lucideConfig = remember(isBlur) { LucideIconConfig(strokeWidth = if (isBlur) 1.65f else 1.75f) }
    val shouldAnimateTheme = !reduceMotion && animateThemeChanges
    val animatedColors = animateAuxioColorScheme(target = colors, animate = shouldAnimateTheme)
    val liquidDarkProgress by
        animateFloatAsState(
            targetValue = if (isDark) 1f else 0f,
            animationSpec = if (shouldAnimateTheme) tween(420, easing = FastOutSlowInEasing) else snap(),
            label = "liquid_dark_progress",
        )

    val cardInkStyle =
        remember(reduceMotion, isDark, isCleanStyle) {
            InkletStyle(
                roughness = if (isCleanStyle) 0.0 else if (isDark) 0.42 else 0.46,
                boil = if (isCleanStyle || reduceMotion) 0.0 else if (isDark) 0.26 else 0.30,
                strokeWidth = AuxioStroke.card,
                animate = !isCleanStyle && !reduceMotion,
            )
        }
    val calmMotion = remember { InkletMotion(boilFrameMillis = 190) }
    val effectiveWallpaperPath =
        resolveEffectiveWallpaperPath(
            wallpaperPath = customWallpaperPath,
            visualStyle = visualStyle,
            enabled = customWallpaperEnabled,
            allThemes = customWallpaperAllThemes,
        )
    CompositionLocalProvider(
        LocalAppVisualStyle provides visualStyle,
        LocalAppReduceMotion provides reduceMotion,
        LocalCustomWallpaperPath provides effectiveWallpaperPath,
        LocalCustomWallpaperDim provides customWallpaperDim.coerceIn(0f, 0.78f),
        LocalLiquidState provides liquidState,
        LocalOverlayLiquidState provides overlayLiquidState,
        LocalLiquidChromePhase provides if (isBlur) chromePhaseProvider else null,
        LocalBlurHazeState provides blurHazeState,
        LocalOverlayBlurHazeState provides overlayBlurHazeState,
        LocalBlurAmbientState provides if (isBlur) blurAmbientState else null,
        LocalLiquidDarkProgress provides liquidDarkProgress,
        LocalLucideIconConfig provides lucideConfig,
    ) {
        MaterialTheme(
            colorScheme = animatedColors,
            typography = typography,
            shapes = shapes,
        ) {
            CompositionLocalProvider(
                androidx.compose.material3.LocalContentColor provides animatedColors.onBackground,
            ) {
                InkletTheme(
                    style = cardInkStyle,
                    motion = calmMotion,
                    reduceMotion = reduceMotion || isCleanStyle,
                    holdBoil = holdBoil,
                    content = content,
                )
            }
        }
    }
}

@Composable
private fun animateAuxioColorScheme(target: ColorScheme, animate: Boolean): ColorScheme {
    if (!animate) return target
    val spec = tween<Color>(durationMillis = 420, easing = FastOutSlowInEasing)
    val primary by animateColorAsState(target.primary, spec, label = "cs_primary")
    val onPrimary by animateColorAsState(target.onPrimary, spec, label = "cs_on_primary")
    val primaryContainer by animateColorAsState(target.primaryContainer, spec, label = "cs_primary_c")
    val onPrimaryContainer by animateColorAsState(target.onPrimaryContainer, spec, label = "cs_on_primary_c")
    val secondary by animateColorAsState(target.secondary, spec, label = "cs_secondary")
    val onSecondary by animateColorAsState(target.onSecondary, spec, label = "cs_on_secondary")
    val secondaryContainer by animateColorAsState(target.secondaryContainer, spec, label = "cs_secondary_c")
    val onSecondaryContainer by animateColorAsState(target.onSecondaryContainer, spec, label = "cs_on_secondary_c")
    val tertiary by animateColorAsState(target.tertiary, spec, label = "cs_tertiary")
    val onTertiary by animateColorAsState(target.onTertiary, spec, label = "cs_on_tertiary")
    val tertiaryContainer by animateColorAsState(target.tertiaryContainer, spec, label = "cs_tertiary_c")
    val onTertiaryContainer by animateColorAsState(target.onTertiaryContainer, spec, label = "cs_on_tertiary_c")
    val background by animateColorAsState(target.background, spec, label = "cs_bg")
    val onBackground by animateColorAsState(target.onBackground, spec, label = "cs_on_bg")
    val surface by animateColorAsState(target.surface, spec, label = "cs_surface")
    val onSurface by animateColorAsState(target.onSurface, spec, label = "cs_on_surface")
    val surfaceVariant by animateColorAsState(target.surfaceVariant, spec, label = "cs_surface_v")
    val onSurfaceVariant by animateColorAsState(target.onSurfaceVariant, spec, label = "cs_on_surface_v")
    val outline by animateColorAsState(target.outline, spec, label = "cs_outline")
    val outlineVariant by animateColorAsState(target.outlineVariant, spec, label = "cs_outline_v")
    val surfaceContainerLowest by animateColorAsState(target.surfaceContainerLowest, spec, label = "cs_sc_lowest")
    val surfaceContainerLow by animateColorAsState(target.surfaceContainerLow, spec, label = "cs_sc_low")
    val surfaceContainer by animateColorAsState(target.surfaceContainer, spec, label = "cs_sc")
    val surfaceContainerHigh by animateColorAsState(target.surfaceContainerHigh, spec, label = "cs_sc_high")
    val surfaceContainerHighest by animateColorAsState(target.surfaceContainerHighest, spec, label = "cs_sc_highest")
    return target.copy(
        primary = primary,
        onPrimary = onPrimary,
        primaryContainer = primaryContainer,
        onPrimaryContainer = onPrimaryContainer,
        secondary = secondary,
        onSecondary = onSecondary,
        secondaryContainer = secondaryContainer,
        onSecondaryContainer = onSecondaryContainer,
        tertiary = tertiary,
        onTertiary = onTertiary,
        tertiaryContainer = tertiaryContainer,
        onTertiaryContainer = onTertiaryContainer,
        background = background,
        onBackground = onBackground,
        surface = surface,
        onSurface = onSurface,
        surfaceVariant = surfaceVariant,
        onSurfaceVariant = onSurfaceVariant,
        outline = outline,
        outlineVariant = outlineVariant,
        surfaceContainerLowest = surfaceContainerLowest,
        surfaceContainerLow = surfaceContainerLow,
        surfaceContainer = surfaceContainer,
        surfaceContainerHigh = surfaceContainerHigh,
        surfaceContainerHighest = surfaceContainerHighest,
    )
}

@Composable
fun AuxioButtonInkScope(content: @Composable () -> Unit) {
    if (LocalAppVisualStyle.current != AppVisualStyle.INKLET) {
        content()
        return
    }
    val buttonStyle =
        remember {
            InkletStyle(
                roughness = 0.45,
                boil = 0.28,
                strokeWidth = AuxioStroke.button,
                animate = true,
            )
        }
    InkletTheme(style = buttonStyle, content = content)
}

internal fun resolveEffectiveWallpaperPath(
    wallpaperPath: String,
    visualStyle: AppVisualStyle,
    enabled: Boolean,
    allThemes: Boolean,
): String {
    if (!enabled || wallpaperPath.isBlank()) return ""
    val isGlassOrBlur =
        visualStyle == AppVisualStyle.BLUR_THEME || visualStyle == AppVisualStyle.LIQUID_GLASS
    return if (allThemes || isGlassOrBlur) wallpaperPath else ""
}

private fun Context.findActivity(): Activity? {
    var current = this
    while (current is ContextWrapper) {
        if (current is Activity) return current
        current = current.baseContext
    }
    return null
}
