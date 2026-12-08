package com.iregados.deckarr.core.components

import android.os.SystemClock
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

private val PRESSED_CORNER_RADIUS = 8.dp
private const val MIN_PRESS_ANIMATION_MS = 140L
private const val MIN_BUTTON_WEIGHT = 0.5f

@Composable
fun ExpressiveActionButtonGroup(
    items: List<ExpressiveActionButtonItem>,
    modifier: Modifier = Modifier,
    buttonHeight: Dp = 48.dp,
    spacing: Dp = 8.dp,
    expandedRatio: Float = 0.15f,
) {
    if (items.isEmpty()) return

    val interactionSources = remember(items.size) {
        List(items.size) { MutableInteractionSource() }
    }

    val activeStates = BooleanArray(items.size)
    for (index in items.indices) {
        key(index) {
            val item = items[index]
            val isPressed by interactionSources[index].collectIsPressedAsState()
            var isActive by remember(items.size) { mutableStateOf(false) }
            var pressStartTimeMs by remember(items.size) { mutableLongStateOf(0L) }

            LaunchedEffect(isPressed, item.enabled, item.isLoading) {
                if (isPressed && item.enabled && !item.isLoading) {
                    pressStartTimeMs = SystemClock.uptimeMillis()
                    isActive = true
                } else if (isActive) {
                    val elapsed = SystemClock.uptimeMillis() - pressStartTimeMs
                    val remaining = MIN_PRESS_ANIMATION_MS - elapsed
                    if (remaining > 0L) {
                        delay(remaining.milliseconds)
                    }
                    isActive = false
                }
            }

            activeStates[index] = isActive
        }
    }

    val weightDeltas = FloatArray(items.size)
    if (items.size > 1) {
        for (index in items.indices) {
            if (activeStates[index]) {
                weightDeltas[index] += expandedRatio
                when (index) {
                    0 -> weightDeltas[1] -= expandedRatio
                    items.lastIndex -> weightDeltas[items.lastIndex - 1] -= expandedRatio
                    else -> {
                        weightDeltas[index - 1] -= expandedRatio / 2f
                        weightDeltas[index + 1] -= expandedRatio / 2f
                    }
                }
            }
        }
    }

    val restCornerRadius = buttonHeight / 2
    val pressedCornerRadius = PRESSED_CORNER_RADIUS.coerceAtMost(restCornerRadius)

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(spacing),
    ) {
        for (index in items.indices) {
            key(index) {
                val item = items[index]
                val targetWeight = (1f + weightDeltas[index]).coerceAtLeast(MIN_BUTTON_WEIGHT)
                val targetCornerRadius = if (activeStates[index]) {
                    pressedCornerRadius
                } else {
                    restCornerRadius
                }

                val animatedWeight by animateFloatAsState(
                    targetValue = targetWeight,
                    animationSpec = MaterialTheme.motionScheme.fastSpatialSpec<Float>(),
                    label = "expressiveActionButtonWeight",
                )
                val animatedCornerRadius by animateDpAsState(
                    targetValue = targetCornerRadius,
                    animationSpec = MaterialTheme.motionScheme.fastSpatialSpec<Dp>(),
                    label = "expressiveActionButtonCornerRadius",
                )

                val baseColors = when (item.style) {
                    ExpressiveActionButtonStyle.Tonal -> ButtonDefaults.filledTonalButtonColors()
                    ExpressiveActionButtonStyle.Primary -> ButtonDefaults.buttonColors()
                    ExpressiveActionButtonStyle.Destructive -> ButtonDefaults.filledTonalButtonColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer,
                        contentColor = MaterialTheme.colorScheme.onErrorContainer,
                    )
                }
                val colors = if (item.isLoading) {
                    baseColors.copy(
                        disabledContainerColor = baseColors.containerColor,
                        disabledContentColor = baseColors.contentColor,
                    )
                } else {
                    baseColors
                }

                Button(
                    onClick = item.onClick,
                    modifier = Modifier
                        .weight(animatedWeight.coerceAtLeast(MIN_BUTTON_WEIGHT))
                        .height(buttonHeight),
                    enabled = item.enabled && !item.isLoading,
                    shape = RoundedCornerShape(animatedCornerRadius.coerceAtLeast(0.dp)),
                    colors = colors,
                    contentPadding = PaddingValues(horizontal = 8.dp),
                    interactionSource = interactionSources[index],
                ) {
                    if (item.isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = LocalContentColor.current,
                            strokeWidth = 2.dp,
                        )
                    } else {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = item.contentDescription,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                }
            }
        }
    }
}
