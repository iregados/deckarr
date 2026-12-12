package com.iregados.deckarr.feature.library

data class LibraryState(
    val mediaType: LibraryMediaType,
    val isLoading: Boolean = true,
    val needsConfiguration: Boolean = false,
    val error: String? = null,
    val items: LibraryItems? = null,
    val hasItems: Boolean = false,
    val filters: List<LibraryFilter> = when (mediaType) {
        LibraryMediaType.Movies -> MovieLibraryFilter.entries
        LibraryMediaType.Series -> SeriesLibraryFilter.entries
    },
    val defaultFilter: LibraryFilter = when (mediaType) {
        LibraryMediaType.Movies -> MovieLibraryFilter.All
        LibraryMediaType.Series -> SeriesLibraryFilter.All
    },
    val selectedFilter: LibraryFilter = defaultFilter,
    val query: String = "",
)
