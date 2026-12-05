package com.iregados.deckarr.api.tmdb.methods

import com.iregados.deckarr.api.common.ApiResult
import com.iregados.deckarr.api.tmdb.TmdbApi
import com.iregados.deckarr.api.tmdb.dto.TmdbMovie
import com.iregados.deckarr.api.tmdb.dto.TmdbPagedResponse

suspend fun TmdbApi.getPopularMovies(
    page: Int = 1
): ApiResult<TmdbPagedResponse<TmdbMovie>> =
    apiGet("/movie/popular?page=$page")
