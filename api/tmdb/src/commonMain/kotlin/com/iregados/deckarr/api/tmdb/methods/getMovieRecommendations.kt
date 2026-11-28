package com.iregados.deckarr.api.tmdb.methods

import com.iregados.deckarr.api.common.ApiResult
import com.iregados.deckarr.api.tmdb.TmdbApi
import com.iregados.deckarr.api.tmdb.dto.TmdbMovie
import com.iregados.deckarr.api.tmdb.dto.TmdbPagedResponse

suspend fun TmdbApi.getMovieRecommendations(
    movieId: Long,
    page: Int = 1
): ApiResult<TmdbPagedResponse<TmdbMovie>> =
    apiGet("/movie/$movieId/recommendations?page=$page")