package com.iregados.deckarr.core.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.outlinedfilled.Keyboard_arrow_down
import com.composables.icons.materialsymbols.outlinedfilled.Keyboard_arrow_up
import com.composables.icons.materialsymbols.outlinedfilled.Sort
import com.iregados.deckarr.core.util.dto.SortOption
import com.iregados.deckarr.core.util.dto.SortSelection

@Composable
fun <T : SortOption> SortMenu(
    options: List<T>,
    selected: SortSelection<T>,
    defaultSort: SortSelection<T>,
    contentDescription: String,
    onSortSelected: (T) -> Unit,
    modifier: Modifier = Modifier,
    buttonSize: Dp = 48.dp,
    onMenuOpen: () -> Unit = {},
) {
    if (options.isEmpty()) return

    var expanded by remember { mutableStateOf(false) }
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val isCustomSort = selected != defaultSort

    val cornerRadius by animateDpAsState(
        targetValue = when {
            isPressed -> PressedCornerRadius
            isCustomSort || expanded -> ActiveCornerRadius
            else -> buttonSize / 2
        },
        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec<Dp>(),
        label = "SortMenuCornerRadius",
    )
    val directionLabel = if (selected.ascending) "ascending" else "descending"

    Box(modifier = modifier) {
        DeckarrButton(
            onClick = {
                onMenuOpen()
                expanded = true
            },
            modifier = Modifier
                .size(buttonSize)
                .semantics {
                    this.contentDescription = "$contentDescription: ${selected.option.label}, $directionLabel"
                },
            style = if (isCustomSort || expanded) DeckarrButtonStyle.Tonal else DeckarrButtonStyle.Surface,
            shape = RoundedCornerShape(cornerRadius.coerceAtLeast(0.dp)),
            contentPadding = PaddingValues(0.dp),
            interactionSource = interactionSource,
        ) {
            Icon(
                imageVector = MaterialSymbols.OutlinedFilled.Sort,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
            )
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
        ) {
            options.forEach { option ->
                val isSelected = option == selected.option
                DropdownMenuItem(
                    text = {
                        Text(
                            text = option.label,
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            },
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                        )
                    },
                    trailingIcon = if (isSelected) {
                        {
                            Icon(
                                imageVector = if (selected.ascending) {
                                    MaterialSymbols.OutlinedFilled.Keyboard_arrow_up
                                } else {
                                    MaterialSymbols.OutlinedFilled.Keyboard_arrow_down
                                },
                                contentDescription = if (selected.ascending) "Ascending" else "Descending",
                                tint = MaterialTheme.colorScheme.primary,
                            )
                        }
                    } else {
                        null
                    },
                    onClick = {
                        onSortSelected(option)
                        expanded = false
                    },
                )
            }
        }
    }
}

private val ActiveCornerRadius = 16.dp
private val PressedCornerRadius = 12.dp
