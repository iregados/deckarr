package com.iregados.deckarr.core.util.extension

import com.iregados.deckarr.api.common.dto.CoverType
import com.iregados.deckarr.api.sonarr.dto.OriginalLanguage
import com.iregados.deckarr.api.sonarr.dto.Ratings
import com.iregados.deckarr.api.sonarr.dto.Season
import com.iregados.deckarr.api.sonarr.dto.Series
import com.iregados.deckarr.api.sonarr.dto.SeriesStatistics
import com.iregados.deckarr.api.sonarr.dto.SonarrImage
import com.iregados.deckarr.api.tmdb.dto.TmdbSeries
import com.iregados.deckarr.api.tmdb.dto.TmdbSeriesDetail
import kotlin.math.roundToInt

fun TmdbSeries.toSonarrSeries(): Series = Series(
    id = null,
    title = name,
    sortTitle = name,
    status = "",
    ended = false,
    overview = overview,
    previousAiring = null,
    network = null,
    airTime = null,
    images = buildList {
        add(
            SonarrImage(
                coverType = CoverType.Poster,
                url = null,
                remoteUrl = posterUrl,
            )
        )
        if (backdropUrl.isNotBlank()) {
            add(
                SonarrImage(
                    coverType = CoverType.FanArt,
                    url = null,
                    remoteUrl = backdropUrl,
                )
            )
        }
    },
    originalLanguage = OriginalLanguage(id = 0L, name = ""),
    seasons = emptyList(),
    year = firstAirDate?.take(4)?.toLongOrNull() ?: 0L,
    path = null,
    qualityProfileId = 0L,
    seasonFolder = false,
    monitored = false,
    monitorNewItems = "",
    useSceneNumbering = false,
    runtime = 0L,
    tvdbId = 0L,
    tvRageId = 0L,
    tvMazeId = 0L,
    tmdbId = id,
    imdbId = null,
    firstAired = firstAirDate,
    lastAired = null,
    seriesType = "",
    cleanTitle = name,
    titleSlug = "",
    rootFolderPath = null,
    certification = null,
    genres = emptyList(),
    added = "",
    ratings = Ratings(
        votes = voteCount,
        value = (voteAverage * 10).roundToInt() / 10.0,
    ),
    statistics = SeriesStatistics(
        seasonCount = 0L,
        episodeFileCount = 0L,
        episodeCount = 0L,
        totalEpisodeCount = 0L,
        sizeOnDisk = 0L,
        releaseGroups = null,
        percentOfEpisodes = 0.0,
    ),
    languageProfileId = 0L,
    nextAiring = null,
    addOptions = null,
)

fun TmdbSeriesDetail.toSonarrSeries(): Series {
    val normalizedStatus = when (status?.trim()?.lowercase()) {
        "returning series" -> "continuing"
        "ended", "canceled" -> "ended"
        "planned", "in production" -> "upcoming"
        else -> status.orEmpty()
    }
    val isEnded = status.equals("Ended", ignoreCase = true) ||
        status.equals("Canceled", ignoreCase = true)

    return Series(
        id = null,
        title = name,
        sortTitle = name,
        status = normalizedStatus,
        ended = isEnded,
        overview = overview,
        previousAiring = null,
        network = networks.firstOrNull { it.name.isNotBlank() }?.name,
        airTime = null,
        images = buildSeriesImages(posterUrl, backdropUrl),
        originalLanguage = OriginalLanguage(
            id = 0L,
            name = originalLanguage.orEmpty(),
        ),
        seasons = seasons.map { season ->
            Season(
                seasonNumber = season.seasonNumber,
                monitored = false,
                statistics = null,
            )
        },
        year = firstAirDate?.take(4)?.toLongOrNull() ?: 0L,
        path = null,
        qualityProfileId = 0L,
        seasonFolder = false,
        monitored = false,
        monitorNewItems = "",
        useSceneNumbering = false,
        runtime = episodeRunTime.firstOrNull { it > 0L } ?: 0L,
        tvdbId = externalIds?.tvdbId ?: 0L,
        tvRageId = 0L,
        tvMazeId = 0L,
        tmdbId = id,
        imdbId = externalIds?.imdbId?.takeIf { it.isNotBlank() },
        firstAired = firstAirDate,
        lastAired = lastAirDate,
        seriesType = "",
        cleanTitle = name,
        titleSlug = "",
        rootFolderPath = null,
        certification = null,
        genres = genres.map { it.name }.filter { it.isNotBlank() },
        added = "",
        ratings = Ratings(
            votes = voteCount,
            value = (voteAverage * 10).roundToInt() / 10.0,
        ),
        statistics = SeriesStatistics(
            seasonCount = numberOfSeasons,
            episodeFileCount = 0L,
            episodeCount = 0L,
            totalEpisodeCount = numberOfEpisodes,
            sizeOnDisk = 0L,
            releaseGroups = null,
            percentOfEpisodes = 0.0,
        ),
        languageProfileId = 0L,
        nextAiring = nextEpisodeToAir?.airDate,
        addOptions = null,
    )
}

private fun buildSeriesImages(
    posterUrl: String,
    backdropUrl: String,
): List<SonarrImage> = buildList {
    if (posterUrl.isNotBlank()) {
        add(
            SonarrImage(
                coverType = CoverType.Poster,
                url = null,
                remoteUrl = posterUrl,
            )
        )
    }
    if (backdropUrl.isNotBlank()) {
        add(
            SonarrImage(
                coverType = CoverType.FanArt,
                url = null,
                remoteUrl = backdropUrl,
            )
        )
    }
}