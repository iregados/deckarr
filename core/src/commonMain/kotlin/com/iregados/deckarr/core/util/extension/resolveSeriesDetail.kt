package com.iregados.deckarr.core.util.extension

import com.iregados.deckarr.api.common.ApiResult
import com.iregados.deckarr.api.sonarr.SonarrApi
import com.iregados.deckarr.api.sonarr.dto.Series
import com.iregados.deckarr.api.sonarr.methods.getSeries
import com.iregados.deckarr.api.sonarr.methods.getSeriesBySonarrId
import com.iregados.deckarr.api.sonarr.methods.getSeriesByTvdbId
import com.iregados.deckarr.api.sonarr.methods.lookupSeries

suspend fun SonarrApi.resolveSeriesDetail(
    tvdbId: Long,
    tmdbId: Long,
    title: String,
    librarySeries: List<Series>?,
): ApiResult<Series> {
    if (tvdbId != 0L) {
        val existing = getSeries(tvdbId)
        if (existing is ApiResult.Error) return existing
        val added = (existing as ApiResult.Success).data.firstOrNull()
        return if (added != null) ApiResult.Success(added) else getSeriesByTvdbId(tvdbId)
    }

    val cachedId = librarySeries
        ?.firstOrNull { tmdbId != 0L && it.tmdbId == tmdbId }?.id
    if (cachedId != null) return getSeriesBySonarrId(cachedId)

    return when (val lookup = lookupSeries(title)) {
        is ApiResult.Success -> {
            val matched = lookup.data.firstOrNull { it.tmdbId == tmdbId }
                ?: lookup.data.firstOrNull()
                ?: return ApiResult.Error("Series not found")
            val added = matched.tvdbId.takeIf { it != 0L }
                ?.let { getSeries(it).getOrNull()?.firstOrNull() }
            ApiResult.Success(added ?: matched)
        }

        is ApiResult.Error -> lookup
    }
}