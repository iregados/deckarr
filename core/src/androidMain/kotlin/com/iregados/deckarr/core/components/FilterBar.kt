package com.iregados.deckarr.core.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.unit.dp

@Composable
fun <T> FilterBar(
    queryState: TextFieldState,
    filters: List<T>,
    selectedFilter: T,
    defaultFilter: T,
    filterLabel: (T) -> String,
    filterContentDescription: String,
    onFilterSelected: (T) -> Unit,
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
        FilterSearchField(
            state = queryState,
            placeholder = searchPlaceholder,
            onSearchSubmit = {
                keyboardController?.hide()
                focusManager.clearFocus()
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
        )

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
