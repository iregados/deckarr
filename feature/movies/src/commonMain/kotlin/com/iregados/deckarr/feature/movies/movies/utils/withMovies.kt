package com.iregados.deckarr.feature.movies.movies.utils

import com.iregados.deckarr.core.domain.dto.RadarrLibraryState
import com.iregados.deckarr.core.domain.dto.TmdbMovieDiscoveryState
import com.iregados.deckarr.feature.movies.movies.MoviesState

private const val TRENDING_MOVIES_LIMIT = 10

fun RadarrLibraryState.withMovies(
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
