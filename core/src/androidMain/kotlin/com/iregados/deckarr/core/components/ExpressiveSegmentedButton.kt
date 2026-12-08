package com.iregados.deckarr.core.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun ExpressiveSegmentedButton(
    selected: Boolean,
    onClick: () -> Unit,
    itemState: ExpressiveButtonGroupItemState,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    outerCornerRadius: Dp = 22.dp,
    innerCornerRadius: Dp = 8.dp,
    pressedCornerRadius: Dp = 8.dp,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerHigh,
    selectedContainerColor: Color = MaterialTheme.colorScheme.secondaryContainer,
    contentColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    selectedContentColor: Color = MaterialTheme.colorScheme.onSecondaryContainer,
    content: @Composable RowScope.() -> Unit,
) {
    val resolvedInnerCorner = innerCornerRadius.coerceAtMost(outerCornerRadius)
    val resolvedPressedCorner = pressedCornerRadius.coerceAtMost(outerCornerRadius)

    val startCorner by animateDpAsState(
        targetValue = when {
            itemState.isPressed -> resolvedPressedCorner
            selected || itemState.isFirst -> outerCornerRadius
            else -> resolvedInnerCorner
        },
        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec<Dp>(),
        label = "ExpressiveSegmentedButtonStartCorner",
    )
    val endCorner by animateDpAsState(
        targetValue = when {
            itemState.isPressed -> resolvedPressedCorner
            selected || itemState.isLast -> outerCornerRadius
            else -> resolvedInnerCorner
        },
        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec<Dp>(),
        label = "ExpressiveSegmentedButtonEndCorner",
    )
    val animatedContainerColor by animateColorAsState(
        targetValue = when {
            !enabled -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
            selected -> selectedContainerColor
            else -> containerColor
        },
        animationSpec = MaterialTheme.motionScheme.fastEffectsSpec<Color>(),
        label = "ExpressiveSegmentedButtonContainerColor",
    )
    val animatedContentColor by animateColorAsState(
        targetValue = when {
            !enabled -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
            selected -> selectedContentColor
            else -> contentColor
        },
        animationSpec = MaterialTheme.motionScheme.fastEffectsSpec<Color>(),
        label = "ExpressiveSegmentedButtonContentColor",
    )

    val safeStart = startCorner.coerceAtLeast(0.dp)
    val safeEnd = endCorner.coerceAtLeast(0.dp)

    Surface(
        selected = selected,
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        shape = RoundedCornerShape(
            topStart = safeStart,
            bottomStart = safeStart,
            topEnd = safeEnd,
            bottomEnd = safeEnd,
        ),
        color = animatedContainerColor,
        contentColor = animatedContentColor,
        interactionSource = itemState.interactionSource,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
            content = content,
        )
    }
}
