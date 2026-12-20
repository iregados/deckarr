package com.iregados.deckarr.feature.releases

sealed class SearchReleaseEvent {
    data class GrabRelease(val releaseKey: String) : SearchReleaseEvent()

    data class SelectSort(val option: ReleaseSortOption) : SearchReleaseEvent()

    data object ToggleApprovedOnly : SearchReleaseEvent()

    data object Retry : SearchReleaseEvent()
}
