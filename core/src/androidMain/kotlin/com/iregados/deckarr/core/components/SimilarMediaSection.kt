package com.iregados.deckarr.core.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp

@Composable
fun <T> SimilarMediaSection(
    title: String,
    items: List<T>,
    isLoading: Boolean,
    emptyMessage: String,
    emptyIcon: ImageVector,
    key: (T) -> Any,
    onHeaderClick: (String) -> Unit,
    itemContent: @Composable (T) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        MediaListHeader(
            title = title,
            enabled = items.isNotEmpty(),
            onClick = onHeaderClick,
        )

        when {
            isLoading && items.isEmpty() -> MediaListSkeleton()
            items.isEmpty() -> EmptyListPlaceholder(
                message = emptyMessage,
                icon = emptyIcon,
            )

            else -> {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(
                        items = items,
                        key = key,
                    ) { item ->
                        itemContent(item)
                    }
                }
            }
        }
    }
}