package com.iregados.deckarr.feature.series.series_list

import com.iregados.deckarr.api.sonarr.dto.Series

data class SeriesListState(
    val isLoading: Boolean = true,
    val series: List<Series>? = null,
    val error: String? = null,
)
