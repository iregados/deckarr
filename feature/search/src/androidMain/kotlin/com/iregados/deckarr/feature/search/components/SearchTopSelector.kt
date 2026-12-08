package com.iregados.deckarr.feature.search.components

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.outlined.Movie
import com.composables.icons.materialsymbols.outlined.Tv
import com.composables.icons.materialsymbols.outlinedfilled.Movie
import com.composables.icons.materialsymbols.outlinedfilled.Tv
import com.iregados.deckarr.core.components.ExpressiveSegmentedButtonGroup
import com.iregados.deckarr.core.components.ExpressiveSegmentedButtonItem
import com.iregados.deckarr.feature.search.SearchType

@Composable
fun SearchTopSelector(
    searchType: SearchType,
    onSelect: (searchType: SearchType) -> Unit,
    modifier: Modifier = Modifier,
) {
    val items = remember {
        listOf(
            ExpressiveSegmentedButtonItem(
                value = SearchType.Movies,
                label = "Movies",
                icon = MaterialSymbols.Outlined.Movie,
                selectedIcon = MaterialSymbols.OutlinedFilled.Movie,
            ),
            ExpressiveSegmentedButtonItem(
                value = SearchType.Series,
                label = "Series",
                icon = MaterialSymbols.Outlined.Tv,
                selectedIcon = MaterialSymbols.OutlinedFilled.Tv,
            ),
        )
    }

    ExpressiveSegmentedButtonGroup(
        items = items,
        selectedValue = searchType,
        onSelect = onSelect,
        modifier = modifier.padding(horizontal = 16.dp),
    )
}
