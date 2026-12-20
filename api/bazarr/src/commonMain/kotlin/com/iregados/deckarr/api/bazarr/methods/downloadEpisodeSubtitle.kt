package com.iregados.deckarr.api.bazarr.methods

import com.iregados.deckarr.api.bazarr.BazarrApi
import com.iregados.deckarr.api.bazarr.dto.BazarrSubtitle
import com.iregados.deckarr.api.common.ApiResult
import io.ktor.client.request.parameter
import io.ktor.http.Parameters

suspend fun BazarrApi.downloadEpisodeSubtitle(
    seriesId: Long,
    episodeId: Long,
    subtitle: BazarrSubtitle,
    originalFormat: Boolean = subtitle.originalFormat == true,
): ApiResult<Boolean> = apiPostForm(
    path = "/api/providers/episodes",
    formParameters = Parameters.build {
        append("hi", if (subtitle.isHearingImpaired) "True" else "False")
        append("forced", if (subtitle.isForced) "True" else "False")
        append("original_format", if (originalFormat) "True" else "False")
        append("provider", subtitle.provider)
        append("subtitle", subtitle.subtitle)
    },
) {
    parameter("seriesid", seriesId)
    parameter("episodeid", episodeId)
}
