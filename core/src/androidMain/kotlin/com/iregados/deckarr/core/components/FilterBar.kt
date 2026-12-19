package com.iregados.deckarr.core.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.unit.dp
import com.iregados.deckarr.core.util.dto.SortOption
import com.iregados.deckarr.core.util.dto.SortSelection

@Composable
fun <F, S : SortOption> FilterBar(
    queryState: TextFieldState,
    filters: List<F>,
    selectedFilter: F,
    defaultFilter: F,
    filterLabel: (F) -> String,
    filterContentDescription: String,
    onFilterSelected: (F) -> Unit,
    sortOptions: List<S>,
    selectedSort: SortSelection<S>,
    defaultSort: SortSelection<S>,
    sortContentDescription: String,
    onSortSelected: (S) -> Unit,
    modifier: Modifier = Modifier,
    searchPlaceholder: String = "Search...",
) {
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 8.dp, bottom = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            FilterSearchField(
                state = queryState,
                placeholder = searchPlaceholder,
                onSearchSubmit = {
                    keyboardController?.hide()
                    focusManager.clearFocus()
                },
                modifier = Modifier.weight(1f),
            )

            if (sortOptions.isNotEmpty()) {
                SortMenu(
                    options = sortOptions,
                    selected = selectedSort,
                    defaultSort = defaultSort,
                    contentDescription = sortContentDescription,
                    onMenuOpen = {
                        focusManager.clearFocus()
                        keyboardController?.hide()
                    },
                    onSortSelected = { option ->
                        focusManager.clearFocus()
                        keyboardController?.hide()
                        onSortSelected(option)
                    },
                )
            }
        }

        FilterSelector(
            filters = filters,
            selectedFilter = selectedFilter,
            defaultFilter = defaultFilter,
            filterLabel = filterLabel,
            contentDescription = filterContentDescription,
            onFilterSelected = { filter ->
                focusManager.clearFocus()
                keyboardController?.hide()
                onFilterSelected(filter)
            },
            modifier = Modifier.fillMaxWidth(),
        )
    }
}
