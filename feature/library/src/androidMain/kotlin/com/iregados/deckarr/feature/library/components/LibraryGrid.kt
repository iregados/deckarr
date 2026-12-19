package com.iregados.deckarr.feature.library.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.iregados.deckarr.api.radarr.dto.Movie
import com.iregados.deckarr.api.sonarr.dto.Series
import com.iregados.deckarr.core.components.EmptyListPlaceholder
import com.iregados.deckarr.core.components.MovieCard
import com.iregados.deckarr.core.components.SeriesCard
import com.iregados.deckarr.core.util.dto.SortSelection
import com.iregados.deckarr.feature.library.LibraryFilter
import com.iregados.deckarr.feature.library.LibraryItems
import com.iregados.deckarr.feature.library.LibrarySort

@Composable
internal fun LibraryGrid(
    items: LibraryItems,
    selectedFilter: LibraryFilter,
    sort: SortSelection<LibrarySort>,
    query: String,
    emptyMessage: String,
    emptyIcon: ImageVector,
    onMovieClick: (Movie) -> Unit,
    onSeriesClick: (Series) -> Unit,
    modifier: Modifier = Modifier,
) {
    val gridState = rememberLazyGridState()

    LaunchedEffect(selectedFilter, query, sort) {
        if (gridState.firstVisibleItemIndex > 0 || gridState.firstVisibleItemScrollOffset > 0) {
            gridState.scrollToItem(0)
        }
    }

    val isEmpty = when (items) {
        is LibraryItems.Movies -> items.items.isEmpty()
        is LibraryItems.SeriesList -> items.items.isEmpty()
    }

    if (isEmpty) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 24.dp),
            contentAlignment = Alignment.TopCenter,
        ) {
            EmptyListPlaceholder(
                message = emptyMessage,
                icon = emptyIcon,
            )
        }
        return
    }

    LazyVerticalGrid(
        state = gridState,
        columns = GridCells.Fixed(2),
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 12.dp,
            bottom = WindowInsets.navigationBars
                .union(WindowInsets.ime)
                .asPaddingValues()
                .calculateBottomPadding() + 16.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        when (items) {
            is LibraryItems.Movies -> {
                items(
                    items = items.items,
                    key = { movie -> movie.tmdbId },
                ) { movie ->
                    MovieCard(
                        modifier = Modifier
                            .height(120.dp)
                            .fillMaxWidth(),
                        movie = movie,
                        onClick = { onMovieClick(movie) },
                    )
                }
            }

            is LibraryItems.SeriesList -> {
                items(
                    items = items.items,
                    key = { series -> series.tvdbId.takeIf { it != 0L } ?: -series.tmdbId },
                ) { series ->
                    SeriesCard(
                        modifier = Modifier
                            .height(120.dp)
                            .fillMaxWidth(),
                        series = series,
                        onClick = { onSeriesClick(series) },
                    )
                }
            }
        }
    }
}
