package com.iregados.deckarr.api.sonarr.methods

import com.iregados.deckarr.api.common.ApiResult
import com.iregados.deckarr.api.sonarr.SonarrApi

suspend fun SonarrApi.removeSeriesById(
    seriesId: Long,
    deleteFiles: Boolean,
    addImportExclusion: Boolean
): ApiResult<Boolean> {
    return apiDelete("/api/v3/series/$seriesId?deleteFiles=$deleteFiles&addImportExclusion=$addImportExclusion")
}
