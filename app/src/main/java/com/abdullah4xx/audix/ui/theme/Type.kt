package com.abdullah4xx.audix.ui.theme

import android.content.Context
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.material3.Typography
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.AndroidFont
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontLoadingStrategy
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.abdullah4xx.audix.R

/**
 * Bilingual custom typography engine pairing Caveat (English/Latin) with Aref Ruqaa (Arabic).
 * On API 29+, builds a single native fallback chain so English renders in Caveat and Arabic
 * automatically renders in Aref Ruqaa even within mixed-script strings.
 */
object AudixFonts {
    @Volatile
    private var cachedBilingualFamily: FontFamily? = null

    private val latinFallbackFamily: FontFamily by lazy {
        FontFamily(
            Font(R.font.caveat, FontWeight.Normal),
            Font(R.font.caveat_bold, FontWeight.Bold),
        )
    }

    private val arabicFallbackFamily: FontFamily by lazy {
        FontFamily(
            Font(R.font.aref_ruqaa, FontWeight.Normal),
            Font(R.font.aref_ruqaa_bold, FontWeight.Bold),
        )
    }

    fun resolve(context: Context, isArabicLocale: Boolean): FontFamily {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            cachedBilingualFamily?.let { return it }
            val created =
                runCatching {
                    FontFamily(
                        BilingualScriptFont(
                            weight = FontWeight.Normal,
                            latinResId = R.font.caveat,
                            arabicResId = R.font.aref_ruqaa,
                        ),
                        BilingualScriptFont(
                            weight = FontWeight.Bold,
                            latinResId = R.font.caveat_bold,
                            arabicResId = R.font.aref_ruqaa_bold,
                        ),
                    )
                }.getOrNull()
            if (created != null) {
                cachedBilingualFamily = created
                return created
            }
        }
        return if (isArabicLocale) arabicFallbackFamily else latinFallbackFamily
    }

    @RequiresApi(Build.VERSION_CODES.Q)
    internal fun buildNativeBilingualTypeface(
        context: Context,
        latinResId: Int,
        arabicResId: Int,
    ): android.graphics.Typeface? =
        runCatching {
            val res = context.resources
            val latinFamily =
                android.graphics.fonts.FontFamily.Builder(
                    android.graphics.fonts.Font.Builder(res, latinResId).build(),
                ).build()
            val arabicFamily =
                android.graphics.fonts.FontFamily.Builder(
                    android.graphics.fonts.Font.Builder(res, arabicResId).build(),
                ).build()
            android.graphics.Typeface.CustomFallbackBuilder(latinFamily)
                .addCustomFallback(arabicFamily)
                .setSystemFallback("sans-serif")
                .build()
        }.getOrNull()

    private class BilingualScriptFont(
        override val weight: FontWeight,
        private val latinResId: Int,
        private val arabicResId: Int,
    ) : AndroidFont(
            loadingStrategy = FontLoadingStrategy.Blocking,
            typefaceLoader =
                object : TypefaceLoader {
                    override fun loadBlocking(
                        context: Context,
                        font: AndroidFont,
                    ): android.graphics.Typeface? =
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                            buildNativeBilingualTypeface(context, latinResId, arabicResId)
                        } else {
                            null
                        }

                    override suspend fun awaitLoad(
                        context: Context,
                        font: AndroidFont,
                    ): android.graphics.Typeface? = loadBlocking(context, font)
                },
            variationSettings = FontVariation.Settings(),
        ) {
        override val style: FontStyle = FontStyle.Normal

        override fun equals(other: Any?): Boolean {
            if (this === other) return true
            if (other !is BilingualScriptFont) return false
            return weight == other.weight && latinResId == other.latinResId && arabicResId == other.arabicResId
        }

        override fun hashCode(): Int {
            var result = weight.hashCode()
            result = 31 * result + latinResId
            result = 31 * result + arabicResId
            return result
        }
    }
}

private val DefaultBilingualPreviewFamily =
    FontFamily(
        Font(R.font.caveat, FontWeight.Normal),
        Font(R.font.caveat_bold, FontWeight.Bold),
    )

/**
 * Shared readable scale calibrated for expressive scripts (Caveat + Aref Ruqaa):
 * generous line height prevents clipping tall calligraphic ascenders/descenders and
 * zero letterSpacing preserves connected cursive Arabic & Latin letter joins.
 */
fun createAudixTypography(fontFamily: FontFamily = DefaultBilingualPreviewFamily): Typography =
    Typography(
        displayLarge =
            TextStyle(
                fontFamily = fontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 46.sp,
                lineHeight = 56.sp,
            ),
        displayMedium =
            TextStyle(
                fontFamily = fontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 38.sp,
                lineHeight = 48.sp,
            ),
        displaySmall =
            TextStyle(
                fontFamily = fontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 34.sp,
                lineHeight = 44.sp,
            ),
        headlineLarge =
            TextStyle(
                fontFamily = fontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 30.sp,
                lineHeight = 40.sp,
            ),
        headlineMedium =
            TextStyle(
                fontFamily = fontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 26.sp,
                lineHeight = 35.sp,
            ),
        headlineSmall =
            TextStyle(
                fontFamily = fontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 23.sp,
                lineHeight = 31.sp,
            ),
        titleLarge =
            TextStyle(
                fontFamily = fontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 21.sp,
                lineHeight = 29.sp,
            ),
        titleMedium =
            TextStyle(
                fontFamily = fontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 18.sp,
                lineHeight = 25.sp,
            ),
        titleSmall =
            TextStyle(
                fontFamily = fontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp,
                lineHeight = 23.sp,
            ),
        bodyLarge =
            TextStyle(
                fontFamily = fontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 17.sp,
                lineHeight = 25.sp,
            ),
        bodyMedium =
            TextStyle(
                fontFamily = fontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 15.5.sp,
                lineHeight = 23.sp,
            ),
        bodySmall =
            TextStyle(
                fontFamily = fontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 14.sp,
                lineHeight = 21.sp,
            ),
        labelLarge =
            TextStyle(
                fontFamily = fontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.5.sp,
                lineHeight = 22.sp,
            ),
        labelMedium =
            TextStyle(
                fontFamily = fontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.5.sp,
                lineHeight = 19.sp,
                fontFeatureSettings = "tnum",
            ),
        labelSmall =
            TextStyle(
                fontFamily = fontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 12.5.sp,
                lineHeight = 17.sp,
                fontFeatureSettings = "tnum",
            ),
    )

val AuxioTypography = createAudixTypography()
