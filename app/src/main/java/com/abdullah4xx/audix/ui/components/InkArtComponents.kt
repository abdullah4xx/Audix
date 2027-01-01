package com.abdullah4xx.audix.ui.components

import android.net.Uri
import android.view.HapticFeedbackConstants
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import coil.size.Precision
import com.abdullah4xx.audix.R
import com.abdullah4xx.audix.data.PlaybackState
import com.abdullah4xx.audix.data.Song
import com.abdullah4xx.audix.data.formatDuration
import com.abdullah4xx.audix.ui.RootDestination
import com.abdullah4xx.audix.ui.theme.AdaptiveButton as InkletButton
import com.abdullah4xx.audix.ui.theme.AdaptiveCard as InkletCard
import com.abdullah4xx.audix.ui.theme.AdaptiveCircularProgressIndicator as InkletCircularProgressIndicator
import com.abdullah4xx.audix.ui.theme.AdaptiveDivider as InkletDivider
import com.abdullah4xx.audix.ui.theme.AdaptiveIconButton as InkletIconButton
import com.abdullah4xx.audix.ui.theme.AdaptiveLinearProgressIndicator as InkletLinearProgressIndicator
import com.abdullah4xx.audix.ui.theme.AppVisualStyle
import com.abdullah4xx.audix.ui.theme.AuxioButtonInkScope
import com.abdullah4xx.audix.ui.theme.AuxioIcon
import com.abdullah4xx.audix.ui.theme.AuxioRadius
import com.abdullah4xx.audix.ui.theme.AuxioSpace
import com.abdullah4xx.audix.ui.theme.AuxioThemedIcon
import com.abdullah4xx.audix.ui.theme.BlurHaptics
import com.abdullah4xx.audix.ui.theme.BlurMotion
import com.abdullah4xx.audix.ui.theme.BlurSurfaceTier
import com.abdullah4xx.audix.ui.theme.LiquidGlassHaptics
import com.abdullah4xx.audix.ui.theme.LiquidGlassMotion
import com.abdullah4xx.audix.ui.theme.LiquidGlassPreset
import com.abdullah4xx.audix.ui.theme.LocalAppReduceMotion
import com.abdullah4xx.audix.ui.theme.LocalAppVisualStyle
import com.abdullah4xx.audix.ui.theme.LocalOverlayBlurHazeState
import com.abdullah4xx.audix.ui.theme.LocalOverlayLiquidState
import com.abdullah4xx.audix.ui.theme.M3ExpressiveMiniWaveBar
import com.abdullah4xx.audix.ui.theme.M3ExpressiveMotion
import com.abdullah4xx.audix.ui.theme.M3ExpressiveToggleIconSwap
import com.abdullah4xx.audix.ui.theme.M3Haptics
import com.abdullah4xx.audix.ui.theme.M3TrackTextTransition
import com.abdullah4xx.audix.ui.theme.adaptiveBorder as inkletBorder
import com.abdullah4xx.audix.ui.theme.adaptiveDecoration as inkletDecoration
import com.abdullah4xx.audix.ui.theme.adaptiveSurface as inkletSurface
import com.abdullah4xx.audix.ui.theme.blurGlassSurface
import com.abdullah4xx.audix.ui.theme.liquidGlass
import com.abdullah4xx.audix.ui.theme.liquidSquish
import com.abdullah4xx.audix.ui.theme.liquidTouchPointTracker
import com.abdullah4xx.audix.ui.theme.m3ExpressivePressScale
import com.abdullah4xx.audix.ui.theme.rememberM3MorphCorner
import com.abdullah4xx.audix.ui.theme.rememberLiquidPressProgress
import com.abdullah4xx.audix.ui.theme.rememberLiquidSurfacePhase
import dev.ggoggam.inklet.InkletDecoration
import kotlin.math.PI
import dev.ggoggam.inklet.material3.InkletVariant
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun InkCoverArt(
    uri: Uri?,
    contentDescription: String,
    seed: Int,
    round: Boolean,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = AuxioRadius.md,
    drawStaticTonearm: Boolean = true,
) {
    val style = LocalAppVisualStyle.current
    val isClean = style != AppVisualStyle.INKLET
    val resolvedCorner =
        if (isClean && cornerRadius >= AuxioRadius.lg) 26.dp
        else if (isClean && cornerRadius >= AuxioRadius.md) 14.dp
        else cornerRadius
    val shape =
        if (round) CircleShape
        else RoundedCornerShape(resolvedCorner)
    val ink =
        if (style == AppVisualStyle.INKLET && round) MaterialTheme.colorScheme.onBackground
        else MaterialTheme.colorScheme.outline
    val surface =
        if (isClean) MaterialTheme.colorScheme.primaryContainer
        else MaterialTheme.colorScheme.surfaceVariant
    val context = LocalContext.current
    val density = LocalDensity.current

    val d = com.abdullah4xx.audix.ui.theme.LocalLiquidDarkProgress.current.coerceIn(0f, 1f)
    val isDark = d >= 0.5f
    val shadowElev =
        when {
            style == AppVisualStyle.INKLET && round -> 6.dp
            style == AppVisualStyle.INKLET -> 0.dp
            cornerRadius >= AuxioRadius.lg -> if (isDark) 14.dp else 10.dp
            else -> if (isDark) 4.dp else 2.dp
        }
    val ambientSpot = Color.Black.copy(alpha = if (isDark) 0.55f else 0.18f)
    val rimTopColor =
        when (style) {
            AppVisualStyle.LIQUID_GLASS -> Color.White.copy(alpha = if (isDark) 0.42f else 0.78f)
            AppVisualStyle.MATERIAL3 -> Color.White.copy(alpha = if (isDark) 0.24f else 0.60f)
            AppVisualStyle.INKLET -> ink.copy(alpha = if (round) 0.52f else 0.24f)
        }
    val rimBottomColor =
        when (style) {
            AppVisualStyle.LIQUID_GLASS -> Color.White.copy(alpha = if (isDark) 0.08f else 0.22f)
            AppVisualStyle.MATERIAL3 -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = if (isDark) 0.26f else 0.36f)
            AppVisualStyle.INKLET -> ink.copy(alpha = if (round) 0.30f else 0.14f)
        }

    BoxWithConstraints(
        modifier =
            when (style) {
                AppVisualStyle.LIQUID_GLASS -> {
                    modifier
                        .shadow(elevation = shadowElev, shape = shape, ambientColor = ambientSpot, spotColor = ambientSpot)
                        .clip(shape)
                }
                AppVisualStyle.MATERIAL3 -> {
                    modifier
                        .shadow(elevation = shadowElev, shape = shape, ambientColor = ambientSpot, spotColor = ambientSpot)
                        .clip(shape)
                }
                AppVisualStyle.INKLET -> {
                    if (round) {
                        modifier
                            .shadow(elevation = shadowElev, shape = CircleShape, ambientColor = ambientSpot, spotColor = ambientSpot)
                            .clip(CircleShape)
                    } else {
                        modifier
                            .inkletSurface(
                                containerColor = surface,
                                ink = ink,
                                cornerRadius = cornerRadius,
                                seed = seed,
                            )
                            .padding(AuxioSpace.xs)
                            .clip(shape)
                    }
                }
            }.drawWithContent {
                drawContent()
                val isHero = size.minDimension >= 120.dp.toPx()
                if (isHero && style != AppVisualStyle.INKLET) {
                    // Subtle top-left satin gallery sheen giving sleeves tactile studio depth
                    drawRect(
                        brush =
                            Brush.linearGradient(
                                colors =
                                    listOf(
                                        Color.White.copy(alpha = if (style == AppVisualStyle.LIQUID_GLASS) 0.11f else 0.06f),
                                        Color.Transparent,
                                        Color.Black.copy(alpha = if (isDark) 0.12f else 0.04f),
                                    ),
                                start = Offset.Zero,
                                end = Offset(size.width, size.height),
                            ),
                    )
                }
                val strokePx = (if (isHero) 1.05.dp else 0.75.dp).toPx()
                val half = strokePx / 2f
                val rimBrush =
                    Brush.linearGradient(
                        colors = listOf(rimTopColor, rimBottomColor),
                        start = Offset.Zero,
                        end = Offset(size.width, size.height),
                    )
                if (round) {
                    drawCircle(
                        brush = rimBrush,
                        radius = (size.minDimension / 2f) - half,
                        style = Stroke(width = strokePx),
                    )
                } else {
                    val cr = resolvedCorner.toPx().coerceAtMost(size.minDimension / 2f)
                    drawRoundRect(
                        brush = rimBrush,
                        topLeft = Offset(half, half),
                        size = Size(size.width - strokePx, size.height - strokePx),
                        cornerRadius = CornerRadius(cr, cr),
                        style = Stroke(width = strokePx),
                    )
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        val targetPx =
            remember(maxWidth, maxHeight, density) {
                val maxEdgeDp = maxOf(maxWidth, maxHeight).takeIf { it != Dp.Infinity && it > 0.dp } ?: 160.dp
                val rawPx = with(density) { (maxEdgeDp * 1.25f).toPx() }.roundToInt()
                rawPx.coerceIn(256, 1280)
            }
        if (uri != null) {
            val imageRequest =
                remember(context, uri, targetPx) {
                    ImageRequest.Builder(context)
                        .data(uri)
                        .size(targetPx, targetPx)
                        .precision(Precision.EXACT)
                        .bitmapConfig(android.graphics.Bitmap.Config.ARGB_8888)
                        .crossfade(280)
                        .build()
                }
            SubcomposeAsyncImage(
                model = imageRequest,
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
                loading = {
                    SketchedVinylGlyph(
                        seed = seed,
                        ink = ink,
                        drawStaticTonearm = drawStaticTonearm,
                    )
                },
                error = {
                    SketchedVinylGlyph(
                        seed = seed,
                        ink = ink,
                        drawStaticTonearm = drawStaticTonearm,
                    )
                },
            )
        } else {
            SketchedVinylGlyph(
                seed = seed,
                ink = ink,
                drawStaticTonearm = drawStaticTonearm,
            )
        }
    }
}

/**
 * Hand-drawn ink vinyl record placeholder in Inklet mode, brushed silver crystal disc in Liquid Glass,
 * or clean tonal radial vinyl badge in Material 3.
 */
@Composable
fun SketchedVinylGlyph(
    seed: Int,
    ink: Color,
    modifier: Modifier = Modifier,
    drawStaticTonearm: Boolean = true,
) {
    if (LocalAppVisualStyle.current == AppVisualStyle.LIQUID_GLASS) {
        val d = com.abdullah4xx.audix.ui.theme.LocalLiquidDarkProgress.current.coerceIn(0f, 1f)
        val bgTop = androidx.compose.ui.graphics.lerp(Color(0xFFF1F5FA), Color(0xFF282E3A), d)
        val bgMid = androidx.compose.ui.graphics.lerp(Color(0xFFDFE6F0), Color(0xFF1A1F28), d)
        val bgBottom = androidx.compose.ui.graphics.lerp(Color(0xFFCFD7E3), Color(0xFF11141B), d)
        val glyphColor = androidx.compose.ui.graphics.lerp(Color(0xFF334155).copy(alpha = 0.72f), Color.White.copy(alpha = 0.76f), d)
        val grooveColor = androidx.compose.ui.graphics.lerp(Color(0xFF0F172A).copy(alpha = 0.08f), Color.White.copy(alpha = 0.10f), d)
        val specColor = Color.White.copy(alpha = androidx.compose.ui.util.lerp(0.55f, 0.24f, d))
        Box(
            modifier =
                modifier
                    .fillMaxSize()
                    .background(
                        brush = Brush.linearGradient(listOf(bgTop, bgMid, bgBottom)),
                    ),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val cx = size.width / 2f
                val cy = size.height / 2f
                val r = size.minDimension * 0.44f
                drawCircle(color = grooveColor, radius = r * 0.90f, center = Offset(cx, cy), style = Stroke(0.9.dp.toPx()))
                drawCircle(color = grooveColor, radius = r * 0.72f, center = Offset(cx, cy), style = Stroke(0.9.dp.toPx()))
                drawArc(
                    color = specColor,
                    startAngle = -140f,
                    sweepAngle = 62f,
                    useCenter = false,
                    topLeft = Offset(cx - r * 0.80f, cy - r * 0.80f),
                    size = Size(r * 1.60f, r * 1.60f),
                    style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round),
                )
            }
            AuxioThemedIcon(
                icon = AuxioIcon.MusicNote,
                contentDescription = null,
                tint = glyphColor,
                modifier = Modifier.fillMaxSize(0.38f),
            )
        }
        return
    }
    if (LocalAppVisualStyle.current != AppVisualStyle.INKLET) {
        val primary = MaterialTheme.colorScheme.primary
        val primaryContainer = MaterialTheme.colorScheme.primaryContainer
        val tertiaryContainer = MaterialTheme.colorScheme.tertiaryContainer
        val onPrimaryContainer = MaterialTheme.colorScheme.onPrimaryContainer
        val surface = MaterialTheme.colorScheme.surface
        Canvas(
            modifier =
                modifier
                    .fillMaxSize()
                    .background(
                        brush =
                            androidx.compose.ui.graphics.Brush.radialGradient(
                                colors = listOf(primaryContainer, tertiaryContainer.copy(alpha = 0.85f)),
                            ),
                    ),
        ) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val r = minOf(size.width, size.height) * 0.46f
            // Subtle minimal vinyl grooves
            drawCircle(
                color = onPrimaryContainer.copy(alpha = 0.10f),
                radius = r * 0.84f,
                center = Offset(cx, cy),
                style = Stroke(width = 1.dp.toPx()),
            )
            drawCircle(
                color = onPrimaryContainer.copy(alpha = 0.14f),
                radius = r * 0.66f,
                center = Offset(cx, cy),
                style = Stroke(width = 1.2.dp.toPx()),
            )
            drawCircle(
                color = onPrimaryContainer.copy(alpha = 0.10f),
                radius = r * 0.48f,
                center = Offset(cx, cy),
                style = Stroke(width = 1.dp.toPx()),
            )
            // Soft diagonal light sheen arcs
            drawArc(
                color = surface.copy(alpha = 0.22f),
                startAngle = -145f,
                sweepAngle = 55f,
                useCenter = false,
                topLeft = androidx.compose.ui.geometry.Offset(cx - r * 0.78f, cy - r * 0.78f),
                size = androidx.compose.ui.geometry.Size(r * 1.56f, r * 1.56f),
                style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round),
            )
            drawArc(
                color = surface.copy(alpha = 0.16f),
                startAngle = 35f,
                sweepAngle = 50f,
                useCenter = false,
                topLeft = androidx.compose.ui.geometry.Offset(cx - r * 0.78f, cy - r * 0.78f),
                size = androidx.compose.ui.geometry.Size(r * 1.56f, r * 1.56f),
                style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round),
            )
            // Clean minimal center label & spindle dot
            drawCircle(
                color = primary.copy(alpha = 0.88f),
                radius = r * 0.26f,
                center = Offset(cx, cy),
            )
            drawCircle(
                color = surface.copy(alpha = 0.92f),
                radius = r * 0.08f,
                center = Offset(cx, cy),
            )
        }
        return
    }
    val onBg = MaterialTheme.colorScheme.onBackground
    val bg = MaterialTheme.colorScheme.background
    Canvas(
        modifier =
            modifier
                .fillMaxSize()
                .padding(if (drawStaticTonearm) AuxioSpace.xs else 0.dp),
    ) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val radius = minOf(size.width, size.height) * (if (drawStaticTonearm) 0.44f else 0.47f)
        val chalk = if (drawStaticTonearm) ink else onBg

        // Subtle filled vinyl matte base so grooves feel tactile on chalkboard & paper
        drawCircle(
            color = onBg.copy(alpha = if (drawStaticTonearm) 0.04f else 0.06f),
            radius = radius,
            center = Offset(cx, cy),
        )

        // Outer rim drawn boldly with crisp chalk stroke
        drawCircle(
            color = chalk.copy(alpha = 0.86f),
            radius = radius,
            center = Offset(cx, cy),
            style = Stroke(width = (if (drawStaticTonearm) 1.5.dp else 2.dp).toPx(), cap = StrokeCap.Round),
        )

        // Crisp concentric micro-grooves
        val grooveRatios =
            if (drawStaticTonearm) floatArrayOf(0.76f, 0.56f)
            else floatArrayOf(0.88f, 0.78f, 0.68f, 0.58f, 0.48f, 0.39f)
        grooveRatios.forEachIndexed { i, ratio ->
            val alpha =
                if (drawStaticTonearm) 0.48f - i * 0.1f
                else if (i % 2 == 0) 0.42f else 0.22f
            drawCircle(
                color = chalk.copy(alpha = alpha),
                radius = radius * ratio,
                center = Offset(cx, cy),
                style = Stroke(width = (if (i == 0 && !drawStaticTonearm) 1.2.dp else 0.9.dp).toPx()),
            )
        }

        // Tactile diagonal chalk sheen arcs that rotate with the disc
        if (!drawStaticTonearm) {
            val sheenR = radius * 0.73f
            drawArc(
                color = chalk.copy(alpha = 0.58f),
                startAngle = -142f,
                sweepAngle = 48f,
                useCenter = false,
                topLeft = Offset(cx - sheenR, cy - sheenR),
                size = Size(sheenR * 2f, sheenR * 2f),
                style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round),
            )
            drawArc(
                color = chalk.copy(alpha = 0.34f),
                startAngle = 36f,
                sweepAngle = 38f,
                useCenter = false,
                topLeft = Offset(cx - sheenR, cy - sheenR),
                size = Size(sheenR * 2f, sheenR * 2f),
                style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round),
            )
            // Inner broken label accent
            val innerR = radius * 0.62f
            drawArc(
                color = chalk.copy(alpha = 0.4f),
                startAngle = 15f,
                sweepAngle = 24f,
                useCenter = false,
                topLeft = Offset(cx - innerR, cy - innerR),
                size = Size(innerR * 2f, innerR * 2f),
                style = Stroke(width = 1.2.dp.toPx(), cap = StrokeCap.Round),
            )
        }

        // Sculpted center paper/chalk record label
        val labelR = radius * (if (drawStaticTonearm) 0.25f else 0.27f)
        drawCircle(
            color = onBg.copy(alpha = if (drawStaticTonearm) 0.14f else 0.92f),
            radius = labelR,
            center = Offset(cx, cy),
        )
        if (!drawStaticTonearm) {
            // Hand-drawn inner label ring & subtle editorial tick marks
            drawCircle(
                color = bg.copy(alpha = 0.55f),
                radius = labelR * 0.72f,
                center = Offset(cx, cy),
                style = Stroke(width = 1.dp.toPx()),
            )
            val tickAngle = ((seed % 12) * 30f).toDouble()
            val tRad = Math.toRadians(tickAngle)
            drawLine(
                color = bg.copy(alpha = 0.7f),
                start = Offset(cx + cos(tRad).toFloat() * labelR * 0.34f, cy + sin(tRad).toFloat() * labelR * 0.34f),
                end = Offset(cx + cos(tRad).toFloat() * labelR * 0.6f, cy + sin(tRad).toFloat() * labelR * 0.6f),
                strokeWidth = 1.5.dp.toPx(),
                cap = StrokeCap.Round,
            )
        } else {
            drawCircle(
                color = chalk,
                radius = labelR,
                center = Offset(cx, cy),
                style = Stroke(width = 1.4.dp.toPx()),
            )
        }

        // Spindle cutout hole
        drawCircle(
            color = if (drawStaticTonearm) chalk else bg,
            radius = (radius * 0.065f).coerceAtLeast(2.2.dp.toPx()),
            center = Offset(cx, cy),
        )

        // Small static tonearm hint strictly for compact list thumbnails
        if (drawStaticTonearm) {
            val angle = ((seed % 7) * 0.04f) - 0.55f
            val armStart = Offset(cx + radius * 0.85f, cy - radius * 0.75f)
            val armEnd = Offset(cx + cos(angle) * radius * 0.35f, cy - sin(angle) * radius * 0.1f)
            drawLine(color = chalk, start = armStart, end = armEnd, strokeWidth = 1.5.dp.toPx(), cap = StrokeCap.Round)
        }
    }
}

/**
 * Hand-drawn ink empty/permission/error illustrations rendered with Canvas.
 */
@Composable
fun InkEmptyIllustration(
    modifier: Modifier = Modifier,
    seed: Int = 42,
    isDownloads: Boolean = false,
) {
    when (LocalAppVisualStyle.current) {
        AppVisualStyle.LIQUID_GLASS -> {
            val reduceMotion = LocalAppReduceMotion.current
            val inf = if (!reduceMotion) rememberInfiniteTransition(label = "liquid_empty_anim") else null
            val floatPhase =
                inf?.animateFloat(
                    initialValue = 0f,
                    targetValue = (2f * PI).toFloat(),
                    animationSpec = infiniteRepeatable(tween(3200, easing = LinearEasing), RepeatMode.Restart),
                    label = "liquid_float_phase",
                )?.value ?: 0f
            val rippleT =
                inf?.animateFloat(
                    initialValue = 0f,
                    targetValue = 1f,
                    animationSpec = infiniteRepeatable(tween(2600, easing = LinearEasing), RepeatMode.Restart),
                    label = "liquid_ripple_t",
                )?.value ?: 0.35f
            val primary = MaterialTheme.colorScheme.primary
            val tertiary = MaterialTheme.colorScheme.tertiary
            Box(
                modifier = modifier.size(136.dp),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val baseR = size.minDimension * 0.34f
                    val maxR = size.minDimension * 0.49f
                    if (!reduceMotion) {
                        for (ring in 0..1) {
                            val t = (rippleT + ring * 0.5f) % 1f
                            val r = baseR + (maxR - baseR) * t
                            val alpha = (1f - t) * 0.36f
                            drawCircle(
                                color = (if (ring == 0) primary else tertiary).copy(alpha = alpha),
                                radius = r,
                                center = Offset(cx, cy),
                                style = Stroke(width = 1.6.dp.toPx()),
                            )
                        }
                        // Orbiting prismatic glint spark
                        val orbAngle = floatPhase + (seed % 5)
                        val orbR = size.minDimension * 0.41f
                        drawCircle(
                            color = primary.copy(alpha = 0.72f),
                            radius = 3.2.dp.toPx(),
                            center = Offset(cx + cos(orbAngle) * orbR, cy + sin(orbAngle) * orbR),
                        )
                        drawCircle(
                            color = Color.White.copy(alpha = 0.85f),
                            radius = 1.5.dp.toPx(),
                            center = Offset(cx + cos(orbAngle) * orbR, cy + sin(orbAngle) * orbR),
                        )
                    }
                }
                Box(
                    modifier =
                        Modifier
                            .size(96.dp)
                            .graphicsLayer {
                                if (!reduceMotion) {
                                    translationY = sin(floatPhase) * 4.5.dp.toPx()
                                    val breathe = 1f + sin(floatPhase * 1.4f) * 0.03f
                                    scaleX = breathe
                                    scaleY = breathe
                                }
                            }
                            .liquidGlass(shape = CircleShape, preset = LiquidGlassPreset.DROPLENS),
                    contentAlignment = Alignment.Center,
                ) {
                    AuxioThemedIcon(
                        icon = AuxioIcon.LibraryMusic,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier =
                            Modifier
                                .size(42.dp)
                                .graphicsLayer {
                                    if (!reduceMotion) {
                                        rotationZ = sin(floatPhase * 1.1f) * 5f
                                    }
                                },
                    )
                }
            }
            return
        }
        AppVisualStyle.MATERIAL3 -> {
            val reduceMotion = LocalAppReduceMotion.current
            val inf = if (!reduceMotion) rememberInfiniteTransition(label = "m3_empty_anim") else null
            val bouncePhase =
                inf?.animateFloat(
                    initialValue = 0f,
                    targetValue = (2f * PI).toFloat(),
                    animationSpec = infiniteRepeatable(tween(2800, easing = LinearEasing), RepeatMode.Restart),
                    label = "m3_bounce_phase",
                )?.value ?: 0f
            val sparkPhase =
                inf?.animateFloat(
                    initialValue = 0f,
                    targetValue = 1f,
                    animationSpec = infiniteRepeatable(tween(2400, easing = LinearEasing), RepeatMode.Restart),
                    label = "m3_spark_phase",
                )?.value ?: 0.2f
            val tertiary = MaterialTheme.colorScheme.tertiary
            val primary = MaterialTheme.colorScheme.primary
            Box(
                modifier = modifier.size(134.dp),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    if (!reduceMotion) {
                        val cx = size.width / 2f
                        val cy = size.height / 2f
                        for (i in 0..2) {
                            val t = (sparkPhase + i * 0.33f) % 1f
                            val ang = bouncePhase + i * 2.1f
                            val dist = size.minDimension * (0.39f + 0.08f * sin(t * PI).toFloat())
                            val alpha = sin(t * PI).toFloat() * 0.75f
                            drawCircle(
                                color = (if (i % 2 == 0) tertiary else primary).copy(alpha = alpha),
                                radius = (if (i == 0) 3.6.dp else 2.6.dp).toPx(),
                                center = Offset(cx + cos(ang) * dist, cy + sin(ang) * dist),
                            )
                        }
                    }
                }
                Box(
                    modifier =
                        Modifier
                            .size(116.dp)
                            .graphicsLayer {
                                if (!reduceMotion) {
                                    translationY = sin(bouncePhase) * 3.5.dp.toPx()
                                }
                            },
                    contentAlignment = Alignment.Center,
                ) {
                    com.abdullah4xx.audix.ui.theme.M3ScallopedAura(
                        isPlaying = !reduceMotion,
                        color = MaterialTheme.colorScheme.primaryContainer,
                        lobes = 10,
                        modifier = Modifier.fillMaxSize(),
                    )
                    AuxioThemedIcon(
                        icon = AuxioIcon.LibraryMusic,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier =
                            Modifier
                                .size(44.dp)
                                .graphicsLayer {
                                    if (!reduceMotion) {
                                        val s = 1f + sin(bouncePhase * 2f) * 0.06f
                                        scaleX = s
                                        scaleY = s
                                        rotationZ = sin(bouncePhase) * 6f
                                    }
                                },
                    )
                }
            }
            return
        }
        AppVisualStyle.INKLET -> Unit
    }
    val ink = MaterialTheme.colorScheme.outline
    val accent = MaterialTheme.colorScheme.primary
    val reduceMotion = LocalAppReduceMotion.current
    val inf = if (!reduceMotion) rememberInfiniteTransition(label = "ink_empty_anim") else null
    val phase =
        inf?.animateFloat(
            initialValue = 0f,
            targetValue = (2f * PI).toFloat(),
            animationSpec = infiniteRepeatable(tween(3400, easing = LinearEasing), RepeatMode.Restart),
            label = "ink_empty_phase",
        )?.value ?: 0f
    val motePhase =
        inf?.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(2800, easing = LinearEasing), RepeatMode.Restart),
            label = "ink_empty_motes",
        )?.value ?: 0.3f

    Canvas(
        modifier =
            modifier
                .size(132.dp)
                .graphicsLayer {
                    if (!reduceMotion) {
                        translationY = sin(phase) * 4.dp.toPx()
                        rotationZ = sin(phase * 0.8f) * 1.8f
                    }
                },
    ) {
        val w = size.width
        val h = size.height
        val mainStroke = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        val softStroke = Stroke(width = 1.2.dp.toPx(), cap = StrokeCap.Round)
        val qStep = ((phase / (2f * PI.toFloat())) * 5f).toInt().toFloat()

        // Soft paper drop shadow behind the sketchbook sheet
        val pageLeft = w * 0.16f
        val pageRight = w * 0.84f
        val pageTop = h * 0.23f
        val pageBottom = h * 0.82f
        val jx = if (reduceMotion) 0f else sin(qStep * 1.7f + seed) * 1.1.dp.toPx()
        val jy = if (reduceMotion) 0f else cos(qStep * 2.1f + seed) * 1.1.dp.toPx()
        drawRect(
            color = ink.copy(alpha = 0.08f),
            topLeft = Offset(pageLeft + 4.dp.toPx(), pageTop + 4.dp.toPx()),
            size = Size(pageRight - pageLeft, pageBottom - pageTop),
        )
        // Double hand-drawn boiling ink frame
        val framePath =
            Path().apply {
                moveTo(pageLeft + jx, pageTop + jy)
                lineTo(pageRight - jx * 0.6f, pageTop + jy * 0.5f)
                lineTo(pageRight + jx * 0.5f, pageBottom - jy)
                lineTo(pageLeft - jx * 0.7f, pageBottom + jy * 0.6f)
                close()
            }
        drawPath(framePath, color = ink, style = mainStroke)
        val innerPath =
            Path().apply {
                val pad = 3.5.dp.toPx()
                moveTo(pageLeft + pad - jx * 0.4f, pageTop + pad + jy * 0.5f)
                lineTo(pageRight - pad + jx * 0.4f, pageTop + pad - jy * 0.4f)
                lineTo(pageRight - pad - jx * 0.5f, pageBottom - pad + jy * 0.3f)
                lineTo(pageLeft + pad + jx * 0.5f, pageBottom - pad - jy * 0.4f)
                close()
            }
        drawPath(innerPath, color = ink.copy(alpha = 0.28f), style = softStroke)

        // Gently undulating hand-ruled music staff lines
        for (i in 0..3) {
            val baseY = h * (0.37f + i * 0.09f)
            val staffPath = Path()
            val startX = w * 0.24f
            val endX = w * 0.76f
            val steps = 16
            for (s in 0..steps) {
                val t = s.toFloat() / steps
                val x = startX + (endX - startX) * t
                val wave = if (reduceMotion) 0f else sin(phase * 1.4f + t * 5f + i * 0.7f) * 1.3.dp.toPx()
                if (s == 0) staffPath.moveTo(x, baseY + wave) else staffPath.lineTo(x, baseY + wave)
            }
            drawPath(staffPath, color = ink.copy(alpha = 0.38f), style = Stroke(width = 1.1.dp.toPx(), cap = StrokeCap.Round))
        }

        // Bobbing eighth note humming on the staff
        val noteBob = if (reduceMotion) 0f else sin(phase * 2f) * 4.dp.toPx()
        val noteTilt = if (reduceMotion) 0f else sin(phase * 2f - 0.6f) * 2.5.dp.toPx()
        val noteX = w * 0.44f
        val noteY = h * 0.55f + noteBob
        drawCircle(color = ink, radius = w * 0.062f, center = Offset(noteX, noteY))
        drawLine(
            color = ink,
            start = Offset(noteX + w * 0.055f, noteY),
            end = Offset(noteX + w * 0.055f + noteTilt * 0.4f, noteY - h * 0.22f),
            strokeWidth = 2.1.dp.toPx(),
            cap = StrokeCap.Round,
        )
        val flag =
            Path().apply {
                moveTo(noteX + w * 0.055f + noteTilt * 0.4f, noteY - h * 0.22f)
                quadraticTo(
                    noteX + w * 0.21f + noteTilt,
                    noteY - h * 0.17f,
                    noteX + w * 0.17f + noteTilt * 0.8f,
                    noteY - h * 0.06f,
                )
            }
        drawPath(flag, color = ink, style = mainStroke)

        // Drifting mini ink motes / musical sparks floating upward around the page
        if (!reduceMotion) {
            for (i in 0..3) {
                val t = (motePhase + i * 0.25f) % 1f
                val alpha = sin(t * PI).toFloat() * 0.65f
                val mx = w * (if (i % 2 == 0) 0.10f + i * 0.03f else 0.88f - (i - 1) * 0.03f) + sin(t * 6f + i) * 3.dp.toPx()
                val my = h * 0.72f - t * h * 0.58f
                drawCircle(
                    color = accent.copy(alpha = alpha),
                    radius = (if (i % 2 == 0) 2.2.dp else 1.5.dp).toPx(),
                    center = Offset(mx, my),
                )
            }
        }

        // Playful pulsing corner pencil hatch marks
        val pulseLen = if (reduceMotion) 0f else sin(phase * 1.5f) * 2.5.dp.toPx()
        val offset = (seed % 3) * 2f
        drawLine(
            color = ink.copy(alpha = 0.45f),
            start = Offset(w * 0.09f, pageTop - 4.dp.toPx() + offset),
            end = Offset(w * 0.19f + pulseLen, pageTop - 11.dp.toPx() + offset),
            strokeWidth = softStroke.width,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = ink.copy(alpha = 0.35f),
            start = Offset(w * 0.80f, pageBottom + 8.dp.toPx()),
            end = Offset(w * 0.90f + pulseLen, pageBottom + 2.dp.toPx()),
            strokeWidth = softStroke.width,
            cap = StrokeCap.Round,
        )
    }
}

@Composable
fun InkStateMessage(
    title: String,
    description: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    isLoading: Boolean = false,
    isDownloads: Boolean = false,
) {
    Column(
        modifier = modifier.fillMaxWidth().padding(AuxioSpace.lg),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(AuxioSpace.md, Alignment.CenterVertically),
    ) {
        if (isLoading) {
            InkletCircularProgressIndicator(
                modifier = Modifier.size(48.dp).creativeItemEntrance(0),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.outlineVariant,
                seed = 77,
            )
        } else {
            InkEmptyIllustration(
                seed = title.hashCode(),
                modifier = Modifier.creativeItemEntrance(0),
                isDownloads = isDownloads || title.contains("download", true) || title.contains("تحميل", true),
            )
        }
        if (title.isNotBlank()) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center,
                modifier = Modifier.creativeItemEntrance(1),
            )
        }
        if (description.isNotBlank()) {
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.creativeItemEntrance(2),
            )
        }
        if (actionLabel != null && onAction != null) {
            AuxioButtonInkScope {
                InkletButton(
                    onClick = onAction,
                    variant = InkletVariant.Solid,
                    cornerRadius = AuxioRadius.md,
                    modifier = Modifier.creativeItemEntrance(3).testTag("state_action_button"),
                    seed = actionLabel.hashCode(),
                ) {
                    Text(actionLabel)
                }
            }
        }
    }
}

@Composable
fun AuxioTopBar(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    showBack: Boolean = false,
    showBrandMark: Boolean = false,
    borderlessInkletBack: Boolean = false,
    blurHazeStateOverride: dev.chrisbanes.haze.HazeState? = null,
    onBack: (() -> Unit)? = null,
    actions: @Composable () -> Unit = {},
) {
    val style = LocalAppVisualStyle.current
    val isClean = style != AppVisualStyle.INKLET
    val isBlur = false
    val isLiquid = style == AppVisualStyle.LIQUID_GLASS
    Column(
        modifier =
            modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = AuxioSpace.md, vertical = AuxioSpace.sm)
                .then(
                    when {
                        isLiquid -> {
                            Modifier
                                .liquidGlass(
                                    shape = RoundedCornerShape(26.dp),
                                    preset = LiquidGlassPreset.BAR,
                                )
                                .padding(horizontal = AuxioSpace.md, vertical = AuxioSpace.sm)
                        }
                        else -> Modifier
                    },
                ),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AuxioSpace.sm),
        ) {
            if (showBack && onBack != null) {
                when (style) {
                    AppVisualStyle.LIQUID_GLASS -> {
                        InkletIconButton(
                            onClick = onBack,
                            variant = InkletVariant.Outline,
                            modifier = Modifier.testTag("topbar_back_button"),
                        ) {
                            AuxioThemedIcon(
                                icon = AuxioIcon.ArrowBack,
                                contentDescription = stringResource(R.string.cd_back),
                                tint = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                    AppVisualStyle.MATERIAL3 -> {
                        FilledTonalIconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("topbar_back_button"),
                        ) {
                            AuxioThemedIcon(
                                icon = AuxioIcon.ArrowBack,
                                contentDescription = stringResource(R.string.cd_back),
                            )
                        }
                    }
                    AppVisualStyle.INKLET -> {
                        if (borderlessInkletBack) {
                            IconButton(
                                onClick = onBack,
                                modifier = Modifier.size(48.dp).testTag("topbar_back_button"),
                            ) {
                                AuxioThemedIcon(
                                    icon = AuxioIcon.ArrowBack,
                                    contentDescription = stringResource(R.string.cd_back),
                                    tint = MaterialTheme.colorScheme.onBackground,
                                )
                            }
                        } else {
                            InkletIconButton(
                                onClick = onBack,
                                variant = InkletVariant.Outline,
                                modifier = Modifier.testTag("topbar_back_button"),
                                seed = 11,
                            ) {
                                AuxioThemedIcon(
                                    icon = AuxioIcon.ArrowBack,
                                    contentDescription = stringResource(R.string.cd_back),
                                    tint = MaterialTheme.colorScheme.onBackground,
                                )
                            }
                        }
                    }
                }
            } else if (showBrandMark) {
                val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
                val reduceMotion = LocalAppReduceMotion.current
                val inkOutline = MaterialTheme.colorScheme.outline
                val brandSpin =
                    if (style == AppVisualStyle.INKLET && !reduceMotion) {
                        val inf = rememberInfiniteTransition(label = "ink_brand_halo")
                        inf.animateFloat(
                            initialValue = 0f,
                            targetValue = 360f,
                            animationSpec = infiniteRepeatable(tween(18000, easing = LinearEasing), RepeatMode.Restart),
                            label = "ink_brand_deg",
                        ).value
                    } else {
                        0f
                    }
                Box(
                    modifier = Modifier.size(44.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    if (style == AppVisualStyle.INKLET) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val r = (size.minDimension / 2f) - 0.8.dp.toPx()
                            val cx = size.width / 2f
                            val cy = size.height / 2f
                            for (i in 0..3) {
                                drawArc(
                                    color = inkOutline.copy(alpha = if (i % 2 == 0) 0.45f else 0.20f),
                                    startAngle = brandSpin + i * 90f,
                                    sweepAngle = 46f,
                                    useCenter = false,
                                    topLeft = Offset(cx - r, cy - r),
                                    size = Size(r * 2f, r * 2f),
                                    style = Stroke(width = 1.2.dp.toPx(), cap = StrokeCap.Round),
                                )
                            }
                        }
                    }
                    Box(
                        modifier =
                            Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                                .border(
                                    width = 1.dp,
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
                                    shape = CircleShape,
                                )
                                .padding(2.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        androidx.compose.foundation.Image(
                            painter = androidx.compose.ui.res.painterResource(R.drawable.auxio_ink_icon_dark),
                            contentDescription = title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize().clip(CircleShape),
                        )
                    }
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier =
                        if (!showBack && !isClean) {
                            Modifier.inkletDecoration(
                                decoration = InkletDecoration.Underline,
                                color = MaterialTheme.colorScheme.outlineVariant,
                                seed = title.hashCode(),
                            )
                        } else {
                            Modifier
                        },
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            actions()
        }
        if (!isClean) {
            Spacer(modifier = Modifier.height(AuxioSpace.xs))
            InkletDivider(
                color = MaterialTheme.colorScheme.outlineVariant,
                seed = title.hashCode() + 3,
            )
        }
    }
}

@Composable
fun SongCardRow(
    song: Song,
    isCurrent: Boolean,
    roundCovers: Boolean,
    onClick: () -> Unit,
    onMoreClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIndex: Int? = null,
    isPlaying: Boolean = false,
) {
    val style = LocalAppVisualStyle.current
    val isM3 = style == AppVisualStyle.MATERIAL3
    val isLiquid = style == AppVisualStyle.LIQUID_GLASS
    val seed = remember(song.id) { song.id.hashCode() }
    val ink =
        if (isCurrent) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.outlineVariant
        }
    val container =
        if (isCurrent) {
            MaterialTheme.colorScheme.secondaryContainer
        } else {
            if (isM3) Color.Transparent else MaterialTheme.colorScheme.surface
        }

    if (isLiquid) {
        val view = LocalView.current
        val rowShape = remember { RoundedCornerShape(22.dp) }
        val rowInteraction = remember { MutableInteractionSource() }
        val rowPress = rememberLiquidPressProgress(rowInteraction)
        var focalPoint by remember { mutableStateOf(Offset(0.5f, 0.5f)) }
        val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
        val currentTint =
            if (isDark) Color(0x24FFFFFF) else Color(0x2CFFFFFF)
        Row(
            modifier =
                modifier
                    .fillMaxWidth()
                    .liquidTouchPointTracker { focalPoint = it }
                    .liquidSquish(
                        pressProgress = { rowPress.value },
                        amplitude = 0.025f,
                        tiltFocal = { focalPoint },
                        tiltDegrees = 0f,
                    )
                    .liquidGlass(
                        shape = rowShape,
                        preset = if (isCurrent) LiquidGlassPreset.BAR else LiquidGlassPreset.CARD,
                        tintOverride = if (isCurrent) currentTint else null,
                        pressProgress = { rowPress.value },
                        focalPoint = { focalPoint },
                    )
                    .clickable(
                        interactionSource = rowInteraction,
                        indication = null,
                        onClick = {
                            LiquidGlassHaptics.tap(view)
                            onClick()
                        },
                    )
                    .padding(horizontal = AuxioSpace.sm, vertical = AuxioSpace.sm)
                    .testTag("song_card_${song.id}"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AuxioSpace.md),
        ) {
            if (leadingIndex != null) {
                Text(
                    text = leadingIndex.toString(),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.width(24.dp),
                    textAlign = TextAlign.Center,
                )
            } else {
                SpinningCoverHalo(
                    isPlaying = isPlaying,
                    isCurrent = isCurrent,
                    round = roundCovers,
                    accentColor = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(if (isCurrent) 54.dp else 48.dp),
                ) {
                    InkCoverArt(
                        uri = song.albumArtUri,
                        contentDescription = song.album,
                        seed = seed,
                        round = roundCovers,
                        modifier = Modifier.size(48.dp),
                        cornerRadius = 14.dp,
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = song.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = if (isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = song.artist,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (isCurrent) {
                ChalkMiniEqualizer(isPlaying = isPlaying)
            }
            Text(
                text = formatDuration(song.durationMs),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            var moreAnchor by remember { mutableStateOf(Offset.Zero) }
            IconButton(
                onClick = {
                    if (moreAnchor != Offset.Zero) {
                        SongMenuAnchorRegistry.record(moreAnchor)
                    }
                    onMoreClick()
                },
                modifier =
                    Modifier
                        .onGloballyPositioned { coords ->
                            moreAnchor = coords.boundsInRoot().center
                        }
                        .testTag("song_more_${song.id}"),
            ) {
                AuxioThemedIcon(
                    icon = AuxioIcon.MoreVert,
                    contentDescription = stringResource(R.string.cd_more_options),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        return
    }

    if (isM3) {
        val m3View = LocalView.current
        val m3Interaction = remember { MutableInteractionSource() }
        val m3Pressed by m3Interaction.collectIsPressedAsState()
        val m3Corner by rememberM3MorphCorner(if (m3Pressed) 26.dp else if (isCurrent) 22.dp else 16.dp, "m3_song_corner")
        val m3Bg by animateColorAsState(
            targetValue =
                if (isCurrent) MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.85f)
                else Color.Transparent,
            animationSpec = M3ExpressiveMotion.colorSpec(240),
            label = "m3_song_bg",
        )
        val m3Fg by animateColorAsState(
            targetValue =
                if (isCurrent) MaterialTheme.colorScheme.onSecondaryContainer
                else MaterialTheme.colorScheme.onSurface,
            animationSpec = M3ExpressiveMotion.colorSpec(240),
            label = "m3_song_fg",
        )
        Surface(
            onClick = {
                M3Haptics.tap(m3View)
                onClick()
            },
            interactionSource = m3Interaction,
            shape = RoundedCornerShape(m3Corner),
            color = m3Bg,
            contentColor = m3Fg,
            modifier =
                modifier
                    .fillMaxWidth()
                    .m3ExpressivePressScale(m3Interaction, pressedScale = 0.97f)
                    .testTag("song_card_${song.id}"),
        ) {
            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = AuxioSpace.sm, vertical = AuxioSpace.sm),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(AuxioSpace.md),
            ) {
                if (leadingIndex != null) {
                    Text(
                        text = leadingIndex.toString(),
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.width(24.dp),
                        textAlign = TextAlign.Center,
                    )
                } else {
                    SpinningCoverHalo(
                        isPlaying = isPlaying,
                        isCurrent = isCurrent,
                        round = roundCovers,
                        accentColor = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(if (isCurrent) 54.dp else 48.dp),
                    ) {
                        InkCoverArt(
                            uri = song.albumArtUri,
                            contentDescription = song.album,
                            seed = seed,
                            round = roundCovers,
                            modifier = Modifier.size(48.dp),
                            cornerRadius = if (isCurrent) 16.dp else 12.dp,
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = song.title,
                        style =
                            MaterialTheme.typography.titleSmall.copy(
                                fontWeight = if (isCurrent) androidx.compose.ui.text.font.FontWeight.Bold else androidx.compose.ui.text.font.FontWeight.Medium,
                            ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = song.artist,
                        style = MaterialTheme.typography.bodySmall,
                        color =
                            if (isCurrent) MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.82f)
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (isCurrent) {
                    ChalkMiniEqualizer(isPlaying = isPlaying)
                }
                Text(
                    text = formatDuration(song.durationMs),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                var moreAnchor by remember { mutableStateOf(Offset.Zero) }
                IconButton(
                    onClick = {
                        M3Haptics.tap(m3View)
                        if (moreAnchor != Offset.Zero) {
                            SongMenuAnchorRegistry.record(moreAnchor)
                        }
                        onMoreClick()
                    },
                    modifier =
                        Modifier
                            .onGloballyPositioned { coords ->
                                moreAnchor = coords.boundsInRoot().center
                            }
                            .testTag("song_more_${song.id}"),
                ) {
                    AuxioThemedIcon(
                        icon = AuxioIcon.MoreVert,
                        contentDescription = stringResource(R.string.cd_more_options),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
        return
    }

    InkletCard(
        modifier =
            modifier
                .fillMaxWidth()
                .testTag("song_card_${song.id}"),
        onClick = onClick,
        containerColor = container,
        ink = ink,
        cornerRadius = AuxioRadius.md,
        seed = seed,
    ) {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = AuxioSpace.md, vertical = AuxioSpace.sm),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AuxioSpace.md),
        ) {
            if (leadingIndex != null) {
                Text(
                    text = leadingIndex.toString(),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.width(24.dp),
                    textAlign = TextAlign.Center,
                )
            } else {
                SpinningCoverHalo(
                    isPlaying = isPlaying,
                    isCurrent = isCurrent,
                    round = roundCovers,
                    accentColor = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(if (isCurrent) 54.dp else 48.dp),
                ) {
                    InkCoverArt(
                        uri = song.albumArtUri,
                        contentDescription = song.album,
                        seed = seed,
                        round = roundCovers,
                        modifier = Modifier.size(48.dp),
                        cornerRadius = AuxioRadius.sm,
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = song.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = song.artist,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (isCurrent) {
                ChalkMiniEqualizer(isPlaying = isPlaying)
            }
            Text(
                text = formatDuration(song.durationMs),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            var moreAnchor by remember { mutableStateOf(Offset.Zero) }
            IconButton(
                onClick = {
                    if (moreAnchor != Offset.Zero) {
                        SongMenuAnchorRegistry.record(moreAnchor)
                    }
                    onMoreClick()
                },
                modifier =
                    Modifier
                        .onGloballyPositioned { coords ->
                            moreAnchor = coords.boundsInRoot().center
                        }
                        .testTag("song_more_${song.id}"),
            ) {
                AuxioThemedIcon(
                    icon = AuxioIcon.MoreVert,
                    contentDescription = stringResource(R.string.cd_more_options),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
fun MiniPlaybackBar(
    playbackState: PlaybackState,
    roundCovers: Boolean,
    onExpand: () -> Unit,
    onTogglePlay: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val style = LocalAppVisualStyle.current
    val overlayLiquidState = LocalOverlayLiquidState.current
    val isLiquid = style == AppVisualStyle.LIQUID_GLASS
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val song = playbackState.currentSong ?: return
    val progress =
        if (playbackState.durationMs > 0L) {
            (playbackState.positionMs.toFloat() / playbackState.durationMs.toFloat()).coerceIn(0f, 1f)
        } else {
            0f
        }
    val liquidPhase =
        if (isLiquid) rememberLiquidSurfacePhase(active = playbackState.isPlaying, periodMillis = 2800)
        else null
    val view = LocalView.current
    val miniSwipeX = remember { Animatable(0f) }
    val miniPullY = remember { Animatable(0f) }
    val miniScope = rememberCoroutineScope()
    val miniInteraction = remember { MutableInteractionSource() }
    val miniPress = rememberLiquidPressProgress(miniInteraction)
    var miniFocal by remember { mutableStateOf(Offset(0.5f, 0.5f)) }
    val currentOnNext by rememberUpdatedState(onNext)
    val currentOnPrevious by rememberUpdatedState(onPrevious)
    val currentOnExpand by rememberUpdatedState(onExpand)
    val playIconBounce =
        androidx.compose.animation.core.animateFloatAsState(
            targetValue = if (playbackState.isPlaying) 1.06f else 1f,
            animationSpec = LiquidGlassMotion.dropletSpring(),
            label = "mini_play_icon_scale",
        )

    fun Modifier.miniSwipeAndExpandGestures(styleKind: AppVisualStyle): Modifier =
        this
            .offset { IntOffset(miniSwipeX.value.roundToInt(), miniPullY.value.roundToInt()) }
            .pointerInput(styleKind) {
                var axisLocked = 0 // 0 = undecided, 1 = horizontal, 2 = vertical
                var crossedSnap = false
                val horizLimit = 96.dp.toPx()
                val horizSkipThreshold = 52.dp.toPx()
                val expandThreshold = 42.dp.toPx()
                detectDragGestures(
                    onDragStart = {
                        axisLocked = 0
                        crossedSnap = false
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        if (axisLocked == 0) {
                            val ax = abs(dragAmount.x)
                            val ay = abs(dragAmount.y)
                            if (ax > 2.5f || ay > 2.5f) {
                                axisLocked = if (ax >= ay) 1 else 2
                            }
                        }
                        miniScope.launch {
                            when (axisLocked) {
                                1 -> {
                                    val nextVal = (miniSwipeX.value + dragAmount.x * 0.78f).coerceIn(-horizLimit, horizLimit)
                                    if (!crossedSnap && abs(nextVal) >= horizSkipThreshold) {
                                        crossedSnap = true
                                        when (styleKind) {
                                            AppVisualStyle.LIQUID_GLASS -> LiquidGlassHaptics.tick(view)
                                            AppVisualStyle.MATERIAL3 -> M3Haptics.tick(view)
                                            AppVisualStyle.INKLET -> view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                                        }
                                    }
                                    miniSwipeX.snapTo(nextVal)
                                }
                                2 -> {
                                    val nextY = (miniPullY.value + dragAmount.y * 0.55f).coerceIn(-72.dp.toPx(), 10.dp.toPx())
                                    if (!crossedSnap && nextY <= -expandThreshold) {
                                        crossedSnap = true
                                        when (styleKind) {
                                            AppVisualStyle.LIQUID_GLASS -> LiquidGlassHaptics.tick(view)
                                            AppVisualStyle.MATERIAL3 -> M3Haptics.tick(view)
                                            AppVisualStyle.INKLET -> view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                                        }
                                    }
                                    miniPullY.snapTo(nextY)
                                }
                            }
                        }
                    },
                    onDragEnd = {
                        miniScope.launch {
                            when {
                                miniPullY.value <= -expandThreshold -> {
                                    if (styleKind == AppVisualStyle.LIQUID_GLASS) LiquidGlassHaptics.snapThreshold(view)
                                    else view.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK)
                                    currentOnExpand()
                                }
                                miniSwipeX.value <= -horizSkipThreshold -> {
                                    if (styleKind == AppVisualStyle.LIQUID_GLASS) LiquidGlassHaptics.snapThreshold(view)
                                    else view.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK)
                                    currentOnNext()
                                }
                                miniSwipeX.value >= horizSkipThreshold -> {
                                    if (styleKind == AppVisualStyle.LIQUID_GLASS) LiquidGlassHaptics.snapThreshold(view)
                                    else view.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK)
                                    currentOnPrevious()
                                }
                            }
                            val rebound =
                                when (styleKind) {
                                    AppVisualStyle.LIQUID_GLASS -> LiquidGlassMotion.snapReboundSpring()
                                    AppVisualStyle.MATERIAL3 -> M3ExpressiveMotion.spatialBouncy()
                                    AppVisualStyle.INKLET -> spring(dampingRatio = 0.62f, stiffness = 360f)
                                }
                            launch { miniSwipeX.animateTo(0f, rebound) }
                            launch { miniPullY.animateTo(0f, rebound) }
                        }
                    },
                    onDragCancel = {
                        miniScope.launch {
                            val rebound =
                                when (styleKind) {
                                    AppVisualStyle.LIQUID_GLASS -> LiquidGlassMotion.snapReboundSpring()
                                    AppVisualStyle.MATERIAL3 -> M3ExpressiveMotion.spatialDefault()
                                    AppVisualStyle.INKLET -> spring(dampingRatio = 0.70f, stiffness = 340f)
                                }
                            launch { miniSwipeX.animateTo(0f, rebound) }
                            launch { miniPullY.animateTo(0f, rebound) }
                        }
                    },
                )
            }

    Column(
        modifier =
            when (style) {
                AppVisualStyle.LIQUID_GLASS -> {
                    val shape = RoundedCornerShape(30.dp)
                    modifier
                        .fillMaxWidth()
                        .padding(horizontal = AuxioSpace.md, vertical = AuxioSpace.xs)
                        .liquidTouchPointTracker { miniFocal = it }
                        .miniSwipeAndExpandGestures(AppVisualStyle.LIQUID_GLASS)
                        .graphicsLayer {
                            val dragFrac = (abs(miniSwipeX.value) / 220f).coerceIn(0f, 0.16f)
                            val pullFrac = ((-miniPullY.value) / 140f).coerceIn(0f, 0.08f)
                            val p = miniPress.value
                            scaleX = 1f + dragFrac * 0.45f + pullFrac * 0.4f + p * 0.035f
                            scaleY = 1f - dragFrac * 0.25f + pullFrac * 0.4f - p * 0.055f
                            if (p > 0.01f) {
                                rotationY = ((miniFocal.x - 0.5f) * 2f) * 2.5f * p
                                rotationX = -((miniFocal.y - 0.5f) * 2f) * 2.5f * p
                                cameraDistance = 14f * density
                            }
                        }
                        .liquidGlass(
                            shape = shape,
                            preset = LiquidGlassPreset.BAR,
                            stateOverride = overlayLiquidState,
                            pressProgress = {
                                val dragFrac = (abs(miniSwipeX.value) / 140f).coerceIn(0f, 1.25f)
                                maxOf(miniPress.value, dragFrac)
                            },
                            fluidPhase = liquidPhase?.let { s -> { s.value } },
                            focalPoint = { miniFocal },
                        )
                        .clickable(
                            interactionSource = miniInteraction,
                            indication = null,
                            onClick = {
                                LiquidGlassHaptics.tap(view)
                                onExpand()
                            },
                        )
                        .testTag("mini_playback_bar")
                }
                AppVisualStyle.MATERIAL3 -> {
                    val m3Shape = RoundedCornerShape(26.dp)
                    modifier
                        .fillMaxWidth()
                        .padding(horizontal = AuxioSpace.md, vertical = AuxioSpace.xs)
                        .miniSwipeAndExpandGestures(AppVisualStyle.MATERIAL3)
                        .m3ExpressivePressScale(miniInteraction, pressedScale = 0.97f)
                        .shadow(elevation = 6.dp, shape = m3Shape, ambientColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f))
                        .clip(m3Shape)
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                        .clickable(
                            interactionSource = miniInteraction,
                            indication = null,
                            onClick = {
                                M3Haptics.tap(view)
                                onExpand()
                            },
                        )
                        .testTag("mini_playback_bar")
                }
                AppVisualStyle.INKLET -> {
                    modifier
                        .fillMaxWidth()
                        .padding(horizontal = AuxioSpace.md, vertical = AuxioSpace.xs)
                        .miniSwipeAndExpandGestures(AppVisualStyle.INKLET)
                        .inkletSurface(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            ink = MaterialTheme.colorScheme.outline,
                            cornerRadius = AuxioRadius.md,
                            seed = 9001,
                        )
                        .clip(RoundedCornerShape(AuxioRadius.md))
                        .clickable(onClick = onExpand)
                        .testTag("mini_playback_bar")
                }
            },
    ) {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = AuxioSpace.sm, vertical = AuxioSpace.sm),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AuxioSpace.sm),
        ) {
            SpinningCoverHalo(
                isPlaying = playbackState.isPlaying,
                isCurrent = true,
                round = roundCovers,
                accentColor = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(50.dp),
                ringPadding = 3.dp,
            ) {
                InkCoverArt(
                    uri = song.albumArtUri,
                    contentDescription = song.album,
                    seed = song.id.hashCode(),
                    round = roundCovers,
                    modifier = Modifier.size(44.dp).aspectRatio(1f),
                    cornerRadius = AuxioRadius.sm,
                )
            }
            if (style == AppVisualStyle.MATERIAL3) {
                M3TrackTextTransition(
                    trackKey = song.id,
                    modifier = Modifier.weight(1f),
                ) {
                    Column {
                        Text(
                            text = song.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = song.artist,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            } else {
                AnimatedContent(
                    targetState = song,
                    contentKey = { it.id },
                    transitionSpec = {
                        fadeIn(tween(220)) togetherWith fadeOut(tween(150))
                    },
                    modifier = Modifier.weight(1f),
                    label = "mini_track_meta",
                ) { currentSong ->
                    Column {
                        Text(
                            text = currentSong.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = currentSong.artist,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
            ChalkMiniEqualizer(isPlaying = playbackState.isPlaying)
            InkletIconButton(
                onClick = onTogglePlay,
                variant = InkletVariant.Solid,
                modifier = Modifier.testTag("mini_play_pause_button"),
                seed = 9002,
            ) {
                if (style == AppVisualStyle.MATERIAL3) {
                    M3ExpressiveToggleIconSwap(
                        checked = playbackState.isPlaying,
                        checkedContent = {
                            AuxioThemedIcon(
                                icon = AuxioIcon.Pause,
                                contentDescription = stringResource(R.string.cd_pause),
                                tint = MaterialTheme.colorScheme.onPrimary,
                            )
                        },
                        uncheckedContent = {
                            AuxioThemedIcon(
                                icon = AuxioIcon.Play,
                                contentDescription = stringResource(R.string.lbl_play),
                                tint = MaterialTheme.colorScheme.onPrimary,
                            )
                        },
                    )
                } else {
                    AuxioThemedIcon(
                        icon = if (playbackState.isPlaying) AuxioIcon.Pause else AuxioIcon.Play,
                        contentDescription =
                            stringResource(
                                if (playbackState.isPlaying) R.string.cd_pause else R.string.lbl_play,
                            ),
                        tint = if (isLiquid) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onPrimary,
                        modifier =
                            Modifier.graphicsLayer {
                                val b = playIconBounce.value
                                scaleX = b
                                scaleY = b
                            },
                    )
                }
            }
            InkletIconButton(
                onClick = onNext,
                variant = InkletVariant.Outline,
                modifier = Modifier.testTag("mini_next_button"),
                seed = 9004,
            ) {
                AuxioThemedIcon(
                    icon = AuxioIcon.SkipNext,
                    contentDescription = stringResource(R.string.cd_next),
                    tint = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
        if (style == AppVisualStyle.MATERIAL3) {
            M3ExpressiveMiniWaveBar(
                progress = { progress },
                isPlaying = playbackState.isPlaying,
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.outlineVariant,
                modifier = Modifier.padding(horizontal = AuxioSpace.md),
            )
        } else {
            LivingProgressWaveBar(
                progress = { progress },
                isPlaying = playbackState.isPlaying,
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.outlineVariant,
                modifier = Modifier.padding(horizontal = AuxioSpace.sm),
            )
        }
        Spacer(modifier = Modifier.height(AuxioSpace.xs))
    }
}

@Composable
fun AuxioBottomBar(
    selected: RootDestination,
    onSelect: (RootDestination) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier =
            modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = AuxioSpace.md, vertical = AuxioSpace.xs),
    ) {
        InkletDivider(
            color = MaterialTheme.colorScheme.outlineVariant,
            seed = 8001,
        )
        Spacer(modifier = Modifier.height(AuxioSpace.xs))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(AuxioSpace.sm),
        ) {
            BottomNavItem(
                label = stringResource(R.string.nav_library),
                icon = AuxioIcon.LibraryMusic,
                selected = selected == RootDestination.LIBRARY,
                onClick = { onSelect(RootDestination.LIBRARY) },
                modifier = Modifier.weight(1f).testTag("nav_library"),
                seed = 8101,
            )
            BottomNavItem(
                label = stringResource(R.string.lbl_search),
                icon = AuxioIcon.Search,
                selected = selected == RootDestination.SEARCH,
                onClick = { onSelect(RootDestination.SEARCH) },
                modifier = Modifier.weight(1f).testTag("nav_search"),
                seed = 8102,
            )
            BottomNavItem(
                label = stringResource(R.string.lbl_settings),
                icon = AuxioIcon.Settings,
                selected = selected == RootDestination.SETTINGS,
                onClick = { onSelect(RootDestination.SETTINGS) },
                modifier = Modifier.weight(1f).testTag("nav_settings"),
                seed = 8103,
            )
        }
    }
}

@Composable
private fun BottomNavItem(
    label: String,
    icon: AuxioIcon,
    selected: Boolean,
    onClick: () -> Unit,
    seed: Int,
    modifier: Modifier = Modifier,
) {
    val reduceMotion = LocalAppReduceMotion.current
    val interactionSource = remember { MutableInteractionSource() }
    val contentColor by
        animateColorAsState(
            targetValue =
                if (selected) {
                    MaterialTheme.colorScheme.onSecondaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
            animationSpec = tween(if (reduceMotion) 1 else 220),
            label = "bottom_nav_color",
        )
    val selectedScale by
        animateFloatAsState(
            targetValue = if (selected && !reduceMotion) 1.05f else 1f,
            animationSpec = spring(dampingRatio = 0.52f, stiffness = Spring.StiffnessMedium),
            label = "bottom_nav_scale",
        )
    Box(
        modifier =
            modifier
                .height(48.dp)
                .creativePressBounce(interactionSource = interactionSource, pressedScale = 0.94f)
                .then(
                    if (selected) {
                        Modifier.inkletSurface(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            ink = MaterialTheme.colorScheme.outline,
                            cornerRadius = AuxioRadius.md,
                            seed = seed,
                        )
                    } else {
                        Modifier.inkletBorder(
                            color = Color.Transparent,
                            cornerRadius = AuxioRadius.md,
                            seed = seed,
                        )
                    },
                )
                .clip(RoundedCornerShape(AuxioRadius.md))
                .clickable(
                    interactionSource = interactionSource,
                    indication = androidx.compose.material3.ripple(),
                    onClick = onClick,
                ),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AuxioSpace.xs),
            modifier = Modifier.padding(horizontal = AuxioSpace.sm),
        ) {
            AuxioThemedIcon(
                icon = icon,
                contentDescription = label,
                tint = contentColor,
                modifier =
                    Modifier
                        .size(20.dp)
                        .graphicsLayer {
                            scaleX = selectedScale
                            scaleY = selectedScale
                        },
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
