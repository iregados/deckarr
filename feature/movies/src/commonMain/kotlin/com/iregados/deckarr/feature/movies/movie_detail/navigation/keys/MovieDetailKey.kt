package com.iregados.deckarr.feature.movies.movie_detail.navigation.keys

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data class MovieDetailKey(
    val tmdbId: Long
) : NavKey