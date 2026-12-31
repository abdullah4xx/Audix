package com.abdullah4xx.audix.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.abdullah4xx.audix.data.CustomWallpaperStore

/**
 * Static state holder kept for Blur Theme composition consistency.
 * Blur Theme uses a calm, motionless monochrome backdrop with zero colored waves.
 */
@Stable
class BlurAmbientState(
    val phaseA: State<Float>,
    val phaseB: State<Float>,
    val phaseC: State<Float>,
    val phaseD: State<Float>,
    val colorShift: State<Float>,
)

@Composable
fun rememberBlurAmbientState(active: Boolean): BlurAmbientState {
    return remember(active) {
        val zero = mutableFloatStateOf(0f)
        BlurAmbientState(zero, zero, zero, zero, zero)
    }
}

/**
 * Clean monochrome backdrop for Blur Theme across Light and Dark modes.
 * Renders the user's custom wallpaper when configured (with an adaptive readability veil),
 * otherwise renders a calm, strictly monochrome white/black gradient with zero colored waves.
 */
@Composable
fun BlurAmbientBackdrop(
    ambientState: BlurAmbientState?,
    modifier: Modifier = Modifier,
) {
    val d = LocalLiquidDarkProgress.current.coerceIn(0f, 1f)
    val wallpaperPath = LocalCustomWallpaperPath.current
    val hasCustomWallpaper = remember(wallpaperPath) { CustomWallpaperStore.resolveModel(wallpaperPath) != null }
    val topTone = lerp(BlurLightAmbientPalette.baseTop, BlurDarkAmbientPalette.baseTop, d)
    val midTone = lerp(BlurLightAmbientPalette.baseMid, BlurDarkAmbientPalette.baseMid, d)
    val bottomTone = lerp(BlurLightAmbientPalette.baseBottom, BlurDarkAmbientPalette.baseBottom, d)

    Box(
        modifier =
            modifier.background(
                Brush.verticalGradient(
                    0f to topTone,
                    0.5f to midTone,
                    1f to bottomTone,
                ),
            ),
    ) {
        if (hasCustomWallpaper) {
            CustomWallpaperBackdrop(modifier = Modifier.fillMaxSize())
        }
    }
}

/**
 * Renders either a bundled preset drawable or a user-selected wallpaper file with an
 * adaptive frosted readability veil tuned for both Light and Dark themes.
 */
@Composable
fun CustomWallpaperBackdrop(
    modifier: Modifier = Modifier,
    edgeVignetteScale: Float = 1f,
) {
    val wallpaperPath = LocalCustomWallpaperPath.current
    val wallpaperModel = remember(wallpaperPath) { CustomWallpaperStore.resolveModel(wallpaperPath) } ?: return
    val d = LocalLiquidDarkProgress.current.coerceIn(0f, 1f)
    val wallpaperDim = LocalCustomWallpaperDim.current.coerceIn(0f, 0.78f)
    val veilAlpha = CustomWallpaperStore.effectiveVeilAlpha(dim = wallpaperDim, darkProgress = d)
    val context = LocalContext.current
    val veilBase = lerp(Color(0xFFF3F5F9), Color(0xFF07090F), d)
    val topVignette = (0.14f + wallpaperDim * 0.28f * edgeVignetteScale).coerceIn(0f, 0.42f)
    val bottomVignette = (0.18f + wallpaperDim * 0.34f * edgeVignetteScale).coerceIn(0f, 0.48f)

    Box(modifier = modifier) {
        AsyncImage(
            model =
                remember(wallpaperModel, context) {
                    ImageRequest.Builder(context)
                        .data(wallpaperModel)
                        .allowHardware(false)
                        .crossfade(true)
                        .build()
                },
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .background(veilBase.copy(alpha = veilAlpha))
                    .background(
                        Brush.verticalGradient(
                            0f to veilBase.copy(alpha = topVignette),
                            0.48f to Color.Transparent,
                            1f to veilBase.copy(alpha = bottomVignette),
                        ),
                    ),
        )
    }
}

private fun lerp(a: Float, b: Float, t: Float): Float = a + (b - a) * t
