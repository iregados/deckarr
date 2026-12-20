package com.iregados.deckarr.api.sonarr.methods

import com.iregados.deckarr.api.common.ApiResult
import com.iregados.deckarr.api.common.util.withSearchTimeout
import com.iregados.deckarr.api.sonarr.SonarrApi
import com.iregados.deckarr.api.sonarr.dto.SonarrRelease

suspend fun SonarrApi.getReleases(
    seriesId: Long,
    seasonNumber: Long,
): ApiResult<List<SonarrRelease>> {
    return apiGet<List<SonarrRelease>>(
        "/api/v3/release?seriesId=${seriesId}&seasonNumber=${seasonNumber}",
    ) {
        withSearchTimeout()
    }
}

suspend fun SonarrApi.getReleases(
    episodeId: Long,
): ApiResult<List<SonarrRelease>> {
    return apiGet<List<SonarrRelease>>("/api/v3/release?episodeId=${episodeId}") {
        withSearchTimeout()
    }
}

