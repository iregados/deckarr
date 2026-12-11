package com.iregados.deckarr.feature.series.series

import com.iregados.deckarr.api.sonarr.dto.Series

data class SeriesState(
    val isLoading: Boolean = true,
    val isLoadingDiscovery: Boolean = false,
    val needsConfiguration: Boolean = false,
    val error: String? = null,
    val series: List<Series>? = null,
    val recommendedSeries: List<Series>? = null,
    val popularSeries: List<Series>? = null,
    val trendingSeries: List<Series>? = null,
)
