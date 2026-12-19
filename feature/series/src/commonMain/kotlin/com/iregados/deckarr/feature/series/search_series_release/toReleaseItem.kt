package com.iregados.deckarr.feature.series.search_series_release

import com.iregados.deckarr.api.sonarr.dto.SonarrRelease
import com.iregados.deckarr.core.util.dto.ReleaseItem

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
)
