package com.iregados.deckarr.feature.library

import com.iregados.deckarr.api.radarr.dto.Movie
import com.iregados.deckarr.api.sonarr.dto.Series
import com.iregados.deckarr.core.util.dto.SortOption
import com.iregados.deckarr.core.util.dto.SortSelection
import com.iregados.deckarr.core.util.extension.compareByNullable

enum class LibrarySort(
    override val label: String,
    override val defaultAscending: Boolean,
) : SortOption {
    Added("Added", defaultAscending = false),
    Title("Title", defaultAscending = true),
    Year("Year", defaultAscending = false),
    Size("Size", defaultAscending = false),
    Rating("Rating", defaultAscending = false),
}

internal fun List<Movie>.sortLibraryMovies(sort: SortSelection<LibrarySort>): List<Movie> {
    val primary = when (sort.option) {
        LibrarySort.Added -> compareByNullable<Movie, String>(sort.ascending) {
            it.added?.takeIf(String::isNotBlank)
        }

        LibrarySort.Title -> compareByNullable<Movie, String>(sort.ascending) {
            it.title.lowercase().takeIf(String::isNotBlank)
        }

        LibrarySort.Year -> compareByNullable<Movie, Long>(sort.ascending) {
            it.year.takeIf { year -> year > 0L }
        }

        LibrarySort.Size -> compareByNullable<Movie, Long>(sort.ascending) {
            it.sizeOnDisk ?: 0L
        }

        LibrarySort.Rating -> compareByNullable<Movie, Double>(sort.ascending) {
            it.sortableRating()
        }
    }

    return sortedWith(
        primary
            .thenBy { it.title.lowercase() }
            .thenBy { it.tmdbId }
    )
}

internal fun List<Series>.sortLibrarySeries(sort: SortSelection<LibrarySort>): List<Series> {
    val primary = when (sort.option) {
        LibrarySort.Added -> compareByNullable<Series, String>(sort.ascending) {
            it.added.takeIf(String::isNotBlank)
        }

        LibrarySort.Title -> compareByNullable<Series, String>(sort.ascending) {
            it.sortableTitle().takeIf(String::isNotBlank)
        }

        LibrarySort.Year -> compareByNullable<Series, Long>(sort.ascending) {
            it.year.takeIf { year -> year > 0L }
        }

        LibrarySort.Size -> compareByNullable<Series, Long>(sort.ascending) {
            it.statistics.sizeOnDisk
        }

        LibrarySort.Rating -> compareByNullable<Series, Double>(sort.ascending) {
            it.ratings.value.takeIf { value -> value > 0.0 }
        }
    }

    return sortedWith(
        primary
            .thenBy { it.sortableTitle() }
            .thenBy { it.tvdbId }
            .thenBy { it.tmdbId }
    )
}

private fun Movie.sortableRating(): Double? {
    val currentRatings = ratings ?: return null
    return currentRatings.imdb?.value?.takeIf { it > 0.0 }
        ?: currentRatings.tmdb?.value?.takeIf { it > 0.0 }
        ?: currentRatings.trakt?.value?.takeIf { it > 0.0 }
        ?: currentRatings.rottenTomatoes?.value?.takeIf { it > 0L }?.let { it / 10.0 }
        ?: currentRatings.metacritic?.value?.takeIf { it > 0L }?.let { it / 10.0 }
}

private fun Series.sortableTitle(): String = sortTitle.ifBlank { title }.lowercase()
