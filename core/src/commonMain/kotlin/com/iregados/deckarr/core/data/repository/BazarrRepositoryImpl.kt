package com.iregados.deckarr.core.data.repository

import com.iregados.deckarr.api.bazarr.BazarrApi
import com.iregados.deckarr.api.bazarr.dto.BazarrSubtitle
import com.iregados.deckarr.api.bazarr.methods.downloadEpisodeSubtitle
import com.iregados.deckarr.api.bazarr.methods.downloadMovieSubtitle
import com.iregados.deckarr.api.bazarr.methods.searchEpisodeSubtitles
import com.iregados.deckarr.api.bazarr.methods.searchMovieSubtitles
import com.iregados.deckarr.api.bazarr.methods.systemStatus
import com.iregados.deckarr.api.common.ApiResult
import com.iregados.deckarr.api.common.util.map
import com.iregados.deckarr.core.data.ApiClientProvider
import com.iregados.deckarr.core.domain.BazarrRepository
import com.iregados.deckarr.core.domain.dto.BazarrSettings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class BazarrRepositoryImpl(
    private val bazarrApiProvider: ApiClientProvider<BazarrSettings, BazarrApi>,
) : BazarrRepository {
    override val isConfigured: Flow<Boolean> = bazarrApiProvider.clientFlow
        .filterNotNull()
        .map { api -> api.config.host.isNotEmpty() && api.config.apiKey.isNotEmpty() }
        .distinctUntilChanged()

    override suspend fun testConnection(
        connectionAddress: String,
        apiKey: String,
    ): ApiResult<Boolean> = withContext(Dispatchers.IO) {
        bazarrApiProvider
            .createTransient(BazarrSettings(connectionAddress, apiKey))
            .use { tempApi -> tempApi.systemStatus().map { true } }
    }

    override suspend fun searchMovieSubtitles(radarrId: Long): ApiResult<List<BazarrSubtitle>> =
        withConfiguredClient { api ->
            api.searchMovieSubtitles(radarrId)
        }

    override suspend fun downloadMovieSubtitle(
        radarrId: Long,
        subtitle: BazarrSubtitle,
    ): ApiResult<Boolean> = withConfiguredClient { api ->
        api.downloadMovieSubtitle(radarrId, subtitle)
    }

    override suspend fun searchEpisodeSubtitles(episodeId: Long): ApiResult<List<BazarrSubtitle>> =
        withConfiguredClient { api ->
            api.searchEpisodeSubtitles(episodeId)
        }

    override suspend fun downloadEpisodeSubtitle(
        seriesId: Long,
        episodeId: Long,
        subtitle: BazarrSubtitle,
    ): ApiResult<Boolean> = withConfiguredClient { api ->
        api.downloadEpisodeSubtitle(seriesId, episodeId, subtitle)
    }

    private suspend fun <T> withConfiguredClient(
        block: suspend (BazarrApi) -> ApiResult<T>,
    ): ApiResult<T> = bazarrApiProvider.withClient { api ->
        if (api.config.host.isEmpty() || api.config.apiKey.isEmpty()) {
            ApiResult.Error("Bazarr is not configured")
        } else {
            block(api)
        }
    }
}
