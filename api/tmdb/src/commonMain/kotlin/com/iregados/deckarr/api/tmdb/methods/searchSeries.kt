package com.iregados.deckarr.api.tmdb.methods

import com.iregados.deckarr.api.common.ApiResult
import com.iregados.deckarr.api.tmdb.TmdbApi
import com.iregados.deckarr.api.tmdb.dto.TmdbPagedResponse
import com.iregados.deckarr.api.tmdb.dto.TmdbSeries
import io.ktor.client.request.parameter

suspend fun TmdbApi.searchSeries(
    query: String,
    page: Int = 1,
): ApiResult<TmdbPagedResponse<TmdbSeries>> =
    apiGet("/search/tv") {
        parameter("query", query)
        parameter("page", page)
    }
