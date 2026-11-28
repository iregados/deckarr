package com.iregados.deckarr.api.sonarr.methods

import com.iregados.deckarr.api.common.ApiResult
import com.iregados.deckarr.api.sonarr.SonarrApi
import com.iregados.deckarr.api.sonarr.dto.Series

suspend fun SonarrApi.getSeries(tvdbId: Long? = null): ApiResult<List<Series>> {
    val query = tvdbId?.let { "?tvdbId=$it" } ?: ""
    return apiGet("/api/v3/series$query")
}