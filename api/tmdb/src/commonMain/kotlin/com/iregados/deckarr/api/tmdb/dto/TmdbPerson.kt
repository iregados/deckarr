package com.iregados.deckarr.api.tmdb.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class TmdbPerson(
    val id: Long,
    val name: String,
    val biography: String? = null,
    val birthday: String? = null,
    val deathday: String? = null,
    @SerialName("place_of_birth") val placeOfBirth: String? = null,
    @SerialName("known_for_department") val knownForDepartment: String? = null,
    @SerialName("profile_path") val profilePath: String? = null,
    @SerialName("imdb_id") val imdbId: String? = null,
    val popularity: Double = 0.0,
    @SerialName("also_known_as") val alsoKnownAs: List<String> = emptyList(),
) {
    val profileUrl: String
        get() = profilePath?.takeIf { it.isNotBlank() }?.let { "$IMAGE_BASE_URL$it" } ?: ""

    companion object {
        private const val IMAGE_BASE_URL = "https://image.tmdb.org/t/p/h632"
    }
}
