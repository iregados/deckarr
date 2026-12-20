package com.iregados.deckarr.feature.releases

import com.iregados.deckarr.api.radarr.dto.RadarrRelease
import com.iregados.deckarr.api.sonarr.dto.SonarrRelease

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
    rejections = rejections,
)

internal fun SonarrRelease.toReleaseItem(): ReleaseItem = ReleaseItem(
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
    rejections = rejections,
)
