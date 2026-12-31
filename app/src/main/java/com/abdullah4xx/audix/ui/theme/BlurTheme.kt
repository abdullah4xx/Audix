package com.abdullah4xx.audix.ui.theme

import android.os.Build
import android.view.HapticFeedbackConstants
import android.view.View
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.abdullah4xx.audix.R
import dev.chrisbanes.haze.HazeState

/**
 * Layer-0 [HazeState] capturing the plain monochrome backdrop when [AppVisualStyle.BLUR_THEME] is active.
 */
val LocalBlurHazeState = compositionLocalOf<HazeState?> { null }

/**
 * Layer-1 [HazeState] capturing scrolling screen content so floating frosted chrome
 * (Top Bar, Tab Bar, Mini Player, Corner Dock, In-Window Modal Sheets) genuinely blurs live items underneath.
 */
val LocalOverlayBlurHazeState = compositionLocalOf<HazeState?> { null }

/**
 * Backdrop state slot kept for Blur Theme composition consistency.
 */
val LocalBlurAmbientState = compositionLocalOf<BlurAmbientState?> { null }

/**
 * Flat-frosted surface hierarchy for Blur Theme (strictly zero 3D outward shadows or bevels).
 */
enum class BlurSurfaceTier {
    /** Full-screen modal blur scrim / backing layer. */
    BASE,

    /** Flat crisp monochrome cards and list rows. */
    CARD,

    /** Floating frosted mini player, corner dock, and overlapping media decks blurring live content. */
    ELEVATED,

    /** Flat crisp translucent buttons and icon controls. */
    BUTTON,

    /** Floating top app bar & segmented tab bar blurring scrolled list items directly underneath. */
    BAR,

    /** Selected pill/chip highlight layer. */
    PILL,

    /** Modal dialog & sheet frosted panel blurring the entire live screen underneath. */
    SHEET,

    /** Flat frosted search/text input field. */
    INPUT,
}

/**
 * Strict monochrome White & Black backdrop palette (zero colored waves or hues).
 */
@Immutable
data class BlurAmbientPalette(
    val baseTop: Color,
    val baseMid: Color,
    val baseBottom: Color,
    val accentSuccess: Color,
    val accentWarning: Color,
    val accentError: Color,
)

val BlurDarkAmbientPalette =
    BlurAmbientPalette(
        baseTop = Color(0xFF0B0B0B),
        baseMid = Color(0xFF080808),
        baseBottom = Color(0xFF050505),
        accentSuccess = Color(0xFFE8E8E8),
        accentWarning = Color(0xFFC8C8C8),
        accentError = Color(0xFFFFFFFF),
    )

val BlurLightAmbientPalette =
    BlurAmbientPalette(
        baseTop = Color(0xFFFFFFFF),
        baseMid = Color(0xFFFAFAFA),
        baseBottom = Color(0xFFF3F3F3),
        accentSuccess = Color(0xFF1A1A1A),
        accentWarning = Color(0xFF404040),
        accentError = Color(0xFF000000),
    )

/**
 * Strict monochrome frosted color system for Blur Theme (Dark):
 * pure obsidian canvas, crisp neutral grays, and clean white ink/accents.
 */
val BlurDarkColors =
    darkColorScheme(
        primary = Color(0xFFF2F2F2),
        onPrimary = Color(0xFF0A0A0A),
        primaryContainer = Color(0xFF262626),
        onPrimaryContainer = Color(0xFFF5F5F5),
        secondary = Color(0xFFD4D4D4),
        onSecondary = Color(0xFF0F0F0F),
        secondaryContainer = Color(0xFF1F1F1F),
        onSecondaryContainer = Color(0xFFEBEBEB),
        tertiary = Color(0xFFB8B8B8),
        onTertiary = Color(0xFF141414),
        tertiaryContainer = Color(0xFF222222),
        onTertiaryContainer = Color(0xFFE5E5E5),
        background = Color(0xFF080808),
        onBackground = Color(0xFFF5F5F5),
        surface = Color(0xFF111111),
        onSurface = Color(0xFFF5F5F5),
        surfaceVariant = Color(0xFF1E1E1E),
        onSurfaceVariant = Color(0xC7E6E6E6),
        outline = Color(0x47FFFFFF),
        outlineVariant = Color(0x26FFFFFF),
        error = Color(0xFFE5E5E5),
        onError = Color(0xFF111111),
        surfaceContainerLowest = Color(0xFF050505),
        surfaceContainerLow = Color(0xFF0E0E0E),
        surfaceContainer = Color(0xFF161616),
        surfaceContainerHigh = Color(0xFF1F1F1F),
        surfaceContainerHighest = Color(0xFF2A2A2A),
    )

/**
 * Strict monochrome frosted color system for Blur Theme (Light):
 * pure white canvas, neutral mist grays, and crisp charcoal/black ink.
 */
val BlurLightColors =
    lightColorScheme(
        primary = Color(0xFF141414),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFE6E6E6),
        onPrimaryContainer = Color(0xFF0A0A0A),
        secondary = Color(0xFF333333),
        onSecondary = Color(0xFFFFFFFF),
        secondaryContainer = Color(0xFFEDEDED),
        onSecondaryContainer = Color(0xFF141414),
        tertiary = Color(0xFF525252),
        onTertiary = Color(0xFFFFFFFF),
        tertiaryContainer = Color(0xFFF0F0F0),
        onTertiaryContainer = Color(0xFF1C1C1C),
        background = Color(0xFFFAFAFA),
        onBackground = Color(0xFF111111),
        surface = Color(0xFFFFFFFF),
        onSurface = Color(0xFF111111),
        surfaceVariant = Color(0xFFEDEDED),
        onSurfaceVariant = Color(0xBD1F1F1F),
        outline = Color(0x33141414),
        outlineVariant = Color(0x1F141414),
        error = Color(0xFF262626),
        onError = Color(0xFFFFFFFF),
        surfaceContainerLowest = Color(0xFFFFFFFF),
        surfaceContainerLow = Color(0xFFF7F7F7),
        surfaceContainer = Color(0xFFF0F0F0),
        surfaceContainerHigh = Color(0xFFE8E8E8),
        surfaceContainerHighest = Color(0xFFDFDFDF),
    )

/** Clean continuous-curve shapes for Blur Theme. */
val BlurShapes =
    Shapes(
        extraSmall = RoundedCornerShape(10.dp),
        small = RoundedCornerShape(14.dp),
        medium = RoundedCornerShape(18.dp),
        large = RoundedCornerShape(24.dp),
        extraLarge = RoundedCornerShape(28.dp),
    )

private val BlurDisplayFont = FontFamily(Font(R.font.space_grotesk))

/** Dedicated typography scale tuned for crisp frosted-acrylic editorial legibility. */
val BlurTypography =
    Typography(
        headlineMedium =
            TextStyle(
                fontFamily = BlurDisplayFont,
                fontWeight = FontWeight.Bold,
                fontSize = 27.sp,
                lineHeight = 34.sp,
                letterSpacing = (-0.5).sp,
            ),
        headlineSmall =
            TextStyle(
                fontFamily = BlurDisplayFont,
                fontWeight = FontWeight.SemiBold,
                fontSize = 22.sp,
                lineHeight = 28.sp,
                letterSpacing = (-0.35).sp,
            ),
        titleLarge =
            TextStyle(
                fontFamily = BlurDisplayFont,
                fontWeight = FontWeight.SemiBold,
                fontSize = 20.sp,
                lineHeight = 26.sp,
                letterSpacing = (-0.25).sp,
            ),
        titleMedium =
            TextStyle(
                fontFamily = BlurDisplayFont,
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp,
                lineHeight = 22.sp,
                letterSpacing = (-0.15).sp,
            ),
        titleSmall =
            TextStyle(
                fontFamily = BlurDisplayFont,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.5.sp,
                lineHeight = 20.sp,
            ),
        bodyLarge =
            TextStyle(
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Normal,
                fontSize = 15.5.sp,
                lineHeight = 22.sp,
            ),
        bodyMedium =
            TextStyle(
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Normal,
                fontSize = 14.sp,
                lineHeight = 21.sp,
            ),
        bodySmall =
            TextStyle(
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Normal,
                fontSize = 12.5.sp,
                lineHeight = 18.sp,
            ),
        labelLarge =
            TextStyle(
                fontFamily = BlurDisplayFont,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.5.sp,
                lineHeight = 18.sp,
                letterSpacing = 0.05.sp,
            ),
        labelMedium =
            TextStyle(
                fontFamily = BlurDisplayFont,
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp,
                lineHeight = 16.sp,
                fontFeatureSettings = "tnum",
            ),
        labelSmall =
            TextStyle(
                fontFamily = BlurDisplayFont,
                fontWeight = FontWeight.Medium,
                fontSize = 11.sp,
                lineHeight = 15.sp,
                fontFeatureSettings = "tnum",
            ),
    )

/** Smooth, continuous motion physics for Blur Theme. */
object BlurMotion {
    fun gentleSpring() = spring<Float>(dampingRatio = 0.84f, stiffness = 290f)
    fun pillSpring() = spring<Float>(dampingRatio = 0.80f, stiffness = 320f)
    fun screenSpring() = spring<IntOffset>(dampingRatio = 0.88f, stiffness = 280f)
    fun fadeSpec(durationMs: Int = 340) = tween<Float>(durationMs, easing = FastOutSlowInEasing)
    fun colorSpec(durationMs: Int = 380) = tween<Color>(durationMs, easing = FastOutSlowInEasing)
}

/** Tactile haptic feedback vocabulary scoped to Blur Theme interactions. */
object BlurHaptics {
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

/** Flat, zero-extrusion optical spec for a single [BlurSurfaceTier]. */
@Stable
data class BlurSurfaceSpec(
    val blurRadius: Dp,
    val surfaceTint: Color,
    val fallbackTint: Color,
    val borderColor: Color,
    val borderWidth: Dp,
    val noiseFactor: Float,
)

/**
 * Resolves satin frosted acrylic blur specs with genuine backdrop diffusion, micro-grain film,
 * and crisp border contrast calibrated for both Light and Dark surfaces.
 */
fun resolveBlurSurfaceSpec(
    tier: BlurSurfaceTier,
    isDark: Boolean,
): BlurSurfaceSpec {
    return if (isDark) {
        when (tier) {
            BlurSurfaceTier.BASE ->
                BlurSurfaceSpec(
                    blurRadius = 24.dp,
                    surfaceTint = Color(0x470A0A0A),
                    fallbackTint = Color(0xBF0B0B0B),
                    borderColor = Color.Transparent,
                    borderWidth = 0.dp,
                    noiseFactor = 0.032f,
                )
            BlurSurfaceTier.INPUT ->
                BlurSurfaceSpec(
                    blurRadius = 22.dp,
                    surfaceTint = Color(0x401A1A1A),
                    fallbackTint = Color(0xB3191919),
                    borderColor = Color(0x33FFFFFF),
                    borderWidth = 0.85.dp,
                    noiseFactor = 0.038f,
                )
            BlurSurfaceTier.PILL ->
                BlurSurfaceSpec(
                    blurRadius = 24.dp,
                    surfaceTint = Color(0x33FFFFFF),
                    fallbackTint = Color(0x4DFFFFFF),
                    borderColor = Color(0x52FFFFFF),
                    borderWidth = 0.9.dp,
                    noiseFactor = 0.032f,
                )
            BlurSurfaceTier.CARD ->
                BlurSurfaceSpec(
                    blurRadius = 30.dp,
                    surfaceTint = Color(0x3D181818),
                    fallbackTint = Color(0xBA161616),
                    borderColor = Color(0x30FFFFFF),
                    borderWidth = 0.8.dp,
                    noiseFactor = 0.042f,
                )
            BlurSurfaceTier.BUTTON ->
                BlurSurfaceSpec(
                    blurRadius = 26.dp,
                    surfaceTint = Color(0x42212121),
                    fallbackTint = Color(0xB31F1F1F),
                    borderColor = Color(0x38FFFFFF),
                    borderWidth = 0.85.dp,
                    noiseFactor = 0.038f,
                )
            BlurSurfaceTier.BAR ->
                BlurSurfaceSpec(
                    blurRadius = 36.dp,
                    surfaceTint = Color(0x4D141414),
                    fallbackTint = Color(0xD1141414),
                    borderColor = Color(0x3BFFFFFF),
                    borderWidth = 0.85.dp,
                    noiseFactor = 0.046f,
                )
            BlurSurfaceTier.ELEVATED ->
                BlurSurfaceSpec(
                    blurRadius = 40.dp,
                    surfaceTint = Color(0x571A1A1A),
                    fallbackTint = Color(0xDC181818),
                    borderColor = Color(0x45FFFFFF),
                    borderWidth = 0.9.dp,
                    noiseFactor = 0.048f,
                )
            BlurSurfaceTier.SHEET ->
                BlurSurfaceSpec(
                    blurRadius = 42.dp,
                    surfaceTint = Color(0x70141414),
                    fallbackTint = Color(0xE8141414),
                    borderColor = Color(0x4DFFFFFF),
                    borderWidth = 1.0.dp,
                    noiseFactor = 0.052f,
                )
        }
    } else {
        when (tier) {
            BlurSurfaceTier.BASE ->
                BlurSurfaceSpec(
                    blurRadius = 24.dp,
                    surfaceTint = Color(0x4CF5F5F5),
                    fallbackTint = Color(0xBEF5F5F5),
                    borderColor = Color.Transparent,
                    borderWidth = 0.dp,
                    noiseFactor = 0.030f,
                )
            BlurSurfaceTier.INPUT ->
                BlurSurfaceSpec(
                    blurRadius = 22.dp,
                    surfaceTint = Color(0x6EFFFFFF),
                    fallbackTint = Color(0xDCFFFFFF),
                    borderColor = Color(0x2E141414),
                    borderWidth = 0.85.dp,
                    noiseFactor = 0.036f,
                )
            BlurSurfaceTier.PILL ->
                BlurSurfaceSpec(
                    blurRadius = 24.dp,
                    surfaceTint = Color(0x96FFFFFF),
                    fallbackTint = Color(0xEBFFFFFF),
                    borderColor = Color(0x30141414),
                    borderWidth = 0.9.dp,
                    noiseFactor = 0.032f,
                )
            BlurSurfaceTier.CARD ->
                BlurSurfaceSpec(
                    blurRadius = 30.dp,
                    surfaceTint = Color(0x58FFFFFF),
                    fallbackTint = Color(0xD6F8F8F8),
                    borderColor = Color(0x26141414),
                    borderWidth = 0.9.dp,
                    noiseFactor = 0.040f,
                )
            BlurSurfaceTier.BUTTON ->
                BlurSurfaceSpec(
                    blurRadius = 26.dp,
                    surfaceTint = Color(0x62FFFFFF),
                    fallbackTint = Color(0xDAF4F4F4),
                    borderColor = Color(0x2B141414),
                    borderWidth = 0.85.dp,
                    noiseFactor = 0.036f,
                )
            BlurSurfaceTier.BAR ->
                BlurSurfaceSpec(
                    blurRadius = 36.dp,
                    surfaceTint = Color(0x68FAFAFA),
                    fallbackTint = Color(0xE8FAFAFA),
                    borderColor = Color(0x29141414),
                    borderWidth = 0.85.dp,
                    noiseFactor = 0.044f,
                )
            BlurSurfaceTier.ELEVATED ->
                BlurSurfaceSpec(
                    blurRadius = 40.dp,
                    surfaceTint = Color(0x78FFFFFF),
                    fallbackTint = Color(0xEEFFFFFF),
                    borderColor = Color(0x30141414),
                    borderWidth = 0.9.dp,
                    noiseFactor = 0.046f,
                )
            BlurSurfaceTier.SHEET ->
                BlurSurfaceSpec(
                    blurRadius = 42.dp,
                    surfaceTint = Color(0x88F8F8F8),
                    fallbackTint = Color(0xF2F8F8F8),
                    borderColor = Color(0x36141414),
                    borderWidth = 1.0.dp,
                    noiseFactor = 0.050f,
                )
        }
    }
}
