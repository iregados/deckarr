package com.iregados.deckarr.api.tmdb.methods

import com.iregados.deckarr.api.common.ApiResult
import com.iregados.deckarr.api.tmdb.TmdbApi
import com.iregados.deckarr.api.tmdb.dto.TmdbMovie
import com.iregados.deckarr.api.tmdb.dto.TmdbPagedResponse

suspend fun TmdbApi.getTrendingMovies(
    timeWindow: String = "week",
    page: Int = 1
): ApiResult<TmdbPagedResponse<TmdbMovie>> =
    apiGet("/trending/movie/$timeWindow?page=$page")
