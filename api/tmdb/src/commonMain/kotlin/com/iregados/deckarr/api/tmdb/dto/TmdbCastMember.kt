package com.iregados.deckarr.api.tmdb.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class TmdbCastMember(
    val id: Long,
    val name: String,
    @SerialName("original_name") val originalName: String? = null,
    @SerialName("known_for_department") val knownForDepartment: String? = null,
    @SerialName("profile_path") val profilePath: String? = null,
    val character: String? = null,
    @SerialName("credit_id") val creditId: String? = null,
    val order: Int = Int.MAX_VALUE,
    val popularity: Double = 0.0,
) {
    val profileUrl: String
        get() = profilePath?.takeIf { it.isNotBlank() }?.let { "$IMAGE_BASE_URL$it" } ?: ""

    companion object {
        private const val IMAGE_BASE_URL = "https://image.tmdb.org/t/p/h632"
    }
}
