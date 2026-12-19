package com.iregados.deckarr.feature.movies.movies_list.navigation.keys

import kotlinx.serialization.Serializable

@Serializable
sealed interface MoviesListSource {
    @Serializable
    data object Recommended : MoviesListSource

    @Serializable
    data object Popular : MoviesListSource

    @Serializable
    data class Similar(val tmdbId: Long) : MoviesListSource

    @Serializable
    data class ByPerson(val personId: Long) : MoviesListSource
}
