package com.iregados.deckarr.api.tmdb.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class TmdbSeriesDetail(
    val id: Long,
    val name: String,
    val overview: String? = null,
    val status: String? = null,
    @SerialName("first_air_date") val firstAirDate: String? = null,
    @SerialName("last_air_date") val lastAirDate: String? = null,
    @SerialName("next_episode_to_air") val nextEpisodeToAir: TmdbEpisodeAirInfo? = null,
    @SerialName("episode_run_time") val episodeRunTime: List<Long> = emptyList(),
    @SerialName("poster_path") val posterPath: String? = null,
    @SerialName("backdrop_path") val backdropPath: String? = null,
    val genres: List<TmdbGenre> = emptyList(),
    val networks: List<TmdbNetwork> = emptyList(),
    @SerialName("number_of_seasons") val numberOfSeasons: Long = 0L,
    @SerialName("number_of_episodes") val numberOfEpisodes: Long = 0L,
    val seasons: List<TmdbSeason> = emptyList(),
    @SerialName("vote_average") val voteAverage: Double = 0.0,
    @SerialName("vote_count") val voteCount: Long = 0L,
    @SerialName("external_ids") val externalIds: TmdbExternalIds? = null,
    @SerialName("original_language") val originalLanguage: String? = null,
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
data class TmdbNetwork(
    val name: String = "",
)

@Serializable
data class TmdbSeason(
    @SerialName("season_number") val seasonNumber: Long = 0L,
    @SerialName("episode_count") val episodeCount: Long = 0L,
)

@Serializable
data class TmdbEpisodeAirInfo(
    @SerialName("air_date") val airDate: String? = null,
)

@Serializable
data class TmdbExternalIds(
    @SerialName("imdb_id") val imdbId: String? = null,
    @SerialName("tvdb_id") val tvdbId: Long? = null,
)
