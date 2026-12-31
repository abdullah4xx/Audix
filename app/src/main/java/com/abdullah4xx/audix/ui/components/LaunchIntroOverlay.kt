package com.abdullah4xx.audix.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.abdullah4xx.audix.R
import com.abdullah4xx.audix.ui.theme.AppVisualStyle
import com.abdullah4xx.audix.ui.theme.LocalAppVisualStyle
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Ultra-clean, minimal launch screen used uniformly across Material 3, Liquid Glass, and Inklet.
 * Pairs the fixed app mark with the flowing Caveat wordmark signature.
 */
@Composable
fun LaunchIntroOverlay(
    reduceMotion: Boolean,
    isDark: Boolean,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier,
    @Suppress("UNUSED_PARAMETER") style: AppVisualStyle = LocalAppVisualStyle.current,
) {
    val lockedDark = remember { isDark }
    val bg = if (lockedDark) Color(0xFF0A0B0E) else Color(0xFFF8F9FB)
    val ink = if (lockedDark) Color(0xFFF2F4F8) else Color(0xFF14161B)

    val contentAlpha = remember { Animatable(if (reduceMotion) 1f else 0f) }
    val contentScale = remember { Animatable(if (reduceMotion) 1f else 0.92f) }
    val wordmarkShift = remember { Animatable(if (reduceMotion) 0f else 12f) }
    val exitAlpha = remember { Animatable(1f) }

    LaunchedEffect(reduceMotion) {
        if (reduceMotion) {
            delay(280L)
            exitAlpha.animateTo(0f, tween(140))
            onFinished()
            return@LaunchedEffect
        }
        val ease = CubicBezierEasing(0.2f, 0.9f, 0.2f, 1f)
        launch { contentAlpha.animateTo(1f, tween(340, easing = ease)) }
        launch { contentScale.animateTo(1f, tween(460, easing = ease)) }
        launch { wordmarkShift.animateTo(0f, tween(420, easing = ease)) }
        delay(680L)
        exitAlpha.animateTo(0f, tween(220, easing = FastOutSlowInEasing))
        onFinished()
    }

    val iconRes =
        if (lockedDark) R.drawable.auxio_ink_icon_dark
        else R.drawable.auxio_ink_icon_art_1798451257212

    Box(
        modifier =
            modifier
                .fillMaxSize()
                .graphicsLayer { alpha = exitAlpha.value.coerceIn(0f, 1f) }
                .background(bg),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier =
                Modifier.graphicsLayer {
                    alpha = contentAlpha.value.coerceIn(0f, 1f)
                    scaleX = contentScale.value
                    scaleY = contentScale.value
                },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Image(
                painter = painterResource(iconRes),
                contentDescription = stringResource(R.string.app_name),
                contentScale = ContentScale.Crop,
                modifier =
                    Modifier
                        .size(84.dp)
                        .clip(RoundedCornerShape(24.dp)),
            )
            Spacer(modifier = Modifier.height(18.dp))
            Text(
                text = stringResource(R.string.app_name),
                style =
                    MaterialTheme.typography.displaySmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 36.sp,
                        letterSpacing = 0.5.sp,
                    ),
                color = ink,
                modifier = Modifier.graphicsLayer { translationY = wordmarkShift.value },
            )
        }
    }
}
