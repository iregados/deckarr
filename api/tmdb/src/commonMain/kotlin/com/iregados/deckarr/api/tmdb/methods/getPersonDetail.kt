package com.iregados.deckarr.api.tmdb.methods

import com.iregados.deckarr.api.common.ApiResult
import com.iregados.deckarr.api.tmdb.TmdbApi
import com.iregados.deckarr.api.tmdb.dto.TmdbPerson

suspend fun TmdbApi.getPersonDetail(
    personId: Long
): ApiResult<TmdbPerson> =
    apiGet("/person/$personId")
