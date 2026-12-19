package com.iregados.deckarr.feature.person.navigation.keys

import kotlinx.serialization.Serializable

@Serializable
sealed interface PersonListSource {
    @Serializable
    data class MovieCast(val tmdbId: Long) : PersonListSource

    @Serializable
    data class SeriesCast(val tmdbId: Long) : PersonListSource
}
