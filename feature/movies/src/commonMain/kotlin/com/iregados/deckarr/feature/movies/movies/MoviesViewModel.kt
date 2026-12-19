package com.iregados.deckarr.feature.movies.movies

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.iregados.deckarr.core.domain.RadarrRepository
import com.iregados.deckarr.core.domain.TmdbRepository
import com.iregados.deckarr.core.domain.dto.RadarrLibraryState
import com.iregados.deckarr.core.domain.dto.TmdbMovieDiscoveryState
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

private const val TRENDING_MOVIES_LIMIT = 10

class MoviesViewModel(
    private val radarrRepository: RadarrRepository,
    private val tmdbRepository: TmdbRepository,
) : ViewModel() {
    val uiState: StateFlow<MoviesState> = combine(
        radarrRepository.libraryState,
        tmdbRepository.movieDiscoveryState,
    ) { radarr, tmdb ->
        radarr.toMoviesState(tmdb)
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        radarrRepository.libraryState.value.toMoviesState(
            tmdbRepository.movieDiscoveryState.value
        )
    )

    private fun RadarrLibraryState.toMoviesState(
        tmdb: TmdbMovieDiscoveryState,
    ): MoviesState = MoviesState(
        isLoading = isLoading,
        isLoadingDiscovery = tmdb.isLoading,
        needsConfiguration = needsConfiguration,
        error = error,
        movies = movies,
        recommendedMovies = tmdb.recommendedMovies,
        popularMovies = tmdb.popularMovies,
        trendingMovies = tmdb.trendingMovies?.take(TRENDING_MOVIES_LIMIT),
    )
}
