package com.iregados.deckarr.api.tmdb.methods

import com.iregados.deckarr.api.common.ApiResult
import com.iregados.deckarr.api.tmdb.TmdbApi
import com.iregados.deckarr.api.tmdb.dto.TmdbMovie
import com.iregados.deckarr.api.tmdb.dto.TmdbPagedResponse
import io.ktor.client.request.parameter

suspend fun TmdbApi.searchMovies(
    query: String,
    page: Int = 1,
): ApiResult<TmdbPagedResponse<TmdbMovie>> =
    apiGet("/search/movie") {
        parameter("query", query)
        parameter("page", page)
    }
