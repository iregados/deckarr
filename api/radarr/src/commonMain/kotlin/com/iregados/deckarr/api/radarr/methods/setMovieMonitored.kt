package com.iregados.deckarr.api.radarr.methods

import com.iregados.deckarr.api.common.ApiError
import com.iregados.deckarr.api.common.ApiResult
import com.iregados.deckarr.api.radarr.RadarrApi
import kotlinx.serialization.Serializable

suspend fun RadarrApi.setMovieMonitored(
    movieId: Long,
    monitored: Boolean,
): ApiResult<Boolean> {
    val response = apiPut<MovieEditorRequest, List<MovieEditorResponse>>(
        path = "/api/v3/movie/editor",
        body = MovieEditorRequest(
            movieIds = listOf(movieId),
            monitored = monitored,
        ),
    )

    return when (response) {
        is ApiResult.Success -> {
            val updated = response.data.firstOrNull { it.id == movieId }
            if (updated != null) {
                ApiResult.Success(updated.monitored)
            } else {
                ApiResult.Error(ApiError.NotFound("Movie not found"))
            }
        }

        is ApiResult.Error -> response
    }
}

@Serializable
private data class MovieEditorRequest(
    val movieIds: List<Long>,
    val monitored: Boolean,
)

@Serializable
private data class MovieEditorResponse(
    val id: Long,
    val monitored: Boolean,
)
