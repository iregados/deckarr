package com.iregados.deckarr.feature.releases.navigation.keys

import kotlinx.serialization.Serializable

@Serializable
sealed interface SearchReleaseParams {
    @Serializable
    data class Movie(
        val movieId: Long,
    ) : SearchReleaseParams

    @Serializable
    data class Season(
        val seriesId: Long,
        val seasonNumber: Long,
    ) : SearchReleaseParams

    @Serializable
    data class Episode(
        val episodeId: Long,
    ) : SearchReleaseParams
}
