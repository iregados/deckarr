package com.iregados.deckarr.api.tmdb.methods

import com.iregados.deckarr.api.common.ApiResult
import com.iregados.deckarr.api.tmdb.TmdbApi
import com.iregados.deckarr.api.tmdb.dto.TmdbMovieDetail
import io.ktor.client.request.parameter

suspend fun TmdbApi.getMovieDetail(
    movieId: Long,
): ApiResult<TmdbMovieDetail> =
    apiGet("/movie/$movieId") {
        parameter("append_to_response", "videos")
    }
