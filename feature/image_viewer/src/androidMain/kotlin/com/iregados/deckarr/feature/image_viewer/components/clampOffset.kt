package com.iregados.deckarr.feature.image_viewer.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import kotlin.math.max

internal fun clampOffset(
    offset: Offset,
    scale: Float,
    imageSize: Size,
    viewport: Size,
): Offset {
    if (
        imageSize.width <= 0f ||
        imageSize.height <= 0f ||
        !viewport.width.isFinite() ||
        !viewport.height.isFinite()
    ) {
        return Offset.Zero
    }

    val maxX = max(0f, (imageSize.width * scale - viewport.width) / 2f)
    val maxY = max(0f, (imageSize.height * scale - viewport.height) / 2f)

    return Offset(
        x = offset.x.coerceIn(-maxX, maxX),
        y = offset.y.coerceIn(-maxY, maxY),
    )
}
