package com.iregados.deckarr.feature.movies.movies.utils

import com.iregados.deckarr.core.domain.dto.RadarrLibraryState
import com.iregados.deckarr.core.domain.dto.TmdbMovieDiscoveryState
import com.iregados.deckarr.feature.movies.movies.MoviesState

fun RadarrLibraryState.withMovies(
    tmdb: TmdbMovieDiscoveryState,
): MoviesState = MoviesState(
    isLoading = isLoading,
    isLoadingRecommended = tmdb.isLoading,
    needsConfiguration = needsConfiguration,
    error = error,
    movies = movies,
    recommendedMovies = tmdb.recommendedMovies,
)
