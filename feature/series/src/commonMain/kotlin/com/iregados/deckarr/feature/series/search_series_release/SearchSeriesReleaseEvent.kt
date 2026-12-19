package com.iregados.deckarr.feature.series.search_series_release

import com.iregados.deckarr.core.util.dto.ReleaseSortOption

sealed class SearchSeriesReleaseEvent {
    data class GrabRelease(val releaseKey: String) : SearchSeriesReleaseEvent()

    data class SelectSort(val option: ReleaseSortOption) : SearchSeriesReleaseEvent()
}
