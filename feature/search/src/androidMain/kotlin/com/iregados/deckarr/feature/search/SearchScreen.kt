package com.iregados.deckarr.feature.search

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.outlinedfilled.Movie
import com.composables.icons.materialsymbols.outlinedfilled.Settings
import com.composables.icons.materialsymbols.outlinedfilled.Tv
import com.iregados.deckarr.api.radarr.dto.Movie
import com.iregados.deckarr.api.sonarr.dto.Series
import com.iregados.deckarr.feature.search.components.MoviesListResult
import com.iregados.deckarr.feature.search.components.SearchStatusPlaceholder
import com.iregados.deckarr.feature.search.components.SearchTopBar
import com.iregados.deckarr.feature.search.components.SearchTopSelector
import com.iregados.deckarr.feature.search.components.SeriesListResult
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf
import kotlin.time.Duration.Companion.milliseconds

private enum class SearchContentState {
    NeedsConfiguration,
    Idle,
    Loading,
    MoviesResults,
    SeriesResults,
}

@Composable
fun SearchScreen(
    initialSearchType: SearchType = SearchType.Movies,
    modifier: Modifier = Modifier,
    popMainBackStack: () -> Unit,
    onMovieClick: (Movie) -> Unit,
    onSeriesClick: (Series) -> Unit,
    searchViewModel: SearchViewModel = koinViewModel(
        parameters = { parametersOf(initialSearchType) }
    ),
) {
    val uiState by searchViewModel.uiState.collectAsStateWithLifecycle()
    val queryState = rememberTextFieldState(uiState.query)
    val focusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current

    LaunchedEffect(queryState) {
        snapshotFlow { queryState.text.toString() }
            .distinctUntilChanged()
            .collect { query ->
                searchViewModel.onEvent(SearchEvent.SetQuery(query))
            }
    }

    LaunchedEffect(Unit) {
        if (uiState.query.isEmpty()) {
            delay(150.milliseconds)
            focusRequester.requestFocus()
            keyboardController?.show()
        }
    }

    val isMovies = uiState.searchType == SearchType.Movies
    val needsConfiguration = if (isMovies) {
        uiState.radarrNeedsConfiguration
    } else {
        uiState.sonarrNeedsConfiguration
    }

    val contentState = when {
        needsConfiguration -> SearchContentState.NeedsConfiguration
        uiState.query.isBlank() -> SearchContentState.Idle
        uiState.isLoading -> SearchContentState.Loading
        isMovies -> SearchContentState.MoviesResults
        else -> SearchContentState.SeriesResults
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.surface,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
    ) { paddingValues ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(paddingValues),
        ) {
            SearchTopBar(
                state = queryState,
                placeholder = if (isMovies) "Search movies" else "Search series",
                focusRequester = focusRequester,
                onBackClick = popMainBackStack,
                onClearClick = {
                    queryState.clearText()
                    focusRequester.requestFocus()
                    keyboardController?.show()
                },
                onSearchSubmit = {
                    keyboardController?.hide()
                    searchViewModel.onEvent(SearchEvent.SubmitSearch)
                },
            )

            SearchTopSelector(
                searchType = uiState.searchType,
                onSelect = { searchViewModel.onEvent(SearchEvent.SetSearchType(it)) },
                modifier = Modifier.padding(bottom = 8.dp),
            )

            AnimatedContent(
                targetState = contentState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                transitionSpec = {
                    fadeIn() togetherWith fadeOut()
                },
                label = "SearchContentState",
            ) { state ->
                when (state) {
                    SearchContentState.NeedsConfiguration -> {
                        SearchStatusPlaceholder(
                            icon = MaterialSymbols.OutlinedFilled.Settings,
                            title = if (isMovies) {
                                "Radarr is not configured"
                            } else {
                                "Sonarr is not configured"
                            },
                            subtitle = if (isMovies) {
                                "Please set up your Radarr server in Settings to search movies."
                            } else {
                                "Please set up your Sonarr server in Settings to search series."
                            },
                            isError = true,
                        )
                    }

                    SearchContentState.Idle -> {
                        SearchStatusPlaceholder(
                            icon = if (isMovies) {
                                MaterialSymbols.OutlinedFilled.Movie
                            } else {
                                MaterialSymbols.OutlinedFilled.Tv
                            },
                            title = if (isMovies) "Search movies" else "Search series",
                            subtitle = "",
                        )
                    }

                    SearchContentState.Loading -> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                ContainedLoadingIndicator()
                                Text(
                                    text = if (isMovies) {
                                        "Searching movies..."
                                    } else {
                                        "Searching series..."
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }

                    SearchContentState.MoviesResults -> {
                        MoviesListResult(
                            movies = uiState.movies,
                            query = uiState.query,
                            error = uiState.error,
                            onRetry = { searchViewModel.onEvent(SearchEvent.SubmitSearch) },
                            onSelect = onMovieClick,
                        )
                    }

                    SearchContentState.SeriesResults -> {
                        SeriesListResult(
                            series = uiState.series,
                            query = uiState.query,
                            error = uiState.error,
                            onRetry = { searchViewModel.onEvent(SearchEvent.SubmitSearch) },
                            onSelect = onSeriesClick,
                        )
                    }
                }
            }
        }
    }
}
