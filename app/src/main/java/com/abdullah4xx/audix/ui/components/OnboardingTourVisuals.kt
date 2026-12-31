package com.abdullah4xx.audix.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.abdullah4xx.audix.R
import com.abdullah4xx.audix.ui.theme.AppVisualStyle
import com.abdullah4xx.audix.ui.theme.AuxioIcon
import com.abdullah4xx.audix.ui.theme.AuxioThemedIcon
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Precision acoustic dial emblem inspired by flagship audio hardware.
 * Zero cartoon shapes: concentric hairline arcs, calibrated ticks, and calm metallic rotation.
 */
@Composable
internal fun OnboardingAcousticEmblem(
    isDark: Boolean,
    reduceMotion: Boolean,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    val inf = if (!reduceMotion) rememberInfiniteTransition(label = "onb_emblem") else null
    val angle =
        inf?.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(tween(26000, easing = LinearEasing), RepeatMode.Restart),
            label = "onb_emblem_angle",
        )?.value ?: 0f
    val pulse =
        inf?.animateFloat(
            initialValue = 0.85f,
            targetValue = 1.0f,
            animationSpec = infiniteRepeatable(tween(2800, easing = LinearEasing), RepeatMode.Reverse),
            label = "onb_emblem_pulse",
        )?.value ?: 1f

    val ringInk = if (isDark) Color(0xFFE8ECF4) else Color(0xFF17191E)

    Box(
        modifier = modifier.size(116.dp),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val rOuter = size.minDimension * 0.46f
            val rMid = size.minDimension * 0.34f
            val rInner = size.minDimension * 0.22f

            // Soft radial sheen core
            drawCircle(
                brush =
                    Brush.radialGradient(
                        colors =
                            listOf(
                                accent.copy(alpha = (if (isDark) 0.24f else 0.16f) * pulse),
                                Color.Transparent,
                            ),
                        center = Offset(cx, cy),
                        radius = rOuter * 1.15f,
                    ),
                radius = rOuter * 1.15f,
                center = Offset(cx, cy),
            )

            // Outer calibrated tick ring
            val ticks = 36
            for (i in 0 until ticks) {
                val deg = i * (360f / ticks) + angle * 0.25f
                val rad = deg * (PI.toFloat() / 180f)
                val major = i % 9 == 0
                val innerR = rOuter - if (major) 7.dp.toPx() else 3.5.dp.toPx()
                drawLine(
                    color = ringInk.copy(alpha = if (major) 0.55f else 0.16f),
                    start = Offset(cx + cos(rad) * innerR, cy + sin(rad) * innerR),
                    end = Offset(cx + cos(rad) * rOuter, cy + sin(rad) * rOuter),
                    strokeWidth = if (major) 1.5.dp.toPx() else 1.dp.toPx(),
                    cap = StrokeCap.Round,
                )
            }

            // Swept metallic hairline arc
            drawArc(
                color = accent.copy(alpha = 0.9f),
                startAngle = angle - 90f,
                sweepAngle = 110f,
                useCenter = false,
                topLeft = Offset(cx - rMid, cy - rMid),
                size = Size(rMid * 2f, rMid * 2f),
                style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round),
            )
            drawCircle(
                color = ringInk.copy(alpha = 0.14f),
                radius = rMid,
                center = Offset(cx, cy),
                style = Stroke(width = 0.8.dp.toPx()),
            )
            drawCircle(
                color = ringInk.copy(alpha = 0.22f),
                radius = rInner,
                center = Offset(cx, cy),
                style = Stroke(width = 1.dp.toPx()),
            )
        }

        // Precision geometric play mark at the center
        Box(
            modifier =
                Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = if (isDark) 0.18f else 0.12f))
                    .border(1.dp, accent.copy(alpha = 0.45f), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            AuxioThemedIcon(
                icon = AuxioIcon.Play,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

/**
 * Minimal animated acoustic equalizer strip used inside the Capabilities step.
 */
@Composable
internal fun OnboardingWaveformStrip(
    activeIndex: Int,
    isDark: Boolean,
    reduceMotion: Boolean,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    val inf = if (!reduceMotion) rememberInfiniteTransition(label = "onb_wave") else null
    val phase =
        inf?.animateFloat(
            initialValue = 0f,
            targetValue = (2f * PI).toFloat(),
            animationSpec = infiniteRepeatable(tween(2400, easing = LinearEasing), RepeatMode.Restart),
            label = "onb_wave_phase",
        )?.value ?: 0.8f

    val idleBar = if (isDark) Color(0xFFFFFFFF).copy(alpha = 0.16f) else Color(0xFF14161A).copy(alpha = 0.14f)

    Canvas(
        modifier = modifier.fillMaxWidth().height(42.dp),
    ) {
        val barCount = 34
        val gap = 4.dp.toPx()
        val totalGap = gap * (barCount - 1)
        val barW = ((size.width - totalGap) / barCount).coerceAtLeast(2.dp.toPx())
        val cy = size.height / 2f
        val focusCenter = ((activeIndex + 0.5f) / 4f) * barCount

        for (i in 0 until barCount) {
            val dist = kotlin.math.abs(i - focusCenter)
            val envelope = (1f - (dist / 10f)).coerceIn(0.18f, 1f)
            val wave = 0.5f + 0.5f * sin(phase + i * 0.48f + activeIndex * 1.1f)
            val h = (size.height * (0.16f + 0.72f * wave * envelope)).coerceAtLeast(4.dp.toPx())
            val x = i * (barW + gap)
            drawRoundRect(
                color = if (dist < 4.5f) accent.copy(alpha = 0.92f) else idleBar,
                topLeft = Offset(x, cy - h / 2f),
                size = Size(barW, h),
                cornerRadius = CornerRadius(barW / 2f, barW / 2f),
            )
        }
    }
}

/**
 * Live architectural Now-Playing miniature reflecting selected theme style & polarity in real time.
 */
@Composable
internal fun OnboardingStyleSpecimen(
    selectedStyle: AppVisualStyle,
    isDark: Boolean,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    val targetBg =
        when (selectedStyle) {
            AppVisualStyle.INKLET -> if (isDark) Color(0xFF1E1A16) else Color(0xFFFAF6EE)
            AppVisualStyle.LIQUID_GLASS -> if (isDark) Color(0xFF13161F) else Color(0xFFEFF3FA)
            AppVisualStyle.MATERIAL3 -> if (isDark) Color(0xFF12151C) else Color(0xFFF2F4FA)
        }
    val targetBorder =
        when (selectedStyle) {
            AppVisualStyle.INKLET -> if (isDark) Color(0xFFE6DEC8).copy(alpha = 0.35f) else Color(0xFF2B251F).copy(alpha = 0.35f)
            AppVisualStyle.LIQUID_GLASS -> if (isDark) Color.White.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.75f)
            AppVisualStyle.MATERIAL3 -> accent.copy(alpha = if (isDark) 0.35f else 0.28f)
        }
    val corner =
        when (selectedStyle) {
            AppVisualStyle.INKLET -> 12.dp
            AppVisualStyle.LIQUID_GLASS -> 24.dp
            AppVisualStyle.MATERIAL3 -> 20.dp
        }
    val inkPrimary =
        when (selectedStyle) {
            AppVisualStyle.INKLET -> if (isDark) Color(0xFFF3ECE0) else Color(0xFF231E19)
            else -> if (isDark) Color(0xFFF4F6FA) else Color(0xFF111318)
        }
    val inkMuted = inkPrimary.copy(alpha = 0.58f)

    val bg by animateColorAsState(targetValue = targetBg, animationSpec = tween(260), label = "spec_bg")
    val borderColor by animateColorAsState(targetValue = targetBorder, animationSpec = tween(260), label = "spec_border")

    Box(
        modifier =
            modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(corner))
                .background(bg)
                .border(1.dp, borderColor, RoundedCornerShape(corner))
                .padding(16.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                // Minimal geometric artwork swatch
                Box(
                    modifier =
                        Modifier
                            .size(52.dp)
                            .clip(RoundedCornerShape(if (selectedStyle == AppVisualStyle.INKLET) 8.dp else 14.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(
                                        accent.copy(alpha = 0.85f),
                                        accent.copy(alpha = 0.32f),
                                    ),
                                ),
                            )
                            .border(
                                0.8.dp,
                                Color.White.copy(alpha = 0.22f),
                                RoundedCornerShape(if (selectedStyle == AppVisualStyle.INKLET) 8.dp else 14.dp),
                            ),
                    contentAlignment = Alignment.Center,
                ) {
                    AuxioThemedIcon(
                        icon = AuxioIcon.MusicNote,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(22.dp),
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Text(
                        text = stringResource(R.string.onb_preview_title),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold, letterSpacing = 0.1.sp),
                        color = inkPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = stringResource(R.string.onb_preview_artist),
                        style = MaterialTheme.typography.labelSmall,
                        color = inkMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Box(
                    modifier =
                        Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(accent),
                    contentAlignment = Alignment.Center,
                ) {
                    AuxioThemedIcon(
                        icon = AuxioIcon.Play,
                        contentDescription = null,
                        tint = if (isDark) Color(0xFF0A0B0F) else Color.White,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }

            // Hairline precision progress rail
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(text = "01:42", style = MaterialTheme.typography.labelSmall, color = inkMuted)
                Box(
                    modifier =
                        Modifier
                            .weight(1f)
                            .height(2.5.dp)
                            .clip(CircleShape)
                            .background(inkPrimary.copy(alpha = 0.14f)),
                ) {
                    Box(
                        modifier =
                            Modifier
                                .fillMaxWidth(0.46f)
                                .height(2.5.dp)
                                .clip(CircleShape)
                                .background(accent),
                    )
                }
                Text(text = "03:48", style = MaterialTheme.typography.labelSmall, color = inkMuted)
            }
        }
    }
}
