package com.iregados.deckarr.feature.movies.search_movie_release

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.iregados.deckarr.core.components.ReleaseSearchContent
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun SearchMovieRelease(
    movieId: Long,
    viewModel: SearchMovieReleaseViewModel = koinViewModel(
        parameters = { parametersOf(movieId) }
    ),
    popMainBackStack: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    ReleaseSearchContent(
        releases = uiState.releases,
        isLoading = uiState.isLoading,
        sort = uiState.sort,
        grabStates = uiState.grabStates,
        notificationFlow = viewModel.notificationFlow,
        onSortSelected = { viewModel.onEvent(SearchMovieReleaseEvent.SelectSort(it)) },
        onGrabRelease = { viewModel.onEvent(SearchMovieReleaseEvent.GrabRelease(it.key)) },
        onClose = popMainBackStack,
    )
}
