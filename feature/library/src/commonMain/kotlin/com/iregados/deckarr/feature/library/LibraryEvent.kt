package com.iregados.deckarr.feature.library

sealed class LibraryEvent {
    data class SetSelectedFilter(
        val filter: LibraryFilter,
    ) : LibraryEvent()

    data class SetSort(
        val sort: LibrarySort,
    ) : LibraryEvent()

    data class SetQuery(
        val query: String,
    ) : LibraryEvent()
}
