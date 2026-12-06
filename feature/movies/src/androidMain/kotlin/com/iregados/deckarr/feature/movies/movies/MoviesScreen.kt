package com.iregados.deckarr.feature.movies.movies

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavKey
import com.iregados.deckarr.core.components.EmptyListPlaceholder
import com.iregados.deckarr.core.components.MediaListHeader
import com.iregados.deckarr.core.components.MediaListSkeleton
import com.iregados.deckarr.core.components.MovieCard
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

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight()
            .padding(horizontal = 16.dp)
            .verticalScroll(rememberScrollState()),
    ) {
        if (uiState.isLoading || uiState.isLoadingRecommended) {
            LinearProgressIndicator(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
            )
        }

        val missingFileMovies = uiState.missingFileMovies.orEmpty()
        if (missingFileMovies.isNotEmpty()) {
            MediaListHeader(
                title = "Missing file",
                onClick = { title ->
                    navigateMainTo(
                        MoviesListKey(
                            movies = missingFileMovies,
                            title = title
                        )
                    )
                }
            )

            LazyRow(
                modifier = Modifier,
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

        val recentlyAddedMovies = uiState.recentlyAddedMovies.orEmpty()
        MediaListHeader(
            title = "Recently added",
            enabled = recentlyAddedMovies.isNotEmpty(),
            onClick = { title ->
                navigateMainTo(
                    MoviesListKey(
                        movies = recentlyAddedMovies,
                        title = title
                    )
                )
            }
        )

        when {
            uiState.isLoading && recentlyAddedMovies.isEmpty() -> MediaListSkeleton()

            recentlyAddedMovies.isEmpty() -> EmptyListPlaceholder(
                message = "No recently added movies",
                icon = Icons.Outlined.Movie
            )

            else -> {
                LazyRow(
                    modifier = Modifier,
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
        val recommendedMovies = uiState.recommendedMovies.orEmpty()
        MediaListHeader(
            title = "Recommended",
            enabled = recommendedMovies.isNotEmpty(),
            onClick = { title ->
                navigateMainTo(
                    MoviesListKey(
                        movies = recommendedMovies,
                        title = title
                    )
                )
            }
        )

        when {
            (uiState.isLoading || uiState.isLoadingRecommended) && recommendedMovies.isEmpty() ->
                MediaListSkeleton()

            recommendedMovies.isEmpty() -> EmptyListPlaceholder(
                message = "No recommended movies available",
                icon = Icons.Outlined.Movie
            )

            else -> {
                LazyRow(
                    modifier = Modifier,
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