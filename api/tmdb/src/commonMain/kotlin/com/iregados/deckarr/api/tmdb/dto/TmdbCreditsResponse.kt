package com.iregados.deckarr.api.tmdb.dto

import kotlinx.serialization.Serializable

@Serializable
data class TmdbCreditsResponse(
    val id: Long,
    val cast: List<TmdbCastMember> = emptyList(),
    val crew: List<TmdbCrewMember> = emptyList(),
)
