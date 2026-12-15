package com.iregados.deckarr.feature.movies.movie_detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavKey
import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.outlined.Movie
import com.iregados.deckarr.api.tmdb.dto.TmdbCastMember
import com.iregados.deckarr.core.components.CastSection
import com.iregados.deckarr.core.components.DetailTopAppBar
import com.iregados.deckarr.core.components.LoadingContent
import com.iregados.deckarr.core.components.MediaGenresRow
import com.iregados.deckarr.core.components.MediaOverviewSection
import com.iregados.deckarr.core.components.MediaSpecPill
import com.iregados.deckarr.core.components.MovieCard
import com.iregados.deckarr.core.components.SimilarMediaSection
import com.iregados.deckarr.core.components.SmartSnackBar
import com.iregados.deckarr.core.util.extension.toHourAndMinute
import com.iregados.deckarr.feature.movies.movie_detail.components.AddMovieDialog
import com.iregados.deckarr.feature.movies.movie_detail.components.MovieDetailActionsRow
import com.iregados.deckarr.feature.movies.movie_detail.components.MovieDetailHeader
import com.iregados.deckarr.feature.movies.movie_detail.components.MovieLibraryCard
import com.iregados.deckarr.feature.movies.movie_detail.components.MovieRatingsSection
import com.iregados.deckarr.feature.movies.movie_detail.components.MovieReleaseDatesSection
import com.iregados.deckarr.feature.movies.movie_detail.components.RemoveMovieDialog
import com.iregados.deckarr.feature.movies.movie_detail.navigation.keys.MovieDetailKey
import com.iregados.deckarr.feature.movies.movie_detail.utils.formatRadarrStatus
import com.iregados.deckarr.feature.movies.movies_list.navigation.keys.MoviesListKey
import com.iregados.deckarr.feature.movies.search_movie_release.navigation.keys.SearchMovieReleaseKey
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MovieDetailScreen(
    tmdbId: Long,
    movieDetailViewModel: MovieDetailViewModel = koinViewModel(
        parameters = { parametersOf(tmdbId) }
    ),
    popMainBackStack: () -> Unit,
    navigateMainTo: (NavKey) -> Unit,
    onPersonClick: (Long) -> Unit,
    onPeopleListClick: (people: List<TmdbCastMember>, title: String) -> Unit,
    onPosterClick: (imageUrl: String, contentDescription: String, aspectRatio: Float) -> Unit,
) {
    val uiState by movieDetailViewModel.uiState.collectAsStateWithLifecycle()

    var showAddNewMovieDialog by remember { mutableStateOf(false) }
    var showRemoveMovieDialog by remember { mutableStateOf(false) }
    val scrollState = rememberScrollState()

    Scaffold(
        modifier = Modifier
            .fillMaxSize(),
        snackbarHost = { SmartSnackBar(movieDetailViewModel.notificationFlow) }
    ) { paddingValues ->
        val movie = uiState.movie

        Box(modifier = Modifier.fillMaxSize()) {
            when {
                uiState.isLoading -> {
                    LoadingContent(
                        message = "Loading movie...",
                        modifier = Modifier.padding(paddingValues),
                    )
                }

                movie == null -> {
                    Text(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(paddingValues),
                        text = "Error while loading movie",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                else -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(scrollState),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        MovieDetailHeader(
                            modifier = Modifier,
                            movie = movie,
                            paddingValues = paddingValues,
                            onPosterClick = onPosterClick,
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            val qualityProfileName = remember(
                                movie.qualityProfileId,
                                uiState.radarrQualityProfiles,
                            ) {
                                uiState.radarrQualityProfiles
                                    ?.firstOrNull { it.id == movie.qualityProfileId }
                                    ?.name
                                    ?.takeIf { it.isNotBlank() }
                            }

                            val hasSpecPills = movie.year > 0L ||
                                movie.runtime > 0L ||
                                movie.status.isNotBlank()
                            val hasGenres = movie.genres.any { it.isNotBlank() }
                            val originalTitle = movie.originalTitle?.takeIf {
                                it.isNotBlank() && !it.equals(movie.title, ignoreCase = true)
                            }
                            if (hasSpecPills || hasGenres || originalTitle != null) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    if (hasSpecPills) {
                                        FlowRow(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp),
                                        ) {
                                            if (movie.year > 0L) {
                                                MediaSpecPill(text = movie.year.toString())
                                            }
                                            if (movie.runtime > 0L) {
                                                MediaSpecPill(text = movie.runtime.toHourAndMinute())
                                            }
                                            if (movie.status.isNotBlank()) {
                                                MediaSpecPill(
                                                    text = formatRadarrStatus(movie.status),
                                                    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                                                    contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                                                )
                                            }
                                        }
                                    }

                                    MediaGenresRow(genres = movie.genres)

                                    if (originalTitle != null) {
                                        Text(
                                            text = "Original title: $originalTitle",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }

                            MovieDetailActionsRow(
                                movie = movie,
                                isAdding = uiState.isAdding,
                                isRemoving = uiState.isRemoving,
                                onSearchReleaseClick = {
                                    navigateMainTo(SearchMovieReleaseKey(movie))
                                },
                                onAddClick = { showAddNewMovieDialog = true },
                                onRemoveClick = { showRemoveMovieDialog = true },
                            )

                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                MovieRatingsSection(ratings = movie.ratings)
                                MovieReleaseDatesSection(movie = movie)
                            }

                            MovieLibraryCard(
                                movie = movie,
                                qualityProfileName = qualityProfileName,
                                isUpdatingMonitored = uiState.isUpdatingMonitored,
                                onToggleMonitored = {
                                    movieDetailViewModel.onEvent(MovieDetailEvent.ToggleMonitored)
                                },
                            )

                            MediaOverviewSection(
                                overview = movie.overview,
                                contentKey = movie.tmdbId,
                            )

                            CastSection(
                                cast = uiState.cast.orEmpty(),
                                isLoading = uiState.isLoadingCast,
                                onPersonClick = onPersonClick,
                                onHeaderClick = {
                                    onPeopleListClick(uiState.cast.orEmpty(), "Cast")
                                },
                            )

                            val similarMovies = uiState.similarMovies.orEmpty()
                            SimilarMediaSection(
                                title = "Similar Movies",
                                items = similarMovies,
                                isLoading = uiState.isLoadingSimilar,
                                emptyMessage = "No similar movies available",
                                emptyIcon = MaterialSymbols.Outlined.Movie,
                                key = { it.tmdbId },
                                onHeaderClick = {
                                    navigateMainTo(
                                        MoviesListKey(
                                            movies = similarMovies,
                                            title = "Similar Movies",
                                        )
                                    )
                                },
                                itemContent = { similarMovie ->
                                    MovieCard(
                                        modifier = Modifier
                                            .height(120.dp)
                                            .width(200.dp),
                                        movie = similarMovie,
                                        onClick = {
                                            navigateMainTo(MovieDetailKey(similarMovie.tmdbId))
                                        },
                                    )
                                },
                            )

                            Spacer(
                                modifier = Modifier.height(paddingValues.calculateBottomPadding())
                            )
                        }
                    }
                }
            }

            DetailTopAppBar(
                title = movie?.title.orEmpty(),
                scrollState = if (!uiState.isLoading && movie != null) scrollState else null,
                onBackClick = popMainBackStack,
                modifier = Modifier.align(Alignment.TopCenter),
            )
        }
    }

    AddMovieDialog(
        showDialog = showAddNewMovieDialog,
        uiState = uiState,
        onAddMovie = { qualityProfileId, rootFolderPath, shouldMonitor ->
            showAddNewMovieDialog = false
            movieDetailViewModel.onEvent(
                MovieDetailEvent.AddMovie(
                    qualityProfileId = qualityProfileId,
                    rootFolderPath = rootFolderPath,
                    shouldMonitor = shouldMonitor,
                )
            )
        },
        onDismiss = { showAddNewMovieDialog = false }
    )

    RemoveMovieDialog(
        showDialog = showRemoveMovieDialog,
        onRemoveMovie = { addToExclusionList, deleteFiles ->
            movieDetailViewModel.onEvent(
                MovieDetailEvent.RemoveMovie(
                    addToExclusionList = addToExclusionList,
                    deleteFiles = deleteFiles,
                )
            )
        },
        onDismiss = { showRemoveMovieDialog = false }
    )
}