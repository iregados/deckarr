package com.iregados.deckarr.feature.downloads.components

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
import com.iregados.deckarr.feature.downloads.DownloadsFilter

@Composable
fun DownloadsFilterBar(
    queryState: TextFieldState,
    selectedFilter: DownloadsFilter,
    onFilterSelected: (DownloadsFilter) -> Unit,
    modifier: Modifier = Modifier,
) {
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            DownloadsSearchField(
                state = queryState,
                onSearchSubmit = {
                    keyboardController?.hide()
                    focusManager.clearFocus()
                },
                modifier = Modifier.weight(1f),
            )

            DownloadsFilterSelector(
                selectedFilter = selectedFilter,
                onOpen = {
                    focusManager.clearFocus()
                    keyboardController?.hide()
                },
                onFilterSelected = onFilterSelected,
            )
        }

        DownloadsActiveFilterIndicator(
            selectedFilter = selectedFilter,
            onClearFilter = { onFilterSelected(DownloadsFilter.All) },
        )
    }
}
