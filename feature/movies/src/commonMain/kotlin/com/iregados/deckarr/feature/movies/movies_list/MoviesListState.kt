package com.iregados.deckarr.feature.movies.movies_list

import com.iregados.deckarr.api.radarr.dto.Movie

data class MoviesListState(
    val isLoading: Boolean = true,
    val movies: List<Movie>? = null,
    val error: String? = null,
)
