package com.iregados.deckarr.api.bazarr.methods

import com.iregados.deckarr.api.bazarr.BazarrApi
import com.iregados.deckarr.api.bazarr.dto.BazarrResponse
import com.iregados.deckarr.api.bazarr.dto.BazarrSubtitle
import com.iregados.deckarr.api.common.ApiResult
import com.iregados.deckarr.api.common.util.map
import com.iregados.deckarr.api.common.util.withSearchTimeout
import io.ktor.client.request.parameter

suspend fun BazarrApi.searchEpisodeSubtitles(episodeId: Long): ApiResult<List<BazarrSubtitle>> =
    apiGet<BazarrResponse<List<BazarrSubtitle>>>("/api/providers/episodes") {
        withSearchTimeout()
        parameter("episodeid", episodeId)
    }.map { it.data }
