package com.iregados.deckarr.feature.image_viewer.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.Velocity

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
