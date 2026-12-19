package com.iregados.deckarr.feature.movies.search_movie_release

import com.iregados.deckarr.api.radarr.dto.RadarrRelease
import com.iregados.deckarr.core.util.dto.ReleaseItem

internal fun RadarrRelease.toReleaseItem(): ReleaseItem = ReleaseItem(
    key = ReleaseItem.createKey(
        indexerId = indexerId,
        guid = guid,
        infoUrl = infoUrl,
        title = title,
        size = size,
    ),
    title = title,
    approved = approved,
    size = size,
    indexer = indexer,
    ageMinutes = ageMinutes,
    qualityName = quality.quality.name,
    resolution = quality.quality.resolution,
    qualityWeight = qualityWeight,
    seeders = seeders,
    leechers = leechers,
)
