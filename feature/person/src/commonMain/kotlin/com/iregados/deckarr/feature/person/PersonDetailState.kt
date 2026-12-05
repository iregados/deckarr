package com.iregados.deckarr.feature.person

import com.iregados.deckarr.api.radarr.dto.Movie
import com.iregados.deckarr.api.sonarr.dto.Series
import com.iregados.deckarr.api.tmdb.dto.TmdbPerson

data class PersonDetailState(
    val isLoading: Boolean = true,
    val isLoadingMovies: Boolean = false,
    val isLoadingSeries: Boolean = false,
    val error: String? = null,
    val person: TmdbPerson? = null,
    val movies: List<Movie>? = null,
    val series: List<Series>? = null,
)
