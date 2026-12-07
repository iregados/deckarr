package com.iregados.deckarr.feature.person

import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.outlined.Movie
import com.composables.icons.materialsymbols.outlined.Tv

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.iregados.deckarr.api.radarr.dto.Movie
import com.iregados.deckarr.api.sonarr.dto.Series
import com.iregados.deckarr.core.components.DetailTopAppBar
import com.iregados.deckarr.core.components.MovieCard
import com.iregados.deckarr.core.components.SeriesCard
import com.iregados.deckarr.core.components.SimilarMediaSection
import com.iregados.deckarr.core.components.SmartSnackBar
import com.iregados.deckarr.feature.person.components.PersonDetailHeader
import com.iregados.deckarr.feature.person.components.PersonDetailInfoSection
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun PersonDetailScreen(
    personId: Long,
    personDetailViewModel: PersonDetailViewModel = koinViewModel(
        parameters = { parametersOf(personId) }
    ),
    popMainBackStack: () -> Unit,
    onMovieClick: (Movie) -> Unit,
    onMoviesListClick: (movies: List<Movie>, title: String) -> Unit,
    onSeriesClick: (Series) -> Unit,
    onSeriesListClick: (series: List<Series>, title: String) -> Unit,
    onPhotoClick: (imageUrl: String, contentDescription: String, aspectRatio: Float) -> Unit,
) {
    val uiState by personDetailViewModel.uiState.collectAsStateWithLifecycle()
    val scrollState = rememberScrollState()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        snackbarHost = { SmartSnackBar(personDetailViewModel.notificationFlow) },
    ) { paddingValues ->
        val person = uiState.person

        Box(modifier = Modifier.fillMaxSize()) {
            when {
                uiState.isLoading -> {
                    LinearProgressIndicator(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                top = paddingValues.calculateTopPadding() +
                                    TopAppBarDefaults.TopAppBarExpandedHeight,
                                start = 16.dp,
                                end = 16.dp,
                            ),
                    )
                }

                person == null -> {
                    Text(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(paddingValues),
                        text = uiState.error ?: "Error while loading person",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error,
                    )
                }

                else -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(scrollState),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        PersonDetailHeader(
                            person = person,
                            paddingValues = paddingValues,
                            onPhotoClick = onPhotoClick,
                        )

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                        ) {
                            PersonDetailInfoSection(person = person)

                            val movies = uiState.movies.orEmpty()
                            SimilarMediaSection(
                                title = "Movies",
                                items = movies,
                                isLoading = uiState.isLoadingMovies,
                                emptyMessage = "No movies available",
                                emptyIcon = MaterialSymbols.Outlined.Movie,
                                key = { it.tmdbId },
                                onHeaderClick = {
                                    onMoviesListClick(movies, "${person.name} - Movies")
                                },
                                itemContent = { movie ->
                                    MovieCard(
                                        modifier = Modifier
                                            .height(120.dp)
                                            .width(200.dp),
                                        movie = movie,
                                        onClick = { onMovieClick(movie) },
                                    )
                                },
                            )

                            val series = uiState.series.orEmpty()
                            SimilarMediaSection(
                                title = "Series",
                                items = series,
                                isLoading = uiState.isLoadingSeries,
                                emptyMessage = "No series available",
                                emptyIcon = MaterialSymbols.Outlined.Tv,
                                key = { item -> item.tvdbId.takeIf { it != 0L } ?: -item.tmdbId },
                                onHeaderClick = {
                                    onSeriesListClick(series, "${person.name} - Series")
                                },
                                itemContent = { item ->
                                    SeriesCard(
                                        modifier = Modifier
                                            .height(120.dp)
                                            .width(200.dp),
                                        series = item,
                                        onClick = { onSeriesClick(item) },
                                    )
                                },
                            )

                            Spacer(modifier = Modifier.height(paddingValues.calculateBottomPadding()))
                        }
                    }
                }
            }

            DetailTopAppBar(
                title = person?.name.orEmpty(),
                scrollState = if (!uiState.isLoading && person != null) scrollState else null,
                onBackClick = popMainBackStack,
                modifier = Modifier.align(Alignment.TopCenter),
            )
        }
    }
}
