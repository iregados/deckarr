package com.iregados.deckarr.core.components

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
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

    ExpressiveButtonGroup(
        itemCount = items.size,
        modifier = modifier
            .height(buttonHeight)
            .selectableGroup(),
        spacing = spacing,
        expandedRatio = expandedRatio,
        isItemInteractive = { index -> items[index].enabled },
    ) { index, itemState ->
        val item = items[index]
        val isSelected = item.value == selectedValue

        ExpressiveSegmentedButton(
            selected = isSelected,
            onClick = { onSelect(item.value) },
            itemState = itemState,
            enabled = item.enabled,
            outerCornerRadius = outerCornerRadius,
            innerCornerRadius = innerCornerRadius,
            pressedCornerRadius = pressedCornerRadius,
            modifier = Modifier.fillMaxHeight(),
        ) {
            if (item.icon != null) {
                val activeIcon = item.selectedIcon ?: item.icon
                if (activeIcon != item.icon) {
                    Crossfade(
                        targetState = isSelected,
                        label = "ExpressiveSegmentedButtonIcon",
                    ) { selected ->
                        Icon(
                            imageVector = if (selected) activeIcon else item.icon,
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
                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
