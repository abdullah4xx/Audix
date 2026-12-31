package com.abdullah4xx.audix.ui.theme

import android.graphics.RenderEffect
import android.graphics.Shader
import android.os.Build
import androidx.compose.foundation.border
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazeProgressive
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.blur.HazeBlurStyle
import dev.chrisbanes.haze.blur.HazeColorEffect
import dev.chrisbanes.haze.blur.hazeBlur

/**
 * Monochrome Creative Blur & live Backdrop Blur pipeline powered by **Haze 2.2.0**
 * enhanced with optional [HazeProgressive] gradient falloff and native **AGSL RuntimeShader**
 * satin frosted micro-grain on API 33+.
 *
 * Strictly monochrome white/gray/black (zero colored waves or hues).
 */
@Composable
fun Modifier.blurGlassSurface(
    shape: Shape,
    tier: BlurSurfaceTier = BlurSurfaceTier.CARD,
    hazeStateOverride: HazeState? = null,
    tintOverride: Color? = null,
    interactivePress: Float = 0f,
    ambientTintOverride: Color? = null,
    progressiveTopFade: Boolean = false,
): Modifier {
    val hazeState = hazeStateOverride ?: LocalBlurHazeState.current
    val d = LocalLiquidDarkProgress.current.coerceIn(0f, 1f)
    val canvasBg = MaterialTheme.colorScheme.background
    val lightSpec = remember(tier) { resolveBlurSurfaceSpec(tier, isDark = false) }
    val darkSpec = remember(tier) { resolveBlurSurfaceSpec(tier, isDark = true) }

    val baseTint = tintOverride ?: lerp(lightSpec.surfaceTint, darkSpec.surfaceTint, d)
    val fallbackTint = tintOverride ?: lerp(lightSpec.fallbackTint, darkSpec.fallbackTint, d)
    val borderColor = lerp(lightSpec.borderColor, darkSpec.borderColor, d)
    val borderWidth = lerp(lightSpec.borderWidth.value, darkSpec.borderWidth.value, d).dp
    val baseBlur = lerp(lightSpec.blurRadius.value, darkSpec.blurRadius.value, d).dp
    val blurRadius = (baseBlur + (interactivePress * 3f).dp).coerceAtLeast(10.dp)
    val noise = lerp(lightSpec.noiseFactor, darkSpec.noiseFactor, d)

    val resolvedTint =
        if (interactivePress > 0.01f) {
            lerp(
                baseTint,
                lerp(Color(0x99ECECEC), Color(0x88262626), d),
                interactivePress * 0.42f,
            )
        } else {
            baseTint
        }

    val blurStyle =
        remember(blurRadius, resolvedTint, fallbackTint, canvasBg, noise, progressiveTopFade) {
            HazeBlurStyle {
                blurEnabled(true)
                blurRadius(blurRadius)
                noiseFactor(noise)
                blurredEdgeTreatment(BlurredEdgeTreatment.Rectangle)
                backgroundColor(canvasBg)
                colorEffects(listOf(HazeColorEffect.tint(resolvedTint)))
                fallbackColorEffect(HazeColorEffect.tint(fallbackTint))
                if (progressiveTopFade) {
                    progressive(
                        HazeProgressive.verticalGradient(
                            startIntensity = 1f,
                            endIntensity = 0.25f,
                        ),
                    )
                }
            }
        }

    val blurMod =
        if (hazeState != null) {
            Modifier.hazeBlur(
                input = HazeInput.Sources(hazeState),
                style = blurStyle,
            )
        } else {
            Modifier
        }

    val hasBorder = borderWidth > 0.dp && borderColor.alpha > 0.005f
    val floatShadowDp =
        when (tier) {
            BlurSurfaceTier.SHEET -> if (d >= 0.5f) 16.dp else 14.dp
            BlurSurfaceTier.ELEVATED -> if (d >= 0.5f) 10.dp else 8.dp
            BlurSurfaceTier.BAR -> if (d >= 0.5f) 6.dp else 4.dp
            else -> 0.dp
        }
    val shadowMod =
        if (floatShadowDp > 0.dp) {
            val shadowTint = lerp(Color(0x2E000000), Color(0x88000000), d)
            Modifier.shadow(
                elevation = floatShadowDp,
                shape = shape,
                clip = false,
                ambientColor = shadowTint,
                spotColor = shadowTint,
            )
        } else {
            Modifier
        }

    val edgeStrength =
        when (tier) {
            BlurSurfaceTier.BASE -> 0f
            BlurSurfaceTier.ELEVATED, BlurSurfaceTier.BAR -> 1.15f
            BlurSurfaceTier.PILL -> 1.25f
            BlurSurfaceTier.SHEET -> 1.0f
            else -> 0.85f
        }
    val rimTopColor = lerp(Color(0xE6FFFFFF), Color(0x61FFFFFF), d)
    val rimBottomColor = lerp(Color(0x3D141414), borderColor, d)
    val grainAmount = (noise * 1.1f).coerceIn(0f, 0.075f)

    return this
        .then(shadowMod)
        .clip(shape)
        .then(blurMod)
        .blurMonochromeSatinShader(
            shape = shape,
            isDark = d >= 0.5f,
            grainAmount = grainAmount,
            edgeStrength = edgeStrength,
        )
        .drawWithCache {
            val outline = shape.createOutline(size, layoutDirection, this)
            val rimBrush =
                if (hasBorder) {
                    Brush.linearGradient(
                        0f to rimTopColor,
                        0.45f to rimBottomColor.copy(alpha = rimBottomColor.alpha * 0.65f),
                        1f to rimBottomColor,
                        start = Offset.Zero,
                        end = Offset(size.width, size.height),
                    )
                } else {
                    null
                }
            val strokePx = borderWidth.toPx()
            onDrawWithContent {
                if (hazeState == null) {
                    drawOutline(outline = outline, color = fallbackTint)
                }
                drawContent()
                if (rimBrush != null) {
                    drawOutline(
                        outline = outline,
                        brush = rimBrush,
                        style = Stroke(width = strokePx),
                    )
                }
            }
        }
}

/**
 * Native Android [RenderEffect] Gaussian blur modifier on API 31+ with graceful fallback.
 */
fun Modifier.nativeBackdropBlur(radiusDp: Dp): Modifier =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && radiusDp > 0.dp) {
        this.graphicsLayer {
            val px = radiusDp.toPx().coerceAtLeast(1f)
            renderEffect = RenderEffect.createBlurEffect(px, px, Shader.TileMode.CLAMP).asComposeRenderEffect()
        }
    } else {
        this
    }
