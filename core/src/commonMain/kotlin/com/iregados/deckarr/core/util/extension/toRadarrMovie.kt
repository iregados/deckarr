package com.iregados.deckarr.core.util.extension

import com.iregados.deckarr.api.common.dto.CoverType
import com.iregados.deckarr.api.radarr.dto.Imdb
import com.iregados.deckarr.api.radarr.dto.Movie
import com.iregados.deckarr.api.radarr.dto.RadarrImage
import com.iregados.deckarr.api.radarr.dto.Ratings
import com.iregados.deckarr.api.tmdb.dto.TmdbMovie
import kotlin.math.roundToInt

fun TmdbMovie.toRadarrMovie(): Movie = Movie(
    title = title,
    originalTitle = null,
    sizeOnDisk = null,
    status = "",
    overview = overview ?: "",
    inCinemas = null,
    physicalRelease = null,
    digitalRelease = null,
    releaseDate = releaseDate,
    images = buildList {
        add(
            RadarrImage(
                coverType = CoverType.Poster,
                url = null,
                remoteUrl = posterUrl,
            )
        )
        if (backdropUrl.isNotBlank()) {
            add(
                RadarrImage(
                    coverType = CoverType.FanArt,
                    url = null,
                    remoteUrl = backdropUrl,
                )
            )
        }
    },
    year = releaseDate?.take(4)?.toLongOrNull() ?: 0L,
    youTubeTrailerId = "",
    hasFile = null,
    movieFileId = null,
    monitored = null,
    folderName = null,
    runtime = 0L,
    cleanTitle = title,
    imdbId = null,
    tmdbId = id,
    genres = emptyList(),
    added = null,
    id = null,
    ratings = Ratings(
        imdb = if (voteCount > 0L) {
            Imdb(
                votes = voteCount,
                value = (voteAverage * 10).roundToInt() / 10.0,
                type = "user",
            )
        } else {
            null
        },
        tmdb = null,
        metacritic = null,
        rottenTomatoes = null,
        trakt = null,
    ),
    movieFile = null,
    isAvailable = null,
    isExisting = null,
    path = null,
    rootFolderPath = null,
    qualityProfileId = null,
    addOptions = null,
    minimumAvailability = null,
)