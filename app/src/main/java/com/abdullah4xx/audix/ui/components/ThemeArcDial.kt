package com.abdullah4xx.audix.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.abdullah4xx.audix.R
import com.abdullah4xx.audix.ui.theme.AppVisualStyle
import com.abdullah4xx.audix.ui.theme.LocalAppReduceMotion
import com.abdullah4xx.audix.ui.theme.LocalM3AccentKey
import com.abdullah4xx.audix.ui.theme.M3AccentPalettes
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

internal fun AppVisualStyle.labelResId(): Int =
    when (this) {
        AppVisualStyle.MATERIAL3 -> R.string.set_style_m3
        AppVisualStyle.INKLET -> R.string.set_style_inklet
        AppVisualStyle.LIQUID_GLASS -> R.string.set_style_liquid
    }

/**
 * Distinct miniature visual representation for each of the 3 app themes.
 * Preserves Inklet's hand-drawn nib mark while presenting sculpted Material You bloom
 * and prismatic optical Liquid Glass lens badges.
 */
@Composable
fun ThemeOrbAvatar(
    orbStyle: AppVisualStyle,
    isDark: Boolean,
    isCurrent: Boolean,
    modifier: Modifier = Modifier,
    showSettingsHint: Boolean = false,
    sizeDp: Dp = 44.dp,
) {
    val reduceMotion = LocalAppReduceMotion.current
    val inf =
        if (!reduceMotion && (orbStyle == AppVisualStyle.INKLET || isCurrent)) {
            rememberInfiniteTransition(label = "theme_orb_${orbStyle.name}")
        } else {
            null
        }
    val boilPhase =
        inf?.animateFloat(
            initialValue = 0f,
            targetValue = (2f * PI).toFloat(),
            animationSpec = infiniteRepeatable(tween(2600, easing = LinearEasing), RepeatMode.Restart),
            label = "orb_phase_${orbStyle.name}",
        )
    val accentRing = MaterialTheme.colorScheme.primary
    val m3AccentKey = LocalM3AccentKey.current
    val m3Seed = remember(m3AccentKey) { M3AccentPalettes.resolveSeedColor(m3AccentKey) }
    val m3Scheme = remember(m3Seed, isDark) { m3Seed?.let { M3AccentPalettes.buildColorScheme(it, isDark) } }

    Box(
        modifier = modifier.size(sizeDp),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            val cx = w / 2f
            val cy = h / 2f
            val strokeScale = (sizeDp.value / 44f).coerceIn(0.48f, 1.2f)
            val r = (this.size.minDimension / 2f) - (1.5.dp.toPx() * strokeScale)
            val phase = boilPhase?.value ?: 0f

            if (isCurrent) {
                val outerAlpha = if (showSettingsHint) 0.58f else 0.28f
                val ringWidth = (if (showSettingsHint) 2.2.dp.toPx() else 1.6.dp.toPx()) * strokeScale
                drawCircle(
                    color = accentRing.copy(alpha = outerAlpha),
                    radius = r + (if (showSettingsHint) 3.4.dp.toPx() else 1.6.dp.toPx()) * strokeScale,
                    center = Offset(cx, cy),
                    style = Stroke(width = ringWidth),
                )
                if (showSettingsHint) {
                    drawCircle(
                        color = accentRing.copy(alpha = 0.14f),
                        radius = r + 6.5.dp.toPx() * strokeScale,
                        center = Offset(cx, cy),
                        style = Stroke(width = 1.2.dp.toPx() * strokeScale),
                    )
                }
            }

            when (orbStyle) {
                AppVisualStyle.MATERIAL3 -> {
                    val cPrimary = m3Scheme?.primary ?: if (isDark) Color(0xFF93B4FF) else Color(0xFF3959D6)
                    val cPrimaryCtr = m3Scheme?.primaryContainer ?: if (isDark) Color(0xFF21325C) else Color(0xFFDCE5FF)
                    val cTertiaryCtr = m3Scheme?.tertiaryContainer ?: if (isDark) Color(0xFF4F2B49) else Color(0xFFFFD8EE)
                    val cTertiary = m3Scheme?.tertiary ?: if (isDark) Color(0xFFF3B3D8) else Color(0xFFA84C82)
                    val cOnPrimaryCtr = m3Scheme?.onPrimaryContainer ?: if (isDark) Color(0xFFE1E8FF) else Color(0xFF102460)

                    // Sculpted 10-lobe Material You expressive seal bloom
                    val lobes = 10
                    val rot = if (!reduceMotion && isCurrent) phase * 0.25f else 0f
                    val bloomPath = Path()
                    val steps = 120
                    for (i in 0..steps) {
                        val a = rot + (i.toFloat() / steps) * (2f * PI.toFloat())
                        val wave = cos(lobes * (a - rot))
                        val rad = r * (0.91f + 0.085f * wave)
                        val px = cx + cos(a) * rad
                        val py = cy + sin(a) * rad
                        if (i == 0) bloomPath.moveTo(px, py) else bloomPath.lineTo(px, py)
                    }
                    bloomPath.close()

                    drawPath(
                        path = bloomPath,
                        brush =
                            Brush.linearGradient(
                                colors = listOf(cPrimaryCtr, cTertiaryCtr),
                                start = Offset(cx - r, cy - r),
                                end = Offset(cx + r, cy + r),
                            ),
                    )
                    drawPath(
                        path = bloomPath,
                        color = cPrimary.copy(alpha = if (isDark) 0.58f else 0.42f),
                        style = Stroke(width = 1.25.dp.toPx() * strokeScale),
                    )

                    // Inner soft tonal disc
                    val innerR = r * 0.56f
                    drawCircle(
                        brush =
                            Brush.radialGradient(
                                colors = listOf(cPrimary.copy(alpha = 0.24f), Color.Transparent),
                                center = Offset(cx, cy),
                                radius = innerR * 1.1f,
                            ),
                        radius = innerR * 1.1f,
                        center = Offset(cx, cy),
                    )

                    // Sculpted melodic double-pill equalizer wave / note crest
                    val barW = r * 0.16f
                    val bars = listOf(-0.26f to 0.36f, 0f to 0.54f, 0.26f to 0.40f)
                    bars.forEachIndexed { idx, (xRatio, hRatio) ->
                        val bx = cx + r * xRatio - barW / 2f
                        val bh = r * hRatio * (if (!reduceMotion && isCurrent) 0.92f + 0.12f * sin(phase * 2f + idx * 1.1f) else 1f)
                        val barColor = if (idx == 1) cPrimary else cOnPrimaryCtr.copy(alpha = 0.85f)
                        drawRoundRect(
                            color = barColor,
                            topLeft = Offset(bx, cy - bh / 2f),
                            size = Size(barW, bh),
                            cornerRadius = androidx.compose.ui.geometry.CornerRadius(barW / 2f, barW / 2f),
                        )
                    }

                    // Expressive top-right spark accent
                    drawCircle(
                        color = cTertiary,
                        radius = r * 0.105f,
                        center = Offset(cx + r * 0.43f, cy - r * 0.41f),
                    )
                }

                AppVisualStyle.INKLET -> {
                    val paper = if (isDark) Color(0xFF1C1916) else Color(0xFFFAF6EE)
                    val ink = if (isDark) Color(0xFFF2ECE1) else Color(0xFF231F1B)
                    drawCircle(color = paper, radius = r, center = Offset(cx, cy))
                    // Hand-drawn double wobbly ink ring with gentle frame-boil motion
                    val wobbleAmt = r * 0.045f
                    val stepAngle = (2f * PI.toFloat()) / 24f
                    val ring1 = Path()
                    val ring2 = Path()
                    val qPhase = ((phase / (2f * PI.toFloat())) * 5f).toInt().toFloat()
                    for (i in 0..24) {
                        val a = i * stepAngle
                        val n1 = sin(a * 3f + qPhase * 1.9f) * wobbleAmt
                        val n2 = cos(a * 4f - qPhase * 2.1f) * wobbleAmt * 0.8f
                        val r1 = r * 0.94f + n1
                        val r2 = r * 0.82f + n2
                        val x1 = cx + cos(a) * r1
                        val y1 = cy + sin(a) * r1
                        val x2 = cx + cos(a) * r2
                        val y2 = cy + sin(a) * r2
                        if (i == 0) {
                            ring1.moveTo(x1, y1)
                            ring2.moveTo(x2, y2)
                        } else {
                            ring1.lineTo(x1, y1)
                            ring2.lineTo(x2, y2)
                        }
                    }
                    ring1.close()
                    ring2.close()
                    drawPath(ring1, color = ink, style = Stroke(width = 1.7.dp.toPx() * strokeScale, cap = StrokeCap.Round, join = StrokeJoin.Round))
                    drawPath(ring2, color = ink.copy(alpha = 0.42f), style = Stroke(width = 1.dp.toPx() * strokeScale, cap = StrokeCap.Round, join = StrokeJoin.Round))

                    // Calligraphic diagonal fountain-pen nib & ink droplet
                    val nibTip = Offset(cx - r * 0.24f, cy + r * 0.28f)
                    val nibTop = Offset(cx + r * 0.28f, cy - r * 0.26f)
                    val nibLeft = Offset(cx - r * 0.16f, cy - r * 0.14f)
                    val nibRight = Offset(cx + r * 0.18f, cy + r * 0.14f)
                    val nibPath =
                        Path().apply {
                            moveTo(nibTip.x, nibTip.y)
                            lineTo(nibLeft.x, nibLeft.y)
                            lineTo(nibTop.x, nibTop.y)
                            lineTo(nibRight.x, nibRight.y)
                            close()
                        }
                    drawPath(nibPath, color = ink.copy(alpha = 0.16f))
                    drawPath(nibPath, color = ink, style = Stroke(width = 1.4.dp.toPx() * strokeScale, join = StrokeJoin.Round))
                    drawLine(
                        color = ink,
                        start = nibTip,
                        end = Offset(cx + r * 0.04f, cy - r * 0.02f),
                        strokeWidth = 1.2.dp.toPx() * strokeScale,
                        cap = StrokeCap.Round,
                    )
                    drawCircle(color = ink, radius = 1.6.dp.toPx() * strokeScale, center = Offset(cx + r * 0.05f, cy - r * 0.03f))
                }

                AppVisualStyle.LIQUID_GLASS -> {
                    val drift = if (!reduceMotion && isCurrent) sin(phase) * 0.08f else 0f

                    // Chromatic optical crystal orb base
                    val depthFill =
                        Brush.linearGradient(
                            colors =
                                if (isDark) {
                                    listOf(
                                        Color(0xFF0A1B38),
                                        Color(0xFF144B82),
                                        Color(0xFF1B89B8),
                                        Color(0xFF47B8E8),
                                    )
                                } else {
                                    listOf(
                                        Color(0xFFEAF5FF),
                                        Color(0xFFA7DCFF),
                                        Color(0xFF5FB7F5),
                                        Color(0xFF338CE0),
                                    )
                                },
                            start = Offset(cx - r, cy - r),
                            end = Offset(cx + r, cy + r),
                        )
                    drawCircle(brush = depthFill, radius = r, center = Offset(cx, cy))

                    // Soft chromatic prism caustic pool near bottom-right
                    drawCircle(
                        brush =
                            Brush.radialGradient(
                                colors =
                                    listOf(
                                        Color(0xFFE0F7FF).copy(alpha = if (isDark) 0.56f else 0.78f),
                                        Color(0xFF7DD3FC).copy(alpha = if (isDark) 0.28f else 0.36f),
                                        Color(0xFFA78BFA).copy(alpha = if (isDark) 0.16f else 0.18f),
                                        Color.Transparent,
                                    ),
                                center = Offset(cx + r * (0.24f + drift), cy + r * 0.28f),
                                radius = r * 0.80f,
                            ),
                        radius = r * 0.90f,
                        center = Offset(cx + r * (0.18f + drift), cy + r * 0.22f),
                    )

                    // Smooth organic curved liquid wave meniscus inside lower hemisphere
                    val meniscusPath =
                        Path().apply {
                            val startX = cx - r * 0.76f
                            val endX = cx + r * 0.76f
                            val midY = cy + r * (0.04f + drift * 0.4f)
                            moveTo(startX, midY)
                            cubicTo(
                                cx - r * 0.32f,
                                cy + r * (0.34f - drift * 0.5f),
                                cx + r * 0.28f,
                                cy - r * (0.20f + drift * 0.5f),
                                endX,
                                midY - r * 0.04f,
                            )
                            arcTo(
                                rect = androidx.compose.ui.geometry.Rect(cx - r * 0.78f, cy - r * 0.78f, cx + r * 0.78f, cy + r * 0.78f),
                                startAngleDegrees = 10f,
                                sweepAngleDegrees = 160f,
                                forceMoveTo = false,
                            )
                            close()
                        }
                    drawPath(
                        path = meniscusPath,
                        brush =
                            Brush.verticalGradient(
                                colors =
                                    listOf(
                                        Color.White.copy(alpha = if (isDark) 0.30f else 0.46f),
                                        Color(0xFFBAE6FD).copy(alpha = if (isDark) 0.14f else 0.22f),
                                        Color.White.copy(alpha = if (isDark) 0.28f else 0.44f),
                                    ),
                                startY = cy - r * 0.15f,
                                endY = cy + r * 0.80f,
                            ),
                    )

                    // Subtle diagonal translucent prism reflection ellipse
                    drawArc(
                        brush =
                            Brush.linearGradient(
                                colors = listOf(Color.White.copy(alpha = 0.85f), Color.White.copy(alpha = 0.0f)),
                                start = Offset(cx - r * 0.7f, cy - r * 0.7f),
                                end = Offset(cx + r * 0.1f, cy),
                            ),
                        startAngle = 198f,
                        sweepAngle = 72f,
                        useCenter = false,
                        topLeft = Offset(cx - r * 0.74f, cy - r * 0.74f),
                        size = Size(r * 1.48f, r * 1.48f),
                        style = Stroke(width = 2.1.dp.toPx() * strokeScale, cap = StrokeCap.Round),
                    )

                    // Secondary crisp glint droplet
                    drawCircle(
                        color = Color.White.copy(alpha = 0.94f),
                        radius = r * 0.085f,
                        center = Offset(cx - r * 0.46f, cy - r * 0.10f),
                    )

                    // Soft bottom-right caustic bounce arc
                    drawArc(
                        color = Color(0xFFE0F7FF).copy(alpha = if (isDark) 0.42f else 0.65f),
                        startAngle = 22f,
                        sweepAngle = 52f,
                        useCenter = false,
                        topLeft = Offset(cx - r * 0.76f, cy - r * 0.76f),
                        size = Size(r * 1.52f, r * 1.52f),
                        style = Stroke(width = 1.2.dp.toPx() * strokeScale, cap = StrokeCap.Round),
                    )

                    // Crisp chromatic Fresnel rim around the orb
                    drawCircle(
                        brush =
                            Brush.linearGradient(
                                colors =
                                    listOf(
                                        Color.White.copy(alpha = if (isDark) 0.88f else 0.96f),
                                        Color(0xFF7DD3FC).copy(alpha = if (isDark) 0.62f else 0.82f),
                                        Color(0xFFC4B5FD).copy(alpha = if (isDark) 0.48f else 0.68f),
                                        Color.White.copy(alpha = if (isDark) 0.56f else 0.76f),
                                    ),
                                start = Offset(cx - r, cy - r),
                                end = Offset(cx + r, cy + r),
                            ),
                        radius = r - 0.6.dp.toPx() * strokeScale,
                        center = Offset(cx, cy),
                        style = Stroke(width = 1.35.dp.toPx() * strokeScale),
                    )
                }
            }
        }
    }
}
