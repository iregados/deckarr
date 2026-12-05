package com.iregados.deckarr.api.tmdb.methods

import com.iregados.deckarr.api.common.ApiResult
import com.iregados.deckarr.api.tmdb.TmdbApi
import com.iregados.deckarr.api.tmdb.dto.TmdbCreditsResponse

suspend fun TmdbApi.getSeriesCredits(
    seriesId: Long
): ApiResult<TmdbCreditsResponse> =
    apiGet("/tv/$seriesId/credits")
