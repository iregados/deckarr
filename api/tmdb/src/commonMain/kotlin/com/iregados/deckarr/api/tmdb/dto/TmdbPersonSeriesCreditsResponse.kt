package com.iregados.deckarr.api.tmdb.dto

import kotlinx.serialization.Serializable

@Serializable
data class TmdbPersonSeriesCreditsResponse(
    val id: Long = 0L,
    val cast: List<TmdbSeries> = emptyList(),
)
