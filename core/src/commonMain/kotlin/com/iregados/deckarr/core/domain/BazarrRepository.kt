package com.iregados.deckarr.core.domain

import com.iregados.deckarr.api.bazarr.dto.BazarrSubtitle
import com.iregados.deckarr.api.common.ApiResult
import kotlinx.coroutines.flow.Flow

interface BazarrRepository {
    val isConfigured: Flow<Boolean>

    suspend fun testConnection(
        connectionAddress: String,
        apiKey: String,
    ): ApiResult<Boolean>

    suspend fun searchMovieSubtitles(radarrId: Long): ApiResult<List<BazarrSubtitle>>

    suspend fun downloadMovieSubtitle(
        radarrId: Long,
        subtitle: BazarrSubtitle,
    ): ApiResult<Boolean>

    suspend fun searchEpisodeSubtitles(episodeId: Long): ApiResult<List<BazarrSubtitle>>

    suspend fun downloadEpisodeSubtitle(
        seriesId: Long,
        episodeId: Long,
        subtitle: BazarrSubtitle,
    ): ApiResult<Boolean>
}
