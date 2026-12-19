package com.iregados.deckarr.feature.movies.movies_list.navigation.keys

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data class MoviesListKey(
    val source: MoviesListSource,
    val title: String,
) : NavKey
