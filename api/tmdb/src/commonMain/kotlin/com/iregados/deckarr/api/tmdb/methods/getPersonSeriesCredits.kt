package com.iregados.deckarr.api.tmdb.methods

import com.iregados.deckarr.api.common.ApiResult
import com.iregados.deckarr.api.tmdb.TmdbApi
import com.iregados.deckarr.api.tmdb.dto.TmdbPersonSeriesCreditsResponse

suspend fun TmdbApi.getPersonSeriesCredits(
    personId: Long
): ApiResult<TmdbPersonSeriesCreditsResponse> =
    apiGet("/person/$personId/tv_credits")
