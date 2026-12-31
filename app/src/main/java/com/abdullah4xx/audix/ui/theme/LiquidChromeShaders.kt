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
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.sin

/**
 * Native AGSL (Android 13+ / API 33+) RuntimeShader suite for **Liquid Chrome & Frosted Blur**,
 * fusing tactile satin micro-grain, studio metal reflections, and Schlick Fresnel sheen,
 * with calibrated Compose vector fallbacks on API 24–32.
 */
object LiquidChromeShaders {

    /**
     * Domain-warped FBM + smooth-minimum SDF metaball molten silver backdrop with analytical
     * surface normals, procedural studio environment reflection mapping, Blinn-Phong specular
     * ridges, and Schlick Fresnel edge brightening.
     */
    const val MOLTEN_SILVER_BACKDROP_AGSL = """
        uniform float2 uResolution;
        uniform float uPhase;
        uniform float uDarkProgress;

        float hash21(float2 p) {
            p = fract(p * float2(127.1, 311.7));
            p += dot(p, p + 34.45);
            return fract(p.x * p.y);
        }

        float valueNoise(float2 p) {
            float2 i = floor(p);
            float2 f = fract(p);
            float2 u = f * f * (3.0 - 2.0 * f);
            float a = hash21(i);
            float b = hash21(i + float2(1.0, 0.0));
            float c = hash21(i + float2(0.0, 1.0));
            float d = hash21(i + float2(1.0, 1.0));
            return mix(mix(a, b, u.x), mix(c, d, u.x), u.y);
        }

        float fbm2(float2 p) {
            float v = 0.0;
            float amp = 0.54;
            mat2 rot = mat2(0.80, -0.60, 0.60, 0.80);
            for (int i = 0; i < 2; i++) {
                v += amp * valueNoise(p);
                p = rot * p * 2.03 + float2(1.7, 9.2);
                amp *= 0.46;
            }
            return v;
        }

        float smin(float a, float b, float k) {
            float h = clamp(0.5 + 0.5 * (b - a) / max(k, 0.0001), 0.0, 1.0);
            return mix(b, a, h) - k * h * (1.0 - h);
        }

        float moltenHeight(float2 p, float t) {
            float2 q = float2(
                fbm2(p * 1.35 + float2(t * 0.22, -t * 0.14)),
                fbm2(p * 1.35 + float2(-t * 0.18 + 3.1, t * 0.16 + 1.4))
            );
            float2 wp = p + (q - 0.5) * 0.34;

            float2 c1 = float2(-0.34 + 0.24 * cos(t * 0.65), -0.46 + 0.18 * sin(t * 0.52));
            float2 c2 = float2(0.36 + 0.22 * sin(t * 0.58 + 1.1), -0.14 + 0.24 * cos(t * 0.48));
            float2 c3 = float2(-0.18 + 0.26 * sin(t * 0.44 + 2.4), 0.40 + 0.18 * cos(t * 0.62));
            float2 c4 = float2(0.30 + 0.20 * cos(t * 0.50 + 4.0), 0.56 + 0.16 * sin(t * 0.56));

            float d1 = length(wp - c1) - 0.34;
            float d2 = length(wp - c2) - 0.30;
            float d3 = length(wp - c3) - 0.36;
            float d4 = length(wp - c4) - 0.27;

            float sdf = smin(smin(d1, d2, 0.32), smin(d3, d4, 0.34), 0.30);
            float blobMask = 1.0 - smoothstep(-0.28, 0.48, sdf);
            float ripples = fbm2(wp * 2.25 + q * 1.4 + float2(0.0, t * 0.12));
            return blobMask * 0.68 + ripples * 0.32;
        }

        half3 sampleChromeStudioEnv(float3 r, float isDark) {
            float horizon = smoothstep(-0.18, 0.22, r.y);
            float crispHorizonLine = exp(-abs(r.y + 0.04) * 11.0);
            float overheadSoftbox =
                smoothstep(0.30, 0.78, r.y) *
                smoothstep(0.68, 0.06, abs(r.x + r.z * 0.28));
            float sideStrip =
                smoothstep(0.28, 0.85, abs(r.x)) *
                smoothstep(0.50, 0.05, abs(r.y - 0.18));

            if (isDark > 0.5) {
                half3 abyss = half3(0.012, 0.016, 0.024);
                half3 steelMid = half3(0.085, 0.105, 0.148);
                half3 zenithSilver = half3(0.340, 0.385, 0.465);
                half3 pureChrome = half3(0.880, 0.915, 0.985);
                half3 env = mix(abyss, steelMid, horizon);
                env = mix(env, zenithSilver, smoothstep(0.18, 0.92, r.y) * 0.58);
                env += pureChrome * (overheadSoftbox * 0.46 + crispHorizonLine * 0.16 + sideStrip * 0.20);
                return env;
            } else {
                half3 brushedDarkBand = half3(0.480, 0.520, 0.595);
                half3 platinumMid = half3(0.860, 0.892, 0.945);
                half3 brightSilver = half3(0.980, 0.990, 1.000);
                half3 env = mix(brushedDarkBand, platinumMid, horizon);
                env = mix(env, brightSilver, smoothstep(0.12, 0.88, r.y) * 0.78);
                env += half3(1.0) * (overheadSoftbox * 0.28 + crispHorizonLine * 0.14 + sideStrip * 0.12);
                return env;
            }
        }

        half4 main(float2 fragCoord) {
            float2 res = max(uResolution, float2(1.0));
            float minDim = min(res.x, res.y);
            float2 p = (fragCoord - 0.5 * res) / minDim;
            float t = uPhase;

            float eps = 0.016;
            float h0 = moltenHeight(p, t);
            float hx = moltenHeight(p + float2(eps, 0.0), t);
            float hy = moltenHeight(p + float2(0.0, eps), t);

            float3 n = normalize(float3((h0 - hx) / eps * 0.28, (h0 - hy) / eps * 0.28, 1.0));
            float3 v = float3(0.0, 0.0, 1.0);
            float3 r = reflect(-v, n);

            float ndotv = clamp(dot(n, v), 0.0, 1.0);
            float fresnel = 0.16 + 0.84 * pow(max(1.0 - ndotv, 0.0001), 3.2);

            float3 l1 = normalize(float3(-0.52, -0.68, 0.52));
            float3 l2 = normalize(float3(0.64, 0.52, 0.56));
            float3 h1 = normalize(l1 + v);
            float3 h2 = normalize(l2 + v);
            float specTight = pow(max(dot(n, h1), 0.0001), 38.0) * 0.58 +
                              pow(max(dot(n, h2), 0.0001), 24.0) * 0.34;
            float specBroad = pow(max(dot(n, h1), 0.0001), 7.0) * 0.18;

            half3 envDark = sampleChromeStudioEnv(r, 1.0);
            half3 envLight = sampleChromeStudioEnv(r, 0.0);
            half3 envColor = mix(envLight, envDark, uDarkProgress);

            half3 baseObsidian = mix(half3(0.91, 0.93, 0.96), half3(0.012, 0.015, 0.022), uDarkProgress);
            half3 chromeRgb = mix(baseObsidian, envColor, clamp(fresnel * 0.82 + h0 * 0.26, 0.0, 1.0));

            half3 specTint = mix(half3(1.0), half3(0.92, 0.95, 1.0), uDarkProgress);
            float specScale = mix(0.32, 0.44, uDarkProgress);
            chromeRgb += specTint * (specTight * specScale + specBroad * mix(0.22, 0.36, uDarkProgress));

            float vignette = smoothstep(1.38, 0.25, length(p));
            half3 finalRgb = mix(baseObsidian, chromeRgb, 0.60 + 0.40 * vignette);
            return half4(clamp(finalRgb, half3(0.0), half3(1.0)), 1.0);
        }
    """

    /**
     * Liquid Chrome surface shader: fuses frosted satin micro-grain, anisotropic studio chrome,
     * Schlick Fresnel edge bevel, and touch-reactive specular flare.
     */
    const val LIQUID_CHROME_SURFACE_AGSL = """
        uniform float2 uResolution;
        uniform float uPhase;
        uniform float uDarkProgress;
        uniform float uPress;
        uniform float2 uFocal;
        uniform float uGrainAmount;
        uniform float uEdgeStrength;

        float hash21(float2 p) {
            p = fract(p * float2(123.34, 456.21));
            p += dot(p, p + 45.32);
            return fract(p.x * p.y);
        }

        half4 main(float2 fragCoord) {
            float2 res = max(uResolution, float2(1.0));
            float2 uv = fragCoord / res;

            float n = (hash21(floor(fragCoord)) - 0.5) * 2.0;
            float grainAlpha = abs(n) * uGrainAmount;
            half grainTone = n > 0.0 ? 1.0 : 0.0;

            float diag = (uv.x * 0.68 + uv.y * 0.32) + sin(uv.y * 3.1 + uPhase * 0.65) * 0.045;
            float horizonBand = exp(-pow((diag - 0.24 - 0.05 * cos(uPhase * 0.5)) * 4.2, 2.0));
            float secondaryBand = exp(-pow((diag - 0.78 + 0.04 * sin(uPhase * 0.4)) * 5.2, 2.0));
            float topCatch = pow(clamp(1.0 - uv.y * 2.8, 0.0, 1.0), 2.0);

            float edgeDist = min(min(uv.x, 1.0 - uv.x), min(uv.y, 1.0 - uv.y));
            float fresnelRim = pow(1.0 - smoothstep(0.0, 0.14, edgeDist), 2.1);

            float2 aspectUv = float2(uv.x * (res.x / max(res.y, 1.0)), uv.y);
            float2 aspectFocal = float2(uFocal.x * (res.x / max(res.y, 1.0)), uFocal.y);
            float dFocal = length(aspectUv - aspectFocal);
            float touchFlare = exp(-dFocal * dFocal * 9.0) * clamp(uPress, 0.0, 1.3);

            float lightAlpha =
                horizonBand * mix(0.26, 0.11, uDarkProgress) * uEdgeStrength +
                secondaryBand * mix(0.12, 0.05, uDarkProgress) * uEdgeStrength +
                topCatch * mix(0.22, 0.08, uDarkProgress) * uEdgeStrength +
                fresnelRim * mix(0.18, 0.10, uDarkProgress) * uEdgeStrength +
                touchFlare * mix(0.28, 0.22, uDarkProgress);

            float trough = pow(clamp((uv.y - 0.45) * 1.8, 0.0, 1.0), 1.8) * mix(0.06, 0.14, uDarkProgress);

            half3 sheenRgb = mix(half3(1.0), half3(0.90, 0.94, 1.0), uDarkProgress);
            half3 grainRgb = half3(grainTone);
            half3 troughRgb = mix(half3(0.32, 0.37, 0.46), half3(0.01, 0.015, 0.025), uDarkProgress);

            float totalA = clamp(grainAlpha + lightAlpha + trough, 0.0, 0.44);
            half3 rgb =
                (grainRgb * grainAlpha + sheenRgb * lightAlpha + troughRgb * trough) /
                max(totalA, 0.001);
            return half4(rgb * totalA, totalA);
        }
    """

    /**
     * Analytical 3D Liquid Mercury Sphere shader with studio horizon reflection & Fresnel meniscus.
     */
    const val MERCURY_SPHERE_AGSL = """
        uniform float2 uResolution;
        uniform float uPhase;
        uniform float uDarkProgress;
        uniform float uPress;

        half4 main(float2 fragCoord) {
            float2 res = max(uResolution, float2(1.0));
            float2 uv = (fragCoord / res) * 2.0 - 1.0;
            float r2 = dot(uv, uv);
            if (r2 > 1.02) {
                return half4(0.0);
            }

            float z = sqrt(max(0.0001, 1.0 - min(r2, 0.999)));
            float rippleX = sin(uv.y * 4.5 + uPhase) * 0.035 * (1.0 + uPress * 0.8);
            float rippleY = cos(uv.x * 4.5 - uPhase * 0.8) * 0.035 * (1.0 + uPress * 0.8);
            float3 n = normalize(float3(uv.x + rippleX, uv.y + rippleY, z));
            float3 v = float3(0.0, 0.0, 1.0);
            float3 r = reflect(-v, n);

            float upperSky = smoothstep(-0.08, 0.45, -r.y);
            float equatorBand = exp(-pow((r.y - 0.14) * 5.2, 2.0));
            float bottomBounce = smoothstep(0.35, 0.92, r.y) * 0.55;

            half3 darkHorizon = mix(half3(0.24, 0.28, 0.36), half3(0.07, 0.09, 0.14), uDarkProgress);
            half3 midChrome = mix(half3(0.76, 0.81, 0.89), half3(0.58, 0.65, 0.77), uDarkProgress);
            half3 highlightChrome = half3(0.97, 0.985, 1.0);

            half3 color = mix(darkHorizon, midChrome, upperSky);
            color = mix(color, darkHorizon * 0.75, equatorBand * 0.72);
            color = mix(color, highlightChrome, smoothstep(0.28, 0.82, -r.y) * 0.88);
            color += midChrome * bottomBounce * 0.45;

            float3 l1 = normalize(float3(-0.46, -0.64, 0.62));
            float3 h1 = normalize(l1 + v);
            float keySpec = pow(max(dot(n, h1), 0.0001), 36.0);
            float softSpec = pow(max(dot(n, h1), 0.0001), 8.0) * 0.22;
            color += half3(1.0) * (keySpec * 0.72 + softSpec);

            float fresnel = pow(max(1.0 - max(dot(n, v), 0.0), 0.0001), 3.0);
            color = mix(color, highlightChrome, fresnel * 0.52);

            float alpha = 1.0 - smoothstep(0.94, 1.01, sqrt(r2));
            return half4(clamp(color, half3(0.0), half3(1.0)) * alpha, alpha);
        }
    """
}

@Composable
fun Modifier.moltenSilverBackdropShader(
    darkProgress: Float,
    phaseProvider: () -> Float,
): Modifier {
    val holder =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            remember { LiquidChromeShaderHolder(LiquidChromeShaders.MOLTEN_SILVER_BACKDROP_AGSL) }
        } else {
            null
        }

    return this.drawWithCache {
        val topTone = lerp(Color(0xFFEDF0F6), Color(0xFF020305), darkProgress)
        val bottomTone = lerp(Color(0xFFD9E0EC), Color(0xFF0A0D13), darkProgress)
        val mercuryCore = lerp(Color(0xFFFFFFFF), Color(0xFF47546E), darkProgress)
        val mercuryTail = lerp(Color(0xFFB7C2D6), Color(0xFF1A202D), darkProgress)
        val fallbackBaseBrush = Brush.verticalGradient(listOf(topTone, bottomTone))

        onDrawBehind {
            val phase = phaseProvider()
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && holder != null) {
                holder.updateBackdropUniforms(
                    width = size.width,
                    height = size.height,
                    phase = phase,
                    darkProgress = darkProgress,
                )
                drawRect(brush = holder.asBrush())
            } else {
                drawRect(brush = fallbackBaseBrush)
                val w = size.width
                val h = size.height
                if (w > 0f && h > 0f) {
                    val cx1 = w * (0.24f + 0.08f * cos(phase))
                    val cy1 = h * (0.20f + 0.06f * sin(phase * 0.7f))
                    val r1 = maxOf(w, h) * 0.65f
                    drawCircle(
                        brush =
                            Brush.radialGradient(
                                colors =
                                    listOf(
                                        mercuryCore.copy(alpha = if (darkProgress >= 0.5f) 0.28f else 0.48f),
                                        mercuryTail.copy(alpha = if (darkProgress >= 0.5f) 0.10f else 0.16f),
                                        Color.Transparent,
                                    ),
                                center = Offset(cx1, cy1),
                                radius = r1,
                            ),
                        radius = r1,
                        center = Offset(cx1, cy1),
                    )
                    val cx2 = w * (0.78f + 0.06f * sin(phase * 0.85f))
                    val cy2 = h * (0.74f + 0.06f * cos(phase * 0.6f))
                    val r2 = maxOf(w, h) * 0.54f
                    drawCircle(
                        brush =
                            Brush.radialGradient(
                                colors =
                                    listOf(
                                        mercuryCore.copy(alpha = if (darkProgress >= 0.5f) 0.20f else 0.34f),
                                        Color.Transparent,
                                    ),
                                center = Offset(cx2, cy2),
                                radius = r2,
                            ),
                        radius = r2,
                        center = Offset(cx2, cy2),
                    )
                }
            }
        }
    }
}

@Composable
fun Modifier.liquidChromeSurfaceOverlay(
    shape: Shape,
    darkProgress: Float,
    grainAmount: Float,
    edgeStrength: Float,
    phaseProvider: () -> Float,
    pressProvider: () -> Float,
    focalProvider: () -> Offset,
): Modifier {
    val holder =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            remember { LiquidChromeShaderHolder(LiquidChromeShaders.LIQUID_CHROME_SURFACE_AGSL) }
        } else {
            null
        }

    return this.drawWithCache {
        val outline = shape.createOutline(size, layoutDirection, this)
        val fallbackTop = lerp(Color(0x66FFFFFF), Color(0x28E2EAF9), darkProgress)
        val fallbackBottom = lerp(Color(0x1E8793AB), Color(0x32030407), darkProgress)
        val fallbackBrush = Brush.verticalGradient(listOf(fallbackTop, Color.Transparent, fallbackBottom))
        onDrawBehind {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && holder != null) {
                val focal = focalProvider()
                holder.updateSurfaceUniforms(
                    width = size.width,
                    height = size.height,
                    phase = phaseProvider(),
                    darkProgress = darkProgress,
                    press = pressProvider(),
                    focalX = focal.x,
                    focalY = focal.y,
                    grainAmount = grainAmount,
                    edgeStrength = edgeStrength,
                )
                drawOutline(outline = outline, brush = holder.asBrush())
            } else {
                drawOutline(outline = outline, brush = fallbackBrush)
            }
        }
    }
}

@Composable
fun rememberMercurySphereShaderHolder(): Any? =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        remember { LiquidChromeShaderHolder(LiquidChromeShaders.MERCURY_SPHERE_AGSL) }
    } else {
        null
    }

fun updateAndGetMercurySphereBrush(
    holderObj: Any?,
    width: Float,
    height: Float,
    phase: Float,
    darkProgress: Float,
    press: Float,
): Brush? {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && holderObj is LiquidChromeShaderHolder) {
        holderObj.updateSphereUniforms(
            width = width,
            height = height,
            phase = phase,
            darkProgress = darkProgress,
            press = press,
        )
        return holderObj.asBrush()
    }
    return null
}

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
internal class LiquidChromeShaderHolder(agslSource: String) {
    private val runtimeShader = RuntimeShader(agslSource)
    private val brush = ShaderBrush(runtimeShader)

    fun updateBackdropUniforms(
        width: Float,
        height: Float,
        phase: Float,
        darkProgress: Float,
    ) {
        runtimeShader.setFloatUniform("uResolution", width.coerceAtLeast(1f), height.coerceAtLeast(1f))
        runtimeShader.setFloatUniform("uPhase", phase)
        runtimeShader.setFloatUniform("uDarkProgress", darkProgress.coerceIn(0f, 1f))
    }

    fun updateSurfaceUniforms(
        width: Float,
        height: Float,
        phase: Float,
        darkProgress: Float,
        press: Float,
        focalX: Float,
        focalY: Float,
        grainAmount: Float,
        edgeStrength: Float,
    ) {
        runtimeShader.setFloatUniform("uResolution", width.coerceAtLeast(1f), height.coerceAtLeast(1f))
        runtimeShader.setFloatUniform("uPhase", phase)
        runtimeShader.setFloatUniform("uDarkProgress", darkProgress.coerceIn(0f, 1f))
        runtimeShader.setFloatUniform("uPress", press.coerceIn(0f, 1.4f))
        runtimeShader.setFloatUniform("uFocal", focalX.coerceIn(0f, 1f), focalY.coerceIn(0f, 1f))
        runtimeShader.setFloatUniform("uGrainAmount", grainAmount.coerceIn(0f, 0.08f))
        runtimeShader.setFloatUniform("uEdgeStrength", edgeStrength.coerceIn(0f, 1.6f))
    }

    fun updateSphereUniforms(
        width: Float,
        height: Float,
        phase: Float,
        darkProgress: Float,
        press: Float,
    ) {
        runtimeShader.setFloatUniform("uResolution", width.coerceAtLeast(1f), height.coerceAtLeast(1f))
        runtimeShader.setFloatUniform("uPhase", phase)
        runtimeShader.setFloatUniform("uDarkProgress", darkProgress.coerceIn(0f, 1f))
        runtimeShader.setFloatUniform("uPress", press.coerceIn(0f, 1.4f))
    }

    fun asBrush(): ShaderBrush = brush
}
