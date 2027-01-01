package com.abdullah4xx.audix.ui.theme

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * Legacy icon bridge kept source-compatible without bundling unused Phosphor vector packs
 * (~9,000+ classes). Falls back cleanly to crisp geometric Canvas icons.
 */
@Composable
internal fun BlurPhosphorIconImpl(
    icon: AuxioIcon,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    tint: Color,
) {
    Canvas(
        modifier = modifier.size(24.dp),
    ) {
        drawLinearGeometricIcon(
            icon = icon,
            tint = tint,
            strokeWidthDp = 1.75f,
            filledAccent = false,
        )
    }
}
