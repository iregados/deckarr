package com.iregados.deckarr.feature.downloads.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.outlinedfilled.Check
import com.composables.icons.materialsymbols.outlinedfilled.Filter_list
import com.iregados.deckarr.feature.downloads.DownloadsFilter

@Composable
internal fun DownloadsFilterSelector(
    selectedFilter: DownloadsFilter,
    onOpen: () -> Unit,
    onFilterSelected: (DownloadsFilter) -> Unit,
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }
    val isHighlighted = selectedFilter != DownloadsFilter.All || expanded
    val labelStyle = MaterialTheme.typography.labelLarge

    val containerColor by animateColorAsState(
        targetValue = if (isHighlighted) {
            MaterialTheme.colorScheme.secondaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainer
        },
        label = "FilterContainerColor",
    )
    val contentColor by animateColorAsState(
        targetValue = if (isHighlighted) {
            MaterialTheme.colorScheme.onSecondaryContainer
        } else {
            MaterialTheme.colorScheme.onSurface
        },
        label = "FilterContentColor",
    )

    Box(modifier = modifier) {
        IconButton(
            onClick = {
                onOpen()
                expanded = true
            },
            modifier = Modifier.size(SelectorButtonSize),
            colors = IconButtonDefaults.iconButtonColors(
                containerColor = containerColor,
                contentColor = contentColor,
            ),
        ) {
            Icon(
                imageVector = MaterialSymbols.OutlinedFilled.Filter_list,
                contentDescription = "Filter torrents",
                modifier = Modifier.size(SelectorIconSize),
            )
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.widthIn(min = MenuMinWidth),
            shape = MaterialTheme.shapes.large,
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        ) {
            DownloadsFilter.entries.forEach { filter ->
                val isSelected = filter == selectedFilter
                DropdownMenuItem(
                    text = {
                        Text(
                            text = filter.label,
                            style = labelStyle,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            },
                        )
                    },
                    trailingIcon = if (isSelected) {
                        {
                            Icon(
                                imageVector = MaterialSymbols.OutlinedFilled.Check,
                                contentDescription = "Selected",
                                modifier = Modifier.size(MenuCheckIconSize),
                                tint = MaterialTheme.colorScheme.primary,
                            )
                        }
                    } else {
                        null
                    },
                    onClick = {
                        onFilterSelected(filter)
                        expanded = false
                    },
                )
            }
        }
    }
}

private val SelectorButtonSize = 48.dp
private val SelectorIconSize = 20.dp
private val MenuMinWidth = 160.dp
private val MenuCheckIconSize = 18.dp
