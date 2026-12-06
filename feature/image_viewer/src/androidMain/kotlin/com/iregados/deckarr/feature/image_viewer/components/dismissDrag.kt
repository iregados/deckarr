package com.iregados.deckarr.feature.image_viewer.components

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.input.pointer.util.addPointerInputChange
import androidx.compose.ui.unit.Velocity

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
