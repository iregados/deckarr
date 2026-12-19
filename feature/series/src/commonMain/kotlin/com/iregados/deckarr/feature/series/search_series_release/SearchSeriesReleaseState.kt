package com.iregados.deckarr.feature.series.search_series_release

import com.iregados.deckarr.core.util.dto.ReleaseGrabState
import com.iregados.deckarr.core.util.dto.ReleaseItem
import com.iregados.deckarr.core.util.dto.ReleaseSortOption
import com.iregados.deckarr.core.util.dto.SortSelection

data class SearchSeriesReleaseState(
    val isLoading: Boolean = true,
    val releases: List<ReleaseItem>? = null,
    val grabStates: Map<String, ReleaseGrabState> = emptyMap(),
    val sort: SortSelection<ReleaseSortOption> = SortSelection(ReleaseSortOption.APPROVED),
)
