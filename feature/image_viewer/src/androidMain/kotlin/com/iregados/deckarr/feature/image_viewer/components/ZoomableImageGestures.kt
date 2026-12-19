package com.iregados.deckarr.feature.image_viewer.components

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.input.pointer.util.addPointerInputChange
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.util.lerp
import kotlin.math.max
import kotlin.math.roundToInt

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

internal fun shouldDismissDrag(
    offset: Offset,
    velocity: Velocity,
    dismissThresholdPx: Float,
    minFlingDistancePx: Float,
    minFlingVelocityPx: Float,
): Boolean {
    val dragDistance = offset.getDistance()
    if (dragDistance >= dismissThresholdPx) return true
    if (dragDistance < minFlingDistancePx) return false

    val directionalVelocity = ((velocity.x * offset.x) + (velocity.y * offset.y)) / dragDistance
    return directionalVelocity >= minFlingVelocityPx
}

@Composable
internal fun Modifier.dismissDrag(
    enabled: () -> Boolean,
    onDrag: (Offset) -> Unit,
    onDragCanceled: () -> Unit,
    onDragStopped: (Velocity) -> Unit,
): Modifier {
    val currentEnabled by rememberUpdatedState(enabled)
    val currentOnDrag by rememberUpdatedState(onDrag)
    val currentOnDragCanceled by rememberUpdatedState(onDragCanceled)
    val currentOnDragStopped by rememberUpdatedState(onDragStopped)

    return pointerInput(Unit) {
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false)
            val start = down.position
            var dragging = false
            var lastPosition = start
            val velocityTracker = VelocityTracker()

            while (true) {
                val event = awaitPointerEvent()
                val tracked = event.changes.firstOrNull { it.id == down.id }
                if (tracked == null || !tracked.pressed) break

                // A second finger means the gesture belongs to pinch-to-zoom: give it up
                // without consuming anything, or `transformable` cancels the pinch.
                if (event.changes.count { it.pressed } > 1) {
                    if (dragging) currentOnDragCanceled()
                    return@awaitEachGesture
                }

                if (dragging) {
                    tracked.consume()
                    val delta = tracked.position - lastPosition
                    lastPosition = tracked.position
                    velocityTracker.addPointerInputChange(tracked)
                    if (delta != Offset.Zero) currentOnDrag(delta)
                } else {
                    val crossedTouchSlop =
                        (tracked.position - start).getDistance() > viewConfiguration.touchSlop
                    if (!currentEnabled() || !crossedTouchSlop) continue

                    dragging = true
                    lastPosition = tracked.position
                    velocityTracker.addPointerInputChange(tracked)
                    tracked.consume()
                }
            }

            if (dragging) currentOnDragStopped(velocityTracker.calculateVelocity())
        }
    }
}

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
