package com.iregados.deckarr.feature.image_viewer.components

import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.layout
import androidx.compose.ui.util.lerp
import kotlin.math.roundToInt

internal fun Modifier.dismissableLayout(
    dismissOffset: () -> Offset,
    viewportHeight: () -> Float,
    minScale: Float,
): Modifier = layout { measurable, constraints ->
    val currentOffset = dismissOffset()
    val progress = calculateDismissProgress(currentOffset, viewportHeight())
    val dismissScale = lerp(1f, minScale, progress)
    val maxWidth = if (constraints.hasBoundedWidth) {
        (constraints.maxWidth * dismissScale).roundToInt()
            .coerceIn(constraints.minWidth, constraints.maxWidth)
    } else {
        constraints.maxWidth
    }
    val maxHeight = if (constraints.hasBoundedHeight) {
        (constraints.maxHeight * dismissScale).roundToInt()
            .coerceIn(constraints.minHeight, constraints.maxHeight)
    } else {
        constraints.maxHeight
    }
    val placeable = measurable.measure(
        constraints.copy(maxWidth = maxWidth, maxHeight = maxHeight),
    )
    layout(placeable.width, placeable.height) {
        placeable.place(
            x = currentOffset.x.roundToInt(),
            y = currentOffset.y.roundToInt(),
        )
    }
}

internal fun calculateDismissProgress(
    dismissOffset: Offset,
    viewportHeight: Float,
): Float {
    if (viewportHeight <= 0f) return 0f
    return (dismissOffset.getDistance() / viewportHeight).coerceIn(0f, 1f)
}
