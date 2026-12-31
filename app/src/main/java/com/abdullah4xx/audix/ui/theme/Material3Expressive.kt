package com.abdullah4xx.audix.ui.theme

import android.os.Build
import android.view.HapticFeedbackConstants
import android.view.View
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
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
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.abdullah4xx.audix.R
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Material 3 Expressive design system for Audix / Auxio.
 *
 * Engineered for calm eye comfort, effortless visual hierarchy, playful-yet-precise spring
 * physics, and distinctive geometric typography — completely independent from Inklet,
 * Liquid Glass, and Blur Theme.
 */

// Calm, eye-comforting Deep Lagoon / Soft Sage tonal fallback palette (used pre-Android 12).
val M3ExpressiveLightColors =
    lightColorScheme(
        primary = Color(0xFF0E6B6D),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFCFF0EE),
        onPrimaryContainer = Color(0xFF043436),
        secondary = Color(0xFF476363),
        onSecondary = Color(0xFFFFFFFF),
        secondaryContainer = Color(0xFFDDEBEA),
        onSecondaryContainer = Color(0xFF152E2E),
        tertiary = Color(0xFF535D88),
        onTertiary = Color(0xFFFFFFFF),
        tertiaryContainer = Color(0xFFE3E7FA),
        onTertiaryContainer = Color(0xFF182047),
        background = Color(0xFFF6F9F8),
        onBackground = Color(0xFF141D1D),
        surface = Color(0xFFF6F9F8),
        onSurface = Color(0xFF141D1D),
        surfaceVariant = Color(0xFFDFE7E5),
        onSurfaceVariant = Color(0xFF43504F),
        outline = Color(0xFF707E7C),
        outlineVariant = Color(0xFFC4D0CE),
        error = Color(0xFFBA1A1A),
        onError = Color(0xFFFFFFFF),
        errorContainer = Color(0xFFFFDAD6),
        onErrorContainer = Color(0xFF410002),
        surfaceContainerLowest = Color(0xFFFFFFFF),
        surfaceContainerLow = Color(0xFFF0F5F4),
        surfaceContainer = Color(0xFFE8EFEE),
        surfaceContainerHigh = Color(0xFFE1E9E8),
        surfaceContainerHighest = Color(0xFFD9E2E1),
    )

val M3ExpressiveDarkColors =
    darkColorScheme(
        primary = Color(0xFF7BDAD8),
        onPrimary = Color(0xFF003738),
        primaryContainer = Color(0xFF0E4F51),
        onPrimaryContainer = Color(0xFFCCF2F0),
        secondary = Color(0xFFB4CCCC),
        onSecondary = Color(0xFF1E3535),
        secondaryContainer = Color(0xFF284141),
        onSecondaryContainer = Color(0xFFD4EAEA),
        tertiary = Color(0xFFBCC5F2),
        onTertiary = Color(0xFF242E57),
        tertiaryContainer = Color(0xFF35406C),
        onTertiaryContainer = Color(0xFFE1E6FF),
        background = Color(0xFF0E1414),
        onBackground = Color(0xFFE2EAE9),
        surface = Color(0xFF0E1414),
        onSurface = Color(0xFFE2EAE9),
        surfaceVariant = Color(0xFF3B4746),
        onSurfaceVariant = Color(0xFFBAC8C6),
        outline = Color(0xFF839290),
        outlineVariant = Color(0xFF33403F),
        error = Color(0xFFFFB4AB),
        onError = Color(0xFF690005),
        errorContainer = Color(0xFF93000A),
        onErrorContainer = Color(0xFFFFDAD6),
        surfaceContainerLowest = Color(0xFF090F0F),
        surfaceContainerLow = Color(0xFF141B1B),
        surfaceContainer = Color(0xFF1A2222),
        surfaceContainerHigh = Color(0xFF222C2C),
        surfaceContainerHighest = Color(0xFF2B3636),
    )

val M3ExpressiveShapes =
    Shapes(
        extraSmall = RoundedCornerShape(8.dp),
        small = RoundedCornerShape(12.dp),
        medium = RoundedCornerShape(18.dp),
        large = RoundedCornerShape(24.dp),
        extraLarge = RoundedCornerShape(32.dp),
    )

// Bundled Space Grotesk gives crisp geometric display/label styling while gracefully falling back for Arabic glyphs.
private val M3DisplayFont = FontFamily(Font(R.font.space_grotesk))

val M3ExpressiveTypography =
    Typography(
        displaySmall =
            TextStyle(
                fontFamily = M3DisplayFont,
                fontWeight = FontWeight.Bold,
                fontSize = 34.sp,
                lineHeight = 40.sp,
                letterSpacing = (-0.5).sp,
            ),
        headlineLarge =
            TextStyle(
                fontFamily = M3DisplayFont,
                fontWeight = FontWeight.Bold,
                fontSize = 30.sp,
                lineHeight = 36.sp,
                letterSpacing = (-0.4).sp,
            ),
        headlineMedium =
            TextStyle(
                fontFamily = M3DisplayFont,
                fontWeight = FontWeight.Bold,
                fontSize = 26.sp,
                lineHeight = 32.sp,
                letterSpacing = (-0.35).sp,
            ),
        headlineSmall =
            TextStyle(
                fontFamily = M3DisplayFont,
                fontWeight = FontWeight.SemiBold,
                fontSize = 22.sp,
                lineHeight = 28.sp,
                letterSpacing = (-0.25).sp,
            ),
        titleLarge =
            TextStyle(
                fontFamily = M3DisplayFont,
                fontWeight = FontWeight.SemiBold,
                fontSize = 20.sp,
                lineHeight = 26.sp,
                letterSpacing = (-0.15).sp,
            ),
        titleMedium =
            TextStyle(
                fontFamily = M3DisplayFont,
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp,
                lineHeight = 22.sp,
                letterSpacing = 0.sp,
            ),
        titleSmall =
            TextStyle(
                fontFamily = M3DisplayFont,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.5.sp,
                lineHeight = 20.sp,
                letterSpacing = 0.05.sp,
            ),
        bodyLarge =
            TextStyle(
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Normal,
                fontSize = 15.5.sp,
                lineHeight = 23.sp,
                letterSpacing = 0.1.sp,
            ),
        bodyMedium =
            TextStyle(
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Normal,
                fontSize = 14.sp,
                lineHeight = 21.sp,
                letterSpacing = 0.15.sp,
            ),
        bodySmall =
            TextStyle(
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Normal,
                fontSize = 12.5.sp,
                lineHeight = 18.sp,
                letterSpacing = 0.2.sp,
            ),
        labelLarge =
            TextStyle(
                fontFamily = M3DisplayFont,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.5.sp,
                lineHeight = 18.sp,
                letterSpacing = 0.1.sp,
            ),
        labelMedium =
            TextStyle(
                fontFamily = M3DisplayFont,
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp,
                lineHeight = 16.sp,
                letterSpacing = 0.2.sp,
                fontFeatureSettings = "tnum",
            ),
        labelSmall =
            TextStyle(
                fontFamily = M3DisplayFont,
                fontWeight = FontWeight.Medium,
                fontSize = 11.sp,
                lineHeight = 15.sp,
                letterSpacing = 0.25.sp,
                fontFeatureSettings = "tnum",
            ),
    )

/**
 * Official Material 3 Expressive motion physics tokens.
 * - Spatial springs allow a gentle, tactile overshoot for shapes, tabs, cards, and buttons.
 * - Effects curves stay smooth and critically damped for opacity & color harmony.
 */
object M3ExpressiveMotion {
    val EmphasizedDecel = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1.0f)
    val EmphasizedAccel = CubicBezierEasing(0.3f, 0.0f, 0.8f, 0.15f)

    fun <T> spatialFast() = spring<T>(dampingRatio = 0.62f, stiffness = 560f)
    fun <T> spatialDefault() = spring<T>(dampingRatio = 0.68f, stiffness = 380f)
    fun <T> spatialSlow() = spring<T>(dampingRatio = 0.78f, stiffness = 220f)
    fun <T> spatialBouncy() = spring<T>(dampingRatio = 0.50f, stiffness = 420f)

    fun <T> effectsFast(durationMs: Int = 180) =
        tween<T>(durationMillis = durationMs, easing = FastOutSlowInEasing)

    fun <T> effectsDefault(durationMs: Int = 280) =
        tween<T>(durationMillis = durationMs, easing = EmphasizedDecel)

    fun <T> colorSpec(durationMs: Int = 260) =
        tween<T>(durationMillis = durationMs, easing = FastOutSlowInEasing)
}

/** Tactile haptic vocabulary for Material 3 Expressive controls. */
object M3Haptics {
    fun tap(view: View) {
        view.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK)
    }

    fun toggle(view: View, checked: Boolean) {
        val code =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && checked) {
                HapticFeedbackConstants.CONFIRM
            } else {
                HapticFeedbackConstants.KEYBOARD_TAP
            }
        view.performHapticFeedback(code)
    }

    fun tick(view: View) {
        view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
    }
}

/**
 * Resolves the active Material 3 ColorScheme:
 * - `"dynamic"`: System Dynamic Color on Android 12+ (Deep Lagoon fallback on older versions).
 * - Preset key or `"custom:#RRGGBB"`: Tonal Material 3 scheme generated from the chosen seed.
 */
@Composable
fun resolveM3ExpressiveColors(
    context: android.content.Context,
    isDark: Boolean,
    accentKey: String = M3AccentPalettes.KEY_DYNAMIC,
) = remember(context, isDark, accentKey) {
    val customSeed = M3AccentPalettes.resolveSeedColor(accentKey)
    when {
        customSeed != null -> M3AccentPalettes.buildColorScheme(customSeed, isDark)
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (isDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        else -> {
            if (isDark) M3ExpressiveDarkColors else M3ExpressiveLightColors
        }
    }
}

/**
 * GPU-only expressive press bounce evaluated purely inside `graphicsLayer`.
 */
fun Modifier.m3ExpressivePressScale(
    interactionSource: InteractionSource,
    pressedScale: Float = 0.95f,
): Modifier = composed {
    val reduceMotion = LocalAppReduceMotion.current
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && !reduceMotion) pressedScale else 1f,
        animationSpec =
            if (reduceMotion) tween(1)
            else M3ExpressiveMotion.spatialBouncy(),
        label = "m3_press_scale",
    )
    this.graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

/**
 * Returns an animated corner radius that morphs dynamically on press or selection
 * (signature Material 3 Expressive shape morphing).
 */
@Composable
fun rememberM3MorphCorner(
    targetDp: Dp,
    label: String = "m3_morph_corner",
): State<Dp> {
    val reduceMotion = LocalAppReduceMotion.current
    return animateDpAsState(
        targetValue = targetDp,
        animationSpec =
            if (reduceMotion) tween(1)
            else M3ExpressiveMotion.spatialFast(),
        label = label,
    )
}

/**
 * Calm, softly breathing tonal mesh backdrop exclusively for Material 3 mode.
 * Ultra-subtle alpha keeps eye fatigue at zero while giving the app serene organic warmth.
 */
@Composable
fun M3ExpressiveBackdrop(
    modifier: Modifier = Modifier,
    accentIntensity: Float = 1f,
) {
    val reduceMotion = LocalAppReduceMotion.current
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val bg = MaterialTheme.colorScheme.background
    val primaryContainer = MaterialTheme.colorScheme.primaryContainer
    val tertiaryContainer = MaterialTheme.colorScheme.tertiaryContainer
    val secondaryContainer = MaterialTheme.colorScheme.secondaryContainer

    val driftPhase =
        if (!reduceMotion) {
            val inf = rememberInfiniteTransition(label = "m3_backdrop_drift")
            inf.animateFloat(
                initialValue = 0f,
                targetValue = (2f * PI).toFloat(),
                animationSpec = infiniteRepeatable(tween(18_000, easing = LinearEasing), RepeatMode.Restart),
                label = "m3_drift_angle",
            )
        } else {
            null
        }

    Box(modifier = modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(color = bg)
            val ph = driftPhase?.value ?: 0.7f
            val w = size.width
            val h = size.height
            val baseAlpha = (if (isDark) 0.22f else 0.34f) * accentIntensity.coerceIn(0f, 1.5f)

            val topX = w * (0.28f + 0.14f * sin(ph))
            val topY = h * (0.12f + 0.06f * cos(ph * 0.8f))
            drawCircle(
                brush =
                    Brush.radialGradient(
                        colors = listOf(primaryContainer.copy(alpha = baseAlpha), Color.Transparent),
                        center = Offset(topX, topY),
                        radius = w * 0.88f,
                    ),
                radius = w * 0.88f,
                center = Offset(topX, topY),
            )

            val midX = w * (0.82f + 0.12f * cos(ph * 1.1f))
            val midY = h * (0.42f + 0.10f * sin(ph * 0.9f))
            drawCircle(
                brush =
                    Brush.radialGradient(
                        colors = listOf(tertiaryContainer.copy(alpha = baseAlpha * 0.72f), Color.Transparent),
                        center = Offset(midX, midY),
                        radius = w * 0.76f,
                    ),
                radius = w * 0.76f,
                center = Offset(midX, midY),
            )

            val botX = w * (0.35f + 0.16f * sin(ph * 0.7f + 1.8f))
            val botY = h * (0.86f + 0.06f * cos(ph))
            drawCircle(
                brush =
                    Brush.radialGradient(
                        colors = listOf(secondaryContainer.copy(alpha = baseAlpha * 0.60f), Color.Transparent),
                        center = Offset(botX, botY),
                        radius = w * 0.80f,
                    ),
                radius = w * 0.80f,
                center = Offset(botX, botY),
            )
        }
        CustomWallpaperBackdrop(
            modifier = Modifier.fillMaxSize(),
            edgeVignetteScale = 0.92f,
        )
    }
}

/**
 * Modern Material 3 Expressive open pill tab strip.
 *
 * Replaces traditional closed segmented boxes with airy, breathing pill chips that morph shape
 * on selection (full capsule → sculpted rounded rectangle), glide an animated indicator dot
 * into view, and softly fade horizontal overflow edges so labels are never harshly clipped.
 */
@Composable
fun <T> M3SegmentedTabBar(
    items: List<T>,
    selectedItem: T,
    labelProvider: @Composable (T) -> String,
    testTagProvider: (T) -> String,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (items.isEmpty()) return
    val view = LocalView.current
    val density = LocalDensity.current
    val reduceMotion = LocalAppReduceMotion.current
    val scrollState = rememberScrollState()
    val primary = MaterialTheme.colorScheme.primary
    val onPrimary = MaterialTheme.colorScheme.onPrimary
    val inactiveBg = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.62f)
    val inactiveFg = MaterialTheme.colorScheme.onSurfaceVariant

    val itemBounds = remember { mutableStateMapOf<Int, Pair<Float, Float>>() }
    val selectedIndex = items.indexOf(selectedItem).coerceAtLeast(0)
    val selectedBounds = itemBounds[selectedIndex]

    LaunchedEffect(selectedIndex, selectedBounds) {
        val bounds = selectedBounds ?: return@LaunchedEffect
        val viewport = scrollState.viewportSize
        if (viewport > 0 && scrollState.maxValue > 0) {
            val targetScroll =
                ((bounds.first + bounds.second * 0.5f) - viewport * 0.5f)
                    .roundToInt()
                    .coerceIn(0, scrollState.maxValue)
            if (reduceMotion) scrollState.scrollTo(targetScroll)
            else scrollState.animateScrollTo(targetScroll, M3ExpressiveMotion.effectsDefault(340))
        }
    }

    val fadeEdgePx = with(density) { 20.dp.toPx() }

    Box(
        modifier =
            modifier
                .fillMaxWidth()
                .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
                .drawWithContent {
                    drawContent()
                    // Soft fade masks on edges strictly when horizontal overflow exists
                    if (scrollState.canScrollBackward) {
                        drawRect(
                            brush =
                                Brush.horizontalGradient(
                                    colors = listOf(Color.Transparent, Color.Black),
                                    startX = 0f,
                                    endX = fadeEdgePx,
                                ),
                            size = Size(fadeEdgePx, size.height),
                            blendMode = BlendMode.DstIn,
                        )
                    }
                    if (scrollState.canScrollForward) {
                        drawRect(
                            brush =
                                Brush.horizontalGradient(
                                    colors = listOf(Color.Black, Color.Transparent),
                                    startX = size.width - fadeEdgePx,
                                    endX = size.width,
                                ),
                            topLeft = Offset(size.width - fadeEdgePx, 0f),
                            size = Size(fadeEdgePx, size.height),
                            blendMode = BlendMode.DstIn,
                        )
                    }
                },
    ) {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .horizontalScroll(scrollState)
                    .padding(horizontal = AuxioSpace.md, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items.forEachIndexed { index, item ->
                val isSelected = item == selectedItem
                val interactionSource = remember { MutableInteractionSource() }
                val pressed by interactionSource.collectIsPressedAsState()
                val itemScale by animateFloatAsState(
                    targetValue = if (pressed && !reduceMotion) 0.92f else 1f,
                    animationSpec = if (reduceMotion) tween(1) else M3ExpressiveMotion.spatialBouncy(),
                    label = "m3_chip_press_$index",
                )
                val cornerRadius by animateDpAsState(
                    targetValue = if (pressed) 12.dp else if (isSelected) 15.dp else 22.dp,
                    animationSpec = if (reduceMotion) tween(1) else M3ExpressiveMotion.spatialFast(),
                    label = "m3_chip_corner_$index",
                )
                val chipBg by animateColorAsState(
                    targetValue = if (isSelected) primary else inactiveBg,
                    animationSpec = if (reduceMotion) tween(1) else M3ExpressiveMotion.colorSpec(240),
                    label = "m3_chip_bg_$index",
                )
                val chipFg by animateColorAsState(
                    targetValue = if (isSelected) onPrimary else inactiveFg,
                    animationSpec = if (reduceMotion) tween(1) else M3ExpressiveMotion.colorSpec(220),
                    label = "m3_chip_fg_$index",
                )
                val chipShape = RoundedCornerShape(cornerRadius)

                Box(
                    modifier =
                        Modifier
                            .onGloballyPositioned { coords ->
                                itemBounds[index] =
                                    coords.positionInParent().x to coords.size.width.toFloat()
                            }
                            .heightIn(min = 48.dp)
                            .graphicsLayer {
                                scaleX = itemScale
                                scaleY = itemScale
                            }
                            .clickable(
                                interactionSource = interactionSource,
                                indication = null,
                                role = Role.Tab,
                                onClick = {
                                    M3Haptics.tap(view)
                                    onSelect(item)
                                },
                            )
                            .semantics {
                                this.selected = isSelected
                                role = Role.Tab
                            }
                            .testTag(testTagProvider(item)),
                    contentAlignment = Alignment.Center,
                ) {
                    Row(
                        modifier =
                            Modifier
                                .height(40.dp)
                                .clip(chipShape)
                                .background(chipBg)
                                .padding(horizontal = if (isSelected) 16.dp else 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        AnimatedVisibility(
                            visible = isSelected,
                            enter =
                                if (reduceMotion) fadeIn(tween(1))
                                else fadeIn(tween(180)) + scaleIn(initialScale = 0.2f),
                            exit =
                                if (reduceMotion) fadeOut(tween(1))
                                else fadeOut(tween(120)) + scaleOut(targetScale = 0.2f),
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier =
                                        Modifier
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(onPrimary),
                                )
                                Spacer(modifier = Modifier.width(7.dp))
                            }
                        }
                        Text(
                            text = labelProvider(item),
                            style =
                                MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    letterSpacing = if (isSelected) 0.1.sp else 0.sp,
                                ),
                            color = chipFg,
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                }
            }
        }
    }
}

/**
 * Material 3 Expressive wavy playback scrubber.
 * - Active left section dances softly as a smooth sinusoidal wave while playing (flattens calmly on pause).
 * - Unplayed right section is a clean rounded track pill with a subtle end stop dot.
 * - Scrubbing blooms the vertical pill thumb and reveals a floating timestamp badge above your finger!
 */
@Composable
fun M3ExpressiveWaveScrubber(
    progress: Float,
    isPlaying: Boolean,
    positionText: String,
    durationText: String,
    onSeek: (Float) -> Unit,
    onSeekFinished: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val view = LocalView.current
    val reduceMotion = LocalAppReduceMotion.current
    val active = isPlaying && !reduceMotion
    val primary = MaterialTheme.colorScheme.primary
    val trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
    val onSurfaceVariant = MaterialTheme.colorScheme.onSurfaceVariant
    val badgeBg = MaterialTheme.colorScheme.primaryContainer
    val badgeFg = MaterialTheme.colorScheme.onPrimaryContainer

    val phaseState =
        if (active) {
            val inf = rememberInfiniteTransition(label = "m3_wave_scrubber")
            inf.animateFloat(
                initialValue = 0f,
                targetValue = (2f * PI).toFloat(),
                animationSpec = infiniteRepeatable(tween(2200, easing = LinearEasing), RepeatMode.Restart),
                label = "m3_wave_phase",
            )
        } else {
            null
        }

    var isDragging by remember { mutableStateOf(false) }
    var lastHapticBucket by remember { mutableStateOf(-1) }
    val waveAmp by animateFloatAsState(
        targetValue = if (active) 1f else 0f,
        animationSpec = if (reduceMotion) tween(1) else M3ExpressiveMotion.spatialSlow(),
        label = "m3_wave_amp",
    )
    val thumbScale by animateFloatAsState(
        targetValue = if (isDragging && !reduceMotion) 1.25f else 1f,
        animationSpec = if (reduceMotion) tween(1) else M3ExpressiveMotion.spatialBouncy(),
        label = "m3_thumb_scale",
    )

    val currentProgress by rememberUpdatedState(progress.coerceIn(0f, 1f))
    val currentOnSeek by rememberUpdatedState(onSeek)
    val currentOnSeekFinished by rememberUpdatedState(onSeekFinished)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        BoxWithConstraints(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .pointerInput(Unit) {
                        detectTapGestures { offset ->
                            M3Haptics.tap(view)
                            val frac = (offset.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                            currentOnSeek(frac)
                            currentOnSeekFinished()
                        }
                    }
                    .pointerInput(Unit) {
                        detectHorizontalDragGestures(
                            onDragStart = { offset ->
                                isDragging = true
                                M3Haptics.tap(view)
                                val frac = (offset.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                                lastHapticBucket = (frac * 20f).toInt()
                                currentOnSeek(frac)
                            },
                            onHorizontalDrag = { change, _ ->
                                change.consume()
                                val frac = (change.position.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                                val bucket = (frac * 20f).toInt()
                                if (bucket != lastHapticBucket) {
                                    lastHapticBucket = bucket
                                    M3Haptics.tick(view)
                                }
                                currentOnSeek(frac)
                            },
                            onDragEnd = {
                                isDragging = false
                                lastHapticBucket = -1
                                currentOnSeekFinished()
                            },
                            onDragCancel = {
                                isDragging = false
                                lastHapticBucket = -1
                                currentOnSeekFinished()
                            },
                        )
                    },
            contentAlignment = Alignment.Center,
        ) {
            val containerWidth = maxWidth
            Canvas(modifier = Modifier.fillMaxSize()) {
                val pad = 10.dp.toPx()
                val usableW = (size.width - pad * 2f).coerceAtLeast(1f)
                val cy = size.height / 2f
                val frac = currentProgress
                val thumbX = pad + usableW * frac
                val gap = 7.dp.toPx()
                val phase = phaseState?.value ?: 0f

                // Unplayed right capsule track
                val trackStart = (thumbX + gap).coerceAtMost(size.width - pad)
                if (trackStart < size.width - pad) {
                    drawLine(
                        color = trackColor,
                        start = Offset(trackStart, cy),
                        end = Offset(size.width - pad, cy),
                        strokeWidth = 6.dp.toPx(),
                        cap = StrokeCap.Round,
                    )
                    // Expressive M3 end stop dot
                    drawCircle(
                        color = primary.copy(alpha = 0.72f),
                        radius = 2.4.dp.toPx(),
                        center = Offset(size.width - pad, cy),
                    )
                }

                // Active left wavy M3 Expressive progress path
                val waveEnd = (thumbX - gap).coerceAtLeast(pad)
                if (waveEnd > pad + 1f) {
                    val path = Path()
                    val amplitude = 4.dp.toPx() * waveAmp
                    val step = 2.5.dp.toPx()
                    val waveFreq = 0.16f
                    path.moveTo(pad, cy + sin(-phase) * amplitude)
                    var x = pad + step
                    while (x < waveEnd) {
                        val fadeIn = ((x - pad) / 14.dp.toPx()).coerceIn(0f, 1f)
                        val fadeOut = ((waveEnd - x) / 14.dp.toPx()).coerceIn(0f, 1f)
                        val y = cy + sin((x - pad) * waveFreq - phase * 1.4f) * amplitude * minOf(fadeIn, fadeOut)
                        path.lineTo(x, y)
                        x += step
                    }
                    path.lineTo(waveEnd, cy)
                    drawPath(
                        path = path,
                        color = primary,
                        style = Stroke(width = 4.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
                    )
                }

                // Expressive vertical pill scrubber thumb
                val pillW = (5.dp * thumbScale).toPx()
                val pillH = (28.dp * thumbScale).toPx()
                drawRoundRect(
                    color = primary,
                    topLeft = Offset(thumbX - pillW / 2f, cy - pillH / 2f),
                    size = Size(pillW, pillH),
                    cornerRadius = CornerRadius(pillW / 2f, pillW / 2f),
                )
            }

            // Floating timestamp badge above finger while dragging
            androidx.compose.animation.AnimatedVisibility(
                visible = isDragging,
                enter = fadeIn(M3ExpressiveMotion.effectsFast(120)) + scaleIn(M3ExpressiveMotion.spatialBouncy(), initialScale = 0.7f),
                exit = fadeOut(M3ExpressiveMotion.effectsFast(120)) + scaleOut(M3ExpressiveMotion.effectsFast(120), targetScale = 0.7f),
                modifier =
                    Modifier
                        .align(Alignment.TopStart)
                        .offset(
                            x = ((containerWidth - 58.dp) * currentProgress).coerceIn(0.dp, (containerWidth - 58.dp).coerceAtLeast(0.dp)),
                            y = (-26).dp,
                        ),
            ) {
                Surface(
                    shape = CircleShape,
                    color = badgeBg,
                    contentColor = badgeFg,
                    tonalElevation = 4.dp,
                ) {
                    Text(
                        text = positionText,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = positionText,
                style = MaterialTheme.typography.labelMedium,
                color = if (isDragging) primary else onSurfaceVariant,
            )
            Text(
                text = durationText,
                style = MaterialTheme.typography.labelMedium,
                color = onSurfaceVariant,
            )
        }
    }
}

/**
 * Animated scalloped flower/clover halo rotating softly behind the M3 Expressive Now Playing art
 * and Launch Intro emblem. Smooth, geometric, unmistakably Material 3 Expressive!
 */
@Composable
fun M3ScallopedAura(
    isPlaying: Boolean,
    color: Color,
    modifier: Modifier = Modifier,
    lobes: Int = 10,
    strokeOnly: Boolean = false,
) {
    val reduceMotion = LocalAppReduceMotion.current
    val active = isPlaying && !reduceMotion

    val rotationState =
        if (active) {
            val inf = rememberInfiniteTransition(label = "m3_scallop_spin")
            inf.animateFloat(
                initialValue = 0f,
                targetValue = 360f,
                animationSpec = infiniteRepeatable(tween(24_000, easing = LinearEasing), RepeatMode.Restart),
                label = "m3_scallop_deg",
            )
        } else {
            null
        }
    val breathState =
        if (active) {
            val inf = rememberInfiniteTransition(label = "m3_scallop_breath")
            inf.animateFloat(
                initialValue = 0f,
                targetValue = (2f * PI).toFloat(),
                animationSpec = infiniteRepeatable(tween(4200, easing = LinearEasing), RepeatMode.Restart),
                label = "m3_scallop_pulse",
            )
        } else {
            null
        }

    val morphAmp by animateFloatAsState(
        targetValue = if (isPlaying) 1f else 0.35f,
        animationSpec = if (reduceMotion) tween(1) else M3ExpressiveMotion.spatialSlow(),
        label = "m3_scallop_amp",
    )

    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val baseR = minOf(size.width, size.height) * 0.44f
        val rotRad = (rotationState?.value ?: 0f) * PI / 180.0
        val pulse = breathState?.value ?: 0f
        val breatheScale = 1f + sin(pulse) * 0.028f * morphAmp
        val lobeDepth = baseR * 0.085f * morphAmp

        val path = Path()
        val steps = 120
        for (i in 0..steps) {
            val theta = (i.toFloat() / steps) * 2.0 * PI
            val r = (baseR + cos(theta * lobes) * lobeDepth) * breatheScale
            val x = cx + (cos(theta + rotRad) * r).toFloat()
            val y = cy + (sin(theta + rotRad) * r).toFloat()
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()

        if (strokeOnly) {
            drawPath(
                path = path,
                color = color,
                style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
            )
        } else {
            drawPath(path = path, color = color)
        }
    }
}

/**
 * Playful M3 Expressive pill-progress bar with rounded track, stop dot, and animated fill.
 */
@Composable
fun M3ExpressiveMiniWaveBar(
    progress: () -> Float,
    isPlaying: Boolean,
    color: Color,
    trackColor: Color,
    modifier: Modifier = Modifier,
) {
    val reduceMotion = LocalAppReduceMotion.current
    val active = isPlaying && !reduceMotion
    val phaseState =
        if (active) {
            val inf = rememberInfiniteTransition(label = "m3_mini_wave")
            inf.animateFloat(
                initialValue = 0f,
                targetValue = (2f * PI).toFloat(),
                animationSpec = infiniteRepeatable(tween(1800, easing = LinearEasing), RepeatMode.Restart),
                label = "m3_mini_wave_phase",
            )
        } else {
            null
        }
    val amp by animateFloatAsState(
        targetValue = if (active) 1f else 0f,
        animationSpec = if (reduceMotion) tween(1) else M3ExpressiveMotion.spatialSlow(),
        label = "m3_mini_wave_amp",
    )

    Canvas(modifier = modifier.fillMaxWidth().height(10.dp)) {
        val cy = size.height / 2f
        val p = progress().coerceIn(0f, 1f)
        val endX = (size.width * p).coerceIn(0f, size.width)
        val ph = phaseState?.value ?: 0f

        drawLine(
            color = trackColor.copy(alpha = 0.55f),
            start = Offset((endX + 4.dp.toPx()).coerceAtMost(size.width), cy),
            end = Offset(size.width, cy),
            strokeWidth = 3.dp.toPx(),
            cap = StrokeCap.Round,
        )

        if (endX > 2f) {
            val path = Path()
            val maxAmp = 2.4.dp.toPx() * amp
            val step = 2.5.dp.toPx()
            path.moveTo(0f, cy + sin(-ph) * maxAmp)
            var x = step
            while (x < endX) {
                val taper = ((endX - x) / 10.dp.toPx()).coerceIn(0f, 1f)
                path.lineTo(x, cy + sin(x * 0.16f - ph * 1.5f) * maxAmp * taper)
                x += step
            }
            path.lineTo(endX, cy)
            drawPath(
                path = path,
                color = color,
                style = Stroke(width = 3.2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
            )
            drawCircle(
                color = color,
                radius = 3.2.dp.toPx(),
                center = Offset(endX, cy),
            )
        }
    }
}

/**
 * Animated song title/subtitle switcher used inside M3 Mini Player & Now Playing.
 */
@Composable
fun M3TrackTextTransition(
    trackKey: Long,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val reduceMotion = LocalAppReduceMotion.current
    AnimatedContent(
        targetState = trackKey,
        transitionSpec = {
            if (reduceMotion) {
                fadeIn(tween(1)) togetherWith fadeOut(tween(1))
            } else {
                (fadeIn(M3ExpressiveMotion.effectsDefault(260)) +
                    slideInVertically(M3ExpressiveMotion.spatialFast()) { (it * 0.35f).roundToInt() }) togetherWith
                    (fadeOut(M3ExpressiveMotion.effectsFast(160)) +
                        slideOutVertically(M3ExpressiveMotion.effectsFast(160)) { -(it * 0.25f).roundToInt() })
            }
        },
        modifier = modifier,
        label = "m3_track_text",
    ) {
        content()
    }
}

/**
 * Expressive M3 animated checkmark/toggle badge container for compact indicators.
 */
@Composable
fun M3ExpressiveToggleIconSwap(
    checked: Boolean,
    checkedContent: @Composable () -> Unit,
    uncheckedContent: @Composable () -> Unit,
) {
    val reduceMotion = LocalAppReduceMotion.current
    AnimatedContent(
        targetState = checked,
        transitionSpec = {
            if (reduceMotion) {
                fadeIn(tween(1)) togetherWith fadeOut(tween(1))
            } else {
                (fadeIn(M3ExpressiveMotion.effectsFast(180)) +
                    scaleIn(M3ExpressiveMotion.spatialBouncy(), initialScale = 0.6f)) togetherWith
                    (fadeOut(M3ExpressiveMotion.effectsFast(120)) +
                        scaleOut(M3ExpressiveMotion.effectsFast(120), targetScale = 0.6f))
            }
        },
        label = "m3_icon_swap",
    ) { isChecked ->
        if (isChecked) checkedContent() else uncheckedContent()
    }
}

/**
 * Subtle tonal pill counter badge with animated value change.
 */
@Composable
fun M3CountPill(
    text: String,
    modifier: Modifier = Modifier,
    emphasized: Boolean = false,
) {
    Surface(
        modifier = modifier,
        shape = CircleShape,
        color =
            if (emphasized) MaterialTheme.colorScheme.primaryContainer
            else MaterialTheme.colorScheme.surfaceContainerHighest,
        contentColor =
            if (emphasized) MaterialTheme.colorScheme.onPrimaryContainer
            else MaterialTheme.colorScheme.onSurfaceVariant,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        )
    }
}
