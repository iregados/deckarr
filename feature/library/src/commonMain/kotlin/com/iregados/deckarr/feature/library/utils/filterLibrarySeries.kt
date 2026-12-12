package com.iregados.deckarr.feature.library.utils

import com.iregados.deckarr.api.sonarr.dto.Series
import com.iregados.deckarr.feature.library.SeriesLibraryFilter

fun List<Series>.filterLibrarySeries(
    filter: SeriesLibraryFilter,
    query: String,
): List<Series> {
    val trimmedQuery = query.trim()
    if (filter == SeriesLibraryFilter.All && trimmedQuery.isEmpty()) return this

    return filter { series ->
        val matchesFilter = when (filter) {
            SeriesLibraryFilter.All -> true
            SeriesLibraryFilter.Continuing -> series.status.equals("continuing", ignoreCase = true)
            SeriesLibraryFilter.Ended -> series.ended || series.status.equals("ended", ignoreCase = true)
            SeriesLibraryFilter.Monitored -> series.monitored
            SeriesLibraryFilter.Unmonitored -> !series.monitored
            SeriesLibraryFilter.MissingEpisodes ->
                series.statistics.episodeFileCount < series.statistics.episodeCount
        }
        val matchesQuery = trimmedQuery.isEmpty() ||
            series.title.contains(trimmedQuery, ignoreCase = true)

        matchesFilter && matchesQuery
    }
}
