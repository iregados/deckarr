package com.iregados.deckarr.core.components

import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun <T> ExpressiveSegmentedButtonGroup(
    items: List<ExpressiveSegmentedButtonItem<T>>,
    selectedValue: T,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    buttonHeight: Dp = 44.dp,
    spacing: Dp = 2.dp,
    expandedRatio: Float = 0.08f,
    innerCornerRadius: Dp = 8.dp,
    pressedCornerRadius: Dp = 8.dp,
) {
    if (items.isEmpty()) return

    val outerCornerRadius = buttonHeight / 2
    val resolvedInnerCorner = innerCornerRadius.coerceAtMost(outerCornerRadius)
    val resolvedPressedCorner = pressedCornerRadius.coerceAtMost(outerCornerRadius)

    ExpressiveButtonGroup(
        itemCount = items.size,
        modifier = modifier
            .height(buttonHeight)
            .selectableGroup(),
        spacing = spacing,
        expandedRatio = expandedRatio,
        isItemEnabled = { index -> items[index].enabled },
    ) { index, interactionSource, isPressed ->
        val item = items[index]
        ExpressiveSegmentedButton(
            item = item,
            selected = item.value == selectedValue,
            isPressed = isPressed,
            isFirst = index == 0,
            isLast = index == items.lastIndex,
            outerCornerRadius = outerCornerRadius,
            innerCornerRadius = resolvedInnerCorner,
            pressedCornerRadius = resolvedPressedCorner,
            interactionSource = interactionSource,
            onClick = { onSelect(item.value) },
        )
    }
}

@Composable
private fun <T> ExpressiveSegmentedButton(
    item: ExpressiveSegmentedButtonItem<T>,
    selected: Boolean,
    isPressed: Boolean,
    isFirst: Boolean,
    isLast: Boolean,
    outerCornerRadius: Dp,
    innerCornerRadius: Dp,
    pressedCornerRadius: Dp,
    interactionSource: MutableInteractionSource,
    onClick: () -> Unit,
) {
    val startCorner by animateDpAsState(
        targetValue = when {
            isPressed -> pressedCornerRadius
            selected || isFirst -> outerCornerRadius
            else -> innerCornerRadius
        },
        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec<Dp>(),
        label = "ExpressiveSegmentedButtonStartCorner",
    )
    val endCorner by animateDpAsState(
        targetValue = when {
            isPressed -> pressedCornerRadius
            selected || isLast -> outerCornerRadius
            else -> innerCornerRadius
        },
        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec<Dp>(),
        label = "ExpressiveSegmentedButtonEndCorner",
    )
    val containerColor by animateColorAsState(
        targetValue = when {
            !item.enabled -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
            selected -> MaterialTheme.colorScheme.secondaryContainer
            else -> MaterialTheme.colorScheme.surfaceContainerHigh
        },
        animationSpec = MaterialTheme.motionScheme.fastEffectsSpec<Color>(),
        label = "ExpressiveSegmentedButtonContainerColor",
    )
    val contentColor by animateColorAsState(
        targetValue = when {
            !item.enabled -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
            selected -> MaterialTheme.colorScheme.onSecondaryContainer
            else -> MaterialTheme.colorScheme.onSurfaceVariant
        },
        animationSpec = MaterialTheme.motionScheme.fastEffectsSpec<Color>(),
        label = "ExpressiveSegmentedButtonContentColor",
    )

    val safeStart = startCorner.coerceAtLeast(0.dp)
    val safeEnd = endCorner.coerceAtLeast(0.dp)

    Surface(
        selected = selected,
        onClick = onClick,
        modifier = Modifier.fillMaxHeight(),
        enabled = item.enabled,
        shape = RoundedCornerShape(
            topStart = safeStart,
            bottomStart = safeStart,
            topEnd = safeEnd,
            bottomEnd = safeEnd,
        ),
        color = containerColor,
        contentColor = contentColor,
        interactionSource = interactionSource,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (item.icon != null) {
                val activeIcon = item.selectedIcon ?: item.icon
                if (activeIcon != item.icon) {
                    Crossfade(
                        targetState = selected,
                        label = "ExpressiveSegmentedButtonIcon",
                    ) { isSelected ->
                        Icon(
                            imageVector = if (isSelected) activeIcon else item.icon,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                } else {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
            Text(
                text = item.label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
