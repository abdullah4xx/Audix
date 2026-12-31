package com.abdullah4xx.audix.ui.theme

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.abdullah4xx.audix.R
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.colorControls
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import com.kyant.backdrop.highlight.Highlight
import com.kyant.backdrop.highlight.HighlightStyle
import com.kyant.backdrop.shadow.InnerShadow
import com.kyant.backdrop.shadow.Shadow
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.blur.HazeBlurStyle
import dev.chrisbanes.haze.blur.hazeBlur
import dev.chrisbanes.haze.hazeSource
import kotlin.math.cos
import kotlin.math.sin

/**
 * Shared monotonic phase provider for Liquid Chrome animations across all surfaces.
 */
val LocalLiquidChromePhase = compositionLocalOf<(() -> Float)?> { null }

@Composable
fun rememberContinuousChromePhase(active: Boolean): () -> Float {
    val phaseState = remember { mutableFloatStateOf(0.8f) }
    LaunchedEffect(active) {
        if (!active) return@LaunchedEffect
        var lastNanos = 0L
        while (true) {
            withFrameNanos { now ->
                if (lastNanos != 0L) {
                    val dt = ((now - lastNanos).toFloat() / 1_000_000_000f).coerceIn(0f, 0.05f)
                    val next = phaseState.floatValue + dt * 0.72f
                    phaseState.floatValue = if (next > 6283.1855f) next - 6283.1855f else next
                }
                lastNanos = now
            }
        }
    }
    return remember { { phaseState.floatValue } }
}

val LiquidSilverDarkColors =
    darkColorScheme(
        primary = Color(0xFFF1F5FD),
        onPrimary = Color(0xFF050609),
        primaryContainer = Color(0xFF212736),
        onPrimaryContainer = Color(0xFFF6F8FD),
        secondary = Color(0xFFC8D2E3),
        onSecondary = Color(0xFF080A0F),
        secondaryContainer = Color(0xFF1B202C),
        onSecondaryContainer = Color(0xFFECEFF8),
        tertiary = Color(0xFF97A4BC),
        onTertiary = Color(0xFF07090E),
        tertiaryContainer = Color(0xFF161A24),
        onTertiaryContainer = Color(0xFFDDE4F2),
        background = Color(0xFF040507),
        onBackground = Color(0xFFF4F6FB),
        surface = Color(0xFF0C0F16),
        onSurface = Color(0xFFF4F6FB),
        surfaceVariant = Color(0xFF171C27),
        onSurfaceVariant = Color(0xFFC6CFDF),
        outline = Color(0xFF6E7A93),
        outlineVariant = Color(0xFF2D3547),
        surfaceContainerLowest = Color(0xFF020305),
        surfaceContainerLow = Color(0xFF0A0D13),
        surfaceContainer = Color(0xFF11151F),
        surfaceContainerHigh = Color(0xFF1A202D),
        surfaceContainerHighest = Color(0xFF242B3C),
    )

val LiquidSilverLightColors =
    lightColorScheme(
        primary = Color(0xFF10141E),
        onPrimary = Color(0xFFF8FAFE),
        primaryContainer = Color(0xFFDCE2EE),
        onPrimaryContainer = Color(0xFF0E121A),
        secondary = Color(0xFF394254),
        onSecondary = Color(0xFFFFFFFF),
        secondaryContainer = Color(0xFFE3E8F2),
        onSecondaryContainer = Color(0xFF161B26),
        tertiary = Color(0xFF556076),
        onTertiary = Color(0xFFFFFFFF),
        tertiaryContainer = Color(0xFFECEFF7),
        onTertiaryContainer = Color(0xFF1B202C),
        background = Color(0xFFECEFF5),
        onBackground = Color(0xFF0F131C),
        surface = Color(0xFFF7F9FD),
        onSurface = Color(0xFF0F131C),
        surfaceVariant = Color(0xFFDFE5EF),
        onSurfaceVariant = Color(0xFF3B4354),
        outline = Color(0xFF7B859C),
        outlineVariant = Color(0xFFC2CAD9),
        surfaceContainerLowest = Color(0xFFFFFFFF),
        surfaceContainerLow = Color(0xFFF3F6FB),
        surfaceContainer = Color(0xFFE9EEF5),
        surfaceContainerHigh = Color(0xFFDFE5F0),
        surfaceContainerHighest = Color(0xFFD3DBE8),
    )

val LiquidSilverShapes =
    Shapes(
        extraSmall = RoundedCornerShape(12.dp),
        small = RoundedCornerShape(18.dp),
        medium = RoundedCornerShape(22.dp),
        large = RoundedCornerShape(28.dp),
        extraLarge = RoundedCornerShape(32.dp),
    )

private val SilverDisplayFont = FontFamily(Font(R.font.space_grotesk))

val LiquidSilverTypography =
    Typography(
        headlineMedium =
            TextStyle(
                fontFamily = SilverDisplayFont,
                fontWeight = FontWeight.Bold,
                fontSize = 27.sp,
                lineHeight = 34.sp,
                letterSpacing = (-0.55).sp,
            ),
        headlineSmall =
            TextStyle(
                fontFamily = SilverDisplayFont,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
                lineHeight = 29.sp,
                letterSpacing = (-0.4).sp,
            ),
        titleLarge =
            TextStyle(
                fontFamily = SilverDisplayFont,
                fontWeight = FontWeight.SemiBold,
                fontSize = 20.sp,
                lineHeight = 26.sp,
                letterSpacing = (-0.3).sp,
            ),
        titleMedium =
            TextStyle(
                fontFamily = SilverDisplayFont,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.5.sp,
                lineHeight = 22.sp,
                letterSpacing = (-0.15).sp,
            ),
        titleSmall =
            TextStyle(
                fontFamily = SilverDisplayFont,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.5.sp,
                lineHeight = 20.sp,
                letterSpacing = (-0.1).sp,
            ),
        bodyLarge =
            TextStyle(
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Normal,
                fontSize = 15.5.sp,
                lineHeight = 22.sp,
            ),
        bodyMedium =
            TextStyle(
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Normal,
                fontSize = 14.sp,
                lineHeight = 21.sp,
            ),
        bodySmall =
            TextStyle(
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Normal,
                fontSize = 12.5.sp,
                lineHeight = 18.sp,
            ),
        labelLarge =
            TextStyle(
                fontFamily = SilverDisplayFont,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.5.sp,
                lineHeight = 18.sp,
                letterSpacing = 0.08.sp,
            ),
        labelMedium =
            TextStyle(
                fontFamily = SilverDisplayFont,
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp,
                lineHeight = 16.sp,
                fontFeatureSettings = "tnum",
            ),
        labelSmall =
            TextStyle(
                fontFamily = SilverDisplayFont,
                fontWeight = FontWeight.Medium,
                fontSize = 11.sp,
                lineHeight = 15.sp,
                fontFeatureSettings = "tnum",
            ),
    )

@Stable
data class LiquidSilverMaterialSpec(
    val blurRadius: Dp,
    val frostRadius: Dp,
    val grainAmount: Float,
    val edgeStrength: Float,
    val refractionHeight: Dp,
    val refractionAmount: Dp,
    val baseTint: Color,
    val metallicTop: Color,
    val metallicBottom: Color,
    val highlightAlpha: Float,
    val highlightWidth: Dp,
    val innerShadowRadius: Dp,
    val innerShadowAlpha: Float,
    val shadowElevation: Dp,
    val shadowAlpha: Float,
)

fun resolveLiquidSilverMaterial(
    preset: LiquidGlassPreset,
    isDark: Boolean,
    tintOverride: Color? = null,
): LiquidSilverMaterialSpec {
    val blurRadius =
        when (preset) {
            LiquidGlassPreset.CARD -> if (isDark) 30.dp else 26.dp
            LiquidGlassPreset.BAR -> if (isDark) 36.dp else 32.dp
            LiquidGlassPreset.DROPLENS -> 16.dp
            LiquidGlassPreset.CHROME -> 30.dp
            LiquidGlassPreset.SHEET -> 42.dp
        }
    val frostRadius =
        when (preset) {
            LiquidGlassPreset.CARD -> if (isDark) 10.dp else 8.dp
            LiquidGlassPreset.BAR -> if (isDark) 12.dp else 10.dp
            LiquidGlassPreset.DROPLENS -> 3.dp
            LiquidGlassPreset.CHROME -> 10.dp
            LiquidGlassPreset.SHEET -> 18.dp
        }
    val grainAmount = 0.028f
    val edgeStrength = 1.15f
    val refractionHeight = 16.dp
    val refractionAmount = 22.dp

    val baseTint =
        tintOverride
            ?: if (isDark) {
                when (preset) {
                    LiquidGlassPreset.CARD -> Color(0x600A0D14)
                    LiquidGlassPreset.BAR -> Color(0x72080B11)
                    LiquidGlassPreset.DROPLENS -> Color(0x48121824)
                    LiquidGlassPreset.CHROME -> Color(0x680B0F17)
                    LiquidGlassPreset.SHEET -> Color(0xA807090F)
                }
            } else {
                when (preset) {
                    LiquidGlassPreset.CARD -> Color(0x56F3F6FC)
                    LiquidGlassPreset.BAR -> Color(0x64F6F8FD)
                    LiquidGlassPreset.DROPLENS -> Color(0x40FFFFFF)
                    LiquidGlassPreset.CHROME -> Color(0x5EF2F5FB)
                    LiquidGlassPreset.SHEET -> Color(0xA2F2F5FA)
                }
            }
    val metallicTop =
        if (isDark) {
            when (preset) {
                LiquidGlassPreset.DROPLENS -> Color(0x56E0E8F8)
                else -> Color(0x28C8D2E8)
            }
        } else {
            when (preset) {
                LiquidGlassPreset.DROPLENS -> Color(0x90FFFFFF)
                else -> Color(0x54FFFFFF)
            }
        }
    val metallicBottom =
        if (isDark) Color(0x2E040507) else Color(0x288C98B0)

    return LiquidSilverMaterialSpec(
        blurRadius = blurRadius,
        frostRadius = frostRadius,
        grainAmount = grainAmount,
        edgeStrength = edgeStrength,
        refractionHeight = refractionHeight,
        refractionAmount = refractionAmount,
        baseTint = baseTint,
        metallicTop = metallicTop,
        metallicBottom = metallicBottom,
        highlightAlpha = if (isDark) 0.82f else 0.88f,
        highlightWidth = 1.1.dp,
        innerShadowRadius = 8.dp,
        innerShadowAlpha = if (isDark) 0.35f else 0.12f,
        shadowElevation = when (preset) {
            LiquidGlassPreset.CARD -> 10.dp
            LiquidGlassPreset.BAR -> 16.dp
            LiquidGlassPreset.DROPLENS -> 18.dp
            LiquidGlassPreset.SHEET -> 28.dp
            else -> 12.dp
        },
        shadowAlpha = if (isDark) 0.45f else 0.15f,
    )
}

/**
 * Flagship **Liquid Chrome & Frosted Blur** surface modifier:
 * Combines Haze 2.2.0 frosted acrylic blur (live background diffusion) with Kyant0 lens refraction
 * and AGSL studio chrome micro-grain reflections.
 */
@Composable
fun Modifier.liquidSilver(
    shape: Shape,
    preset: LiquidGlassPreset = LiquidGlassPreset.CARD,
    tintOverride: Color? = null,
    frostOverride: Dp? = null,
    stateOverride: Backdrop? = null,
    pressProgress: (() -> Float)? = null,
    fluidPhase: (() -> Float)? = null,
    focalPoint: (() -> Offset)? = null,
): Modifier {
    val backdropState = stateOverride ?: LocalLiquidState.current
    val hazeState = LocalBlurHazeState.current
    val sharedChromePhase = LocalLiquidChromePhase.current
    val effectivePhase: () -> Float = fluidPhase ?: sharedChromePhase ?: { 0.8f }
    val darkProgress = LocalLiquidDarkProgress.current.coerceIn(0f, 1f)
    val lightSpec = remember(preset, tintOverride) {
        resolveLiquidSilverMaterial(preset = preset, isDark = false, tintOverride = tintOverride)
    }
    val darkSpec = remember(preset, tintOverride) {
        resolveLiquidSilverMaterial(preset = preset, isDark = true, tintOverride = tintOverride)
    }

    val animatedBlur = silverLerp(lightSpec.blurRadius.value, darkSpec.blurRadius.value, darkProgress).dp
    val animatedFrost = frostOverride ?: silverLerp(lightSpec.frostRadius.value, darkSpec.frostRadius.value, darkProgress).dp
    val animatedTint = lerp(lightSpec.baseTint, darkSpec.baseTint, darkProgress)
    val animatedMetalTop = lerp(lightSpec.metallicTop, darkSpec.metallicTop, darkProgress)
    val animatedMetalBottom = lerp(lightSpec.metallicBottom, darkSpec.metallicBottom, darkProgress)
    val animatedHighlightAlpha = silverLerp(lightSpec.highlightAlpha, darkSpec.highlightAlpha, darkProgress)
    val animatedInnerShadowAlpha = silverLerp(lightSpec.innerShadowAlpha, darkSpec.innerShadowAlpha, darkProgress)
    val animatedElevation = silverLerp(lightSpec.shadowElevation.value, darkSpec.shadowElevation.value, darkProgress).dp
    val animatedShadowAlpha = silverLerp(lightSpec.shadowAlpha, darkSpec.shadowAlpha, darkProgress)

    val surfaceShaderHolder =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            remember { LiquidChromeShaderHolder(LiquidChromeShaders.LIQUID_CHROME_SURFACE_AGSL) }
        } else {
            null
        }

    val hazeStyle =
        remember(animatedBlur, animatedTint) {
            HazeBlurStyle {
                blurEnabled(true)
                blurRadius(animatedBlur)
                noiseFactor(0.035f)
                colorEffects(listOf(dev.chrisbanes.haze.blur.HazeColorEffect.tint(animatedTint)))
            }
        }

    val hazedMod =
        if (hazeState != null) {
            this.hazeBlur(dev.chrisbanes.haze.HazeInput.Sources(hazeState), hazeStyle)
        } else {
            this
        }

    if (backdropState == null) {
        val fallbackBg = lerp(Color(0xFFF3F6FC), Color(0xFF0C0F16), darkProgress)
        val fallbackRim = lerp(Color(0xFF9EA8BC), Color(0xFF4B556B), darkProgress)
        return hazedMod
            .clip(shape)
            .background(fallbackBg.copy(alpha = 0.85f))
            .liquidChromeSurfaceOverlay(
                shape = shape,
                darkProgress = darkProgress,
                grainAmount = darkSpec.grainAmount,
                edgeStrength = darkSpec.edgeStrength,
                phaseProvider = effectivePhase,
                pressProvider = { pressProgress?.invoke() ?: 0f },
                focalProvider = { focalPoint?.invoke() ?: Offset(0.5f, 0.38f) },
            )
            .border(0.9.dp, fallbackRim.copy(alpha = 0.65f), shape)
    }

    val specularSilver = lerp(Color(0xFFFFFFFF), Color(0xFFEEF3FF), darkProgress)
    val secondaryChrome = lerp(Color(0xFF8894AC), Color(0xFF5D6982), darkProgress)

    return hazedMod.drawBackdrop(
        backdrop = backdropState,
        shape = { shape },
        effects = {
            val press = pressProgress?.invoke()?.coerceIn(0f, 1.4f) ?: 0f
            val ripple = sin(effectivePhase())
            vibrancy()
            blur(animatedFrost.toPx())
            colorControls(
                brightness = if (darkProgress >= 0.5f) -0.02f + press * 0.03f else 0.02f,
                contrast = (1.16f + press * 0.05f).coerceIn(1f, 1.30f),
                saturation = if (darkProgress >= 0.5f) 0.58f else 0.68f,
            )
            lens(
                refractionHeight = (lightSpec.refractionHeight.toPx() + press * 5.dp.toPx() + ripple * 1.1.dp.toPx()).coerceAtLeast(1f),
                refractionAmount = (lightSpec.refractionAmount.toPx() + press * 8.dp.toPx() + ripple * 1.8.dp.toPx()).coerceAtLeast(1f),
                depthEffect = true,
                chromaticAberration = false,
            )
        },
        highlight = {
            val p = pressProgress?.invoke()?.coerceIn(0f, 1.4f) ?: 0f
            Highlight(
                width = lightSpec.highlightWidth,
                blurRadius = 0.85.dp,
                alpha = (animatedHighlightAlpha + p * 0.12f).coerceIn(0f, 1f),
                style = HighlightStyle.Default(angle = 38f, falloff = 1.15f),
            )
        },
        shadow = {
            if (animatedElevation > 0.dp) {
                Shadow(
                    radius = animatedElevation,
                    offset = DpOffset(0.dp, animatedElevation * 0.34f),
                    color = lerp(Color(0xFF1A2233), Color.Black, darkProgress),
                    alpha = animatedShadowAlpha,
                )
            } else {
                null
            }
        },
        innerShadow = {
            if (lightSpec.innerShadowRadius > 0.dp && animatedInnerShadowAlpha > 0.005f) {
                val p = pressProgress?.invoke()?.coerceIn(0f, 1.4f) ?: 0f
                InnerShadow(
                    radius = lightSpec.innerShadowRadius + (p * 3f).dp,
                    offset = DpOffset(0.dp, 1.5.dp),
                    color = lerp(Color(0xFF283248), Color.Black, darkProgress),
                    alpha = (animatedInnerShadowAlpha + p * 0.08f).coerceIn(0f, 0.75f),
                )
            } else {
                null
            }
        },
        onDrawSurface = {
            val p = pressProgress?.invoke()?.coerceIn(0f, 1.4f) ?: 0f
            val phase = effectivePhase()
            val shimmerShift = cos(phase * 0.85f) * size.width * 0.09f
            val outline = shape.createOutline(size, layoutDirection, this)

            drawRect(color = animatedTint)

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && surfaceShaderHolder != null) {
                val focus = focalPoint?.invoke() ?: Offset(0.5f, 0.36f)
                surfaceShaderHolder.updateSurfaceUniforms(
                    width = size.width,
                    height = size.height,
                    phase = phase,
                    darkProgress = darkProgress,
                    press = p,
                    focalX = focus.x,
                    focalY = focus.y,
                    grainAmount = darkSpec.grainAmount,
                    edgeStrength = darkSpec.edgeStrength,
                )
                drawOutline(outline = outline, brush = surfaceShaderHolder.asBrush())
            } else {
                drawRect(
                    brush =
                        Brush.linearGradient(
                            0f to animatedMetalTop,
                            0.30f to animatedMetalTop.copy(alpha = animatedMetalTop.alpha * 0.25f),
                            0.68f to Color.Transparent,
                            1f to animatedMetalBottom,
                            start = Offset(shimmerShift * 0.4f, 0f),
                            end = Offset(size.width * 0.85f + shimmerShift * 0.4f, size.height),
                        ),
                )
            }

            val rimAlphaTop = silverLerp(0.86f, 0.70f, darkProgress)
            val chromeRim =
                Brush.linearGradient(
                    0f to specularSilver.copy(alpha = rimAlphaTop),
                    0.30f to specularSilver.copy(alpha = rimAlphaTop * 0.24f),
                    0.66f to secondaryChrome.copy(alpha = rimAlphaTop * 0.42f),
                    1f to specularSilver.copy(alpha = rimAlphaTop * 0.72f),
                    start = Offset(shimmerShift * 0.35f, 0f),
                    end = Offset(size.width + shimmerShift * 0.35f, size.height),
                )
            drawOutline(
                outline = outline,
                brush = chromeRim,
                style = Stroke(width = if (preset == LiquidGlassPreset.DROPLENS) 1.15.dp.toPx() else 0.90.dp.toPx()),
            )
        },
    )
}

/**
 * Flagship Liquid Chrome backdrop combining Haze source and molten-mercury SDF shaders.
 */
@Composable
fun LiquidSilverBackdropCanvas(
    isDark: Boolean,
    phaseProvider: () -> Float,
    modifier: Modifier = Modifier,
) {
    val d = LocalLiquidDarkProgress.current.coerceIn(0f, 1f)
    val sharedPhase = LocalLiquidChromePhase.current
    val effectivePhase = sharedPhase ?: phaseProvider
    val hazeState = LocalBlurHazeState.current

    Box(
        modifier =
            modifier
                .then(
                    if (hazeState != null) Modifier.hazeSource(hazeState)
                    else Modifier,
                )
                .moltenSilverBackdropShader(
                    darkProgress = d,
                    phaseProvider = effectivePhase,
                ),
    ) {
        CustomWallpaperBackdrop(
            modifier = Modifier.fillMaxSize(),
            edgeVignetteScale = 0.92f,
        )
    }
}

private fun silverLerp(start: Float, stop: Float, fraction: Float): Float =
    start + (stop - start) * fraction
