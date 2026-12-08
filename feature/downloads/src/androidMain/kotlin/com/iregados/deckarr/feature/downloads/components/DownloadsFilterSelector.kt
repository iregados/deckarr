package com.iregados.deckarr.feature.downloads.components

import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.outlinedfilled.Check
import com.composables.icons.materialsymbols.outlinedfilled.Keyboard_arrow_down

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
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

    val textMeasurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val labelStyle = MaterialTheme.typography.labelLarge
    val selectorWidth = remember(textMeasurer, labelStyle, density) {
        val maxLabelPx = DownloadsFilter.entries.maxOf { filter ->
            textMeasurer.measure(
                text = filter.label,
                style = labelStyle,
                maxLines = 1,
            ).size.width
        }
        val maxLabelDp = with(density) { maxLabelPx.toDp() }
        (
            maxLabelDp +
                SelectorStartPadding +
                SelectorEndPadding +
                SelectorContentSpacing +
                SelectorIconSize +
                SelectorWidthBuffer
            ).coerceAtMost(SelectorMaxWidth)
    }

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
    val chevronRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        label = "FilterChevronRotation",
    )

    Box(modifier = modifier) {
        Surface(
            onClick = {
                onOpen()
                expanded = true
            },
            modifier = Modifier
                .height(SelectorHeight)
                .width(selectorWidth),
            shape = CircleShape,
            color = containerColor,
            contentColor = contentColor,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = SelectorStartPadding, end = SelectorEndPadding),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(SelectorContentSpacing),
            ) {
                Text(
                    text = selectedFilter.label,
                    modifier = Modifier.weight(1f),
                    style = labelStyle,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Icon(
                    imageVector = MaterialSymbols.OutlinedFilled.Keyboard_arrow_down,
                    contentDescription = "Filter torrents",
                    modifier = Modifier
                        .size(SelectorIconSize)
                        .rotate(chevronRotation),
                )
            }
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.widthIn(min = selectorWidth),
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
                                modifier = Modifier.size(SelectorIconSize),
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

private val SelectorHeight = 48.dp
private val SelectorMaxWidth = 168.dp
private val SelectorStartPadding = 16.dp
private val SelectorEndPadding = 12.dp
private val SelectorContentSpacing = 8.dp
private val SelectorIconSize = 18.dp
private val SelectorWidthBuffer = 2.dp
