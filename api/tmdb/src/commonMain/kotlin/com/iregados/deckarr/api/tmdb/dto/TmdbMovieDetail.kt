package com.iregados.deckarr.api.tmdb.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class TmdbMovieDetail(
    val id: Long,
    val title: String,
    @SerialName("original_title") val originalTitle: String? = null,
    val overview: String? = null,
    val status: String? = null,
    @SerialName("release_date") val releaseDate: String? = null,
    val runtime: Long? = null,
    @SerialName("poster_path") val posterPath: String? = null,
    @SerialName("backdrop_path") val backdropPath: String? = null,
    @SerialName("imdb_id") val imdbId: String? = null,
    val genres: List<TmdbGenre> = emptyList(),
    @SerialName("vote_average") val voteAverage: Double = 0.0,
    @SerialName("vote_count") val voteCount: Long = 0L,
    val videos: TmdbVideosResponse? = null,
) {
    val posterUrl: String
        get() = posterPath?.let { "$IMAGE_BASE_URL$it" } ?: ""

    val backdropUrl: String
        get() = backdropPath?.takeIf { it.isNotBlank() }?.let { "$BACKDROP_BASE_URL$it" } ?: ""

    companion object {
        private const val IMAGE_BASE_URL = "https://image.tmdb.org/t/p/w500"
        private const val BACKDROP_BASE_URL = "https://image.tmdb.org/t/p/w1280"
    }
}

@Serializable
data class TmdbVideosResponse(
    val results: List<TmdbVideo> = emptyList(),
)

@Serializable
data class TmdbVideo(
    val key: String = "",
    val site: String = "",
    val type: String = "",
    val official: Boolean = false,
)
