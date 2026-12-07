package com.iregados.deckarr.feature.movies.movies

import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.outlined.Movie

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavKey
import com.iregados.deckarr.core.components.EmptyListPlaceholder
import com.iregados.deckarr.core.components.MediaListHeader
import com.iregados.deckarr.core.components.MediaListSkeleton
import com.iregados.deckarr.core.components.MovieCard
import com.iregados.deckarr.core.util.LocalNavigationBarInset
import com.iregados.deckarr.feature.movies.movies_list.navigation.keys.MoviesListKey
import com.iregados.deckarr.feature.movies.movie_detail.navigation.keys.MovieDetailKey
import org.koin.compose.viewmodel.koinViewModel


@Composable
fun MoviesScreen(
    navigateMainTo: (NavKey) -> Unit,
    moviesViewModel: MoviesViewModel = koinViewModel(),
) {
    val uiState by moviesViewModel.uiState.collectAsStateWithLifecycle()

    if (uiState.needsConfiguration) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Please set up your Radarr server",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error
            )
        }
        return
    }

    if (!uiState.isLoading && uiState.movies == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = uiState.error ?: "Error while loading movies",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error
            )
        }
        return
    }

    val movies = uiState.movies.orEmpty()
    val missingFileMovies = remember(movies) {
        movies.filter { it.hasFile != true }.sortedByDescending { it.added }
    }
    val recentlyAddedMovies = remember(movies) {
        movies.filter { it.hasFile == true }.sortedByDescending { it.added }
    }
    val recommendedMovies = uiState.recommendedMovies.orEmpty()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            bottom = LocalNavigationBarInset.current + 16.dp,
        ),
    ) {
        if (uiState.isLoading || uiState.isLoadingRecommended) {
            item(key = "loading") {
                LinearProgressIndicator(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                )
            }
        }

        if (missingFileMovies.isNotEmpty()) {
            item(key = "missing_file_header") {
                MediaListHeader(
                    title = "Missing file",
                    onClick = {
                        navigateMainTo(
                            MoviesListKey(
                                movies = missingFileMovies,
                                title = "Missing file"
                            )
                        )
                    }
                )
            }

            item(key = "missing_file_row") {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(
                        missingFileMovies.size,
                        key = { index -> missingFileMovies[index].tmdbId }
                    ) { index ->
                        MovieCard(
                            modifier = Modifier
                                .height(120.dp)
                                .width(200.dp),
                            movie = missingFileMovies[index],
                            onClick = {
                                navigateMainTo(
                                    MovieDetailKey(
                                        missingFileMovies[index].tmdbId
                                    )
                                )
                            }
                        )
                    }
                }
            }
        }

        item(key = "recently_added_header") {
            MediaListHeader(
                title = "Recently added",
                enabled = recentlyAddedMovies.isNotEmpty(),
                onClick = {
                    navigateMainTo(
                        MoviesListKey(
                            movies = recentlyAddedMovies,
                            title = "Recently added"
                        )
                    )
                }
            )
        }

        when {
            uiState.isLoading && recentlyAddedMovies.isEmpty() -> item(key = "recently_added_loading") {
                MediaListSkeleton()
            }

            recentlyAddedMovies.isEmpty() -> item(key = "recently_added_empty") {
                EmptyListPlaceholder(
                    message = "No recently added movies",
                    icon = MaterialSymbols.Outlined.Movie
                )
            }

            else -> item(key = "recently_added_row") {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(
                        recentlyAddedMovies.size,
                        key = { index -> recentlyAddedMovies[index].tmdbId }
                    ) { index ->
                        MovieCard(
                            modifier = Modifier
                                .height(120.dp)
                                .width(200.dp),
                            movie = recentlyAddedMovies[index],
                            onClick = {
                                navigateMainTo(
                                    MovieDetailKey(
                                        recentlyAddedMovies[index].tmdbId
                                    )
                                )
                            }
                        )
                    }
                }
            }
        }

        item(key = "recommended_header") {
            MediaListHeader(
                title = "Recommended",
                enabled = recommendedMovies.isNotEmpty(),
                onClick = {
                    navigateMainTo(
                        MoviesListKey(
                            movies = recommendedMovies,
                            title = "Recommended"
                        )
                    )
                }
            )
        }

        when {
            (uiState.isLoading || uiState.isLoadingRecommended) && recommendedMovies.isEmpty() ->
                item(key = "recommended_loading") {
                    MediaListSkeleton()
                }

            recommendedMovies.isEmpty() -> item(key = "recommended_empty") {
                EmptyListPlaceholder(
                    message = "No recommended movies available",
                    icon = MaterialSymbols.Outlined.Movie
                )
            }

            else -> item(key = "recommended_row") {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(
                        recommendedMovies.size,
                        key = { index -> recommendedMovies[index].tmdbId }
                    ) { index ->
                        MovieCard(
                            modifier = Modifier
                                .height(120.dp)
                                .width(200.dp),
                            movie = recommendedMovies[index],
                            onClick = {
                                navigateMainTo(
                                    MovieDetailKey(
                                        recommendedMovies[index].tmdbId
                                    )
                                )
                            }
                        )
                    }
                }
            }
        }
    }
}
