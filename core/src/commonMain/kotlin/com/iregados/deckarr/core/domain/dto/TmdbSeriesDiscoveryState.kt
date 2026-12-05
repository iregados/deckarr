package com.iregados.deckarr.core.domain.dto

import com.iregados.deckarr.api.sonarr.dto.Series

data class TmdbSeriesDiscoveryState(
    val isLoading: Boolean = false,
    val recommendedSeries: List<Series>? = null,
    val trendingSeries: List<Series>? = null,
    val popularSeries: List<Series>? = null,
)
