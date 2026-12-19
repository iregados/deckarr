package com.iregados.deckarr.feature.library

import com.iregados.deckarr.api.radarr.dto.Movie
import com.iregados.deckarr.api.sonarr.dto.Series
import com.iregados.deckarr.core.util.dto.SortSelection
import kotlinx.serialization.Serializable

@Serializable
enum class LibraryMediaType {
    Movies,
    Series,
}

sealed interface LibraryFilter {
    val label: String
}

enum class MovieLibraryFilter(override val label: String) : LibraryFilter {
    All("All"),
    Downloaded("Downloaded"),
    Missing("Missing"),
    Monitored("Monitored"),
    Unmonitored("Unmonitored"),
}

enum class SeriesLibraryFilter(override val label: String) : LibraryFilter {
    All("All"),
    Continuing("Continuing"),
    Ended("Ended"),
    Monitored("Monitored"),
    Unmonitored("Unmonitored"),
    MissingEpisodes("Missing episodes"),
}

sealed interface LibraryItems {
    data class Movies(val items: List<Movie>) : LibraryItems
    data class SeriesList(val items: List<Series>) : LibraryItems
}

data class LibraryState(
    val mediaType: LibraryMediaType,
    val isLoading: Boolean = true,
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
    val sort: SortSelection<LibrarySort> = SortSelection(LibrarySort.Added),
    val query: String = "",
)
