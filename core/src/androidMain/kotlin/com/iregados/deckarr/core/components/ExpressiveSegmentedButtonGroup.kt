package com.iregados.deckarr.core.components

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Immutable
data class ExpressiveSegmentedButtonItem<T>(
    val value: T,
    val label: String,
    val icon: ImageVector? = null,
    val selectedIcon: ImageVector? = icon,
    val enabled: Boolean = true,
)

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
            isSelected = item.value == selectedValue,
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
    isSelected: Boolean,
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
            isSelected || isFirst -> outerCornerRadius
            else -> innerCornerRadius
        },
        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec<Dp>(),
        label = "ExpressiveSegmentedButtonStartCorner",
    )
    val endCorner by animateDpAsState(
        targetValue = when {
            isPressed -> pressedCornerRadius
            isSelected || isLast -> outerCornerRadius
            else -> innerCornerRadius
        },
        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec<Dp>(),
        label = "ExpressiveSegmentedButtonEndCorner",
    )

    val safeStart = startCorner.coerceAtLeast(0.dp)
    val safeEnd = endCorner.coerceAtLeast(0.dp)

    DeckarrButton(
        onClick = onClick,
        modifier = Modifier
            .fillMaxHeight()
            .semantics { selected = isSelected },
        enabled = item.enabled,
        style = if (isSelected) DeckarrButtonStyle.Tonal else DeckarrButtonStyle.Surface,
        shape = RoundedCornerShape(
            topStart = safeStart,
            bottomStart = safeStart,
            topEnd = safeEnd,
            bottomEnd = safeEnd,
        ),
        contentPadding = PaddingValues(horizontal = 12.dp),
        interactionSource = interactionSource,
    ) {
        if (item.icon != null) {
            val activeIcon = item.selectedIcon ?: item.icon
            if (activeIcon != item.icon) {
                Crossfade(
                    targetState = isSelected,
                    label = "ExpressiveSegmentedButtonIcon",
                ) { selectedState ->
                    Icon(
                        imageVector = if (selectedState) activeIcon else item.icon,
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
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(
            text = item.label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
