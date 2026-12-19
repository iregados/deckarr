package com.iregados.deckarr.feature.series.series_list.navigation.keys

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data class SeriesListKey(
    val source: SeriesListSource,
    val title: String,
) : NavKey