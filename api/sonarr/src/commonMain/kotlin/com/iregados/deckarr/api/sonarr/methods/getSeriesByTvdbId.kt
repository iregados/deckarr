package com.iregados.deckarr.api.sonarr.methods

import com.iregados.deckarr.api.common.ApiResult
import com.iregados.deckarr.api.sonarr.SonarrApi
import com.iregados.deckarr.api.sonarr.dto.Series

suspend fun SonarrApi.getSeriesByTvdbId(tvdbId: Long): ApiResult<Series> {
    return when (
        val response = apiGet<List<Series>>("/api/v3/series/lookup?term=tvdb:$tvdbId")
    ) {
        is ApiResult.Success -> response.data.firstOrNull()
            ?.let { ApiResult.Success(it) }
            ?: ApiResult.Error("Series not found")

        is ApiResult.Error -> response
    }
}