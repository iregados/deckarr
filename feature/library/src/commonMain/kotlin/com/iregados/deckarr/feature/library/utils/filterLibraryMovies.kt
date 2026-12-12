package com.iregados.deckarr.feature.library.utils

import com.iregados.deckarr.api.radarr.dto.Movie
import com.iregados.deckarr.feature.library.MovieLibraryFilter

fun List<Movie>.filterLibraryMovies(
    filter: MovieLibraryFilter,
    query: String,
): List<Movie> {
    val trimmedQuery = query.trim()
    if (filter == MovieLibraryFilter.All && trimmedQuery.isEmpty()) return this

    return filter { movie ->
        val matchesFilter = when (filter) {
            MovieLibraryFilter.All -> true
            MovieLibraryFilter.Downloaded -> movie.hasFile == true
            MovieLibraryFilter.Missing -> movie.hasFile != true
            MovieLibraryFilter.Monitored -> movie.monitored == true
            MovieLibraryFilter.Unmonitored -> movie.monitored != true
        }
        val matchesQuery = trimmedQuery.isEmpty() ||
            movie.title.contains(trimmedQuery, ignoreCase = true) ||
            movie.originalTitle?.contains(trimmedQuery, ignoreCase = true) == true

        matchesFilter && matchesQuery
    }
}
