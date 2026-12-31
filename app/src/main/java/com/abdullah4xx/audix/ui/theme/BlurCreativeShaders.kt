package com.abdullah4xx.audix.ui.theme

import android.graphics.RuntimeShader
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Custom AGSL / RuntimeShader optical effects for **Creative Blur** and **Optical Glass** surfaces.
 *
 * Design notes:
 * - Zero colored aurora waves: Blur Theme shaders stay strictly monochrome white/black/neutral gray.
 * - Uses native Android `RuntimeShader` (AGSL) on API 33+ with lightweight procedural math tuned
 *   for smooth 60–120Hz scrolling on mid-range Android devices.
 * - Falls back cleanly to Compose vector gradients on API 24–32 so every device keeps crisp visuals.
 */
object CreativeBlurShaders {

    /**
     * Strictly monochrome satin frosted-acrylic micro-grain + subtle edge fresnel bevel (AGSL).
     * Adds tactile optical frost texture on top of real Haze 2.2.0 Gaussian backdrop blur without
     * introducing color casts or animated waves.
     */
    const val MONOCHROME_SATIN_FROST_AGSL = """
        uniform float2 uResolution;
        uniform float uGrainAmount;
        uniform float uIsDark;
        uniform float uEdgeStrength;

        // Lightweight hash for crisp film-grain frost texture (fast on mobile GPUs)
        float hash21(float2 p) {
            p = fract(p * float2(123.34, 456.21));
            p += dot(p, p + 45.32);
            return fract(p.x * p.y);
        }

        half4 main(float2 fragCoord) {
            float2 uv = fragCoord / max(uResolution, float2(1.0));
            // Fine optical satin grain centered around zero
            float n = (hash21(floor(fragCoord * 1.0)) - 0.5) * 2.0;
            float grainAlpha = abs(n) * uGrainAmount;
            half grainTone = n > 0.0 ? 1.0 : 0.0;

            // Subtle neutral top-edge satin catchlight (strictly monochrome)
            float topCatch = pow(clamp(1.0 - uv.y * 2.4, 0.0, 1.0), 2.2);
            float catchAlpha = topCatch * (uIsDark > 0.5 ? 0.065 : 0.19) * uEdgeStrength;

            // Gentle corner-to-corner edge fresnel brightening
            float edgeDist = min(min(uv.x, 1.0 - uv.x), min(uv.y, 1.0 - uv.y));
            float rimMask = 1.0 - smoothstep(0.0, 0.16, edgeDist);
            float rimAlpha = rimMask * (uIsDark > 0.5 ? 0.055 : 0.09) * uEdgeStrength;

            half3 grainRgb = half3(grainTone);
            half3 sheenRgb = half3(1.0);
            float totalLightAlpha = catchAlpha + rimAlpha;

            // Premultiplied blend: combine neutral white catchlight + fine grain
            half outA = clamp(grainAlpha + totalLightAlpha, 0.0, 0.35);
            half3 outRgb = (grainRgb * grainAlpha + sheenRgb * totalLightAlpha) / max(outA, 0.001);
            return half4(outRgb * outA, outA);
        }
    """

    /**
     * Optical convex glass lens chromatic dispersion shader (AGSL).
     * Creates subtle physical refraction highlights & tiny warm-to-cool prism edge whisper
     * around the sliding glass magnifying lens in Liquid Glass toggles.
     */
    const val OPTICAL_LENS_DISPERSION_AGSL = """
        uniform float2 uResolution;
        uniform float uActiveAmount;
        uniform float uIsDark;

        half4 main(float2 fragCoord) {
            float2 res = max(uResolution, float2(1.0));
            float2 uv = (fragCoord / res) * 2.0 - 1.0;
            float r = length(uv);
            if (r > 1.02) {
                return half4(0.0);
            }

            // Convex dome normal approximation
            float edge = smoothstep(0.45, 0.98, r);
            float innerGloss = smoothstep(0.95, 0.25, length(uv - float2(-0.34, -0.44)));

            // Directional specular rim crescent (top-left bright, bottom-right bounce)
            float topLeft = clamp(dot(normalize(uv + 0.0001), normalize(float2(-0.62, -0.78))), 0.0, 1.0);
            float bottomRight = clamp(dot(normalize(uv + 0.0001), normalize(float2(0.62, 0.78))), 0.0, 1.0);
            float rimArc = smoothstep(0.76, 0.98, r) * (pow(topLeft, 1.6) * 0.65 + pow(bottomRight, 1.6) * 0.42);

            // Subtle chromatic amber-peach dispersion whisper on the right flank over green track
            float rightFlank = smoothstep(0.18, 0.88, uv.x) * smoothstep(0.72, 0.0, abs(uv.y)) * smoothstep(0.35, 0.92, r);
            half3 prismWarm = half3(0.96, 0.56, 0.24);
            float prismAlpha = rightFlank * uActiveAmount * (uIsDark > 0.5 ? 0.22 : 0.28);

            // Soft convex glass interior lift
            float domeAlpha = edge * (uIsDark > 0.5 ? 0.14 : 0.18) + innerGloss * (uIsDark > 0.5 ? 0.14 : 0.26);
            half3 whiteRgb = half3(1.0);

            float whiteAlpha = clamp(domeAlpha + rimArc * (uIsDark > 0.5 ? 0.52 : 0.72), 0.0, 0.85);
            float outA = clamp(whiteAlpha + prismAlpha, 0.0, 0.88);
            half3 outRgb = (whiteRgb * whiteAlpha + prismWarm * prismAlpha) / max(outA, 0.001);
            return half4(outRgb * outA, outA);
        }
    """
}

/**
 * Applies a strictly monochrome AGSL satin frosted-grain & fresnel rim overlay on API 33+,
 * falling back to a clean monochrome sheen gradient on older Android versions.
 */
@Composable
fun Modifier.blurMonochromeSatinShader(
    shape: androidx.compose.ui.graphics.Shape,
    isDark: Boolean,
    grainAmount: Float,
    edgeStrength: Float = 1f,
): Modifier {
    val shaderBrush =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            remember {
                CreativeBlurRuntimeHolder(CreativeBlurShaders.MONOCHROME_SATIN_FROST_AGSL)
            }
        } else {
            null
        }

    return this.drawWithCache {
        val outline = shape.createOutline(size, layoutDirection, this)
        val fallbackSheen =
            Brush.verticalGradient(
                0f to Color.White.copy(alpha = (if (isDark) 0.11f else 0.28f) * edgeStrength),
                0.30f to Color.White.copy(alpha = (if (isDark) 0.03f else 0.07f) * edgeStrength),
                0.65f to Color.Transparent,
                1f to Color.Transparent,
            )
        val brush =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && shaderBrush != null) {
                shaderBrush.updateSatinUniforms(
                    width = size.width,
                    height = size.height,
                    grainAmount = grainAmount.coerceIn(0f, 0.12f),
                    isDark = if (isDark) 1f else 0f,
                    edgeStrength = edgeStrength.coerceIn(0f, 1.5f),
                )
                shaderBrush.asBrush()
            } else {
                null
            }
        onDrawWithContent {
            if (brush != null) {
                drawOutline(outline = outline, brush = brush)
            } else {
                drawOutline(outline = outline, brush = fallbackSheen)
            }
            drawContent()
        }
    }
}

/**
 * Applies the optical convex glass lens dispersion + specular arc finish on API 33+,
 * with crisp vector highlight arcs on API 24–32.
 */
@Composable
fun Modifier.opticalLensDispersionOverlay(
    activeAmount: Float,
    isDark: Boolean,
    rimStrokeWidth: Dp = 1.dp,
): Modifier {
    val shaderHolder =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            remember {
                CreativeBlurRuntimeHolder(CreativeBlurShaders.OPTICAL_LENS_DISPERSION_AGSL)
            }
        } else {
            null
        }

    return this.drawWithCache {
        val strokePx = rimStrokeWidth.toPx()
        val r = size.minDimension * 0.5f
        val center = Offset(size.width * 0.5f, size.height * 0.5f)
        val brush =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && shaderHolder != null) {
                shaderHolder.updateLensUniforms(
                    width = size.width,
                    height = size.height,
                    activeAmount = activeAmount.coerceIn(0f, 1f),
                    isDark = if (isDark) 1f else 0f,
                )
                shaderHolder.asBrush()
            } else {
                null
            }
        val warmFallback =
            Brush.radialGradient(
                colors =
                    listOf(
                        Color(0xFFF5903D).copy(alpha = 0.24f * activeAmount),
                        Color.Transparent,
                    ),
                center = Offset(size.width * 0.80f, size.height * 0.50f),
                radius = r * 0.72f,
            )
        onDrawWithContent {
            drawContent()
            if (brush != null) {
                drawCircle(brush = brush, radius = r, center = center)
            } else if (activeAmount > 0.02f) {
                drawCircle(brush = warmFallback, radius = r, center = center)
            }
            // Razor-sharp outer optical rim
            drawCircle(
                brush =
                    Brush.linearGradient(
                        0f to Color.White.copy(alpha = if (isDark) 0.78f else 0.96f),
                        0.45f to Color.White.copy(alpha = if (isDark) 0.16f else 0.34f),
                        0.72f to Color.White.copy(alpha = if (isDark) 0.28f else 0.48f),
                        1f to Color.White.copy(alpha = if (isDark) 0.68f else 0.90f),
                        start = Offset.Zero,
                        end = Offset(size.width, size.height),
                    ),
                radius = r - strokePx * 0.5f,
                center = center,
                style = Stroke(width = strokePx),
            )
        }
    }
}

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
private class CreativeBlurRuntimeHolder(agslSource: String) {
    private val runtimeShader = RuntimeShader(agslSource)
    private val brush = ShaderBrush(runtimeShader)

    fun updateSatinUniforms(
        width: Float,
        height: Float,
        grainAmount: Float,
        isDark: Float,
        edgeStrength: Float,
    ) {
        runtimeShader.setFloatUniform("uResolution", width.coerceAtLeast(1f), height.coerceAtLeast(1f))
        runtimeShader.setFloatUniform("uGrainAmount", grainAmount)
        runtimeShader.setFloatUniform("uIsDark", isDark)
        runtimeShader.setFloatUniform("uEdgeStrength", edgeStrength)
    }

    fun updateLensUniforms(
        width: Float,
        height: Float,
        activeAmount: Float,
        isDark: Float,
    ) {
        runtimeShader.setFloatUniform("uResolution", width.coerceAtLeast(1f), height.coerceAtLeast(1f))
        runtimeShader.setFloatUniform("uActiveAmount", activeAmount)
        runtimeShader.setFloatUniform("uIsDark", isDark)
    }

    fun asBrush(): ShaderBrush = brush
}
