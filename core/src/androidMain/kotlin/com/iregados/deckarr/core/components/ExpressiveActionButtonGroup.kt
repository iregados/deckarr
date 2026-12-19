package com.iregados.deckarr.core.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

private val PRESSED_CORNER_RADIUS = 8.dp

@Immutable
data class ExpressiveActionButtonItem(
    val icon: ImageVector,
    val contentDescription: String?,
    val onClick: () -> Unit,
    val enabled: Boolean = true,
    val isLoading: Boolean = false,
    val style: DeckarrButtonStyle = DeckarrButtonStyle.Tonal,
)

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

        DeckarrButton(
            onClick = item.onClick,
            modifier = Modifier.fillMaxHeight(),
            enabled = item.enabled,
            isLoading = item.isLoading,
            style = item.style,
            shape = RoundedCornerShape(animatedCornerRadius.coerceAtLeast(0.dp)),
            contentPadding = PaddingValues(horizontal = 8.dp),
            interactionSource = interactionSource,
        ) {
            Icon(
                imageVector = item.icon,
                contentDescription = item.contentDescription,
                modifier = Modifier.size(24.dp),
            )
        }
    }
}
