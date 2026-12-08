package com.iregados.deckarr.core.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

private const val MIN_ITEM_WEIGHT = 0.5f
private const val MAX_EXPANDED_RATIO = 0.4f

@Composable
fun ExpressiveButtonGroup(
    itemCount: Int,
    modifier: Modifier = Modifier,
    spacing: Dp = 2.dp,
    expandedRatio: Float = 0.08f,
    isItemInteractive: (index: Int) -> Boolean = { true },
    itemContent: @Composable (index: Int, itemState: ExpressiveButtonGroupItemState) -> Unit,
) {
    if (itemCount <= 0) return

    val interactionSources = remember(itemCount) {
        List(itemCount) { MutableInteractionSource() }
    }

    val pressedStates = BooleanArray(itemCount)
    for (index in 0 until itemCount) {
        key(index) {
            val isPressed by interactionSources[index].collectIsPressedAsState()
            pressedStates[index] = isPressed && isItemInteractive(index)
        }
    }

    val targetWeights = calculateButtonGroupWeights(
        pressedStates = pressedStates,
        expandedRatio = expandedRatio,
    )

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(spacing),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        for (index in 0 until itemCount) {
            key(index) {
                val animatedWeight by animateFloatAsState(
                    targetValue = targetWeights[index],
                    animationSpec = MaterialTheme.motionScheme.fastSpatialSpec<Float>(),
                    label = "ExpressiveButtonGroupWeight",
                )
                val interactionSource = interactionSources[index]
                val isPressed = pressedStates[index]
                val isFirst = index == 0
                val isLast = index == itemCount - 1
                val itemState = remember(interactionSource, isPressed, isFirst, isLast) {
                    ExpressiveButtonGroupItemState(
                        interactionSource = interactionSource,
                        isPressed = isPressed,
                        isFirst = isFirst,
                        isLast = isLast,
                    )
                }

                Box(
                    modifier = Modifier.weight(animatedWeight.coerceAtLeast(MIN_ITEM_WEIGHT)),
                    propagateMinConstraints = true,
                ) {
                    itemContent(index, itemState)
                }
            }
        }
    }
}

private fun calculateButtonGroupWeights(
    pressedStates: BooleanArray,
    expandedRatio: Float,
): FloatArray {
    val ratio = expandedRatio.coerceIn(0f, MAX_EXPANDED_RATIO)
    val deltas = FloatArray(pressedStates.size)

    if (pressedStates.size > 1) {
        for (index in pressedStates.indices) {
            if (pressedStates[index]) {
                deltas[index] += ratio
                when (index) {
                    0 -> deltas[1] -= ratio
                    pressedStates.lastIndex -> deltas[pressedStates.lastIndex - 1] -= ratio
                    else -> {
                        deltas[index - 1] -= ratio / 2f
                        deltas[index + 1] -= ratio / 2f
                    }
                }
            }
        }
    }

    return FloatArray(pressedStates.size) { index ->
        (1f + deltas[index]).coerceAtLeast(MIN_ITEM_WEIGHT)
    }
}
