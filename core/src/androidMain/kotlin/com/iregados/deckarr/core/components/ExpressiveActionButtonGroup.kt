package com.iregados.deckarr.core.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

private val PRESSED_CORNER_RADIUS = 8.dp

@Composable
fun ExpressiveActionButtonGroup(
    items: List<ExpressiveActionButtonItem>,
    modifier: Modifier = Modifier,
    buttonHeight: Dp = 48.dp,
    spacing: Dp = 8.dp,
    expandedRatio: Float = 0.15f,
) {
    if (items.isEmpty()) return

    val restCornerRadius = buttonHeight / 2
    val pressedCornerRadius = PRESSED_CORNER_RADIUS.coerceAtMost(restCornerRadius)

    ExpressiveButtonGroup(
        itemCount = items.size,
        modifier = modifier.height(buttonHeight),
        spacing = spacing,
        expandedRatio = expandedRatio,
        isItemEnabled = { index -> items[index].enabled && !items[index].isLoading },
    ) { index, interactionSource, isPressed ->
        val item = items[index]
        val animatedCornerRadius by animateDpAsState(
            targetValue = if (isPressed) pressedCornerRadius else restCornerRadius,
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
            modifier = Modifier.fillMaxHeight(),
            enabled = item.enabled && !item.isLoading,
            shape = RoundedCornerShape(animatedCornerRadius.coerceAtLeast(0.dp)),
            colors = colors,
            contentPadding = PaddingValues(horizontal = 8.dp),
            interactionSource = interactionSource,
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
