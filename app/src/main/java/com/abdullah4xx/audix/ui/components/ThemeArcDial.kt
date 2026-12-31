package com.abdullah4xx.audix.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.abdullah4xx.audix.R
import com.abdullah4xx.audix.ui.theme.AppVisualStyle
import com.abdullah4xx.audix.ui.theme.LocalAppReduceMotion
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

internal fun AppVisualStyle.labelResId(): Int =
    when (this) {
        AppVisualStyle.MATERIAL3 -> R.string.set_style_m3
        AppVisualStyle.INKLET -> R.string.set_style_inklet
        AppVisualStyle.LIQUID_GLASS -> R.string.set_style_liquid
        AppVisualStyle.BLUR_THEME -> R.string.set_style_blur
    }

/**
 * Distinct miniature visual representation for each of the 4 app themes.
 * Used both as the 4th (active) Palette anchor button and the 3 fanned circular orbs.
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
            animationSpec = infiniteRepeatable(tween(2400, easing = LinearEasing), RepeatMode.Restart),
            label = "orb_phase_${orbStyle.name}",
        )
    val accentRing = MaterialTheme.colorScheme.primary
    val onBg = MaterialTheme.colorScheme.onBackground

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

            // Subtle symmetrical selection halo when this orb is the 4th/active theme button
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
                    val outerBg = if (isDark) Color(0xFF1F2233) else Color(0xFFECEBFF)
                    val clover = if (isDark) Color(0xFF8FA4FF) else Color(0xFF5365D6)
                    val dot = if (isDark) Color(0xFF15192B) else Color(0xFFFFFFFF)
                    drawCircle(color = outerBg, radius = r, center = Offset(cx, cy))
                    // Scalloped 8-lobe M3 Expressive clover shape
                    val lobes = 8
                    val path = Path()
                    val steps = 48
                    val rot = if (isCurrent && !reduceMotion) phase * 0.2f else 0f
                    for (i in 0..steps) {
                        val a = (i.toFloat() / steps) * 2f * PI.toFloat() + rot
                        val lr = r * (0.64f + 0.14f * cos(lobes * a))
                        val px = cx + cos(a) * lr
                        val py = cy + sin(a) * lr
                        if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
                    }
                    path.close()
                    drawPath(path = path, color = clover)
                    // Minimal 3-dot tonal chord
                    drawCircle(color = dot.copy(alpha = 0.95f), radius = r * 0.13f, center = Offset(cx - r * 0.22f, cy + r * 0.05f))
                    drawCircle(color = dot.copy(alpha = 0.85f), radius = r * 0.17f, center = Offset(cx + r * 0.06f, cy - r * 0.14f))
                    drawCircle(color = dot.copy(alpha = 0.72f), radius = r * 0.10f, center = Offset(cx + r * 0.24f, cy + r * 0.17f))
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
                    // Transparent clear water bubble with Fresnel rim, curved glossy reflection & caustic bounce
                    // Subtle crystal-clear interior glass tint (stays see-through, not opaque)
                    val interiorFill =
                        Brush.radialGradient(
                            colors =
                                if (isDark) {
                                    listOf(
                                        Color(0x05FFFFFF),
                                        Color(0x14BAE6FD),
                                        Color(0x38E0F2FE),
                                    )
                                } else {
                                    listOf(
                                        Color(0x14FFFFFF),
                                        Color(0x2EFFFFFF),
                                        Color(0x52BAE6FD),
                                    )
                                },
                            center = Offset(cx + r * 0.12f, cy + r * 0.16f),
                            radius = r * 1.05f,
                        )
                    drawCircle(brush = interiorFill, radius = r, center = Offset(cx, cy))

                    // Delicate top-left glossy window specular reflection inside the water bubble
                    drawCircle(
                        brush =
                            Brush.radialGradient(
                                colors =
                                    listOf(
                                        Color.White.copy(alpha = if (isDark) 0.36f else 0.78f),
                                        Color.White.copy(alpha = if (isDark) 0.08f else 0.18f),
                                        Color.Transparent,
                                    ),
                                center = Offset(cx - r * 0.36f, cy - r * 0.38f),
                                radius = r * 0.56f,
                            ),
                        radius = r * 0.60f,
                        center = Offset(cx - r * 0.32f, cy - r * 0.34f),
                    )

                    // Bottom-right internal water caustic light pool (focused refracted light)
                    drawArc(
                        brush =
                            Brush.sweepGradient(
                                colors =
                                    listOf(
                                        Color.Transparent,
                                        Color(0xFF7DD3FC).copy(alpha = if (isDark) 0.45f else 0.65f),
                                        Color.White.copy(alpha = if (isDark) 0.55f else 0.85f),
                                        Color(0xFFC4B5FD).copy(alpha = if (isDark) 0.35f else 0.48f),
                                        Color.Transparent,
                                    ),
                                center = Offset(cx, cy),
                            ),
                        startAngle = 15f,
                        sweepAngle = 92f,
                        useCenter = false,
                        topLeft = Offset(cx - r * 0.78f, cy - r * 0.78f),
                        size = Size(r * 1.56f, r * 1.56f),
                        style = Stroke(width = 2.4.dp.toPx() * strokeScale, cap = StrokeCap.Round),
                    )

                    // Crisp main curved glossy highlight arc (signature water bubble reflection)
                    drawArc(
                        color = Color.White.copy(alpha = if (isDark) 0.86f else 0.98f),
                        startAngle = 200f,
                        sweepAngle = 62f,
                        useCenter = false,
                        topLeft = Offset(cx - r * 0.76f, cy - r * 0.76f),
                        size = Size(r * 1.52f, r * 1.52f),
                        style = Stroke(width = 2.1.dp.toPx() * strokeScale, cap = StrokeCap.Round),
                    )

                    // Secondary tiny sharp specular glint dot near the upper-left curve
                    drawCircle(
                        color = Color.White.copy(alpha = if (isDark) 0.92f else 1.0f),
                        radius = r * 0.085f,
                        center = Offset(cx - r * 0.54f, cy - r * 0.04f),
                    )

                    // Thin shimmering outer water-film rim (Fresnel glass/water boundary)
                    drawCircle(
                        brush =
                            Brush.sweepGradient(
                                colors =
                                    listOf(
                                        Color.White.copy(alpha = if (isDark) 0.65f else 0.92f),
                                        Color(0xFF7DD3FC).copy(alpha = if (isDark) 0.55f else 0.75f),
                                        Color.White.copy(alpha = if (isDark) 0.35f else 0.68f),
                                        Color(0xFFBAE6FD).copy(alpha = if (isDark) 0.55f else 0.80f),
                                        Color.White.copy(alpha = if (isDark) 0.65f else 0.92f),
                                    ),
                                center = Offset(cx, cy),
                            ),
                        radius = r - 0.55.dp.toPx() * strokeScale,
                        center = Offset(cx, cy),
                        style = Stroke(width = 1.25.dp.toPx() * strokeScale),
                    )
                }

                AppVisualStyle.BLUR_THEME -> {
                    // Calm monochrome layered frosted-mist orb (soft diffusion, zero hard inner target ring)
                    val monoBase =
                        Brush.linearGradient(
                            colors =
                                if (isDark) {
                                    listOf(
                                        Color(0xFF282828),
                                        Color(0xFF171717),
                                        Color(0xFF0D0D0D),
                                    )
                                } else {
                                    listOf(
                                        Color(0xFFFFFFFF),
                                        Color(0xFFEDEDED),
                                        Color(0xFFDADADA),
                                    )
                                },
                            start = Offset(cx - r, cy - r),
                            end = Offset(cx + r, cy + r),
                        )
                    drawCircle(brush = monoBase, radius = r, center = Offset(cx, cy))

                    // Two soft feathered overlapping monochrome blur blooms for genuine frosted depth
                    val mistTone = if (isDark) Color.White else Color(0xFF1C1C1C)
                    drawCircle(
                        brush =
                            Brush.radialGradient(
                                colors =
                                    listOf(
                                        mistTone.copy(alpha = if (isDark) 0.34f else 0.24f),
                                        mistTone.copy(alpha = if (isDark) 0.12f else 0.08f),
                                        Color.Transparent,
                                    ),
                                center = Offset(cx - r * 0.22f, cy - r * 0.16f),
                                radius = r * 0.68f,
                            ),
                        radius = r * 0.72f,
                        center = Offset(cx - r * 0.22f, cy - r * 0.16f),
                    )
                    drawCircle(
                        brush =
                            Brush.radialGradient(
                                colors =
                                    listOf(
                                        Color.White.copy(alpha = if (isDark) 0.22f else 0.78f),
                                        Color.White.copy(alpha = 0.0f),
                                    ),
                                center = Offset(cx + r * 0.20f, cy + r * 0.20f),
                                radius = r * 0.64f,
                            ),
                        radius = r * 0.68f,
                        center = Offset(cx + r * 0.20f, cy + r * 0.20f),
                    )

                    // Subtle frosted inner sheen arc (soft satin glass edge)
                    drawArc(
                        brush =
                            Brush.sweepGradient(
                                colors =
                                    listOf(
                                        Color.White.copy(alpha = if (isDark) 0.42f else 0.88f),
                                        Color.Transparent,
                                        mistTone.copy(alpha = if (isDark) 0.20f else 0.14f),
                                        Color.White.copy(alpha = if (isDark) 0.42f else 0.88f),
                                    ),
                                center = Offset(cx, cy),
                            ),
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = Offset(cx - r * 0.62f, cy - r * 0.62f),
                        size = Size(r * 1.24f, r * 1.24f),
                        style = Stroke(width = 1.0.dp.toPx() * strokeScale),
                    )

                    // Clean outer monochrome rim
                    drawCircle(
                        color = (if (isDark) Color.White else Color(0xFF141414)).copy(alpha = if (isDark) 0.34f else 0.22f),
                        radius = r - 0.5.dp.toPx() * strokeScale,
                        center = Offset(cx, cy),
                        style = Stroke(width = 1.1.dp.toPx() * strokeScale),
                    )
                }
            }
        }
    }
}

/**
 * Sleek continuous curved capsule rail cradling the active theme orb (90°, r=136.dp)
 * and the 3 orbiting theme orbs (116° / 142° / 168°).
 */
@Composable
internal fun ThemeArcGuideTrack(
    visible: Boolean,
    style: AppVisualStyle,
    reduceMotion: Boolean,
    pulseKey: Int,
    arcRadius: Dp = 136.dp,
    modifier: Modifier = Modifier,
) {
    val reveal = remember { Animatable(0f) }
    val switchBurst = remember { Animatable(1f) }
    LaunchedEffect(visible) {
        if (reduceMotion) {
            reveal.snapTo(if (visible) 1f else 0f)
        } else if (visible) {
            reveal.animateTo(1f, spring(dampingRatio = 0.72f, stiffness = 310f))
        } else {
            reveal.animateTo(0f, tween(150, easing = CubicBezierEasing(0.4f, 0f, 1f, 1f)))
        }
    }
    LaunchedEffect(pulseKey) {
        if (pulseKey > 0 && !reduceMotion) {
            switchBurst.snapTo(0f)
            switchBurst.animateTo(1f, tween(480, easing = FastOutSlowInEasing))
        }
    }
    if (!visible && reveal.value <= 0.01f) return

    val surfaceFill = MaterialTheme.colorScheme.surfaceContainerHigh
    val lineColor = MaterialTheme.colorScheme.outline
    val accent = MaterialTheme.colorScheme.primary
    val isInk = style == AppVisualStyle.INKLET

    Canvas(modifier = modifier.size(340.dp)) {
        // Anchor matches bottom-right corner of the 68.dp FAB container inside this 340.dp overlay
        val anchorOffsetPx = 34.dp.toPx()
        val cx = size.width - anchorOffsetPx
        val cy = size.height - anchorOffsetPx
        val arcR = arcRadius.toPx()
        val p = reveal.value.coerceIn(0f, 1f)
        val railWidth = 62.dp.toPx()
        val sweep = -78f * p

        // Soft outer shadow ring behind the curved capsule rail
        drawArc(
            color = Color.Black.copy(alpha = (if (isInk) 0.06f else 0.28f) * p),
            startAngle = 270f,
            sweepAngle = sweep,
            useCenter = false,
            topLeft = Offset(cx - arcR, cy - arcR + 4.dp.toPx()),
            size = Size(arcR * 2f, arcR * 2f),
            style = Stroke(width = railWidth + 4.dp.toPx(), cap = StrokeCap.Round),
        )
        // Outer luminous rim border
        drawArc(
            color = (if (isInk) lineColor else accent).copy(alpha = (if (isInk) 0.36f else 0.24f) * p),
            startAngle = 270f,
            sweepAngle = sweep,
            useCenter = false,
            topLeft = Offset(cx - arcR, cy - arcR),
            size = Size(arcR * 2f, arcR * 2f),
            style = Stroke(width = railWidth + 2.4.dp.toPx(), cap = StrokeCap.Round),
        )
        // Continuous frosted/tonal capsule body cradling all 4 theme orbs uniformly
        drawArc(
            color = surfaceFill.copy(alpha = (if (isInk) 0.96f else 0.90f) * p),
            startAngle = 270f,
            sweepAngle = sweep,
            useCenter = false,
            topLeft = Offset(cx - arcR, cy - arcR),
            size = Size(arcR * 2f, arcR * 2f),
            style = Stroke(width = railWidth, cap = StrokeCap.Round),
        )

        // Subtle expanding ripple burst at the 4th (Palette) button position whenever theme switches
        val burst = switchBurst.value
        if (burst < 0.99f) {
            val paletteCenter = Offset(cx, cy - arcR)
            val waveR = 23.dp.toPx() + burst * 34.dp.toPx()
            drawCircle(
                color = (if (isInk) lineColor else accent).copy(alpha = (1f - burst) * 0.65f),
                radius = waveR,
                center = paletteCenter,
                style = Stroke(width = (2.2.dp * (1f - burst * 0.55f)).toPx()),
            )
            if (isInk) {
                for (i in 0 until 6) {
                    val a = Math.toRadians((i * 60.0) + 15.0)
                    val d1 = 24.dp.toPx() + burst * 18.dp.toPx()
                    val d2 = d1 + 6.dp.toPx() * (1f - burst * 0.5f)
                    drawLine(
                        color = lineColor.copy(alpha = (1f - burst) * 0.7f),
                        start = Offset(paletteCenter.x + cos(a).toFloat() * d1, paletteCenter.y + sin(a).toFloat() * d1),
                        end = Offset(paletteCenter.x + cos(a).toFloat() * d2, paletteCenter.y + sin(a).toFloat() * d2),
                        strokeWidth = 1.6.dp.toPx(),
                        cap = StrokeCap.Round,
                    )
                }
            }
        }
    }
}

/**
 * Clean compact floating capsule showing the currently active theme name directly above
 * the arc apex; tapping it opens full Appearance settings.
 */
@Composable
internal fun ThemeArcActiveLabelPill(
    visible: Boolean,
    style: AppVisualStyle,
    reduceMotion: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val alpha = remember { Animatable(0f) }
    val slideY = remember { Animatable(12f) }
    LaunchedEffect(visible) {
        if (reduceMotion) {
            alpha.snapTo(if (visible) 1f else 0f)
            slideY.snapTo(0f)
        } else if (visible) {
            launch { alpha.animateTo(1f, tween(180, easing = FastOutSlowInEasing)) }
            launch { slideY.animateTo(0f, spring(dampingRatio = 0.72f, stiffness = 360f)) }
        } else {
            launch { alpha.animateTo(0f, tween(110, easing = CubicBezierEasing(0.4f, 0f, 1f, 1f))) }
            launch { slideY.animateTo(10f, tween(110, easing = CubicBezierEasing(0.4f, 0f, 1f, 1f))) }
        }
    }
    if (!visible && alpha.value <= 0.01f) return

    androidx.compose.material3.Surface(
        onClick = onClick,
        shape = androidx.compose.foundation.shape.RoundedCornerShape(999.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.94f),
        contentColor = MaterialTheme.colorScheme.onSurface,
        tonalElevation = 4.dp,
        shadowElevation = 6.dp,
        border =
            androidx.compose.foundation.BorderStroke(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f),
            ),
        modifier =
            modifier
                .graphicsLayer {
                    this.alpha = alpha.value.coerceIn(0f, 1f)
                    translationY = slideY.value
                }
                .testTag("dock_theme_active_pill"),
    ) {
        androidx.compose.foundation.layout.Row(
            modifier =
                androidx.compose.ui.Modifier.padding(
                    horizontal = 14.dp,
                    vertical = 8.dp,
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(6.dp),
        ) {
            com.abdullah4xx.audix.ui.theme.AuxioThemedIcon(
                icon = com.abdullah4xx.audix.ui.theme.AuxioIcon.Tune,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(15.dp),
            )
            androidx.compose.material3.Text(
                text = stringResource(style.labelResId()),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
            )
        }
    }
}

/**
 * Circular orbital button representing one of the 3 non-active themes.
 * Animates along the exact concentric arc from the Palette button (90°, r=136.dp)
 * out to its target angle (116° / 142° / 168°).
 */
@Composable
internal fun ThemeOrbArcNode(
    orbStyle: AppVisualStyle,
    targetAngleDeg: Float,
    arcRadius: Dp,
    delayMs: Int,
    visible: Boolean,
    isDark: Boolean,
    reduceMotion: Boolean,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    val orbit = remember { Animatable(0f) }
    val alpha = remember { Animatable(0f) }
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val pressScale = if (pressed && !reduceMotion) 0.88f else 1f

    LaunchedEffect(visible) {
        if (reduceMotion) {
            orbit.snapTo(if (visible) 1f else 0f)
            alpha.snapTo(if (visible) 1f else 0f)
            return@LaunchedEffect
        }
        if (visible) {
            delay(delayMs.toLong())
            launch {
                alpha.animateTo(1f, tween(durationMillis = 150, easing = FastOutSlowInEasing))
            }
            orbit.animateTo(
                targetValue = 1f,
                animationSpec = spring(dampingRatio = 0.54f, stiffness = 340f),
            )
        } else {
            launch {
                alpha.animateTo(0f, tween(durationMillis = 110, easing = CubicBezierEasing(0.4f, 0f, 1f, 1f)))
            }
            orbit.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = 160, easing = CubicBezierEasing(0.4f, 0f, 1f, 1f)),
            )
        }
    }

    if (!visible && alpha.value <= 0.01f && orbit.value <= 0.01f) return

    val p = orbit.value
    val radiusPx = with(density) { arcRadius.toPx() }
    val currentAngleDeg = 90f + (targetAngleDeg - 90f) * p
    val rad = currentAngleDeg * PI / 180.0
    val dxPx = (cos(rad) * radiusPx).toFloat()
    val dyPx = (-sin(rad) * radiusPx).toFloat()

    val overshoot = (p - 1f).coerceIn(-0.28f, 0.28f)
    val baseScale = p.coerceIn(0f, 1.06f) * pressScale
    val label = stringResource(orbStyle.labelResId())

    Box(
        modifier =
            modifier
                .size(68.dp)
                .absoluteOffset { IntOffset(x = dxPx.roundToInt(), y = dyPx.roundToInt()) }
                .graphicsLayer {
                    this.alpha = alpha.value.coerceIn(0f, 1f)
                    scaleX = baseScale * (1f + overshoot * 0.28f)
                    scaleY = baseScale * (1f - overshoot * 0.22f)
                    rotationZ = (1f - p.coerceIn(0f, 1f)) * 36f
                },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier =
                Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        role = Role.Button,
                        onClick = onSelect,
                    )
                    .semantics {
                        contentDescription = label
                        selected = false
                    }
                    .testTag("dock_theme_${orbStyle.name.lowercase()}"),
            contentAlignment = Alignment.Center,
        ) {
            ThemeOrbAvatar(
                orbStyle = orbStyle,
                isDark = isDark,
                isCurrent = false,
                sizeDp = 46.dp,
            )
        }
    }
}
