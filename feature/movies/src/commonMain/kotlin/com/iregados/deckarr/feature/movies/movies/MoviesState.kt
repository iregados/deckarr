package com.iregados.deckarr.feature.movies.movies

import com.iregados.deckarr.api.radarr.dto.Movie

data class MoviesState(
    val isLoading: Boolean = true,
    val isLoadingRecommended: Boolean = false,
    val needsConfiguration: Boolean = false,
    val error: String? = null,
    val movies: List<Movie>? = null,
    val recommendedMovies: List<Movie>? = null,
)
