package com.iregados.deckarr.core.data.repository

import com.iregados.deckarr.api.common.ApiResult
import com.iregados.deckarr.api.common.util.map
import com.iregados.deckarr.api.sonarr.SonarrApi
import com.iregados.deckarr.api.sonarr.dto.AddOptions
import com.iregados.deckarr.api.sonarr.dto.Series
import com.iregados.deckarr.api.sonarr.dto.SonarrRelease
import com.iregados.deckarr.api.sonarr.methods.addRelease
import com.iregados.deckarr.api.sonarr.methods.addSeries
import com.iregados.deckarr.api.sonarr.methods.getEpisodesBySonarrId
import com.iregados.deckarr.api.sonarr.methods.getQualityProfiles
import com.iregados.deckarr.api.sonarr.methods.getReleases
import com.iregados.deckarr.api.sonarr.methods.getRootFolders
import com.iregados.deckarr.api.sonarr.methods.getSeries
import com.iregados.deckarr.api.sonarr.methods.getSeriesBySonarrId
import com.iregados.deckarr.api.sonarr.methods.getSeriesByTvdbId
import com.iregados.deckarr.api.sonarr.methods.lookupSeries
import com.iregados.deckarr.api.sonarr.methods.removeSeriesById
import com.iregados.deckarr.api.sonarr.methods.setSeriesMonitored
import com.iregados.deckarr.api.sonarr.methods.systemStatus
import com.iregados.deckarr.core.data.ApiClientProvider
import com.iregados.deckarr.core.domain.SonarrRepository
import com.iregados.deckarr.core.domain.dto.SonarrLibraryState
import com.iregados.deckarr.core.domain.dto.SonarrSettings
import com.iregados.deckarr.core.util.dto.Notification
import com.iregados.deckarr.core.util.extension.emitError
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class SonarrRepositoryImpl(
    private val sonarrApiProvider: ApiClientProvider<SonarrSettings, SonarrApi>,
    private val scope: CoroutineScope
) : SonarrRepository {
    private val _libraryState = MutableStateFlow(SonarrLibraryState())
    override val libraryState = _libraryState.asStateFlow()

    private val _notificationFlow = MutableSharedFlow<Notification>(
        replay = 0,
        extraBufferCapacity = 4
    )
    override val notificationFlow = _notificationFlow.asSharedFlow()

    init {
        scope.launch {
            sonarrApiProvider.clientFlow.filterNotNull().collectLatest { api ->
                val apiConfig = api.config
                if (apiConfig.host.isEmpty() || apiConfig.apiKey.isEmpty()) {
                    _libraryState.value = SonarrLibraryState(
                        isLoading = false,
                        needsConfiguration = true,
                    )
                } else {
                    _libraryState.value = SonarrLibraryState(
                        isLoading = true,
                        needsConfiguration = false,
                    )
                    refresh()
                }
            }
        }
    }

    override suspend fun refresh(): ApiResult<Boolean> = withContext(Dispatchers.IO) {
        if (_libraryState.value.needsConfiguration) {
            return@withContext ApiResult.Success(false)
        }

        _libraryState.update { it.copy(isLoading = true, error = null) }

        val seriesResult = getSeries()

        _libraryState.update { state ->
            state.copy(
                series = seriesResult.getOrNull() ?: state.series,
                isLoading = false,
                error = (seriesResult as? ApiResult.Error)?.message
            )
        }

        val seriesError = seriesResult as? ApiResult.Error
        if (seriesError != null && _libraryState.value.series != null) {
            _notificationFlow.emitError("Error loading series: ${seriesError.message}")
        }

        when (seriesResult) {
            is ApiResult.Success -> ApiResult.Success(true)
            is ApiResult.Error -> seriesResult
        }
    }

    override suspend fun testConnection(
        connectionAddress: String,
        apiKey: String
    ): ApiResult<Boolean> = withContext(Dispatchers.IO) {
        sonarrApiProvider
            .createTransient(SonarrSettings(connectionAddress, apiKey))
            .use { tempApi -> tempApi.systemStatus().map { true } }
    }

    override suspend fun addSeries(
        series: Series,
        qualityProfileId: Long,
        rootFolderPath: String,
        shouldMonitor: Boolean
    ): ApiResult<Series> {
        val result = sonarrApiProvider.withClient { api ->
            api.addSeries(
                series.copy(
                    qualityProfileId = qualityProfileId,
                    rootFolderPath = rootFolderPath,
                    addOptions = AddOptions(
                        monitor = if (shouldMonitor) "all" else "none",
                        searchForMissingEpisodes = false,
                        searchForCutoffUnmetEpisodes = false
                    ),
                    monitored = shouldMonitor,
                    seasons = series.seasons.map { it.copy(monitored = shouldMonitor) }
                ),
            )
        }
        if (result is ApiResult.Success) {
            _libraryState.update { state ->
                val updatedSeries = ((state.series ?: emptyList())
                    .filterNot { it.tvdbId == result.data.tvdbId || it.id == result.data.id } + result.data)
                    .sortedByDescending { it.added }
                state.copy(series = updatedSeries)
            }
        }
        return result
    }

    override suspend fun getSeries() = withContext(Dispatchers.IO) {
        sonarrApiProvider.withClient { api ->
            api.getSeries()
                .map { series -> series.sortedByDescending { it.added } }
        }
    }

    override suspend fun removeSeriesById(
        seriesId: Long,
        deleteFiles: Boolean,
        addImportExclusion: Boolean
    ): ApiResult<Boolean> {
        val result = sonarrApiProvider.withClient { api ->
            api.removeSeriesById(seriesId, deleteFiles, addImportExclusion)
        }
        if (result is ApiResult.Success && result.data) {
            _libraryState.update { state ->
                state.copy(
                    series = state.series?.filter { it.id != seriesId }
                )
            }
        }
        return result
    }

    override suspend fun getSeriesDetail(
        tvdbId: Long,
        tmdbId: Long,
        title: String
    ): ApiResult<Series> = sonarrApiProvider.withClient { api ->
        api.resolveSeriesDetail(
            tvdbId = tvdbId,
            tmdbId = tmdbId,
            title = title,
            librarySeries = _libraryState.value.series,
        )
    }

    override suspend fun getEpisodesBySonarrId(
        seriesId: Long
    ) = sonarrApiProvider.withClient { it.getEpisodesBySonarrId(seriesId) }

    override suspend fun getReleases(
        episodeId: Long
    ) = sonarrApiProvider.withClient { it.getReleases(episodeId) }

    override suspend fun getReleases(
        seriesId: Long,
        seasonNumber: Long
    ) = sonarrApiProvider.withClient { it.getReleases(seriesId, seasonNumber) }

    override suspend fun addRelease(
        sonarrRelease: SonarrRelease
    ) = sonarrApiProvider.withClient { it.addRelease(sonarrRelease) }

    override suspend fun getQualityProfiles() =
        sonarrApiProvider.withClient { it.getQualityProfiles() }

    override suspend fun getRootFolders() =
        sonarrApiProvider.withClient { it.getRootFolders() }

    override suspend fun lookupSeries(query: String) =
        sonarrApiProvider.withClient { it.lookupSeries(query) }

    override suspend fun setSeriesMonitored(
        seriesId: Long,
        monitored: Boolean,
    ): ApiResult<Boolean> {
        val result = sonarrApiProvider.withClient { api ->
            api.setSeriesMonitored(seriesId, monitored)
        }
        if (result is ApiResult.Success) {
            _libraryState.update { state ->
                state.copy(
                    series = state.series?.map { series ->
                        if (series.id == seriesId) series.copy(monitored = result.data) else series
                    }
                )
            }
        }
        return result
    }

    private suspend fun SonarrApi.resolveSeriesDetail(
        tvdbId: Long,
        tmdbId: Long,
        title: String,
        librarySeries: List<Series>?,
    ): ApiResult<Series> {
        if (tvdbId != 0L) {
            val existing = getSeries(tvdbId)
            if (existing is ApiResult.Error) return existing
            val added = (existing as ApiResult.Success).data.firstOrNull()
            return if (added != null) ApiResult.Success(added) else getSeriesByTvdbId(tvdbId)
        }

        val cachedId = librarySeries
            ?.firstOrNull { tmdbId != 0L && it.tmdbId == tmdbId }?.id
        if (cachedId != null) return getSeriesBySonarrId(cachedId)

        return when (val lookup = lookupSeries(title)) {
            is ApiResult.Success -> {
                val matched = lookup.data.firstOrNull { it.tmdbId == tmdbId }
                    ?: lookup.data.firstOrNull()
                    ?: return ApiResult.Error("Series not found")
                val added = matched.tvdbId.takeIf { it != 0L }
                    ?.let { getSeries(it).getOrNull()?.firstOrNull() }
                ApiResult.Success(added ?: matched)
            }

            is ApiResult.Error -> lookup
        }
    }
}