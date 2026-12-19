package com.iregados.deckarr.feature.movies.movies_list

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavKey
import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.outlined.Movie
import com.iregados.deckarr.core.components.MediaGridListScreen
import com.iregados.deckarr.core.components.MovieCard
import com.iregados.deckarr.feature.movies.movie_detail.navigation.keys.MovieDetailKey
import com.iregados.deckarr.feature.movies.movies_list.navigation.keys.MoviesListSource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun MoviesListScreen(
    source: MoviesListSource,
    title: String,
    popMainBackStack: () -> Unit,
    navigateMainTo: (NavKey) -> Unit,
    moviesListViewModel: MoviesListViewModel = koinViewModel(
        parameters = { parametersOf(source) }
    ),
) {
    val uiState by moviesListViewModel.uiState.collectAsStateWithLifecycle()

    MediaGridListScreen(
        title = title,
        items = uiState.movies,
        isLoading = uiState.isLoading,
        loadingMessage = "Loading movies...",
        errorMessage = uiState.error ?: "Error while loading movies",
        emptyMessage = "No movies available",
        emptyIcon = MaterialSymbols.Outlined.Movie,
        notificationFlow = moviesListViewModel.notificationFlow,
        key = { it.tmdbId },
        onBack = popMainBackStack,
    ) { movie ->
        MovieCard(
            modifier = Modifier
                .height(120.dp)
                .fillMaxWidth(),
            movie = movie,
            onClick = { navigateMainTo(MovieDetailKey(movie.tmdbId)) },
        )
    }
}
