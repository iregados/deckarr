package com.iregados.deckarr.feature.home

import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.outlined.Movie
import com.composables.icons.materialsymbols.outlined.Tv

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.iregados.deckarr.api.radarr.dto.Movie
import com.iregados.deckarr.api.sonarr.dto.Series
import com.iregados.deckarr.core.components.LoadingContent
import com.iregados.deckarr.core.util.LocalNavigationBarInset
import com.iregados.deckarr.feature.home.components.HomeCategoryHeader
import com.iregados.deckarr.feature.home.components.HomeMoviesSection
import com.iregados.deckarr.feature.home.components.HomeSeriesSection
import com.iregados.deckarr.feature.home.components.StatsComponent
import org.koin.androidx.compose.koinViewModel

@Composable
fun HomeScreen(
    onMovieClick: (Movie) -> Unit,
    onMoviesListClick: (movies: List<Movie>, title: String) -> Unit,
    onSeriesClick: (Series) -> Unit,
    onSeriesListClick: (series: List<Series>, title: String) -> Unit,
    homeViewModel: HomeViewModel = koinViewModel(),
) {
    val uiState by homeViewModel.uiState.collectAsStateWithLifecycle()
    val radarr = uiState.radarr
    val sonarr = uiState.sonarr
    val downloads = uiState.downloads
    val tmdbMovies = uiState.tmdbMovies
    val tmdbSeries = uiState.tmdbSeries

    val isAnyLoading =
        radarr.isLoading || sonarr.isLoading || downloads.isLoading || tmdbMovies.isLoading || tmdbSeries.isLoading
    val hasAnyData = radarr.movies != null || sonarr.series != null || downloads.torrents != null

    if (isAnyLoading && !hasAnyData) {
        LoadingContent(message = "Loading...")
        return
    }

    if (
        radarr.needsConfiguration &&
        sonarr.needsConfiguration &&
        downloads.needsConfiguration
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Please set up your servers",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error
            )
        }
        return
    }

    if (!isAnyLoading && !hasAnyData) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Connection failed",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error
            )
        }
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            bottom = LocalNavigationBarInset.current + 16.dp,
        ),
    ) {
        if (radarr.needsConfiguration) {
            item(key = "radarr_unconfigured") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Please set up your Radarr server",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }

        if (sonarr.needsConfiguration) {
            item(key = "sonarr_unconfigured") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Please set up your Sonarr server",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }

        if (downloads.needsConfiguration) {
            item(key = "downloads_unconfigured") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Please set up your Torrent server",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }

        item(key = "stats") {
            Column(modifier = Modifier.fillMaxWidth()) {
                StatsComponent(
                    radarrState = radarr,
                    sonarrState = sonarr,
                    downloadsState = downloads,
                )
            }
        }

        if (!radarr.needsConfiguration) {
            item(key = "movies_header") {
                HomeCategoryHeader(
                    title = "Movies",
                    icon = MaterialSymbols.Outlined.Movie,
                )
            }

            item(key = "popular_movies") {
                Column(modifier = Modifier.fillMaxWidth()) {
                    HomeMoviesSection(
                        title = "Popular movies",
                        emptyMessage = "No popular movies available",
                        movies = tmdbMovies.popularMovies.orEmpty(),
                        isLoading = radarr.isLoading || tmdbMovies.isLoading,
                        onMovieClick = onMovieClick,
                        onMoviesListClick = onMoviesListClick,
                    )
                }
            }

            item(key = "trending_movies") {
                Column(modifier = Modifier.fillMaxWidth()) {
                    HomeMoviesSection(
                        title = "Trending movies",
                        emptyMessage = "No trending movies available",
                        movies = tmdbMovies.trendingMovies.orEmpty(),
                        isLoading = radarr.isLoading || tmdbMovies.isLoading,
                        onMovieClick = onMovieClick,
                        onMoviesListClick = onMoviesListClick,
                    )
                }
            }
        }

        if (!sonarr.needsConfiguration) {
            item(key = "series_header") {
                HomeCategoryHeader(
                    title = "Series",
                    icon = MaterialSymbols.Outlined.Tv,
                )
            }

            item(key = "popular_series") {
                Column(modifier = Modifier.fillMaxWidth()) {
                    HomeSeriesSection(
                        title = "Popular series",
                        emptyMessage = "No popular series available",
                        series = tmdbSeries.popularSeries.orEmpty(),
                        isLoading = sonarr.isLoading || tmdbSeries.isLoading,
                        onSeriesClick = onSeriesClick,
                        onSeriesListClick = onSeriesListClick,
                    )
                }
            }

            item(key = "trending_series") {
                Column(modifier = Modifier.fillMaxWidth()) {
                    HomeSeriesSection(
                        title = "Trending series",
                        emptyMessage = "No trending series available",
                        series = tmdbSeries.trendingSeries.orEmpty(),
                        isLoading = sonarr.isLoading || tmdbSeries.isLoading,
                        onSeriesClick = onSeriesClick,
                        onSeriesListClick = onSeriesListClick,
                    )
                }
            }
        }
    }
}