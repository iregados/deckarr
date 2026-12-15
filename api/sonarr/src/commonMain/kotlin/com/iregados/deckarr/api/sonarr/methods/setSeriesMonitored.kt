package com.iregados.deckarr.api.sonarr.methods

import com.iregados.deckarr.api.common.ApiError
import com.iregados.deckarr.api.common.ApiResult
import com.iregados.deckarr.api.sonarr.SonarrApi
import com.iregados.deckarr.api.sonarr.dto.SeriesEditorRequest
import com.iregados.deckarr.api.sonarr.dto.SeriesEditorResponse

suspend fun SonarrApi.setSeriesMonitored(
    seriesId: Long,
    monitored: Boolean,
): ApiResult<Boolean> {
    val response = apiPut<SeriesEditorRequest, List<SeriesEditorResponse>>(
        path = "/api/v3/series/editor",
        body = SeriesEditorRequest(
            seriesIds = listOf(seriesId),
            monitored = monitored,
        ),
    )

    return when (response) {
        is ApiResult.Success -> {
            val updated = response.data.firstOrNull { it.id == seriesId }
            if (updated != null) {
                ApiResult.Success(updated.monitored)
            } else {
                ApiResult.Error(ApiError.NotFound("Series not found"))
            }
        }

        is ApiResult.Error -> response
    }
}
