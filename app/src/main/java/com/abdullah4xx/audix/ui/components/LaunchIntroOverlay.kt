package com.abdullah4xx.audix.ui.components

import android.graphics.RenderEffect
import android.graphics.Shader
import android.os.Build
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.abdullah4xx.audix.R
import com.abdullah4xx.audix.ui.theme.AppVisualStyle
import com.abdullah4xx.audix.ui.theme.AuxioSpace
import com.abdullah4xx.audix.ui.theme.BlurDarkAmbientPalette
import com.abdullah4xx.audix.ui.theme.BlurLightAmbientPalette
import com.abdullah4xx.audix.ui.theme.LiquidGlassPreset
import com.abdullah4xx.audix.ui.theme.LocalAppVisualStyle
import com.abdullah4xx.audix.ui.theme.blurMonochromeSatinShader
import com.abdullah4xx.audix.ui.theme.liquidGlass
import com.abdullah4xx.audix.ui.theme.rememberLiquidSurfacePhase
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Distinct per-theme launch intro overlay.
 *
 * Reads the user's persisted [AppVisualStyle] and resolved dark/light state prior to mounting
 * so every theme opens with its own signature visual language, light/dark canvas, and motion curve:
 * - MATERIAL3: Rotating scalloped clover bloom with bouncing tonal chord accents
 * - LIQUID_GLASS: Expanding optical water ripples + live lens-refracted water bubble orb
 * - BLUR_THEME: Strictly monochrome white/black frosted focus-pull reveal (blur -> razor sharp)
 * - INKLET: Cotton paper notebook rules + self-drawing double wobbly ink ring & stamped emblem
 */
@Composable
fun LaunchIntroOverlay(
    reduceMotion: Boolean,
    isDark: Boolean,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier,
    style: AppVisualStyle = LocalAppVisualStyle.current,
) {
    // Lock onto the resolved saved style & mode at mount time so no mid-intro bleed occurs.
    val lockedStyle = remember { style }
    val lockedDark = remember { isDark }

    val progress = remember { Animatable(if (reduceMotion) 1f else 0f) }
    val emblemScale = remember { Animatable(if (reduceMotion) 1f else 0.70f) }
    val emblemRotation = remember { Animatable(if (reduceMotion) 0f else -22f) }
    val textAlpha = remember { Animatable(if (reduceMotion) 1f else 0f) }
    val lineProgress = remember { Animatable(if (reduceMotion) 1f else 0f) }
    val exitAlpha = remember { Animatable(1f) }

    LaunchedEffect(reduceMotion) {
        if (reduceMotion) {
            delay(380L)
            exitAlpha.animateTo(0f, tween(180))
            onFinished()
            return@LaunchedEffect
        }
        val easeOut = CubicBezierEasing(0.16f, 1f, 0.3f, 1f)
        launch {
            progress.animateTo(1f, tween(700, easing = easeOut))
        }
        launch {
            emblemScale.animateTo(
                targetValue = 1f,
                animationSpec =
                    when (lockedStyle) {
                        AppVisualStyle.MATERIAL3 ->
                            spring(dampingRatio = 0.56f, stiffness = Spring.StiffnessMediumLow)
                        AppVisualStyle.LIQUID_GLASS ->
                            spring(dampingRatio = 0.62f, stiffness = 280f)
                        AppVisualStyle.BLUR_THEME ->
                            tween(680, easing = easeOut)
                        AppVisualStyle.INKLET ->
                            tween(620, easing = FastOutSlowInEasing)
                    },
            )
        }
        launch {
            if (lockedStyle == AppVisualStyle.INKLET) {
                emblemRotation.animateTo(0f, tween(680, easing = FastOutSlowInEasing))
            } else {
                emblemRotation.snapTo(0f)
            }
        }
        delay(220L)
        launch {
            textAlpha.animateTo(1f, tween(360, easing = easeOut))
        }
        launch {
            lineProgress.animateTo(1f, tween(460, easing = easeOut))
        }
        delay(680L)
        exitAlpha.animateTo(0f, tween(260, easing = FastOutSlowInEasing))
        onFinished()
    }

    val palette =
        remember(lockedStyle, lockedDark) {
            resolveIntroPalette(style = lockedStyle, isDark = lockedDark)
        }

    when (lockedStyle) {
        AppVisualStyle.LIQUID_GLASS ->
            LiquidGlassIntro(
                palette = palette,
                isDark = lockedDark,
                frac = progress.value.coerceIn(0f, 1f),
                emblemScale = emblemScale.value,
                textAlpha = textAlpha.value,
                lineProgress = lineProgress.value,
                exitAlpha = exitAlpha.value,
                reduceMotion = reduceMotion,
                modifier = modifier,
            )

        AppVisualStyle.BLUR_THEME ->
            BlurThemeIntro(
                palette = palette,
                isDark = lockedDark,
                frac = progress.value.coerceIn(0f, 1f),
                emblemScale = emblemScale.value,
                textAlpha = textAlpha.value,
                lineProgress = lineProgress.value,
                exitAlpha = exitAlpha.value,
                reduceMotion = reduceMotion,
                modifier = modifier,
            )

        AppVisualStyle.MATERIAL3 ->
            Material3Intro(
                palette = palette,
                isDark = lockedDark,
                frac = progress.value.coerceIn(0f, 1f),
                emblemScale = emblemScale.value,
                textAlpha = textAlpha.value,
                lineProgress = lineProgress.value,
                exitAlpha = exitAlpha.value,
                modifier = modifier,
            )

        AppVisualStyle.INKLET ->
            InkletIntro(
                palette = palette,
                isDark = lockedDark,
                frac = progress.value.coerceIn(0f, 1f),
                emblemScale = emblemScale.value,
                emblemRotation = emblemRotation.value,
                textAlpha = textAlpha.value,
                lineProgress = lineProgress.value,
                exitAlpha = exitAlpha.value,
                reduceMotion = reduceMotion,
                modifier = modifier,
            )
    }
}

private data class IntroPalette(
    val background: Color,
    val secondaryBg: Color,
    val accent: Color,
    val softContainer: Color,
    val titleColor: Color,
    val subtitleColor: Color,
)

private fun resolveIntroPalette(
    style: AppVisualStyle,
    isDark: Boolean,
): IntroPalette =
    when (style) {
        AppVisualStyle.INKLET ->
            if (isDark) {
                IntroPalette(
                    background = Color(0xFF151311),
                    secondaryBg = Color(0xFF1C1916),
                    accent = Color(0xFFF2ECE1),
                    softContainer = Color(0xFF2B2621),
                    titleColor = Color(0xFFF5EFE6),
                    subtitleColor = Color(0xB8E5DDD0),
                )
            } else {
                IntroPalette(
                    background = Color(0xFFFAF7F2),
                    secondaryBg = Color(0xFFF3EDE3),
                    accent = Color(0xFF231F1B),
                    softContainer = Color(0xFFE7DFD2),
                    titleColor = Color(0xFF1F1B18),
                    subtitleColor = Color(0xFF665D54),
                )
            }
        AppVisualStyle.MATERIAL3 ->
            if (isDark) {
                IntroPalette(
                    background = Color(0xFF0E1414),
                    secondaryBg = Color(0xFF161F1F),
                    accent = Color(0xFF7BDAD8),
                    softContainer = Color(0xFF1E3232),
                    titleColor = Color(0xFFE8F1F0),
                    subtitleColor = Color(0xB5CBE0DF),
                )
            } else {
                IntroPalette(
                    background = Color(0xFFF6F9F8),
                    secondaryBg = Color(0xFFECF3F2),
                    accent = Color(0xFF0E6B6D),
                    softContainer = Color(0xFFCFF0EE),
                    titleColor = Color(0xFF141D1D),
                    subtitleColor = Color(0xFF43504F),
                )
            }
        AppVisualStyle.LIQUID_GLASS ->
            if (isDark) {
                IntroPalette(
                    background = Color(0xFF090C11),
                    secondaryBg = Color(0xFF101620),
                    accent = Color(0xFF7DD3FC),
                    softContainer = Color(0xFF1A2433),
                    titleColor = Color(0xFFF2F6FC),
                    subtitleColor = Color(0xB8C7D6EA),
                )
            } else {
                IntroPalette(
                    background = Color(0xFFEEF3F8),
                    secondaryBg = Color(0xFFE3ECF5),
                    accent = Color(0xFF0E1118),
                    softContainer = Color(0xFFDCE5F0),
                    titleColor = Color(0xFF0E1118),
                    subtitleColor = Color(0xB3121722),
                )
            }
        AppVisualStyle.BLUR_THEME ->
            if (isDark) {
                IntroPalette(
                    background = BlurDarkAmbientPalette.baseTop,
                    secondaryBg = BlurDarkAmbientPalette.baseBottom,
                    accent = Color(0xFFF2F2F2),
                    softContainer = Color(0xFF242424),
                    titleColor = Color(0xFFF5F5F5),
                    subtitleColor = Color(0xB8E0E0E0),
                )
            } else {
                IntroPalette(
                    background = BlurLightAmbientPalette.baseTop,
                    secondaryBg = BlurLightAmbientPalette.baseBottom,
                    accent = Color(0xFF141414),
                    softContainer = Color(0xFFE8E8E8),
                    titleColor = Color(0xFF111111),
                    subtitleColor = Color(0xB3222222),
                )
            }
    }

@Composable
private fun Material3Intro(
    palette: IntroPalette,
    isDark: Boolean,
    frac: Float,
    emblemScale: Float,
    textAlpha: Float,
    lineProgress: Float,
    exitAlpha: Float,
    modifier: Modifier,
) {
    Box(
        modifier =
            modifier
                .fillMaxSize()
                .graphicsLayer { alpha = exitAlpha }
                .background(
                    Brush.verticalGradient(
                        listOf(palette.background, palette.secondaryBg),
                    ),
                ),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(AuxioSpace.lg),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(182.dp),
            ) {
                // Expanding expressive 8-lobe tonal aura rotating into rest
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val lobes = 8
                    val baseR = size.minDimension * 0.44f * (0.65f + 0.35f * frac)
                    val lobeDepth = baseR * 0.095f
                    val rotRad = (1f - frac) * 0.85f
                    val outerPath = Path()
                    val steps = 96
                    for (i in 0..steps) {
                        val theta = (i.toFloat() / steps.toFloat()) * 2.0 * PI
                        val r = baseR + cos(theta * lobes) * lobeDepth
                        val x = cx + (cos(theta + rotRad) * r).toFloat()
                        val y = cy + (sin(theta + rotRad) * r).toFloat()
                        if (i == 0) outerPath.moveTo(x, y) else outerPath.lineTo(x, y)
                    }
                    outerPath.close()
                    drawPath(
                        path = outerPath,
                        color = palette.softContainer.copy(alpha = 0.78f * frac),
                    )
                    drawPath(
                        path = outerPath,
                        color = palette.accent.copy(alpha = 0.30f * frac),
                        style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round),
                    )
                }

                Box(
                    modifier =
                        Modifier.graphicsLayer {
                            scaleX = emblemScale
                            scaleY = emblemScale
                            rotationZ = (1f - frac) * -18f
                        },
                ) {
                    ThemeOrbAvatar(
                        orbStyle = AppVisualStyle.MATERIAL3,
                        isDark = isDark,
                        isCurrent = true,
                        sizeDp = 118.dp,
                    )
                }
            }

            IntroFooterText(
                palette = palette,
                textAlpha = textAlpha,
                lineProgress = lineProgress,
                trackHeightDp = 6,
                showTrack = true,
            )
        }
    }
}

@Composable
private fun LiquidGlassIntro(
    palette: IntroPalette,
    isDark: Boolean,
    frac: Float,
    emblemScale: Float,
    textAlpha: Float,
    lineProgress: Float,
    exitAlpha: Float,
    reduceMotion: Boolean,
    modifier: Modifier,
) {
    val introLiquidState = rememberLayerBackdrop()
    val waterPhase = rememberLiquidSurfacePhase(active = !reduceMotion, periodMillis = 3000)
    Box(
        modifier =
            modifier
                .fillMaxSize()
                .graphicsLayer { alpha = exitAlpha }
                .background(palette.background),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(
            modifier =
                Modifier
                    .fillMaxSize()
                    .layerBackdrop(introLiquidState),
        ) {
            drawRect(
                brush = Brush.verticalGradient(listOf(palette.background, palette.secondaryBg)),
            )
            val cx = size.width / 2f
            val cy = size.height / 2f - 36.dp.toPx()
            drawCircle(
                brush =
                    Brush.radialGradient(
                        colors =
                            listOf(
                                (if (isDark) Color(0xFF1F384D) else Color.White).copy(alpha = 0.80f),
                                Color.Transparent,
                            ),
                        center = Offset(cx, cy),
                        radius = size.minDimension * 0.48f,
                    ),
                radius = size.minDimension * 0.48f,
                center = Offset(cx, cy),
            )
            // Twin concentric optical water ripples expanding outward
            for (i in 0..2) {
                val r = (68.dp.toPx() + (i * 26.dp.toPx()) + 48.dp.toPx() * frac)
                drawCircle(
                    color = palette.accent.copy(alpha = (0.20f - i * 0.05f) * (1f - frac * 0.45f)),
                    radius = r,
                    center = Offset(cx, cy),
                    style = Stroke(width = (1.6f - i * 0.35f).dp.toPx()),
                )
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(AuxioSpace.lg),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier =
                    Modifier
                        .size(164.dp)
                        .graphicsLayer {
                            val s = 0.84f + 0.16f * emblemScale
                            scaleX = s
                            scaleY = s
                        }
                        .liquidGlass(
                            shape = CircleShape,
                            preset = LiquidGlassPreset.DROPLENS,
                            stateOverride = introLiquidState,
                            pressProgress = { (1f - frac) * 0.78f },
                            fluidPhase = waterPhase?.let { state -> { state.value } },
                        ),
            ) {
                ThemeOrbAvatar(
                    orbStyle = AppVisualStyle.LIQUID_GLASS,
                    isDark = isDark,
                    isCurrent = false,
                    sizeDp = 120.dp,
                )
            }
            IntroFooterText(
                palette = palette,
                textAlpha = textAlpha,
                lineProgress = lineProgress,
                trackHeightDp = 4,
                showTrack = true,
            )
        }
    }
}

@Composable
private fun BlurThemeIntro(
    palette: IntroPalette,
    isDark: Boolean,
    frac: Float,
    emblemScale: Float,
    textAlpha: Float,
    lineProgress: Float,
    exitAlpha: Float,
    reduceMotion: Boolean,
    modifier: Modifier,
) {
    // Signature Blur-to-Focus optical pull (Gaussian blur dissolves cleanly to razor sharpness)
    val blurPx = if (reduceMotion) 0f else ((1f - frac) * 28f).coerceAtLeast(0f)

    Box(
        modifier =
            modifier
                .fillMaxSize()
                .graphicsLayer { alpha = exitAlpha }
                .background(
                    Brush.verticalGradient(
                        listOf(palette.background, palette.secondaryBg),
                    ),
                ),
        contentAlignment = Alignment.Center,
    ) {
        // Strictly monochrome frosted aperture rings (zero colored waves or hues)
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val cy = size.height / 2f - 32.dp.toPx()
            val mistColor = if (isDark) Color.White else Color.Black
            val rOuter = 112.dp.toPx() + 26.dp.toPx() * (1f - frac)
            drawCircle(
                brush =
                    Brush.radialGradient(
                        colors = listOf(mistColor.copy(alpha = if (isDark) 0.14f else 0.08f), Color.Transparent),
                        center = Offset(cx, cy),
                        radius = rOuter * 1.45f,
                    ),
                radius = rOuter * 1.45f,
                center = Offset(cx, cy),
            )
            drawCircle(
                color = mistColor.copy(alpha = (if (isDark) 0.22f else 0.14f) * frac),
                radius = 96.dp.toPx() + 12.dp.toPx() * frac,
                center = Offset(cx, cy),
                style = Stroke(width = 1.dp.toPx()),
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier =
                Modifier
                    .padding(AuxioSpace.lg)
                    .graphicsLayer {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && blurPx > 0.6f) {
                            renderEffect = RenderEffect.createBlurEffect(blurPx, blurPx, Shader.TileMode.CLAMP).asComposeRenderEffect()
                        }
                    },
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier =
                    Modifier
                        .size(164.dp)
                        .graphicsLayer {
                            val s = 0.88f + 0.12f * emblemScale
                            scaleX = s
                            scaleY = s
                            alpha = (0.28f + 0.72f * frac).coerceIn(0f, 1f)
                        }
                        .clip(CircleShape)
                        .blurMonochromeSatinShader(
                            shape = CircleShape,
                            isDark = isDark,
                            grainAmount = 0.045f,
                            edgeStrength = 1.2f,
                        )
                        .background(
                            if (isDark) Color(0x36FFFFFF) else Color(0x99FFFFFF),
                        )
                        .border(
                            width = 1.1.dp,
                            brush =
                                Brush.linearGradient(
                                    listOf(
                                        Color.White.copy(alpha = if (isDark) 0.55f else 0.95f),
                                        palette.accent.copy(alpha = 0.20f),
                                    ),
                                ),
                            shape = CircleShape,
                        ),
            ) {
                ThemeOrbAvatar(
                    orbStyle = AppVisualStyle.BLUR_THEME,
                    isDark = isDark,
                    isCurrent = false,
                    sizeDp = 118.dp,
                )
            }
            IntroFooterText(
                palette = palette,
                textAlpha = textAlpha,
                lineProgress = lineProgress,
                trackHeightDp = 4,
                showTrack = true,
            )
        }
    }
}

@Composable
private fun InkletIntro(
    palette: IntroPalette,
    isDark: Boolean,
    frac: Float,
    emblemScale: Float,
    emblemRotation: Float,
    textAlpha: Float,
    lineProgress: Float,
    exitAlpha: Float,
    reduceMotion: Boolean,
    modifier: Modifier,
) {
    val emblemRes =
        if (isDark) R.drawable.auxio_ink_icon_dark
        else R.drawable.auxio_ink_icon_art_1798451257212

    Box(
        modifier =
            modifier
                .fillMaxSize()
                .graphicsLayer { alpha = exitAlpha }
                .background(palette.background),
        contentAlignment = Alignment.Center,
    ) {
        // Subtle sketchbook ruled music lines sweeping gently across the paper
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cy = size.height / 2f - 28.dp.toPx()
            val ruleColor = palette.accent.copy(alpha = 0.055f * frac)
            for (row in -2..2) {
                val y = cy + row * 22.dp.toPx()
                val span = size.width * frac
                drawLine(
                    color = ruleColor,
                    start = Offset((size.width - span) * 0.5f, y),
                    end = Offset((size.width + span) * 0.5f, y),
                    strokeWidth = 1.dp.toPx(),
                )
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(AuxioSpace.lg),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(178.dp),
            ) {
                // Hand-inked double wobbly pen ring + radiating ink-splash ticks
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val strokePx = 2.dp.toPx()
                    val inset = strokePx * 2f
                    val diameter = size.minDimension - inset * 2f
                    drawArc(
                        color = palette.accent,
                        startAngle = -90f,
                        sweepAngle = frac * 360f,
                        useCenter = false,
                        topLeft = Offset(inset, inset),
                        size = Size(diameter, diameter),
                        style = Stroke(width = strokePx, cap = StrokeCap.Round, join = StrokeJoin.Round),
                    )
                    val innerInset = inset + 7.dp.toPx()
                    val innerDiameter = size.minDimension - innerInset * 2f
                    drawArc(
                        color = palette.accent.copy(alpha = 0.36f),
                        startAngle = 90f,
                        sweepAngle = frac * 270f,
                        useCenter = false,
                        topLeft = Offset(innerInset, innerInset),
                        size = Size(innerDiameter, innerDiameter),
                        style = Stroke(width = 1.dp.toPx(), cap = StrokeCap.Round),
                    )
                    if (frac > 0.25f) {
                        val splashP = ((frac - 0.25f) / 0.75f).coerceIn(0f, 1f)
                        for (i in 0 until 8) {
                            val a = Math.toRadians(i * 45.0 + 12.0)
                            val d1 = size.minDimension * 0.48f + splashP * 5.dp.toPx()
                            val d2 = d1 + 6.dp.toPx() * (1f - splashP * 0.4f)
                            drawLine(
                                color = palette.accent.copy(alpha = (1f - splashP * 0.55f) * 0.45f),
                                start = Offset(cx + cos(a).toFloat() * d1, cy + sin(a).toFloat() * d1),
                                end = Offset(cx + cos(a).toFloat() * d2, cy + sin(a).toFloat() * d2),
                                strokeWidth = 1.4.dp.toPx(),
                                cap = StrokeCap.Round,
                            )
                        }
                    }
                }
                Image(
                    painter = painterResource(emblemRes),
                    contentDescription = stringResource(R.string.app_name),
                    contentScale = ContentScale.Crop,
                    modifier =
                        Modifier
                            .size(132.dp)
                            .graphicsLayer {
                                scaleX = emblemScale
                                scaleY = emblemScale
                                rotationZ = emblemRotation
                                alpha = if (reduceMotion) 1f else ((emblemScale - 0.3f) / 0.7f).coerceIn(0f, 1f)
                            }
                            .clip(CircleShape),
                )
            }

            IntroFooterText(
                palette = palette,
                textAlpha = textAlpha,
                lineProgress = lineProgress,
                trackHeightDp = 4,
                showTrack = false,
            )
        }
    }
}

@Composable
private fun IntroFooterText(
    palette: IntroPalette,
    textAlpha: Float,
    lineProgress: Float,
    trackHeightDp: Int,
    showTrack: Boolean,
) {
    Spacer(modifier = Modifier.height(AuxioSpace.lg))
    Text(
        text = stringResource(R.string.app_name),
        style = MaterialTheme.typography.headlineMedium,
        color = palette.titleColor,
        modifier = Modifier.alpha(textAlpha),
    )
    Spacer(modifier = Modifier.height(AuxioSpace.xs))
    Canvas(modifier = Modifier.fillMaxWidth(0.32f).height(trackHeightDp.dp)) {
        val strokePx = (if (showTrack) 3.5.dp else 1.8.dp).toPx()
        if (showTrack) {
            drawLine(
                color = palette.softContainer,
                start = Offset(0f, size.height / 2f),
                end = Offset(size.width, size.height / 2f),
                strokeWidth = strokePx,
                cap = StrokeCap.Round,
            )
        }
        drawLine(
            color = palette.accent,
            start = Offset(0f, size.height / 2f),
            end = Offset(size.width * lineProgress, size.height / 2f),
            strokeWidth = strokePx,
            cap = StrokeCap.Round,
        )
    }
    Spacer(modifier = Modifier.height(AuxioSpace.sm))
    Text(
        text = stringResource(R.string.info_app_desc),
        style = MaterialTheme.typography.bodySmall,
        color = palette.subtitleColor,
        modifier = Modifier.alpha(textAlpha),
    )
}
