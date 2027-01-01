package com.abdullah4xx.audix.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Curated luxury seed presets for Material 3 Expressive, plus arbitrary custom hex colors
 * encoded as `"custom:#RRGGBB"`. `"dynamic"` delegates to Android 12+ system Dynamic Color
 * with Deep Lagoon as the fallback on older API levels.
 */
@Immutable
data class M3AccentPreset(
    val key: String,
    val labelEn: String,
    val labelAr: String,
    val seed: Color,
)

object M3AccentPalettes {
    const val KEY_DYNAMIC = "dynamic"
    const val CUSTOM_PREFIX = "custom:"

    val presets: List<M3AccentPreset> =
        listOf(
            M3AccentPreset("lagoon", "Lagoon", "لاغون", Color(0xFF0E6B6D)),
            M3AccentPreset("indigo", "Indigo", "نيلي", Color(0xFF4F5BD5)),
            M3AccentPreset("emerald", "Emerald", "زمردي", Color(0xFF1A7A58)),
            M3AccentPreset("ocean", "Sapphire", "ياقوتي", Color(0xFF0B679E)),
            M3AccentPreset("violet", "Violet", "بنفسجي", Color(0xFF7B4AC2)),
            M3AccentPreset("crimson", "Crimson", "قرمزي", Color(0xFFB0344C)),
            M3AccentPreset("amber", "Amber", "كهرماني", Color(0xFFB86B11)),
            M3AccentPreset("slate", "Titanium", "تيتانيوم", Color(0xFF4A5868)),
            M3AccentPreset("coral", "Coral", "مرجاني", Color(0xFFE05638)),
            M3AccentPreset("rose", "Rose", "وردي", Color(0xFFD63384)),
            M3AccentPreset("gold", "Gold", "ذهبي", Color(0xFFD4AF37)),
            M3AccentPreset("mint", "Mint", "نعناعي", Color(0xFF20C997)),
            M3AccentPreset("teal", "Teal", "تيركواز", Color(0xFF0D9488)),
            M3AccentPreset("cyan", "Cyan", "سماوي", Color(0xFF0EA5E9)),
            M3AccentPreset("purple", "Purple", "أرجواني", Color(0xFF9333EA)),
            M3AccentPreset("olive", "Olive", "زيتوني", Color(0xFF65A30D)),
            M3AccentPreset("peach", "Peach", "خوخي", Color(0xFFFB923C)),
            M3AccentPreset("obsidian", "Obsidian", "أسود فاحم", Color(0xFF121212)),
            M3AccentPreset("snow", "Snow", "أبيض نقي", Color(0xFFF2F4F8)),
        )

    fun customKeyFor(color: Color): String {
        val rgb = color.toArgb() and 0xFFFFFF
        return "$CUSTOM_PREFIX#${String.format("%06X", rgb)}"
    }

    fun isCustomKey(key: String): Boolean = key.startsWith(CUSTOM_PREFIX)

    fun resolveSeedColor(key: String): Color? {
        if (key.isBlank() || key == KEY_DYNAMIC) return null
        if (key.startsWith(CUSTOM_PREFIX)) {
            val hex = key.removePrefix(CUSTOM_PREFIX).trim()
            return runCatching { Color(android.graphics.Color.parseColor(hex)) }.getOrNull()
        }
        return presets.find { it.key == key }?.seed
    }

    fun colorFromHue(hueDeg: Float, saturation: Float = 0.62f, lightness: Float = 0.44f): Color =
        hslToColor(
            h = ((hueDeg % 360f) + 360f) % 360f,
            s = saturation.coerceIn(0f, 1f),
            l = lightness.coerceIn(0f, 1f),
        )

    fun hueFromColor(color: Color): Float = colorToHsl(color)[0]

    /**
     * Generates a balanced, high-contrast Material 3 tonal [ColorScheme] from any seed color.
     */
    fun buildColorScheme(seed: Color, isDark: Boolean): ColorScheme {
        val hsl = colorToHsl(seed)
        val h = hsl[0]
        val baseSat = hsl[1].coerceIn(0.18f, 0.78f)
        val secHue = (h + 18f) % 360f
        val terHue = (h + 52f) % 360f
        val neutralSat = (baseSat * 0.14f).coerceIn(0.03f, 0.11f)

        return if (isDark) {
            darkColorScheme(
                primary = hslToColor(h, (baseSat * 0.92f).coerceIn(0.32f, 0.85f), 0.76f),
                onPrimary = hslToColor(h, (baseSat * 0.85f).coerceIn(0.28f, 0.80f), 0.16f),
                primaryContainer = hslToColor(h, (baseSat * 0.74f).coerceIn(0.24f, 0.72f), 0.25f),
                onPrimaryContainer = hslToColor(h, (baseSat * 0.82f).coerceIn(0.30f, 0.85f), 0.90f),
                secondary = hslToColor(secHue, (baseSat * 0.38f).coerceIn(0.12f, 0.36f), 0.76f),
                onSecondary = hslToColor(secHue, (baseSat * 0.36f).coerceIn(0.12f, 0.34f), 0.18f),
                secondaryContainer = hslToColor(secHue, (baseSat * 0.34f).coerceIn(0.10f, 0.30f), 0.24f),
                onSecondaryContainer = hslToColor(secHue, (baseSat * 0.38f).coerceIn(0.14f, 0.38f), 0.90f),
                tertiary = hslToColor(terHue, (baseSat * 0.56f).coerceIn(0.18f, 0.52f), 0.78f),
                onTertiary = hslToColor(terHue, (baseSat * 0.50f).coerceIn(0.16f, 0.48f), 0.18f),
                tertiaryContainer = hslToColor(terHue, (baseSat * 0.42f).coerceIn(0.14f, 0.40f), 0.26f),
                onTertiaryContainer = hslToColor(terHue, (baseSat * 0.50f).coerceIn(0.18f, 0.52f), 0.90f),
                background = hslToColor(h, neutralSat, 0.065f),
                onBackground = hslToColor(h, neutralSat * 0.7f, 0.91f),
                surface = hslToColor(h, neutralSat, 0.065f),
                onSurface = hslToColor(h, neutralSat * 0.7f, 0.91f),
                surfaceVariant = hslToColor(h, neutralSat * 1.15f, 0.20f),
                onSurfaceVariant = hslToColor(h, neutralSat * 0.9f, 0.76f),
                outline = hslToColor(h, neutralSat * 0.85f, 0.54f),
                outlineVariant = hslToColor(h, neutralSat * 0.95f, 0.22f),
                error = Color(0xFFFFB4AB),
                onError = Color(0xFF690005),
                errorContainer = Color(0xFF93000A),
                onErrorContainer = Color(0xFFFFDAD6),
                surfaceContainerLowest = hslToColor(h, neutralSat, 0.045f),
                surfaceContainerLow = hslToColor(h, neutralSat, 0.088f),
                surfaceContainer = hslToColor(h, neutralSat, 0.112f),
                surfaceContainerHigh = hslToColor(h, neutralSat, 0.142f),
                surfaceContainerHighest = hslToColor(h, neutralSat, 0.176f),
            )
        } else {
            lightColorScheme(
                primary = hslToColor(h, (baseSat * 0.95f).coerceIn(0.30f, 0.82f), 0.36f),
                onPrimary = Color.White,
                primaryContainer = hslToColor(h, (baseSat * 0.76f).coerceIn(0.24f, 0.78f), 0.88f),
                onPrimaryContainer = hslToColor(h, (baseSat * 0.85f).coerceIn(0.28f, 0.80f), 0.14f),
                secondary = hslToColor(secHue, (baseSat * 0.34f).coerceIn(0.10f, 0.32f), 0.38f),
                onSecondary = Color.White,
                secondaryContainer = hslToColor(secHue, (baseSat * 0.36f).coerceIn(0.12f, 0.36f), 0.90f),
                onSecondaryContainer = hslToColor(secHue, (baseSat * 0.36f).coerceIn(0.12f, 0.36f), 0.15f),
                tertiary = hslToColor(terHue, (baseSat * 0.50f).coerceIn(0.16f, 0.48f), 0.40f),
                onTertiary = Color.White,
                tertiaryContainer = hslToColor(terHue, (baseSat * 0.48f).coerceIn(0.16f, 0.48f), 0.90f),
                onTertiaryContainer = hslToColor(terHue, (baseSat * 0.48f).coerceIn(0.16f, 0.48f), 0.16f),
                background = hslToColor(h, neutralSat * 0.7f, 0.975f),
                onBackground = hslToColor(h, neutralSat, 0.11f),
                surface = hslToColor(h, neutralSat * 0.7f, 0.975f),
                onSurface = hslToColor(h, neutralSat, 0.11f),
                surfaceVariant = hslToColor(h, neutralSat * 0.9f, 0.90f),
                onSurfaceVariant = hslToColor(h, neutralSat * 0.95f, 0.30f),
                outline = hslToColor(h, neutralSat * 0.85f, 0.48f),
                outlineVariant = hslToColor(h, neutralSat * 0.85f, 0.80f),
                error = Color(0xFFBA1A1A),
                onError = Color.White,
                errorContainer = Color(0xFFFFDAD6),
                onErrorContainer = Color(0xFF410002),
                surfaceContainerLowest = Color.White,
                surfaceContainerLow = hslToColor(h, neutralSat * 0.65f, 0.955f),
                surfaceContainer = hslToColor(h, neutralSat * 0.7f, 0.935f),
                surfaceContainerHigh = hslToColor(h, neutralSat * 0.75f, 0.910f),
                surfaceContainerHighest = hslToColor(h, neutralSat * 0.8f, 0.882f),
            )
        }
    }

    private fun colorToHsl(color: Color): FloatArray {
        val r = color.red
        val g = color.green
        val b = color.blue
        val maxC = max(r, max(g, b))
        val minC = min(r, min(g, b))
        val delta = maxC - minC
        val l = (maxC + minC) / 2f
        val s =
            if (delta == 0f) 0f
            else delta / (1f - abs(2f * l - 1f))
        val h =
            when {
                delta == 0f -> 0f
                maxC == r -> 60f * (((g - b) / delta) % 6f)
                maxC == g -> 60f * (((b - r) / delta) + 2f)
                else -> 60f * (((r - g) / delta) + 4f)
            }
        return floatArrayOf(((h % 360f) + 360f) % 360f, s.coerceIn(0f, 1f), l.coerceIn(0f, 1f))
    }

    private fun hslToColor(h: Float, s: Float, l: Float): Color {
        val c = (1f - abs(2f * l - 1f)) * s
        val x = c * (1f - abs(((h / 60f) % 2f) - 1f))
        val m = l - c / 2f
        val (r1, g1, b1) =
            when {
                h < 60f -> Triple(c, x, 0f)
                h < 120f -> Triple(x, c, 0f)
                h < 180f -> Triple(0f, c, x)
                h < 240f -> Triple(0f, x, c)
                h < 300f -> Triple(x, 0f, c)
                else -> Triple(c, 0f, x)
            }
        return Color(
            red = ((r1 + m).coerceIn(0f, 1f) * 255f).roundToInt(),
            green = ((g1 + m).coerceIn(0f, 1f) * 255f).roundToInt(),
            blue = ((b1 + m).coerceIn(0f, 1f) * 255f).roundToInt(),
        )
    }
}
