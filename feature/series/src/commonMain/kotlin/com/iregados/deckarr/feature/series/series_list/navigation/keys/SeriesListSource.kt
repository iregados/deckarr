package com.iregados.deckarr.feature.series.series_list.navigation.keys

import kotlinx.serialization.Serializable

@Serializable
sealed interface SeriesListSource {
    @Serializable
    data object Recommended : SeriesListSource

    @Serializable
    data object Popular : SeriesListSource

    @Serializable
    data class Similar(val tmdbId: Long) : SeriesListSource

    @Serializable
    data class ByPerson(val personId: Long) : SeriesListSource
}
