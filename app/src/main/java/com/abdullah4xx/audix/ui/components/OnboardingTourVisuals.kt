package com.abdullah4xx.audix.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.abdullah4xx.audix.R
import com.abdullah4xx.audix.audio.visual.AudioDeviceVisual
import com.abdullah4xx.audix.audio.visual.AudioDeviceVisualCategory
import com.abdullah4xx.audix.audio.visual.DeviceVisualState
import com.abdullah4xx.audix.ui.theme.AppVisualStyle
import com.abdullah4xx.audix.ui.theme.AuxioIcon
import com.abdullah4xx.audix.ui.theme.AuxioThemedIcon
import com.abdullah4xx.audix.ui.theme.LiquidGlassHaptics
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlinx.coroutines.launch

/**
 * Welcome Hero — Sculptural scalloped clover halo, gentle breathing pulse ring,
 * side waveform accents, and the circular app emblem. Adapts cleanly to every theme.
 */
@Composable
internal fun OnboardingWelcomeHero(
    isDark: Boolean,
    reduceMotion: Boolean,
    modifier: Modifier = Modifier,
) {
    val primary = MaterialTheme.colorScheme.primary
    val primaryContainer = MaterialTheme.colorScheme.primaryContainer
    val tertiaryContainer = MaterialTheme.colorScheme.tertiaryContainer
    val bg = MaterialTheme.colorScheme.background

    val phase =
        if (!reduceMotion) {
            val inf = rememberInfiniteTransition(label = "welcome_hero")
            inf.animateFloat(
                initialValue = 0f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(tween(14000, easing = LinearEasing), RepeatMode.Restart),
                label = "welcome_hero_phase",
            ).value
        } else {
            0f
        }

    val pulse =
        if (!reduceMotion) {
            val inf = rememberInfiniteTransition(label = "welcome_pulse")
            inf.animateFloat(
                initialValue = 0.94f,
                targetValue = 1.05f,
                animationSpec = infiniteRepeatable(tween(2600, easing = FastOutSlowInEasing), RepeatMode.Reverse),
                label = "welcome_pulse_scale",
            ).value
        } else {
            1f
        }

    Box(
        modifier = modifier.size(216.dp),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val baseR = size.minDimension * 0.42f

            // Outer gentle breathing ring
            drawCircle(
                color = primary.copy(alpha = if (isDark) 0.14f else 0.10f),
                radius = baseR * 1.12f * pulse,
                center = center,
            )

            // Rotating scalloped organic clover backdrop
            rotate(degrees = phase * 360f, pivot = center) {
                val path = Path()
                val lobes = 10
                val steps = 120
                for (i in 0..steps) {
                    val angle = (i.toFloat() / steps) * (2f * PI.toFloat())
                    val r = baseR * (0.94f + 0.08f * cos(lobes * angle))
                    val x = center.x + r * cos(angle)
                    val y = center.y + r * sin(angle)
                    if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }
                path.close()
                drawPath(
                    path = path,
                    brush =
                        Brush.linearGradient(
                            colors = listOf(primaryContainer, tertiaryContainer),
                            start = Offset(0f, 0f),
                            end = Offset(size.width, size.height),
                        ),
                )
            }

            // Delicate inner hairline ring
            drawCircle(
                color = primary.copy(alpha = if (isDark) 0.34f else 0.24f),
                radius = baseR * 0.72f,
                center = center,
                style = Stroke(width = 1.25.dp.toPx()),
            )
            // Small floating accent orbit dots
            val orbitR = baseR * 0.88f
            val dotAngle1 = phase * 2f * PI.toFloat() - 0.8f
            val dotAngle2 = dotAngle1 + PI.toFloat() * 0.9f
            drawCircle(
                color = primary.copy(alpha = 0.75f),
                radius = 4.5.dp.toPx(),
                center = Offset(center.x + orbitR * cos(dotAngle1), center.y + orbitR * sin(dotAngle1)),
            )
            drawCircle(
                color = primary.copy(alpha = 0.40f),
                radius = 3.dp.toPx(),
                center = Offset(center.x + orbitR * cos(dotAngle2), center.y + orbitR * sin(dotAngle2)),
            )
        }

        // Crisp circular emblem sitting in a clean tonal frame
        Box(
            modifier =
                Modifier
                    .size(112.dp)
                    .clip(CircleShape)
                    .background(bg)
                    .padding(5.dp)
                    .clip(CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                painter =
                    painterResource(
                        if (isDark) R.drawable.auxio_ink_icon_dark
                        else R.drawable.auxio_ink_icon_art_1798451257212,
                    ),
                contentDescription = stringResource(R.string.app_name),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

/**
 * Library & Studio Sound Hero — Layered floating album-art fan above a sleek
 * miniature playback pill with animated equalizer bars & sinusoidal waveform.
 */
@Composable
internal fun OnboardingLibraryHero(
    isDark: Boolean,
    reduceMotion: Boolean,
    modifier: Modifier = Modifier,
) {
    val primary = MaterialTheme.colorScheme.primary
    val onPrimary = MaterialTheme.colorScheme.onPrimary
    val primaryContainer = MaterialTheme.colorScheme.primaryContainer
    val secondaryContainer = MaterialTheme.colorScheme.secondaryContainer
    val tertiaryContainer = MaterialTheme.colorScheme.tertiaryContainer
    val surfaceHigh = MaterialTheme.colorScheme.surfaceContainerHigh
    val onSurface = MaterialTheme.colorScheme.onSurface

    val wavePhase =
        if (!reduceMotion) {
            val inf = rememberInfiniteTransition(label = "lib_wave")
            inf.animateFloat(
                initialValue = 0f,
                targetValue = (2f * PI).toFloat(),
                animationSpec = infiniteRepeatable(tween(2600, easing = LinearEasing), RepeatMode.Restart),
                label = "lib_wave_phase",
            ).value
        } else {
            0f
        }

    val floatOffset =
        if (!reduceMotion) sin(wavePhase) * 3.5f else 0f

    Box(
        modifier = modifier.fillMaxWidth().height(216.dp),
        contentAlignment = Alignment.Center,
    ) {
        // Soft ambient wash behind fan
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush =
                    Brush.radialGradient(
                        colors = listOf(primaryContainer.copy(alpha = if (isDark) 0.34f else 0.52f), Color.Transparent),
                        center = Offset(size.width / 2f, size.height * 0.44f),
                        radius = size.minDimension * 0.62f,
                    ),
                radius = size.minDimension * 0.62f,
                center = Offset(size.width / 2f, size.height * 0.44f),
            )
        }

        // Left fanned album card
        Box(
            modifier =
                Modifier
                    .offset(x = (-62).dp, y = (-12 + floatOffset * 0.5f).dp)
                    .rotate(-11f)
                    .size(96.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(tertiaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            AuxioThemedIcon(
                icon = AuxioIcon.LibraryMusic,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.72f),
                modifier = Modifier.size(34.dp),
            )
        }

        // Right fanned album card
        Box(
            modifier =
                Modifier
                    .offset(x = 62.dp, y = (-10 - floatOffset * 0.5f).dp)
                    .rotate(10f)
                    .size(96.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(secondaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            AuxioThemedIcon(
                icon = AuxioIcon.QueueMusic,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.75f),
                modifier = Modifier.size(36.dp),
            )
        }

        // Center hero album card
        Box(
            modifier =
                Modifier
                    .offset(y = (-24 - floatOffset * 0.7f).dp)
                    .size(116.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(primary, primary.copy(alpha = 0.72f)),
                        ),
                    ),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val c = Offset(size.width / 2f, size.height / 2f)
                drawCircle(
                    color = onPrimary.copy(alpha = 0.14f),
                    radius = size.minDimension * 0.40f,
                    center = c,
                    style = Stroke(width = 1.5.dp.toPx()),
                )
                drawCircle(
                    color = onPrimary.copy(alpha = 0.22f),
                    radius = size.minDimension * 0.26f,
                    center = c,
                    style = Stroke(width = 1.2.dp.toPx()),
                )
            }
            AuxioThemedIcon(
                icon = AuxioIcon.MusicNote,
                contentDescription = null,
                tint = onPrimary,
                modifier = Modifier.size(44.dp),
            )
        }

        // Floating sleek mini-bar anchored in front of the fanned cards
        Row(
            modifier =
                Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 12.dp)
                    .width(248.dp)
                    .height(58.dp)
                    .clip(RoundedCornerShape(29.dp))
                    .background(surfaceHigh)
                    .border(1.dp, primary.copy(alpha = if (isDark) 0.22f else 0.14f), RoundedCornerShape(29.dp))
                    .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier =
                    Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(primary),
                contentAlignment = Alignment.Center,
            ) {
                AuxioThemedIcon(
                    icon = AuxioIcon.Play,
                    contentDescription = null,
                    tint = onPrimary,
                    modifier = Modifier.size(20.dp),
                )
            }
            // Live animated sinusoidal waveform ribbon inside the mini-bar
            Canvas(modifier = Modifier.weight(1f).height(26.dp)) {
                val midY = size.height / 2f
                val path = Path()
                val amp = size.height * 0.30f
                val freq = 3.2f * PI.toFloat() / size.width
                val steps = 40
                for (i in 0..steps) {
                    val t = i.toFloat() / steps
                    val x = t * size.width
                    val envelope = sin(t * PI).toFloat()
                    val y = midY + sin(x * freq - wavePhase * 2f) * amp * envelope
                    if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }
                drawPath(
                    path = path,
                    color = primary,
                    style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round),
                )
            }
            // Animated 3-bar equalizer indicator
            Canvas(modifier = Modifier.width(18.dp).height(18.dp)) {
                val barW = 3.dp.toPx()
                val gap = (size.width - barW * 3f) / 2f
                for (i in 0 until 3) {
                    val frac = 0.38f + 0.56f * ((sin(wavePhase * 1.8f + i * 1.5f) + 1f) * 0.5f)
                    val barH = size.height * frac
                    drawRoundRect(
                        color = onSurface.copy(alpha = 0.72f),
                        topLeft = Offset(i * (barW + gap), (size.height - barH) / 2f),
                        size = Size(barW, barH),
                        cornerRadius = CornerRadius(barW / 2f),
                    )
                }
            }
        }
    }
}

/**
 * Smart Audio Hero — Spacious, calm pedestal featuring the interactive Bluetooth device visual.
 * Tapping cycles between Earbuds / Over-Ear / Smart Case / Speaker with a crisp spring pop.
 */
@Composable
internal fun OnboardingAudioHero(
    category: AudioDeviceVisualCategory,
    caseOpen: Boolean,
    onTapPreview: () -> Unit,
    isDark: Boolean,
    reduceMotion: Boolean,
    modifier: Modifier = Modifier,
) {
    val view = LocalView.current
    val primary = MaterialTheme.colorScheme.primary
    val primaryContainer = MaterialTheme.colorScheme.primaryContainer
    val scope = rememberCoroutineScope()
    val popScale = remember { Animatable(1f) }

    val pulse =
        if (!reduceMotion) {
            val inf = rememberInfiniteTransition(label = "audio_pulse")
            inf.animateFloat(
                initialValue = 0.92f,
                targetValue = 1.06f,
                animationSpec = infiniteRepeatable(tween(2400, easing = FastOutSlowInEasing), RepeatMode.Reverse),
                label = "audio_pulse_scale",
            ).value
        } else {
            1f
        }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            modifier =
                Modifier
                    .size(188.dp)
                    .graphicsLayer {
                        scaleX = popScale.value
                        scaleY = popScale.value
                    }
                    .clip(CircleShape)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {
                            LiquidGlassHaptics.tap(view)
                            if (!reduceMotion) {
                                scope.launch {
                                    popScale.snapTo(0.91f)
                                    popScale.animateTo(1f, spring(dampingRatio = 0.46f, stiffness = 420f))
                                }
                            }
                            onTapPreview()
                        },
                    )
                    .testTag("tour_bt_visual_preview"),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val c = Offset(size.width / 2f, size.height / 2f)
                val outerR = size.minDimension * 0.48f
                drawCircle(
                    color = primary.copy(alpha = if (isDark) 0.14f else 0.09f),
                    radius = outerR * pulse,
                    center = c,
                )
                drawCircle(
                    color = primaryContainer.copy(alpha = if (isDark) 0.42f else 0.72f),
                    radius = outerR * 0.82f,
                    center = c,
                )
                drawCircle(
                    color = primary.copy(alpha = if (isDark) 0.30f else 0.18f),
                    radius = outerR * 0.82f,
                    center = c,
                    style = Stroke(width = 1.25.dp.toPx()),
                )
            }
            AudioDeviceVisual(
                category = category,
                state =
                    DeviceVisualState(
                        connected = true,
                        isCaseOpen = caseOpen,
                        earbudsOut = true,
                    ),
                interactiveTilt = true,
                modifier = Modifier.size(126.dp),
            )
        }

        // Tiny subtle tap hint pill
        Row(
            modifier =
                Modifier
                    .clip(CircleShape)
                    .background(primaryContainer.copy(alpha = if (isDark) 0.45f else 0.7f))
                    .padding(horizontal = 12.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            AuxioThemedIcon(
                icon = AuxioIcon.Tune,
                contentDescription = null,
                tint = primary,
                modifier = Modifier.size(13.dp),
            )
            Text(
                text = stringResource(R.string.tour_bt_hint),
                style = MaterialTheme.typography.labelSmall,
                color = primary,
            )
        }
    }
}

/**
 * Live Theme Preview Mockup — A sleek miniature player frame that instantly morphs
 * its colors, corner geometry, surface feel, and accent as the user chooses their look!
 */
@Composable
internal fun OnboardingLiveThemePreview(
    selectedStyle: AppVisualStyle,
    isDark: Boolean,
    modifier: Modifier = Modifier,
) {
    val targetBg =
        when (selectedStyle) {
            AppVisualStyle.MATERIAL3 -> if (isDark) Color(0xFF0E1414) else Color(0xFFF6F9F8)
            AppVisualStyle.LIQUID_GLASS -> if (isDark) Color(0xFF0A1214) else Color(0xFFEEF3F5)
            AppVisualStyle.BLUR_THEME -> if (isDark) Color(0xFF080808) else Color(0xFFF5F5F5)
            AppVisualStyle.INKLET -> if (isDark) Color(0xFF141311) else Color(0xFFF8F4EC)
        }
    val targetCard =
        when (selectedStyle) {
            AppVisualStyle.MATERIAL3 -> if (isDark) Color(0xFF1A2424) else Color(0xFFFFFFFF)
            AppVisualStyle.LIQUID_GLASS -> if (isDark) Color(0x33FFFFFF) else Color(0xCCFFFFFF)
            AppVisualStyle.BLUR_THEME -> if (isDark) Color(0x2BFFFFFF) else Color(0xB8FFFFFF)
            AppVisualStyle.INKLET -> if (isDark) Color(0xFF211F1B) else Color(0xFFFFFCF6)
        }
    val targetAccent =
        when (selectedStyle) {
            AppVisualStyle.MATERIAL3 -> if (isDark) Color(0xFF7BDAD8) else Color(0xFF0E6B6D)
            AppVisualStyle.LIQUID_GLASS -> if (isDark) Color(0xFF6EE7DE) else Color(0xFF1F7D7A)
            AppVisualStyle.BLUR_THEME -> if (isDark) Color(0xFFEBEBEB) else Color(0xFF1A1A1A)
            AppVisualStyle.INKLET -> if (isDark) Color(0xFFE9E2D4) else Color(0xFF221F1A)
        }
    val targetInk =
        if (isDark) Color(0xFFEAF0F0) else Color(0xFF1A2020)

    val bgColor by animateColorAsState(targetBg, tween(300), label = "preview_bg")
    val cardColor by animateColorAsState(targetCard, tween(300), label = "preview_card")
    val accentColor by animateColorAsState(targetAccent, tween(300), label = "preview_accent")
    val inkColor by animateColorAsState(targetInk, tween(300), label = "preview_ink")

    val frameRadius =
        when (selectedStyle) {
            AppVisualStyle.MATERIAL3 -> 28.dp
            AppVisualStyle.LIQUID_GLASS -> 32.dp
            AppVisualStyle.BLUR_THEME -> 24.dp
            AppVisualStyle.INKLET -> 16.dp
        }
    val artRadius by animateFloatAsState(
        targetValue =
            when (selectedStyle) {
                AppVisualStyle.INKLET -> 50f
                AppVisualStyle.MATERIAL3 -> 24f
                AppVisualStyle.LIQUID_GLASS -> 20f
                AppVisualStyle.BLUR_THEME -> 16f
            },
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 360f),
        label = "preview_art_radius",
    )

    val borderStrokeColor =
        when (selectedStyle) {
            AppVisualStyle.INKLET -> accentColor.copy(alpha = 0.55f)
            AppVisualStyle.LIQUID_GLASS, AppVisualStyle.BLUR_THEME ->
                if (isDark) Color.White.copy(alpha = 0.24f) else Color.White.copy(alpha = 0.85f)
            AppVisualStyle.MATERIAL3 -> accentColor.copy(alpha = if (isDark) 0.24f else 0.16f)
        }

    Box(
        modifier =
            modifier
                .width(236.dp)
                .height(148.dp)
                .clip(RoundedCornerShape(frameRadius))
                .background(bgColor)
                .border(1.5.dp, borderStrokeColor, RoundedCornerShape(frameRadius)),
    ) {
        // Subtle ambient style glow inside the preview window
        if (selectedStyle != AppVisualStyle.INKLET) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    brush =
                        Brush.radialGradient(
                            colors = listOf(accentColor.copy(alpha = if (isDark) 0.26f else 0.18f), Color.Transparent),
                            center = Offset(size.width * 0.28f, size.height * 0.26f),
                            radius = size.maxDimension * 0.65f,
                        ),
                    radius = size.maxDimension * 0.65f,
                    center = Offset(size.width * 0.28f, size.height * 0.26f),
                )
            }
        }

        Column(
            modifier = Modifier.fillMaxSize().padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            // Mock top status pill + dot
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier =
                        Modifier
                            .width(46.dp)
                            .height(6.dp)
                            .clip(CircleShape)
                            .background(inkColor.copy(alpha = 0.22f)),
                )
                Box(
                    modifier =
                        Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(accentColor),
                )
            }

            // Mock mini player card inside phone screen
            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(if (selectedStyle == AppVisualStyle.INKLET) 12.dp else 18.dp))
                        .background(cardColor)
                        .then(
                            if (selectedStyle == AppVisualStyle.INKLET) {
                                Modifier.border(1.dp, accentColor.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                            } else {
                                Modifier
                            },
                        )
                        .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    modifier =
                        Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(percent = artRadius.toInt().coerceIn(8, 50)))
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(accentColor, accentColor.copy(alpha = 0.45f)),
                                ),
                            ),
                    contentAlignment = Alignment.Center,
                ) {
                    if (selectedStyle == AppVisualStyle.INKLET) {
                        Box(
                            modifier =
                                Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(bgColor),
                        )
                    } else {
                        AuxioThemedIcon(
                            icon = AuxioIcon.MusicNote,
                            contentDescription = null,
                            tint = bgColor,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Box(
                        modifier =
                            Modifier
                                .fillMaxWidth(0.84f)
                                .height(8.dp)
                                .clip(CircleShape)
                                .background(inkColor.copy(alpha = 0.78f)),
                    )
                    Box(
                        modifier =
                            Modifier
                                .fillMaxWidth(0.54f)
                                .height(6.dp)
                                .clip(CircleShape)
                                .background(inkColor.copy(alpha = 0.28f)),
                    )
                    Spacer(modifier = Modifier.height(1.dp))
                    // Progress bar preview
                    Box(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .height(4.dp)
                                .clip(CircleShape)
                                .background(inkColor.copy(alpha = 0.14f)),
                    ) {
                        Box(
                            modifier =
                                Modifier
                                    .fillMaxWidth(0.58f)
                                    .height(4.dp)
                                    .clip(CircleShape)
                                    .background(accentColor),
                        )
                    }
                }
                Box(
                    modifier =
                        Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(accentColor),
                    contentAlignment = Alignment.Center,
                ) {
                    AuxioThemedIcon(
                        icon = AuxioIcon.Play,
                        contentDescription = null,
                        tint = bgColor,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }

            // Bottom subtle skeleton bar row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(
                    modifier =
                        Modifier
                            .weight(1f)
                            .height(10.dp)
                            .clip(CircleShape)
                            .background(accentColor.copy(alpha = 0.22f)),
                )
                Box(
                    modifier =
                        Modifier
                            .weight(1f)
                            .height(10.dp)
                            .clip(CircleShape)
                            .background(inkColor.copy(alpha = 0.10f)),
                )
                Box(
                    modifier =
                        Modifier
                            .weight(1f)
                            .height(10.dp)
                            .clip(CircleShape)
                            .background(inkColor.copy(alpha = 0.10f)),
                )
            }
        }
    }
}
