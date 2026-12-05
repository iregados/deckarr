package com.iregados.deckarr.api.tmdb.methods

import com.iregados.deckarr.api.common.ApiResult
import com.iregados.deckarr.api.tmdb.TmdbApi
import com.iregados.deckarr.api.tmdb.dto.TmdbPersonMovieCreditsResponse

suspend fun TmdbApi.getPersonMovieCredits(
    personId: Long
): ApiResult<TmdbPersonMovieCreditsResponse> =
    apiGet("/person/$personId/movie_credits")
