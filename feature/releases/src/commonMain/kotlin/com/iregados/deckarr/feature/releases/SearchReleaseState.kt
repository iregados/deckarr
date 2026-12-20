package com.iregados.deckarr.feature.releases

import com.iregados.deckarr.core.util.dto.SortSelection

data class SearchReleaseState(
    val isLoading: Boolean = true,
    val releases: List<ReleaseItem>? = null,
    val errorMessage: String? = null,
    val grabStates: Map<String, ReleaseGrabState> = emptyMap(),
    val sort: SortSelection<ReleaseSortOption> = SortSelection(ReleaseSortOption.APPROVED),
    val approvedOnly: Boolean = false,
)
