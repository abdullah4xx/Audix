package com.abdullah4xx.audix.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.util.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import dev.ggoggam.inklet.material3.InkletVariant
import com.kyant.backdrop.backdrops.LayerBackdrop
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.colorControls
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import com.kyant.backdrop.highlight.Highlight
import com.kyant.backdrop.highlight.HighlightStyle
import com.kyant.backdrop.shadow.InnerShadow
import com.kyant.backdrop.shadow.Shadow
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.IntOffset
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Dedicated reusable optical components exclusively for [AppVisualStyle.LIQUID_GLASS].
 * Built directly on pure Compose layout primitives without Material 3 Surface wrappers
 * so zero rectangular outlines or M3 background boxes appear behind glass shapes.
 */

@Composable
fun LiquidGlassButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    variant: InkletVariant = InkletVariant.Solid,
    cornerRadius: Dp = 22.dp,
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
    content: @Composable RowScope.() -> Unit,
) {
    val view = LocalView.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressProgress = rememberLiquidPressProgress(interactionSource)
    var focalPoint by remember { mutableStateOf(Offset(0.5f, 0.5f)) }
    val btnShape = remember(cornerRadius) { RoundedCornerShape(cornerRadius.coerceAtLeast(24.dp)) }
    val d = LocalLiquidDarkProgress.current.coerceIn(0f, 1f)
    val isDark = d >= 0.5f
    val isSolid = variant == InkletVariant.Solid
    val glassTint =
        if (isSolid) {
            if (isDark) Color(0x1EE8F0FF)
            else Color(0x66FFFFFF)
        } else {
            if (isDark) Color(0x0DFFFFFF)
            else Color(0x2EFFFFFF)
        }
    val contentCol =
        if (isDark) Color.White
        else Color(0xFF0E1118)
    val borderBrush =
        if (isSolid) {
            Brush.verticalGradient(
                listOf(
                    Color.White.copy(alpha = if (isDark) 0.58f else 0.96f),
                    Color.White.copy(alpha = if (isDark) 0.14f else 0.34f),
                ),
            )
        } else {
            Brush.verticalGradient(
                listOf(
                    Color.White.copy(alpha = if (isDark) 0.32f else 0.80f),
                    Color.White.copy(alpha = if (isDark) 0.08f else 0.22f),
                ),
            )
        }

    Box(
        modifier =
            modifier
                .defaultMinSize(minWidth = 64.dp, minHeight = 48.dp)
                .alpha(if (enabled) 1f else 0.45f)
                .liquidTouchPointTracker { focalPoint = it }
                .liquidSquish(
                    pressProgress = { pressProgress.value },
                    amplitude = 0.06f,
                    tiltFocal = { focalPoint },
                    tiltDegrees = 3.2f,
                )
                .liquidGlass(
                    shape = btnShape,
                    preset = LiquidGlassPreset.DROPLENS,
                    tintOverride = glassTint,
                    frostOverride = 0.dp,
                    pressProgress = { pressProgress.value },
                    focalPoint = { focalPoint },
                )
                .border(if (isSolid) 1.dp else 0.75.dp, borderBrush, btnShape)
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    enabled = enabled,
                    role = Role.Button,
                    onClick = {
                        LiquidGlassHaptics.tap(view)
                        onClick()
                    },
                ),
        contentAlignment = Alignment.Center,
    ) {
        CompositionLocalProvider(LocalContentColor provides contentCol) {
            ProvideTextStyle(value = MaterialTheme.typography.labelLarge) {
                Row(
                    modifier = Modifier.padding(contentPadding),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                    content = content,
                )
            }
        }
    }
}

@Composable
fun LiquidGlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 22.dp,
    preset: LiquidGlassPreset = LiquidGlassPreset.CARD,
    onClick: (() -> Unit)? = null,
    enabled: Boolean = true,
    content: @Composable ColumnScope.() -> Unit,
) {
    val view = LocalView.current
    val shape = RoundedCornerShape(cornerRadius.coerceAtLeast(18.dp))
    val interactionSource = remember { MutableInteractionSource() }
    val pressProgress = if (onClick != null) rememberLiquidPressProgress(interactionSource) else null
    var focalPoint by remember { mutableStateOf(Offset(0.5f, 0.5f)) }

    Column(
        modifier =
            modifier
                .then(
                    if (pressProgress != null) {
                        Modifier
                            .liquidTouchPointTracker { focalPoint = it }
                            .liquidSquish(
                                pressProgress = { pressProgress.value },
                                amplitude = 0.022f,
                                tiltFocal = { focalPoint },
                                tiltDegrees = 1.8f,
                            )
                    } else {
                        Modifier
                    },
                )
                .liquidGlass(
                    shape = shape,
                    preset = preset,
                    pressProgress = pressProgress?.let { state -> { state.value } },
                    focalPoint = if (pressProgress != null) { { focalPoint } } else null,
                )
                .then(
                    if (onClick != null) {
                        Modifier.clickable(
                            interactionSource = interactionSource,
                            indication = null,
                            enabled = enabled,
                            role = Role.Button,
                            onClick = {
                                LiquidGlassHaptics.tap(view)
                                onClick()
                            },
                        )
                    } else {
                        Modifier
                    },
                ),
        content = content,
    )
}

@Composable
fun LiquidGlassBadge(
    text: String,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(14.dp)
    Box(
        modifier = modifier.liquidGlass(shape = shape, preset = LiquidGlassPreset.BAR),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        )
    }
}

@Composable
fun LiquidGlassIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    variant: InkletVariant = InkletVariant.Outline,
    content: @Composable () -> Unit,
) {
    val view = LocalView.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressProgress = rememberLiquidPressProgress(interactionSource)
    var focalPoint by remember { mutableStateOf(Offset(0.5f, 0.5f)) }
    val d = LocalLiquidDarkProgress.current.coerceIn(0f, 1f)
    val isSolid = variant == InkletVariant.Solid
    val solidTint = lerp(Color(0xC20E1118), Color(0x38FFFFFF), d)
    val contentCol =
        if (isSolid) Color.White
        else MaterialTheme.colorScheme.onSurface

    Box(
        modifier =
            modifier
                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                .alpha(if (enabled) 1f else 0.45f)
                .liquidTouchPointTracker { focalPoint = it }
                .liquidSquish(
                    pressProgress = { pressProgress.value },
                    amplitude = 0.085f,
                    tiltFocal = { focalPoint },
                    tiltDegrees = 3.5f,
                )
                .liquidGlass(
                    shape = CircleShape,
                    preset = LiquidGlassPreset.DROPLENS,
                    tintOverride = if (isSolid) solidTint else null,
                    frostOverride = if (isSolid && d >= 0.5f) 4.dp else 0.dp,
                    pressProgress = { pressProgress.value },
                    focalPoint = { focalPoint },
                )
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    enabled = enabled,
                    role = Role.Button,
                    onClick = {
                        LiquidGlassHaptics.tap(view)
                        onClick()
                    },
                ),
        contentAlignment = Alignment.Center,
    ) {
        CompositionLocalProvider(LocalContentColor provides contentCol) {
            content()
        }
    }
}

@Composable
fun LiquidGlassIconToggleButton(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable () -> Unit,
) {
    val view = LocalView.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressProgress = rememberLiquidPressProgress(interactionSource)
    var focalPoint by remember { mutableStateOf(Offset(0.5f, 0.5f)) }
    val checkedScale =
        animateFloatAsState(
            targetValue = if (checked) 1.06f else 1f,
            animationSpec = LiquidGlassMotion.dropletSpring(),
            label = "liquid_icon_toggle_scale",
        )
    val d = LocalLiquidDarkProgress.current.coerceIn(0f, 1f)
    val checkedTint = lerp(Color(0xC20E1118), Color(0x38FFFFFF), d)

    Box(
        modifier =
            modifier
                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                .alpha(if (enabled) 1f else 0.45f)
                .liquidTouchPointTracker { focalPoint = it }
                .graphicsLayer {
                    val pop = checkedScale.value
                    val p = pressProgress.value
                    scaleX = pop * (1f + p * 0.06f)
                    scaleY = pop * (1f - p * 0.06f)
                }
                .liquidGlass(
                    shape = CircleShape,
                    preset = LiquidGlassPreset.DROPLENS,
                    tintOverride = if (checked) checkedTint else null,
                    frostOverride = if (checked && d >= 0.5f) 4.dp else 1.5.dp,
                    pressProgress = { pressProgress.value },
                    focalPoint = { focalPoint },
                )
                .toggleable(
                    value = checked,
                    enabled = enabled,
                    interactionSource = interactionSource,
                    indication = null,
                    role = Role.Checkbox,
                    onValueChange = { next ->
                        LiquidGlassHaptics.toggle(view, next)
                        onCheckedChange(next)
                    },
                ),
        contentAlignment = Alignment.Center,
    ) {
        val contentTint by
            animateColorAsState(
                targetValue =
                    if (checked) Color.White
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                animationSpec = tween(220),
                label = "liquid_icon_toggle_tint",
            )
        CompositionLocalProvider(LocalContentColor provides contentTint) {
            content()
        }
    }
}

@Composable
fun LiquidGlassFilterChip(
    selected: Boolean,
    onClick: () -> Unit,
    label: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
) {
    val view = LocalView.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressProgress = rememberLiquidPressProgress(interactionSource)
    var focalPoint by remember { mutableStateOf(Offset(0.5f, 0.5f)) }
    val shape = remember { RoundedCornerShape(24.dp) }
    val d = LocalLiquidDarkProgress.current.coerceIn(0f, 1f)
    val selectedTint = lerp(Color(0xBE0E1118), Color(0x3AFFFFFF), d)
    val unselectedTint = lerp(Color(0x28FFFFFF), Color(0x1EFFFFFF), d)
    val contentColor by
        animateColorAsState(
            targetValue =
                if (selected) Color.White
                else MaterialTheme.colorScheme.onSurface,
            animationSpec = tween(220),
            label = "liquid_chip_fg",
        )

    Box(
        modifier =
            modifier
                .heightIn(min = 48.dp)
                .alpha(if (enabled) 1f else 0.45f)
                .liquidTouchPointTracker { focalPoint = it }
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    enabled = enabled,
                    role = Role.Button,
                    onClick = {
                        LiquidGlassHaptics.tap(view)
                        onClick()
                    },
                ),
        contentAlignment = Alignment.Center,
    ) {
        val chipBg by animateColorAsState(
            targetValue = if (selected) selectedTint else unselectedTint,
            animationSpec = tween(240),
            label = "liquid_chip_bg",
        )
        Row(
            modifier =
                Modifier
                    .heightIn(min = 38.dp)
                    .liquidSquish(
                        pressProgress = { pressProgress.value },
                        amplitude = 0.055f,
                        tiltFocal = { focalPoint },
                        tiltDegrees = 0f,
                    )
                    .liquidGlass(
                        shape = shape,
                        preset = if (selected) LiquidGlassPreset.BAR else LiquidGlassPreset.DROPLENS,
                        tintOverride = chipBg,
                        frostOverride = if (selected && d >= 0.5f) 4.dp else 2.dp,
                        pressProgress = { pressProgress.value },
                        focalPoint = { focalPoint },
                    )
                    .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            CompositionLocalProvider(LocalContentColor provides contentColor) {
                ProvideTextStyle(
                    value =
                        MaterialTheme.typography.labelLarge.copy(
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                        ),
                ) {
                    if (leadingIcon != null) {
                        leadingIcon()
                        Spacer(Modifier.width(6.dp))
                    }
                    label()
                    if (trailingIcon != null) {
                        Spacer(Modifier.width(6.dp))
                        trailingIcon()
                    }
                }
            }
        }
    }
}

@Composable
fun LiquidGlassToggle(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val view = LocalView.current
    val d = LocalLiquidDarkProgress.current.coerceIn(0f, 1f)
    val reduceMotion = LocalAppReduceMotion.current
    val interactionSource = remember { MutableInteractionSource() }
    val density = LocalDensity.current

    // Interactive horizontal drag support so the user can physically slide the magnifying glass lens
    var isDragging by remember { mutableStateOf(false) }
    var dragFraction by remember { mutableFloatStateOf(if (checked) 1f else 0f) }
    val targetFraction = if (isDragging) dragFraction else if (checked) 1f else 0f
    val thumbFractionState =
        animateFloatAsState(
            targetValue = targetFraction,
            animationSpec =
                if (isDragging || reduceMotion) tween(durationMillis = 16)
                else spring(dampingRatio = 0.68f, stiffness = 360f),
            label = "liquid_switch_pos",
        )
    val checkedOn = thumbFractionState.value.coerceIn(0f, 1f)

    // Sleek compact dimensions matching sculpted crystal capsule proportions
    val outerW = 58.dp
    val outerH = 32.dp
    val innerPillW = 38.dp
    val innerPillH = 14.dp
    val lensDiameter = 26.dp
    val lensInsetH = 3.dp
    val travelPx = with(density) { (outerW - lensDiameter - lensInsetH * 2).toPx() }

    val parentLiquidState = LocalLiquidState.current
    val innerPillBackdrop = rememberLayerBackdrop()

    val offPillColor = lerp(Color(0x36141414), Color(0x34FFFFFF), d)
    val onPillStart = Color(0xFF00D612)
    val onPillEnd = Color(0xFF00B80D)

    val currentOnCheckedChange by rememberUpdatedState(onCheckedChange)
    val currentChecked by rememberUpdatedState(checked)

    Box(
        modifier =
            modifier
                .defaultMinSize(minWidth = outerW, minHeight = 48.dp)
                .alpha(if (enabled) 1f else 0.45f)
                .pointerInput(enabled, travelPx) {
                    if (!enabled) return@pointerInput
                    detectHorizontalDragGestures(
                        onDragStart = {
                            isDragging = true
                            dragFraction = if (currentChecked) 1f else 0f
                        },
                        onDragCancel = {
                            isDragging = false
                        },
                        onDragEnd = {
                            val next = dragFraction >= 0.5f
                            isDragging = false
                            if (next != currentChecked) {
                                LiquidGlassHaptics.toggle(view, next)
                                currentOnCheckedChange(next)
                            }
                        },
                        onHorizontalDrag = { change, dragAmount ->
                            change.consume()
                            if (travelPx > 0f) {
                                dragFraction = (dragFraction + dragAmount / travelPx).coerceIn(0f, 1f)
                            }
                        },
                    )
                }
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    enabled = enabled,
                    role = Role.Switch,
                    onClick = {
                        val next = !checked
                        LiquidGlassHaptics.toggle(view, next)
                        onCheckedChange(next)
                    },
                ),
        contentAlignment = Alignment.Center,
    ) {
        // Layer 0: Soft green caustic bounce cast subtly underneath the clear outer capsule when ON
        Canvas(modifier = Modifier.size(width = outerW + 10.dp, height = outerH + 8.dp)) {
            if (checkedOn > 0.02f) {
                val glowColor = Color(0xFF00D114).copy(alpha = (if (d >= 0.5f) 0.30f else 0.22f) * checkedOn)
                drawRoundRect(
                    brush =
                        Brush.radialGradient(
                            colors = listOf(glowColor, Color.Transparent),
                            center = Offset(size.width * (0.42f + checkedOn * 0.16f), size.height * 0.72f),
                            radius = size.width * 0.48f,
                        ),
                    topLeft = Offset(0f, 4.dp.toPx()),
                    size = Size(size.width, size.height - 4.dp.toPx()),
                    cornerRadius = CornerRadius(size.height * 0.5f, size.height * 0.5f),
                )
            }
        }

        // Layer 1: Crystal-clear sculpted outer glass capsule shell (double bevel + specular rim)
        Box(
            modifier =
                Modifier
                    .size(width = outerW, height = outerH)
                    .then(
                        if (parentLiquidState != null) {
                            Modifier.drawBackdrop(
                                backdrop = parentLiquidState,
                                shape = { CircleShape },
                                effects = {
                                    vibrancy()
                                    blur(4.dp.toPx())
                                    colorControls(
                                        brightness = if (d >= 0.5f) 0.03f else 0.02f,
                                        contrast = 1.05f,
                                        saturation = 1.12f,
                                    )
                                    lens(
                                        refractionHeight = 10.dp.toPx(),
                                        refractionAmount = 12.dp.toPx(),
                                        depthEffect = true,
                                        chromaticAberration = true,
                                    )
                                },
                                highlight = {
                                    Highlight(
                                        width = 1.3.dp,
                                        blurRadius = 1.2.dp,
                                        alpha = if (d >= 0.5f) 0.78f else 0.94f,
                                        style = HighlightStyle.Default(angle = 45f, falloff = 1.1f),
                                    )
                                },
                                shadow = {
                                    Shadow(
                                        radius = 10.dp,
                                        offset = androidx.compose.ui.unit.DpOffset(0.dp, 4.dp),
                                        color = lerp(Color(0xFF0A140C), Color.Black, d),
                                        alpha = if (d >= 0.5f) 0.36f else 0.14f,
                                    )
                                },
                                innerShadow = {
                                    InnerShadow(
                                        radius = 4.dp,
                                        offset = androidx.compose.ui.unit.DpOffset(0.dp, 1.5.dp),
                                        color = Color.Black,
                                        alpha = if (d >= 0.5f) 0.24f else 0.08f,
                                    )
                                },
                                onDrawSurface = {
                                    drawRect(color = lerp(Color(0x28FFFFFF), Color(0x16FFFFFF), d))
                                },
                            )
                        } else {
                            Modifier
                                .clip(CircleShape)
                                .background(lerp(Color(0x52FFFFFF), Color(0x22FFFFFF), d))
                        },
                    ),
            contentAlignment = Alignment.Center,
        ) {
            // Subtle inner glass wall ring reinforcing the thick optical capsule look
            Canvas(modifier = Modifier.fillMaxSize()) {
                val inset = 2.6.dp.toPx()
                val cr = (size.height - inset * 2f) * 0.5f
                drawRoundRect(
                    brush =
                        Brush.verticalGradient(
                            0f to Color.White.copy(alpha = if (d >= 0.5f) 0.38f else 0.72f),
                            0.45f to Color.Transparent,
                            1f to Color.White.copy(alpha = if (d >= 0.5f) 0.22f else 0.52f),
                        ),
                    topLeft = Offset(inset, inset),
                    size = Size(size.width - inset * 2f, size.height - inset * 2f),
                    cornerRadius = CornerRadius(cr, cr),
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 0.85.dp.toPx()),
                )
            }
        }

        // Layer 2: Captured inset pill track (vivid emerald green when ON, subtle glass when OFF)
        Box(
            modifier =
                Modifier
                    .size(width = outerW, height = outerH)
                    .layerBackdrop(innerPillBackdrop),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier =
                    Modifier
                        .size(width = innerPillW, height = innerPillH)
                        .clip(CircleShape)
                        .background(offPillColor),
            ) {
                if (checkedOn > 0.005f) {
                    Box(
                        modifier =
                            Modifier
                                .fillMaxSize()
                                .alpha(checkedOn)
                                .background(
                                    Brush.horizontalGradient(
                                        0f to onPillStart,
                                        0.72f to onPillEnd,
                                        1f to lerp(onPillEnd, Color(0xFFB38642), 0.36f * checkedOn),
                                    ),
                                ),
                    )
                    // Subtle top gloss meniscus inside the emerald pill
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawRoundRect(
                            brush =
                                Brush.verticalGradient(
                                    0f to Color.White.copy(alpha = 0.34f * checkedOn),
                                    0.42f to Color.Transparent,
                                    1f to Color.Black.copy(alpha = 0.14f * checkedOn),
                                ),
                            cornerRadius = CornerRadius(size.height * 0.5f, size.height * 0.5f),
                        )
                    }
                }
            }
        }

        // Layer 3: Oversized sliding circular crystal magnifying lens thumb
        Box(
            modifier =
                Modifier
                    .size(width = outerW, height = outerH)
                    .padding(horizontal = lensInsetH),
            contentAlignment = Alignment.CenterStart,
        ) {
            val stretchNow =
                sin(checkedOn * PI.toFloat()).coerceIn(0f, 1f) + (if (isDragging) 0.25f else 0f)
            val clampedStretch = stretchNow.coerceIn(0f, 1f)
            val lensFrost = lerp(2.2f, 0.9f, clampedStretch).dp

            Box(
                modifier =
                    Modifier
                        .layout { measurable, _ ->
                            val frac = thumbFractionState.value.coerceIn(0f, 1f)
                            val baseSize = lensDiameter.roundToPx()
                            val extraW = (clampedStretch * 3.5f).dp.roundToPx()
                            val maxTrack = (outerW - lensInsetH * 2).roundToPx()
                            val placeable = measurable.measure(Constraints.fixed(baseSize + extraW, baseSize))
                            layout(maxTrack, baseSize) {
                                val x = ((maxTrack - (baseSize + extraW)) * frac).roundToInt()
                                placeable.placeRelative(x, 0)
                            }
                        }
                        .graphicsLayer {
                            val scaleBoost = 1f + (if (isDragging) 0.045f else 0f)
                            scaleX = scaleBoost
                            scaleY = scaleBoost * (1f - clampedStretch * 0.035f)
                        }
                        .drawBackdrop(
                            backdrop = innerPillBackdrop,
                            shape = { CircleShape },
                            effects = {
                                vibrancy()
                                blur(lensFrost.toPx())
                                colorControls(
                                    brightness = 0.035f,
                                    contrast = 1.07f,
                                    saturation = 1.26f,
                                )
                                lens(
                                    refractionHeight = 14.dp.toPx() + clampedStretch * 4.dp.toPx(),
                                    refractionAmount = 18.dp.toPx() + clampedStretch * 5.dp.toPx(),
                                    depthEffect = true,
                                    chromaticAberration = true,
                                )
                            },
                            highlight = {
                                Highlight(
                                    width = 1.4.dp,
                                    blurRadius = 1.1.dp,
                                    alpha = if (d >= 0.5f) 0.85f else 0.96f,
                                    style = HighlightStyle.Default(angle = 45f, falloff = 0.95f),
                                )
                            },
                            shadow = {
                                Shadow(
                                    radius = 7.dp,
                                    offset = androidx.compose.ui.unit.DpOffset(0.dp, 2.5.dp),
                                    color = lerp(Color(0xFF0A140C), Color.Black, d),
                                    alpha = if (d >= 0.5f) 0.42f else 0.18f,
                                )
                            },
                            innerShadow = {
                                InnerShadow(
                                    radius = 3.5.dp,
                                    offset = androidx.compose.ui.unit.DpOffset(0.dp, 1.dp),
                                    color = Color.Black,
                                    alpha = if (d >= 0.5f) 0.22f else 0.09f,
                                )
                            },
                            onDrawSurface = {
                                drawRect(color = lerp(Color(0x26FFFFFF), Color(0x1CFFFFFF), d))
                            },
                        )
                        .opticalLensDispersionOverlay(
                            activeAmount = checkedOn,
                            isDark = d >= 0.5f,
                            rimStrokeWidth = 1.15.dp,
                        ),
            )
        }
    }
}

@Composable
fun LiquidGlassSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    onValueChangeFinished: (() -> Unit)? = null,
) {
    val view = LocalView.current
    val d = LocalLiquidDarkProgress.current.coerceIn(0f, 1f)
    val onBg = MaterialTheme.colorScheme.onBackground
    val sliderLiquidState = rememberLayerBackdrop()
    var dragging by remember { mutableStateOf(false) }
    var lastHapticStep by remember { mutableIntStateOf(-1) }
    val dragBloom by
        animateFloatAsState(
            targetValue = if (dragging) 1f else 0f,
            animationSpec = LiquidGlassMotion.dropletSpring(),
            label = "liquid_slider_bloom",
        )
    val span = (valueRange.endInclusive - valueRange.start).coerceAtLeast(0.0001f)
    val fraction = ((value - valueRange.start) / span).coerceIn(0f, 1f)
    val currentOnChange by rememberUpdatedState(onValueChange)
    val currentOnFinished by rememberUpdatedState(onValueChangeFinished)

    Box(
        modifier =
            modifier
                .fillMaxWidth()
                .height(48.dp)
                .pointerInput(enabled, valueRange) {
                    if (!enabled) return@pointerInput
                    detectTapGestures { offset ->
                        val f = (offset.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                        LiquidGlassHaptics.tap(view)
                        currentOnChange(valueRange.start + f * span)
                        currentOnFinished?.invoke()
                    }
                }
                .pointerInput(enabled, valueRange) {
                    if (!enabled) return@pointerInput
                    detectHorizontalDragGestures(
                        onDragStart = { offset ->
                            dragging = true
                            val f = (offset.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                            lastHapticStep = (f * 20f).roundToInt()
                            LiquidGlassHaptics.tap(view)
                            currentOnChange(valueRange.start + f * span)
                        },
                        onHorizontalDrag = { change, _ ->
                            change.consume()
                            val f = (change.position.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                            val step = (f * 20f).roundToInt()
                            if (step != lastHapticStep) {
                                lastHapticStep = step
                                LiquidGlassHaptics.tick(view)
                            }
                            currentOnChange(valueRange.start + f * span)
                        },
                        onDragEnd = {
                            dragging = false
                            currentOnFinished?.invoke()
                        },
                        onDragCancel = {
                            dragging = false
                            currentOnFinished?.invoke()
                        },
                    )
                },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(26.dp)
                    .layerBackdrop(sliderLiquidState),
        ) {
            val barH = (6.dp + (dragBloom * 5f).dp).toPx()
            val cy = size.height / 2f
            val r = barH / 2f
            drawRoundRect(
                color = onBg.copy(alpha = 0.16f + 0.08f * d),
                topLeft = Offset(0f, cy - r),
                size = Size(size.width, barH),
                cornerRadius = CornerRadius(r, r),
            )
            drawRoundRect(
                color = onBg,
                topLeft = Offset(0f, cy - r),
                size = Size((size.width * fraction).coerceAtLeast(barH), barH),
                cornerRadius = CornerRadius(r, r),
            )
        }
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val maxPx = maxWidth
            val thumbW = 28.dp + (dragBloom * 14f).dp
            val thumbH = 26.dp + (dragBloom * 6f).dp
            val xOffset = (maxPx - thumbW) * fraction
            val restTint = lerp(Color(0x2EFFFFFF), Color(0x26FFFFFF), d)
            val dragTint = Color(0x18FFFFFF)
            Box(
                modifier =
                    Modifier
                        .offset(x = xOffset)
                        .size(width = thumbW, height = thumbH)
                        .liquidGlass(
                            shape = RoundedCornerShape(20.dp),
                            preset = LiquidGlassPreset.DROPLENS,
                            tintOverride = lerp(restTint, dragTint, dragBloom),
                            frostOverride = lerp(6f, 1f, dragBloom).dp,
                            stateOverride = sliderLiquidState,
                            pressProgress = { dragBloom * 1.15f },
                        ),
            )
        }
    }
}

@Composable
fun LiquidGlassTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isError: Boolean = false,
    singleLine: Boolean = true,
    placeholder: (@Composable () -> Unit)? = null,
    readOnly: Boolean = false,
    textStyle: TextStyle = LocalTextStyle.current,
    label: (@Composable () -> Unit)? = null,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
    supportingText: (@Composable () -> Unit)? = null,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    minLines: Int = 1,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val focused by interactionSource.collectIsFocusedAsState()
    val focusExpand by
        animateFloatAsState(
            targetValue = if (focused) 1f else 0f,
            animationSpec = LiquidGlassMotion.pillSpring(),
            label = "liquid_field_focus",
        )
    val shape = remember { RoundedCornerShape(26.dp) }
    val d = LocalLiquidDarkProgress.current.coerceIn(0f, 1f)
    val focusTint =
        if (focused) {
            lerp(Color(0x24FFFFFF), Color(0x1CFFFFFF), d)
        } else {
            null
        }

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        interactionSource = interactionSource,
        modifier =
            modifier
                .graphicsLayer {
                    val f = focusExpand
                    scaleX = 1f + f * 0.012f
                    scaleY = 1f + f * 0.012f
                }
                .liquidGlass(
                    shape = shape,
                    preset = LiquidGlassPreset.BAR,
                    tintOverride = focusTint,
                    pressProgress = { focusExpand * 0.65f },
                ),
        enabled = enabled,
        readOnly = readOnly,
        textStyle = textStyle.copy(color = MaterialTheme.colorScheme.onSurface),
        label = label,
        placeholder = placeholder,
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
        supportingText = supportingText,
        isError = isError,
        visualTransformation = visualTransformation,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        singleLine = singleLine,
        maxLines = maxLines,
        minLines = minLines,
        shape = shape,
        colors =
            OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color.Transparent,
                unfocusedBorderColor = Color.Transparent,
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent,
                focusedTextColor = MaterialTheme.colorScheme.onSurface,
                unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                focusedPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant,
                unfocusedPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant,
                focusedLeadingIconColor = MaterialTheme.colorScheme.onSurface,
                unfocusedLeadingIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                focusedTrailingIconColor = MaterialTheme.colorScheme.onSurface,
                unfocusedTrailingIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                cursorColor = MaterialTheme.colorScheme.onSurface,
            ),
    )
}

@Composable
fun <T> LiquidGlassSegmentedTabBar(
    items: List<T>,
    selectedItem: T,
    labelProvider: @Composable (T) -> String,
    testTagProvider: (T) -> String,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
) {
    val view = LocalView.current
    val density = LocalDensity.current
    val d = LocalLiquidDarkProgress.current.coerceIn(0f, 1f)
    // Captures the composited capsule bar + tab labels so the overhanging magnifying droplet lens
    // bends and chromatically splits the actual tab text & capsule edges just like iOS 26.
    val tabContentBackdrop = rememberLayerBackdrop()
    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()
    val boundsMap = remember { mutableStateMapOf<Int, Pair<Offset, IntSize>>() }
    val selectedIndex = items.indexOf(selectedItem).coerceAtLeast(0)
    val currentItems by rememberUpdatedState(items)
    val currentOnSelect by rememberUpdatedState(onSelect)

    var isDraggingLens by remember { mutableStateOf(false) }
    var dragCenterX by remember { mutableFloatStateOf(0f) }
    var lastHoveredIdx by remember { mutableIntStateOf(selectedIndex) }
    val rowWidthPx = remember { mutableFloatStateOf(0f) }
    val containerWidthPx = remember { mutableFloatStateOf(0f) }

    LaunchedEffect(selectedIndex, boundsMap[selectedIndex]) {
        val pair = boundsMap[selectedIndex] ?: return@LaunchedEffect
        val tabStart = pair.first.x
        val tabEnd = tabStart + pair.second.width
        val viewport = scrollState.viewportSize
        if (viewport > 0) {
            val desired = ((tabStart + tabEnd) * 0.5f - viewport * 0.5f).roundToInt().coerceIn(0, scrollState.maxValue)
            scrollState.animateScrollTo(desired, spring(dampingRatio = 0.85f, stiffness = 320f))
        }
    }

    val targetPair = boundsMap[selectedIndex]
    val restingX = targetPair?.first?.x ?: 0f
    val restingW = targetPair?.second?.width?.toFloat() ?: 0f

    val targetX =
        if (isDraggingLens && restingW > 1f) {
            val halfW = restingW * 0.5f
            val maxX = (rowWidthPx.floatValue - restingW).coerceAtLeast(0f)
            (dragCenterX - halfW).coerceIn(0f, maxX)
        } else {
            restingX
        }
    val targetW = restingW

    val animXState =
        animateFloatAsState(
            targetValue = targetX,
            animationSpec = if (isDraggingLens) spring(dampingRatio = 0.82f, stiffness = 920f) else LiquidGlassMotion.lensSlideSpring(),
            label = "liquid_tab_lens_x",
        )
    val animWState =
        animateFloatAsState(
            targetValue = targetW,
            animationSpec = LiquidGlassMotion.lensSlideSpring(),
            label = "liquid_tab_lens_w",
        )

    val railHeightDp = 52.dp
    val railInnerPadPx = with(density) { 4.dp.toPx() }
    val railShape = remember { RoundedCornerShape(30.dp) }
    val railTint = lerp(Color(0x28F6FAFC), Color(0x2C141822), d)

    val dist = abs(targetX - animXState.value)
    val surge = ((dist / 120f) + if (isDraggingLens) 0.72f else 0f).coerceIn(0f, 1f)
    val dropletScaleAnim by
        animateFloatAsState(
            targetValue = if (isDraggingLens || dist > 6f) 1f else 0f,
            animationSpec = LiquidGlassMotion.dropletSpring(),
            label = "liquid_tab_lens_pop",
        )
    val effectiveSurge = maxOf(surge, dropletScaleAnim * 0.75f).coerceIn(0f, 1f)

    // Unclipped outer container with generous vertical room so the glass droplet lens visibly
    // pops above and below the capsule bar without being cropped.
    Box(
        modifier =
            modifier
                .fillMaxWidth()
                .padding(horizontal = AuxioSpace.md, vertical = 10.dp)
                .height(72.dp)
                .onGloballyPositioned { containerWidthPx.floatValue = it.size.width.toFloat() },
        contentAlignment = Alignment.CenterStart,
    ) {
        // Layer A: Capsule pill bar + tab labels captured together for real optical refraction & chromatic dispersion
        Box(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(railHeightDp + 16.dp)
                    .align(Alignment.Center)
                    .layerBackdrop(tabContentBackdrop),
            contentAlignment = Alignment.Center,
        ) {
            // Crystal capsule rail background reading the live wallpaper/scrolled content underneath
            Box(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .height(railHeightDp)
                        .liquidGlass(
                            shape = railShape,
                            preset = LiquidGlassPreset.BAR,
                            tintOverride = railTint,
                            frostOverride = 2.dp,
                        ),
            )

            // Crisp scrollable tab labels inside the capsule
            Box(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .height(railHeightDp)
                        .clip(railShape)
                        .pointerInput(items.size) {
                            detectHorizontalDragGestures(
                                onDragStart = { offset ->
                                    isDraggingLens = true
                                    dragCenterX = offset.x + scrollState.value - railInnerPadPx
                                    LiquidGlassHaptics.tap(view)
                                },
                                onHorizontalDrag = { change, _ ->
                                    change.consume()
                                    dragCenterX = change.position.x + scrollState.value - railInnerPadPx
                                    var closestIdx = lastHoveredIdx
                                    var minDist = Float.MAX_VALUE
                                    currentItems.indices.forEach { idx ->
                                        val pair = boundsMap[idx] ?: return@forEach
                                        val cx = pair.first.x + pair.second.width * 0.5f
                                        val distX = abs(dragCenterX - cx)
                                        if (distX < minDist) {
                                            minDist = distX
                                            closestIdx = idx
                                        }
                                    }
                                    if (closestIdx != lastHoveredIdx && closestIdx in currentItems.indices) {
                                        lastHoveredIdx = closestIdx
                                        LiquidGlassHaptics.tick(view)
                                        currentOnSelect(currentItems[closestIdx])
                                    }
                                },
                                onDragEnd = {
                                    isDraggingLens = false
                                    LiquidGlassHaptics.snapThreshold(view)
                                },
                                onDragCancel = {
                                    isDraggingLens = false
                                },
                            )
                        },
                contentAlignment = Alignment.CenterStart,
            ) {
                Row(
                    modifier =
                        Modifier
                            .horizontalScroll(scrollState)
                            .padding(horizontal = 4.dp)
                            .onGloballyPositioned { coords ->
                                rowWidthPx.floatValue = coords.size.width.toFloat()
                            },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    items.forEachIndexed { idx, item ->
                        val isSelected = idx == selectedIndex
                        val label = labelProvider(item)
                        val textColor by
                            animateColorAsState(
                                targetValue =
                                    if (isSelected) MaterialTheme.colorScheme.onSurface
                                    else MaterialTheme.colorScheme.onSurfaceVariant,
                                animationSpec = tween(180),
                                label = "liquid_tab_text_color",
                            )
                        val tabInteraction = remember { MutableInteractionSource() }
                        Box(
                            modifier =
                                Modifier
                                    .heightIn(min = 48.dp)
                                    .onGloballyPositioned { coords ->
                                        boundsMap[idx] = coords.positionInParent() to coords.size
                                    }
                                    .clickable(
                                        interactionSource = tabInteraction,
                                        indication = null,
                                        role = Role.Tab,
                                    ) {
                                        lastHoveredIdx = idx
                                        LiquidGlassHaptics.tap(view)
                                        scope.launch {
                                            val pair = boundsMap[idx]
                                            if (pair != null && scrollState.viewportSize > 0) {
                                                val desired =
                                                    ((pair.first.x + pair.second.width * 0.5f) - scrollState.viewportSize * 0.5f)
                                                        .roundToInt()
                                                        .coerceIn(0, scrollState.maxValue)
                                                scrollState.animateScrollTo(desired, spring(dampingRatio = 0.85f, stiffness = 320f))
                                            }
                                        }
                                        onSelect(item)
                                    }
                                    .padding(horizontal = 16.dp, vertical = 10.dp)
                                    .testTag(testTagProvider(item)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = label,
                                style =
                                    MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    ),
                                color = textColor,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }

        // Layer B: Floating iOS 26 crystal droplet lens OVER the tab bar.
        // At rest it sits neatly inside the capsule bar (calm frosted pill); while tapping/dragging
        // it swells above & below the bar and activates full refraction & chromatic dispersion.
        if (targetW > 2f) {
            val extraW = lerp(-2f, 20f, effectiveSurge)
            val lensW = (with(density) { animWState.value.toDp() } + extraW.dp).coerceAtLeast(48.dp)
            val lensH = lerp(42f, 66f, effectiveSurge).dp
            val lensShape = RoundedCornerShape(percent = 50)
            val extraWPx = with(density) { extraW.dp.toPx() }
            val visualX = (animXState.value - scrollState.value + railInnerPadPx - extraWPx * 0.5f)
            val shadowColor = lerp(Color(0xFF0E1424), Color.Black, d)
            val innerShadowColor = lerp(Color(0xFF182238), Color.Black, d)
            val lensTint = lerp(Color(0x1EFFFFFF), Color(0x0EFFFFFF), effectiveSurge)

            Box(
                modifier =
                    Modifier
                        .offset { IntOffset(x = visualX.roundToInt(), y = 0) }
                        .size(width = lensW, height = lensH)
                        .graphicsLayer {
                            scaleX = 1f + effectiveSurge * 0.04f
                            scaleY = 1f + effectiveSurge * 0.025f
                        }
                        .drawBackdrop(
                            backdrop = tabContentBackdrop,
                            shape = { lensShape },
                            effects = {
                                vibrancy()
                                blur(lerp(0.6f, 0f, effectiveSurge).dp.toPx())
                                colorControls(
                                    brightness = lerp(0.01f, 0.02f, effectiveSurge),
                                    contrast = lerp(1.00f, 1.07f, effectiveSurge),
                                    saturation = lerp(1.08f, 1.30f, effectiveSurge),
                                )
                                lens(
                                    refractionHeight = (10.dp + (effectiveSurge * 18f).dp).toPx().coerceAtLeast(1f),
                                    refractionAmount = (12.dp + (effectiveSurge * 30f).dp).toPx().coerceAtLeast(1f),
                                    depthEffect = true,
                                    chromaticAberration = effectiveSurge > 0.08f,
                                )
                            },
                            highlight = {
                                Highlight(
                                    width = lerp(0.65f, 1.05f, effectiveSurge).dp,
                                    blurRadius = 0.8.dp,
                                    alpha = lerp(0.28f, 0.72f, effectiveSurge) * lerp(1f, 0.76f, d),
                                    style =
                                        HighlightStyle.Default(
                                            angle = 45f,
                                            falloff = 1f,
                                        ),
                                )
                            },
                            shadow = {
                                Shadow(
                                    radius = (4.dp + (effectiveSurge * 12f).dp),
                                    offset = DpOffset(0.dp, lerp(1f, 5f, effectiveSurge).dp),
                                    color = shadowColor,
                                    alpha = lerp(0.03f, 0.22f, effectiveSurge) + d * lerp(0.02f, 0.08f, effectiveSurge),
                                )
                            },
                            innerShadow = {
                                InnerShadow(
                                    radius = (3.dp + (effectiveSurge * 4f).dp),
                                    offset = DpOffset(0.dp, 1.dp),
                                    color = innerShadowColor,
                                    alpha = lerp(0.02f, 0.16f, effectiveSurge) + d * lerp(0.02f, 0.05f, effectiveSurge),
                                )
                            },
                            onDrawSurface = {
                                val outline = lensShape.createOutline(size, layoutDirection, this)
                                // Calm sheer pill tint at rest; crystal-clear when gliding
                                drawRect(color = lensTint)
                                // Delicate top meniscus catchlight
                                drawRect(
                                    brush =
                                        Brush.verticalGradient(
                                            0f to Color.White.copy(alpha = lerp(0.08f, 0.16f, effectiveSurge) * lerp(1f, 0.6f, d)),
                                            0.22f to Color.White.copy(alpha = 0.02f),
                                            0.40f to Color.Transparent,
                                            1f to Color.Transparent,
                                        ),
                                )
                                // Single soft Fresnel rim (subtle at rest, livelier while sliding)
                                drawOutline(
                                    outline = outline,
                                    brush =
                                        Brush.linearGradient(
                                            0f to Color.White.copy(alpha = lerp(0.26f, 0.62f, effectiveSurge) * lerp(1f, 0.68f, d)),
                                            0.36f to Color.White.copy(alpha = 0.05f),
                                            0.70f to Color.Transparent,
                                            1f to Color.White.copy(alpha = lerp(0.14f, 0.36f, effectiveSurge) * lerp(1f, 0.62f, d)),
                                            start = Offset(0f, 0f),
                                            end = Offset(size.width, size.height),
                                        ),
                                    style = Stroke(width = lerp(0.6f, 0.95f, effectiveSurge).dp.toPx()),
                                )
                            },
                        ),
            )
        }
    }
}

/**
 * Floats [topBar] above scrollable [content] in [AppVisualStyle.LIQUID_GLASS] so list items,
 * artwork, and typography scroll directly behind the translucent glass header & tab bar
 * and are genuinely refracted through Kyant0/AndroidLiquidGlass (`io.github.kyant0:backdrop`).
 */
@Composable
fun LiquidFloatingTopBarScaffold(
    topBar: @Composable (LayerBackdrop?) -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable (topContentPadding: Dp) -> Unit,
) {
    val isLiquid = LocalAppVisualStyle.current == AppVisualStyle.LIQUID_GLASS
    if (!isLiquid) {
        Column(modifier = modifier.fillMaxSize()) {
            topBar(null)
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                content(0.dp)
            }
        }
        return
    }
    val screenLiquidState = rememberLayerBackdrop()
    val d = LocalLiquidDarkProgress.current.coerceIn(0f, 1f)
    val density = LocalDensity.current
    var headerHeightPx by remember { mutableIntStateOf(0) }
    val headerHeightDp = with(density) { headerHeightPx.toDp() }
    val causticPhase = rememberLiquidSurfacePhase(active = true, periodMillis = 7600)

    Box(modifier = modifier.fillMaxSize()) {
        // Scrollable layer captured by layerBackdrop so the floating Liquid Glass header refracts live rows!
        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .layerBackdrop(screenLiquidState),
        ) {
            LiquidGlassBackdropCanvas(
                isDark = d >= 0.5f,
                phaseProvider = { causticPhase?.value ?: 0.7f },
                modifier = Modifier.fillMaxSize(),
            )
            content(headerHeightDp)
        }
        // Floating Liquid Glass header positioned above scrolling content
        CompositionLocalProvider(LocalLiquidState provides screenLiquidState) {
            Box(
                modifier =
                    Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .onGloballyPositioned { headerHeightPx = it.size.height },
            ) {
                topBar(screenLiquidState)
            }
        }
    }
}
