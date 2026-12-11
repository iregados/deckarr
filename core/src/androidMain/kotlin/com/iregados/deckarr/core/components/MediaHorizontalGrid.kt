package com.iregados.deckarr.core.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyHorizontalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

private val MediaCardHeight = 120.dp
private val MediaGridSpacing = 8.dp
private const val DefaultMaxGridRows = 2

@Composable
fun <T> MediaHorizontalGrid(
    items: List<T>,
    key: (T) -> Any,
    modifier: Modifier = Modifier,
    maxRows: Int = DefaultMaxGridRows,
    itemContent: @Composable (T) -> Unit,
) {
    val rowCount = items.size.coerceIn(1, maxRows.coerceAtLeast(1))
    val gridHeight = MediaCardHeight * rowCount + MediaGridSpacing * (rowCount - 1)

    LazyHorizontalGrid(
        rows = GridCells.Fixed(rowCount),
        modifier = modifier
            .fillMaxWidth()
            .height(gridHeight),
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(MediaGridSpacing),
        verticalArrangement = Arrangement.spacedBy(MediaGridSpacing),
    ) {
        items(
            items = items,
            key = key,
        ) { item ->
            itemContent(item)
        }
    }
}
