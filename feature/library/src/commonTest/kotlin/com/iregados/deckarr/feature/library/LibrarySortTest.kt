package com.iregados.deckarr.feature.library

import com.iregados.deckarr.api.radarr.dto.Imdb
import com.iregados.deckarr.api.radarr.dto.Movie
import com.iregados.deckarr.api.radarr.dto.Ratings as RadarrRatings
import com.iregados.deckarr.api.radarr.dto.RottenTomatoes
import com.iregados.deckarr.api.radarr.dto.Tmdb
import com.iregados.deckarr.api.sonarr.dto.OriginalLanguage
import com.iregados.deckarr.api.sonarr.dto.Ratings as SonarrRatings
import com.iregados.deckarr.api.sonarr.dto.Series
import com.iregados.deckarr.api.sonarr.dto.SeriesStatistics
import com.iregados.deckarr.core.util.dto.SortSelection
import kotlin.test.Test
import kotlin.test.assertEquals

class LibrarySortTest {
    @Test
    fun sortLibraryMoviesHandlesAddedTitleYearSizeAndRating() {
        val alpha = movie(
            tmdbId = 1,
            title = "Alpha",
            added = "2025-01-01T00:00:00Z",
            year = 2020,
            sizeOnDisk = 3_000,
            ratings = RadarrRatings(
                imdb = Imdb(votes = 100, value = 8.4, type = "user"),
                tmdb = null,
                metacritic = null,
                rottenTomatoes = null,
                trakt = null,
            ),
        )
        val beta = movie(
            tmdbId = 2,
            title = "Beta",
            added = "2025-03-01T00:00:00Z",
            year = 0,
            sizeOnDisk = 1_000,
            ratings = RadarrRatings(
                imdb = null,
                tmdb = Tmdb(votes = 50, value = 7.2, type = "user"),
                metacritic = null,
                rottenTomatoes = null,
                trakt = null,
            ),
        )
        val gamma = movie(
            tmdbId = 3,
            title = "Gamma",
            added = "2025-02-01T00:00:00Z",
            year = 2024,
            sizeOnDisk = 5_000,
            ratings = RadarrRatings(
                imdb = null,
                tmdb = null,
                metacritic = null,
                rottenTomatoes = RottenTomatoes(votes = 10, value = 91, type = "critic"),
                trakt = null,
            ),
        )
        val unrated = movie(
            tmdbId = 4,
            title = "Delta",
            added = null,
            year = 2018,
            sizeOnDisk = null,
            ratings = null,
        )
        val movies = listOf(alpha, beta, gamma, unrated)

        assertEquals(
            listOf(2L, 3L, 1L, 4L),
            movies.sortLibraryMovies(SortSelection(LibrarySort.Added)).map { it.tmdbId },
        )
        assertEquals(
            listOf(1L, 2L, 4L, 3L),
            movies.sortLibraryMovies(SortSelection(LibrarySort.Title)).map { it.tmdbId },
        )
        assertEquals(
            listOf(4L, 1L, 3L, 2L),
            movies.sortLibraryMovies(SortSelection(LibrarySort.Year, ascending = true)).map { it.tmdbId },
        )
        assertEquals(
            listOf(3L, 1L, 4L, 2L),
            movies.sortLibraryMovies(SortSelection(LibrarySort.Year, ascending = false)).map { it.tmdbId },
        )
        assertEquals(
            listOf(3L, 1L, 2L, 4L),
            movies.sortLibraryMovies(SortSelection(LibrarySort.Size)).map { it.tmdbId },
        )
        assertEquals(
            listOf(3L, 1L, 2L, 4L),
            movies.sortLibraryMovies(SortSelection(LibrarySort.Rating, ascending = false)).map { it.tmdbId },
        )
        assertEquals(
            listOf(2L, 1L, 3L, 4L),
            movies.sortLibraryMovies(SortSelection(LibrarySort.Rating, ascending = true)).map { it.tmdbId },
        )
    }

    @Test
    fun sortLibrarySeriesUsesSortTitleAndPlacesZeroRatingLast() {
        val theShow = series(
            tvdbId = 1,
            title = "The Bear",
            sortTitle = "bear",
            added = "2025-01-01T00:00:00Z",
            year = 2022,
            sizeOnDisk = 2_000,
            rating = 8.6,
        )
        val arcane = series(
            tvdbId = 2,
            title = "Arcane",
            sortTitle = "",
            added = "2025-02-01T00:00:00Z",
            year = 2021,
            sizeOnDisk = 4_000,
            rating = 9.0,
        )
        val unrated = series(
            tvdbId = 3,
            title = "Unrated",
            sortTitle = "unrated",
            added = "2025-03-01T00:00:00Z",
            year = 0,
            sizeOnDisk = 500,
            rating = 0.0,
        )
        val list = listOf(theShow, arcane, unrated)

        assertEquals(
            listOf(2L, 1L, 3L),
            list.sortLibrarySeries(SortSelection(LibrarySort.Title)).map { it.tvdbId },
        )
        assertEquals(
            listOf(3L, 2L, 1L),
            list.sortLibrarySeries(SortSelection(LibrarySort.Added)).map { it.tvdbId },
        )
        assertEquals(
            listOf(2L, 1L, 3L),
            list.sortLibrarySeries(SortSelection(LibrarySort.Size)).map { it.tvdbId },
        )
        assertEquals(
            listOf(1L, 2L, 3L),
            list.sortLibrarySeries(SortSelection(LibrarySort.Rating, ascending = true)).map { it.tvdbId },
        )
    }

    private fun movie(
        tmdbId: Long,
        title: String,
        added: String?,
        year: Long,
        sizeOnDisk: Long?,
        ratings: RadarrRatings?,
    ): Movie = Movie(
        title = title,
        originalTitle = title,
        sizeOnDisk = sizeOnDisk,
        status = "released",
        overview = "",
        inCinemas = null,
        physicalRelease = null,
        digitalRelease = null,
        releaseDate = null,
        images = emptyList(),
        year = year,
        youTubeTrailerId = "",
        hasFile = sizeOnDisk != null && sizeOnDisk > 0,
        movieFileId = null,
        monitored = true,
        folderName = null,
        runtime = 120,
        cleanTitle = title.lowercase(),
        imdbId = null,
        tmdbId = tmdbId,
        genres = emptyList(),
        added = added,
        id = tmdbId,
        ratings = ratings,
        movieFile = null,
        isAvailable = true,
        isExisting = true,
        path = null,
        rootFolderPath = null,
        qualityProfileId = 1,
        addOptions = null,
        minimumAvailability = null,
    )

    private fun series(
        tvdbId: Long,
        title: String,
        sortTitle: String,
        added: String,
        year: Long,
        sizeOnDisk: Long,
        rating: Double,
    ): Series = Series(
        id = tvdbId,
        title = title,
        sortTitle = sortTitle,
        status = "continuing",
        ended = false,
        overview = null,
        previousAiring = null,
        network = null,
        airTime = null,
        images = emptyList(),
        originalLanguage = OriginalLanguage(1, "English"),
        seasons = emptyList(),
        year = year,
        path = null,
        qualityProfileId = 1,
        seasonFolder = true,
        monitored = true,
        monitorNewItems = "all",
        useSceneNumbering = false,
        runtime = 45,
        tvdbId = tvdbId,
        tvRageId = 0,
        tvMazeId = 0,
        tmdbId = tvdbId,
        imdbId = null,
        firstAired = null,
        lastAired = null,
        seriesType = "standard",
        cleanTitle = title.lowercase(),
        titleSlug = title.lowercase(),
        rootFolderPath = null,
        certification = null,
        genres = emptyList(),
        added = added,
        ratings = SonarrRatings(votes = 10, value = rating),
        statistics = SeriesStatistics(
            seasonCount = 1,
            episodeFileCount = 1,
            episodeCount = 1,
            totalEpisodeCount = 1,
            sizeOnDisk = sizeOnDisk,
            releaseGroups = null,
            percentOfEpisodes = 100.0,
        ),
        languageProfileId = 1,
        nextAiring = null,
        addOptions = null,
    )
}
