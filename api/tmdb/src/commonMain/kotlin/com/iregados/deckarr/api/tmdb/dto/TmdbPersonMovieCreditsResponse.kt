package com.iregados.deckarr.api.tmdb.dto

import kotlinx.serialization.Serializable

@Serializable
data class TmdbPersonMovieCreditsResponse(
    val id: Long = 0L,
    val cast: List<TmdbMovie> = emptyList(),
)
