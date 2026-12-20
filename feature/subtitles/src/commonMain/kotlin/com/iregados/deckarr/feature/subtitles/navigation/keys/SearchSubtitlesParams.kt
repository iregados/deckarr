package com.iregados.deckarr.feature.subtitles.navigation.keys

import kotlinx.serialization.Serializable

@Serializable
sealed interface SearchSubtitlesParams {
    @Serializable
    data class Movie(
        val radarrId: Long,
    ) : SearchSubtitlesParams

    @Serializable
    data class Episode(
        val seriesId: Long,
        val episodeId: Long,
    ) : SearchSubtitlesParams
}
