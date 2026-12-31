package com.abdullah4xx.audix.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.abdullah4xx.audix.R
import com.abdullah4xx.audix.ui.theme.AppVisualStyle
import com.abdullah4xx.audix.ui.theme.AuxioIcon
import com.abdullah4xx.audix.ui.theme.AuxioThemedIcon
import com.abdullah4xx.audix.ui.theme.LiquidGlassPreset
import com.abdullah4xx.audix.ui.theme.LocalAppReduceMotion
import com.abdullah4xx.audix.ui.theme.LocalLiquidDarkProgress
import com.abdullah4xx.audix.ui.theme.LocalM3AccentKey
import com.abdullah4xx.audix.ui.theme.LocalOverlayLiquidState
import com.abdullah4xx.audix.ui.theme.M3AccentPalettes
import com.abdullah4xx.audix.ui.theme.adaptiveSurface
import com.abdullah4xx.audix.ui.theme.liquidGlass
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
 * Used both as the active Palette anchor button and the 2 fanned circular orbs.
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
    val m3AccentKey = LocalM3AccentKey.current
    val m3Seed = remember(m3AccentKey) { M3AccentPalettes.resolveSeedColor(m3AccentKey) }
    val m3Scheme = remember(m3Seed, isDark) { m3Seed?.let { M3AccentPalettes.buildColorScheme(it, isDark) } }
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
                    val outerBg = m3Scheme?.primaryContainer ?: if (isDark) Color(0xFF1D2438) else Color(0xFFE6ECFF)
                    val toneStrong = m3Scheme?.primary ?: if (isDark) Color(0xFF8AA4FF) else Color(0xFF3E5CE6)
                    val toneMid = m3Scheme?.secondary ?: if (isDark) Color(0xFFBBC6F5) else Color(0xFF6B7FD7)
                    val toneSoft = m3Scheme?.tertiary ?: if (isDark) Color(0xFFE6B8D6) else Color(0xFFB56B9A)
                    val ringTint = toneStrong.copy(alpha = if (isDark) 0.36f else 0.24f)

                    // Crisp circular tonal disc matching Material You palette geometry
                    drawCircle(color = outerBg, radius = r, center = Offset(cx, cy))
                    drawCircle(
                        color = ringTint,
                        radius = r - 0.6.dp.toPx() * strokeScale,
                        center = Offset(cx, cy),
                        style = Stroke(width = 1.dp.toPx() * strokeScale),
                    )

                    // Balanced 2×2 Material You geometric tiles (rounded square + circle + circle + pill)
                    val cell = r * 0.42f
                    val gap = r * 0.11f
                    val left = cx - gap / 2f - cell
                    val right = cx + gap / 2f
                    val top = cy - gap / 2f - cell
                    val bottom = cy + gap / 2f
                    val corner = androidx.compose.ui.geometry.CornerRadius(cell * 0.34f, cell * 0.34f)

                    // Top-left: primary rounded square
                    drawRoundRect(
                        color = toneStrong,
                        topLeft = Offset(left, top),
                        size = Size(cell, cell),
                        cornerRadius = corner,
                    )
                    // Top-right: secondary circle
                    drawCircle(
                        color = toneMid.copy(alpha = 0.88f),
                        radius = cell * 0.50f,
                        center = Offset(right + cell / 2f, top + cell / 2f),
                    )
                    // Bottom-left: tertiary circle
                    drawCircle(
                        color = toneSoft.copy(alpha = 0.86f),
                        radius = cell * 0.50f,
                        center = Offset(left + cell / 2f, bottom + cell / 2f),
                    )
                    // Bottom-right: primary soft rounded square
                    drawRoundRect(
                        color = toneStrong.copy(alpha = 0.58f),
                        topLeft = Offset(right, bottom),
                        size = Size(cell, cell),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(cell * 0.46f, cell * 0.46f),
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
                    // Rich optical sapphire-to-cyan glass sphere so it reads unmistakably on both dark & light themes
                    val depthFill =
                        Brush.linearGradient(
                            colors =
                                if (isDark) {
                                    listOf(
                                        Color(0xFF0E2942),
                                        Color(0xFF144D73),
                                        Color(0xFF288CC2),
                                    )
                                } else {
                                    listOf(
                                        Color(0xFFD6EEFF),
                                        Color(0xFF8FD3FA),
                                        Color(0xFF4CAEF0),
                                    )
                                },
                            start = Offset(cx - r, cy - r),
                            end = Offset(cx + r, cy + r),
                        )
                    drawCircle(brush = depthFill, radius = r, center = Offset(cx, cy))

                    // Soft internal refracted cyan-white core glow near the lower-right
                    drawCircle(
                        brush =
                            Brush.radialGradient(
                                colors =
                                    listOf(
                                        Color(0xFFE0F2FE).copy(alpha = if (isDark) 0.52f else 0.72f),
                                        Color(0xFF38BDF8).copy(alpha = if (isDark) 0.24f else 0.28f),
                                        Color.Transparent,
                                    ),
                                center = Offset(cx + r * 0.26f, cy + r * 0.30f),
                                radius = r * 0.78f,
                            ),
                        radius = r * 0.85f,
                        center = Offset(cx + r * 0.20f, cy + r * 0.24f),
                    )

                    // Crisp floating frosted droplet meniscus inside the glass lens
                    val lensW = r * 1.12f
                    val lensH = r * 0.56f
                    drawRoundRect(
                        brush =
                            Brush.verticalGradient(
                                colors =
                                    listOf(
                                        Color.White.copy(alpha = if (isDark) 0.44f else 0.68f),
                                        Color.White.copy(alpha = if (isDark) 0.12f else 0.22f),
                                    ),
                                startY = cy - lensH / 2f,
                                endY = cy + lensH / 2f,
                            ),
                        topLeft = Offset(cx - lensW / 2f, cy - lensH / 2f),
                        size = Size(lensW, lensH),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(lensH / 2f, lensH / 2f),
                    )
                    drawRoundRect(
                        color = Color.White.copy(alpha = if (isDark) 0.52f else 0.78f),
                        topLeft = Offset(cx - lensW / 2f, cy - lensH / 2f),
                        size = Size(lensW, lensH),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(lensH / 2f, lensH / 2f),
                        style = Stroke(width = 0.9.dp.toPx() * strokeScale),
                    )

                    // Crisp upper-left curved glossy highlight arc
                    drawArc(
                        color = Color.White.copy(alpha = if (isDark) 0.92f else 0.98f),
                        startAngle = 202f,
                        sweepAngle = 64f,
                        useCenter = false,
                        topLeft = Offset(cx - r * 0.76f, cy - r * 0.76f),
                        size = Size(r * 1.52f, r * 1.52f),
                        style = Stroke(width = 1.9.dp.toPx() * strokeScale, cap = StrokeCap.Round),
                    )

                    // Small specular glint dot
                    drawCircle(
                        color = Color.White.copy(alpha = 0.95f),
                        radius = r * 0.085f,
                        center = Offset(cx - r * 0.50f, cy - r * 0.04f),
                    )

                    // Sharp diagonal Fresnel outer glass rim
                    drawCircle(
                        brush =
                            Brush.linearGradient(
                                colors =
                                    listOf(
                                        Color.White.copy(alpha = if (isDark) 0.85f else 0.96f),
                                        Color(0xFF7DD3FC).copy(alpha = if (isDark) 0.55f else 0.78f),
                                        Color.White.copy(alpha = if (isDark) 0.48f else 0.72f),
                                    ),
                                start = Offset(cx - r, cy - r),
                                end = Offset(cx + r, cy + r),
                            ),
                        radius = r - 0.6.dp.toPx() * strokeScale,
                        center = Offset(cx, cy),
                        style = Stroke(width = 1.3.dp.toPx() * strokeScale),
                    )
                }
            }
        }
    }
}

/**
 * Clean, minimal, straight 56.dp capsule theme switcher matching the exact geometry,
 * corner radius, and right-edge alignment of the main corner FAB.
 *
 * The Tune button sits on the rightmost slot directly above the Settings Gear and FAB
 * centerline (in both LTR and RTL), while the 3 theme orbs sit symmetrically to its left.
 */
@Composable
internal fun ThemeDockSwitcherBar(
    visible: Boolean,
    activeStyle: AppVisualStyle,
    isDark: Boolean,
    reduceMotion: Boolean,
    onSelectStyle: (AppVisualStyle) -> Unit,
    onOpenAppearance: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val reveal = remember { Animatable(0f) }
    LaunchedEffect(visible) {
        if (reduceMotion) {
            reveal.snapTo(if (visible) 1f else 0f)
        } else if (visible) {
            reveal.animateTo(
                targetValue = 1f,
                animationSpec = spring(dampingRatio = 0.78f, stiffness = 420f),
            )
        } else {
            reveal.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = 140, easing = CubicBezierEasing(0.4f, 0f, 1f, 1f)),
            )
        }
    }
    if (!visible && reveal.value <= 0.01f) return

    val p = reveal.value.coerceIn(0f, 1f)
    val overlayLiquidState = LocalOverlayLiquidState.current
    val liquidDark = LocalLiquidDarkProgress.current.coerceIn(0f, 1f)
    val outlineColor = MaterialTheme.colorScheme.outlineVariant
    val inkOutline = MaterialTheme.colorScheme.outline
    val primaryColor = MaterialTheme.colorScheme.primary
    val primaryContainer = MaterialTheme.colorScheme.primaryContainer
    val onSurface = MaterialTheme.colorScheme.onSurface
    val surfaceColor = MaterialTheme.colorScheme.surface
    val surfaceContainerHigh = MaterialTheme.colorScheme.surfaceContainerHigh
    val density = LocalDensity.current
    val slidePx = with(density) { 10.dp.toPx() }
    val themes = remember {
        listOf(
            AppVisualStyle.MATERIAL3,
            AppVisualStyle.LIQUID_GLASS,
            AppVisualStyle.INKLET,
        )
    }

    val motionModifier =
        modifier.graphicsLayer {
            alpha = p
            scaleX = 0.90f + 0.10f * p
            scaleY = 0.90f + 0.10f * p
            translationY = (1f - p) * slidePx
            transformOrigin = TransformOrigin(1f, 0.5f)
        }

    val barContent: @Composable () -> Unit = {
        // Keep LTR inside the capsule so the Tune button always stays aligned vertically above
        // the right-anchored Settings gear and FAB centerline in both English and Arabic.
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Row(
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                themes.forEach { orbStyle ->
                    val isSelected = orbStyle == activeStyle
                    val label = stringResource(orbStyle.labelResId())
                    val itemScale by animateFloatAsState(
                        targetValue = if (isSelected) 1f else 0.88f,
                        animationSpec =
                            if (reduceMotion) tween(1)
                            else spring(dampingRatio = 0.72f, stiffness = 420f),
                        label = "theme_bar_scale_${orbStyle.name}",
                    )
                    val highlightAlpha by animateFloatAsState(
                        targetValue = if (isSelected) 1f else 0f,
                        animationSpec = if (reduceMotion) tween(1) else tween(180, easing = FastOutSlowInEasing),
                        label = "theme_bar_hl_${orbStyle.name}",
                    )
                    val highlightColor =
                        when (activeStyle) {
                            AppVisualStyle.MATERIAL3 -> primaryContainer.copy(alpha = 0.95f * highlightAlpha)
                            AppVisualStyle.LIQUID_GLASS -> primaryColor.copy(alpha = 0.18f * highlightAlpha)
                            AppVisualStyle.INKLET -> primaryColor.copy(alpha = 0.16f * highlightAlpha)
                        }

                    Box(
                        modifier =
                            Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .clickable(
                                    role = Role.Button,
                                    onClick = { onSelectStyle(orbStyle) },
                                )
                                .semantics {
                                    contentDescription = label
                                    selected = isSelected
                                }
                                .testTag("dock_theme_${orbStyle.name.lowercase()}"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(
                            modifier =
                                Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(highlightColor),
                            contentAlignment = Alignment.Center,
                        ) {
                            ThemeOrbAvatar(
                                orbStyle = orbStyle,
                                isDark = isDark,
                                isCurrent = isSelected,
                                showSettingsHint = false,
                                sizeDp = 30.dp,
                                modifier =
                                    Modifier.graphicsLayer {
                                        scaleX = itemScale
                                        scaleY = itemScale
                                        alpha = if (isSelected) 1f else 0.80f
                                    },
                            )
                        }
                    }
                }

                // Subtle vertical hairline separating the 3 theme orbs from the Appearance shortcut
                Box(
                    modifier =
                        Modifier
                            .padding(horizontal = 3.dp)
                            .size(width = 1.dp, height = 22.dp)
                            .background(outlineColor.copy(alpha = 0.45f)),
                )

                // Appearance settings shortcut aligned directly above the Settings gear & FAB
                val appearanceLabel = stringResource(R.string.set_ui)
                Box(
                    modifier =
                        Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .clickable(
                                role = Role.Button,
                                onClick = onOpenAppearance,
                            )
                            .semantics {
                                contentDescription = appearanceLabel
                            }
                            .testTag("dock_theme_active_pill"),
                    contentAlignment = Alignment.Center,
                ) {
                    AuxioThemedIcon(
                        icon = AuxioIcon.Tune,
                        contentDescription = null,
                        tint = onSurface,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }
    }

    when (activeStyle) {
        AppVisualStyle.LIQUID_GLASS -> {
            val glassTint =
                lerp(
                    Color(0x28F7FAFC),
                    Color(0x36141822),
                    liquidDark,
                )
            Box(
                modifier =
                    motionModifier.liquidGlass(
                        shape = CircleShape,
                        preset = LiquidGlassPreset.BAR,
                        tintOverride = glassTint,
                        stateOverride = overlayLiquidState,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                barContent()
            }
        }

        AppVisualStyle.INKLET -> {
            Box(
                modifier =
                    motionModifier
                        .adaptiveSurface(
                            containerColor = surfaceColor,
                            ink = inkOutline,
                            cornerRadius = 28.dp,
                            seed = 8301,
                        ),
                contentAlignment = Alignment.Center,
            ) {
                barContent()
            }
        }

        AppVisualStyle.MATERIAL3 -> {
            Surface(
                shape = CircleShape,
                color = surfaceContainerHigh,
                contentColor = onSurface,
                tonalElevation = 3.dp,
                shadowElevation = 6.dp,
                border =
                    BorderStroke(
                        width = 1.dp,
                        color = outlineColor.copy(alpha = 0.55f),
                    ),
                modifier = motionModifier,
            ) {
                barContent()
            }
        }
    }
}

