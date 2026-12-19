package com.iregados.deckarr.feature.movies.movies

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.outlined.Movie
import com.iregados.deckarr.api.common.dto.CoverType
import com.iregados.deckarr.api.radarr.dto.Movie
import com.iregados.deckarr.core.components.EmptyListPlaceholder
import com.iregados.deckarr.core.components.MediaHorizontalGrid
import com.iregados.deckarr.core.components.MediaListHeader
import com.iregados.deckarr.core.components.MediaListSkeleton
import com.iregados.deckarr.core.components.MovieCard
import com.iregados.deckarr.core.components.ServiceSetupBanner
import com.iregados.deckarr.core.components.TrendingMediaCarousel
import com.iregados.deckarr.core.util.LocalNavigationBarInset
import com.iregados.deckarr.feature.movies.movie_detail.navigation.keys.MovieDetailKey
import com.iregados.deckarr.feature.movies.movies_list.navigation.keys.MoviesListKey
import com.iregados.deckarr.feature.movies.movies_list.navigation.keys.MoviesListSource
import org.koin.compose.viewmodel.koinViewModel


@Composable
fun MoviesScreen(
    navigateMainTo: (NavKey) -> Unit,
    onAvailableMoviesClick: () -> Unit,
    onSettingsClick: () -> Unit,
    moviesViewModel: MoviesViewModel = koinViewModel(),
) {
    val uiState by moviesViewModel.uiState.collectAsStateWithLifecycle()

    if (!uiState.needsConfiguration && !uiState.isLoading && uiState.movies == null) {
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
    val availableMovies = remember(movies) {
        movies.sortedByDescending { it.added }
    }
    val recommendedMovies = uiState.recommendedMovies.orEmpty()
    val popularMovies = uiState.popularMovies.orEmpty()
    val trendingMovies = uiState.trendingMovies.orEmpty()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            top = 8.dp,
            bottom = LocalNavigationBarInset.current + 16.dp,
        ),
    ) {
        if (trendingMovies.isNotEmpty() || uiState.isLoading || uiState.isLoadingDiscovery) {
            item(key = "trending_carousel") {
                TrendingMediaCarousel(
                    items = trendingMovies,
                    isLoading = uiState.isLoading || uiState.isLoadingDiscovery,
                    itemKey = { it.tmdbId },
                    itemTitle = { it.title },
                    itemImageUrl = { it.carouselImageUrl() },
                    onItemClick = { movie ->
                        navigateMainTo(MovieDetailKey(movie.tmdbId))
                    },
                    modifier = Modifier.padding(bottom = 8.dp),
                )
            }
        }

        if (uiState.needsConfiguration) {
            item(key = "radarr_setup_banner") {
                ServiceSetupBanner(
                    message = "Connect Radarr for your library",
                    onClick = onSettingsClick,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                )
            }
        } else {
            item(key = "available_movies_header") {
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                    MediaListHeader(
                        title = "Radarr movies",
                        enabled = availableMovies.isNotEmpty(),
                        onClick = onAvailableMoviesClick
                    )
                }
            }

            when {
                uiState.isLoading && availableMovies.isEmpty() -> item(key = "available_movies_loading") {
                    MediaListSkeleton(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        itemCount = 6,
                        rows = 2,
                    )
                }

                availableMovies.isEmpty() -> item(key = "available_movies_empty") {
                    EmptyListPlaceholder(
                        message = "No available movies",
                        icon = MaterialSymbols.Outlined.Movie,
                        modifier = Modifier.padding(horizontal = 16.dp),
                    )
                }

                else -> item(key = "available_movies_grid") {
                    MediaHorizontalGrid(
                        items = availableMovies,
                        key = { it.tmdbId },
                    ) { movie ->
                        MovieCard(
                            modifier = Modifier
                                .height(120.dp)
                                .width(200.dp),
                            movie = movie,
                            onClick = { navigateMainTo(MovieDetailKey(movie.tmdbId)) },
                        )
                    }
                }
            }

            item(key = "recommended_header") {
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                    MediaListHeader(
                        title = "Recommended",
                        enabled = recommendedMovies.isNotEmpty(),
                        onClick = {
                            navigateMainTo(
                                MoviesListKey(
                                    source = MoviesListSource.Recommended,
                                    title = "Recommended",
                                )
                            )
                        }
                    )
                }
            }

            when {
                (uiState.isLoading || uiState.isLoadingDiscovery) && recommendedMovies.isEmpty() ->
                    item(key = "recommended_loading") {
                        MediaListSkeleton(modifier = Modifier.padding(horizontal = 16.dp))
                    }

                recommendedMovies.isEmpty() -> item(key = "recommended_empty") {
                    EmptyListPlaceholder(
                        message = "No recommended movies available",
                        icon = MaterialSymbols.Outlined.Movie,
                        modifier = Modifier.padding(horizontal = 16.dp),
                    )
                }

                else -> item(key = "recommended_row") {
                    MoviesHorizontalRow(
                        movies = recommendedMovies,
                        onMovieClick = { movie ->
                            navigateMainTo(MovieDetailKey(movie.tmdbId))
                        },
                    )
                }
            }
        }

        item(key = "popular_header") {
            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                MediaListHeader(
                    title = "Popular",
                    enabled = popularMovies.isNotEmpty(),
                    onClick = {
                        navigateMainTo(
                            MoviesListKey(
                                source = MoviesListSource.Popular,
                                title = "Popular",
                            )
                        )
                    }
                )
            }
        }

        when {
            (uiState.isLoading || uiState.isLoadingDiscovery) && popularMovies.isEmpty() ->
                item(key = "popular_loading") {
                    MediaListSkeleton(modifier = Modifier.padding(horizontal = 16.dp))
                }

            popularMovies.isEmpty() -> item(key = "popular_empty") {
                EmptyListPlaceholder(
                    message = "No popular movies available",
                    icon = MaterialSymbols.Outlined.Movie,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            }

            else -> item(key = "popular_row") {
                MoviesHorizontalRow(
                    movies = popularMovies,
                    onMovieClick = { movie ->
                        navigateMainTo(MovieDetailKey(movie.tmdbId))
                    },
                )
            }
        }
    }
}

@Composable
private fun MoviesHorizontalRow(
    movies: List<Movie>,
    onMovieClick: (Movie) -> Unit,
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(
            movies.size,
            key = { index -> movies[index].tmdbId },
        ) { index ->
            val movie = movies[index]
            MovieCard(
                modifier = Modifier
                    .height(120.dp)
                    .width(200.dp),
                movie = movie,
                onClick = { onMovieClick(movie) },
            )
        }
    }
}

private fun Movie.carouselImageUrl(): String =
    images.firstOrNull { it.coverType == CoverType.FanArt }
        ?.remoteUrl
        ?.takeIf { it.isNotBlank() }
        ?: images.firstOrNull { it.coverType == CoverType.Poster }
            ?.remoteUrl
            .orEmpty()
