package com.iregados.deckarr.core.domain.dto

import com.iregados.deckarr.api.radarr.dto.Movie

data class TmdbMovieDiscoveryState(
    val isLoading: Boolean = false,
    val recommendedMovies: List<Movie>? = null,
    val trendingMovies: List<Movie>? = null,
    val popularMovies: List<Movie>? = null,
)
