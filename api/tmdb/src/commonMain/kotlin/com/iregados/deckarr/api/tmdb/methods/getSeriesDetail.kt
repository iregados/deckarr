package com.iregados.deckarr.api.tmdb.methods

import com.iregados.deckarr.api.common.ApiResult
import com.iregados.deckarr.api.tmdb.TmdbApi
import com.iregados.deckarr.api.tmdb.dto.TmdbSeriesDetail
import io.ktor.client.request.parameter

suspend fun TmdbApi.getSeriesDetail(
    seriesId: Long,
): ApiResult<TmdbSeriesDetail> =
    apiGet("/tv/$seriesId") {
        parameter("append_to_response", "external_ids")
    }
