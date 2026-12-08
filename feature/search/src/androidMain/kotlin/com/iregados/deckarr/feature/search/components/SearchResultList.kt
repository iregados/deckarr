package com.iregados.deckarr.feature.search.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.outlinedfilled.Search

@Composable
internal fun <T> SearchResultList(
    items: List<T>?,
    query: String,
    sectionTitle: String,
    emptyItemLabel: String,
    error: String?,
    onRetry: () -> Unit,
    itemKey: (T) -> Any,
    itemContent: @Composable (item: T, shape: Shape) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (items == null) {
        SearchStatusPlaceholder(
            icon = MaterialSymbols.OutlinedFilled.Search,
            title = "Couldn't complete search",
            subtitle = error ?: "Something went wrong while searching.",
            isError = true,
            actionLabel = "Try again",
            onAction = onRetry,
            modifier = modifier,
        )
        return
    }

    if (items.isEmpty()) {
        SearchStatusPlaceholder(
            icon = MaterialSymbols.OutlinedFilled.Search,
            title = "No results found",
            subtitle = "No $emptyItemLabel matched \"${query.trim()}\".",
            modifier = modifier,
        )
        return
    }

    val listState = rememberLazyListState()
    LaunchedEffect(query, sectionTitle) {
        if (listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 0) {
            listState.scrollToItem(0)
        }
    }

    val bottomInset = WindowInsets.navigationBars
        .union(WindowInsets.ime)
        .asPaddingValues()
        .calculateBottomPadding()

    LazyColumn(
        state = listState,
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 4.dp,
            bottom = bottomInset + 16.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        item(key = "results_header") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 4.dp, end = 4.dp, top = 8.dp, bottom = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = sectionTitle,
                    style = MaterialTheme.typography.titleSmallEmphasized,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = "${items.size} ${if (items.size == 1) "result" else "results"}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        itemsIndexed(
            items = items,
            key = { _, item -> itemKey(item) },
        ) { index, item ->
            itemContent(item, searchResultItemShape(index, items.size))
        }
    }
}
