package com.iregados.deckarr.core.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.TimeSource

private const val MIN_ITEM_WEIGHT = 0.5f
private const val MAX_EXPANDED_RATIO = 0.4f
private const val MIN_PRESS_DURATION_MS = 80L

@Composable
fun ExpressiveButtonGroup(
    itemCount: Int,
    modifier: Modifier = Modifier,
    spacing: Dp = 2.dp,
    expandedRatio: Float = 0.08f,
    isItemEnabled: (index: Int) -> Boolean = { true },
    itemContent: @Composable (
        index: Int,
        interactionSource: MutableInteractionSource,
        isPressed: Boolean,
    ) -> Unit,
) {
    if (itemCount <= 0) return

    val interactionSources = remember(itemCount) {
        List(itemCount) { MutableInteractionSource() }
    }
    val animationSpec = MaterialTheme.motionScheme.fastSpatialSpec<Float>()
    val pressedStates = BooleanArray(itemCount)
    val expansions = FloatArray(itemCount)

    for (index in 0 until itemCount) {
        key(index) {
            val isPressed = rememberPressedState(
                interactionSource = interactionSources[index],
                enabled = isItemEnabled(index),
            )
            val expansion by animateFloatAsState(
                targetValue = if (isPressed) 1f else 0f,
                animationSpec = animationSpec,
                label = "ExpressiveButtonGroupExpansion",
            )
            pressedStates[index] = isPressed
            expansions[index] = expansion
        }
    }

    val weights = calculateItemWeights(expansions, expandedRatio)

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(spacing.coerceAtLeast(0.dp)),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        for (index in 0 until itemCount) {
            key(index) {
                Box(
                    modifier = Modifier.weight(weights[index]),
                    propagateMinConstraints = true,
                ) {
                    itemContent(index, interactionSources[index], pressedStates[index])
                }
            }
        }
    }
}

@Composable
private fun rememberPressedState(
    interactionSource: InteractionSource,
    enabled: Boolean,
): Boolean {
    var isPressed by remember(interactionSource) { mutableStateOf(false) }

    LaunchedEffect(interactionSource, enabled) {
        if (!enabled) {
            isPressed = false
            return@LaunchedEffect
        }

        val activePresses = mutableListOf<PressInteraction.Press>()
        var pressStartMark = TimeSource.Monotonic.markNow()
        var releaseJob: Job? = null

        interactionSource.interactions.collect { interaction ->
            when (interaction) {
                is PressInteraction.Press -> {
                    releaseJob?.cancel()
                    if (activePresses.isEmpty()) {
                        pressStartMark = TimeSource.Monotonic.markNow()
                    }
                    activePresses.add(interaction)
                    isPressed = true
                }

                is PressInteraction.Release -> {
                    if (activePresses.remove(interaction.press) && activePresses.isEmpty()) {
                        releaseJob?.cancel()
                        val remainingMs =
                            MIN_PRESS_DURATION_MS - pressStartMark.elapsedNow().inWholeMilliseconds
                        if (remainingMs > 0L) {
                            releaseJob = this@LaunchedEffect.launch {
                                delay(remainingMs.milliseconds)
                                isPressed = false
                            }
                        } else {
                            isPressed = false
                        }
                    }
                }

                is PressInteraction.Cancel -> {
                    if (activePresses.remove(interaction.press) && activePresses.isEmpty()) {
                        releaseJob?.cancel()
                        isPressed = false
                    }
                }
            }
        }
    }

    return enabled && isPressed
}

private fun calculateItemWeights(
    expansions: FloatArray,
    expandedRatio: Float,
): FloatArray {
    val count = expansions.size
    if (count <= 1) return FloatArray(count) { 1f }

    val weights = FloatArray(count) { 1f }
    val ratio = expandedRatio.coerceIn(0f, MAX_EXPANDED_RATIO)

    for (index in expansions.indices) {
        val delta = expansions[index] * ratio
        if (delta == 0f) continue
        weights[index] += delta
        when (index) {
            0 -> weights[1] -= delta
            expansions.lastIndex -> weights[expansions.lastIndex - 1] -= delta
            else -> {
                weights[index - 1] -= delta / 2f
                weights[index + 1] -= delta / 2f
            }
        }
    }

    for (index in weights.indices) {
        weights[index] = weights[index].coerceAtLeast(MIN_ITEM_WEIGHT)
    }
    return weights
}
