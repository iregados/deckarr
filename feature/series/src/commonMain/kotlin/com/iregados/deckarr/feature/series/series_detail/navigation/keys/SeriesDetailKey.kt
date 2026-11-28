package com.iregados.deckarr.feature.series.series_detail.navigation.keys

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data class SeriesDetailKey(
    val tvdbId: Long,
    val tmdbId: Long = 0L,
    val title: String = "",
) : NavKey