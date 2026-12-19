package com.iregados.deckarr.api.tmdb.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class TmdbCreditsResponse(
    val id: Long,
    val cast: List<TmdbCastMember> = emptyList(),
    val crew: List<TmdbCrewMember> = emptyList(),
)

@Serializable
data class TmdbCrewMember(
    val id: Long,
    val name: String,
    @SerialName("original_name") val originalName: String? = null,
    @SerialName("known_for_department") val knownForDepartment: String? = null,
    @SerialName("profile_path") val profilePath: String? = null,
    val department: String? = null,
    val job: String? = null,
    @SerialName("credit_id") val creditId: String? = null,
    val popularity: Double = 0.0,
)

@Serializable
data class TmdbPersonMovieCreditsResponse(
    val id: Long = 0L,
    val cast: List<TmdbMovie> = emptyList(),
)

@Serializable
data class TmdbPersonSeriesCreditsResponse(
    val id: Long = 0L,
    val cast: List<TmdbSeries> = emptyList(),
)
