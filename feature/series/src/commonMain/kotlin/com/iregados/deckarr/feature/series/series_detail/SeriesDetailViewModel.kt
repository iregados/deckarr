package com.iregados.deckarr.feature.series.series_detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.iregados.deckarr.api.common.ApiResult
import com.iregados.deckarr.core.domain.PreferencesRepository
import com.iregados.deckarr.core.domain.SonarrRepository
import com.iregados.deckarr.core.domain.TmdbRepository
import com.iregados.deckarr.core.util.dto.Notification
import com.iregados.deckarr.core.util.extension.emitError
import com.iregados.deckarr.feature.series.series_detail.navigation.keys.SeriesDetailKey
import com.iregados.deckarr.feature.series.series_detail.utils.loadEpisodesWhenReady
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SeriesDetailViewModel(
    private val sonarrRepository: SonarrRepository,
    private val tmdbRepository: TmdbRepository,
    private val preferencesRepository: PreferencesRepository,
    private val seriesKey: SeriesDetailKey
) : ViewModel() {
    private val _uiState: MutableStateFlow<SeriesDetailState> =
        MutableStateFlow(SeriesDetailState())
    val uiState = _uiState
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            _uiState.value
        )
    private val _notificationFlow = MutableSharedFlow<Notification>(replay = 0)
    val notificationFlow = _notificationFlow.asSharedFlow()

    init {
        loadData()
    }

    fun loadData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            val qualityProfilesDeferred = async { sonarrRepository.getQualityProfiles() }
            val rootFoldersDeferred = async { sonarrRepository.getRootFolders() }
            val seriesDetailDeferred = async {
                sonarrRepository.getSeriesDetail(
                    tvdbId = seriesKey.tvdbId,
                    tmdbId = seriesKey.tmdbId,
                    title = seriesKey.title,
                )
            }

            val seriesDetailResult = seriesDetailDeferred.await()
            val resolvedSeries = seriesDetailResult.getOrNull()
            val resolvedTmdbId = resolvedSeries?.tmdbId?.takeIf { it != 0L } ?: seriesKey.tmdbId
            val similarSeriesDeferred =
                resolvedTmdbId.takeIf { it != 0L }?.let { async { loadSimilarSeries(it) } }
            val castDeferred =
                resolvedTmdbId.takeIf { it != 0L }?.let { async { loadCast(it) } }
            val episodesResult = resolvedSeries?.id?.let { sonarrId ->
                sonarrRepository.getEpisodesBySonarrId(sonarrId)
            }
            val qualityProfilesResult = qualityProfilesDeferred.await()
            val rootFoldersResult = rootFoldersDeferred.await()

            val qualityProfiles = qualityProfilesResult.getOrNull()
            val rootFolders = rootFoldersResult.getOrNull()

            val selectedQualityProfileId =
                preferencesRepository.getSonarrQualityProfileId().firstOrNull()
                    ?: qualityProfiles?.last()?.id
            val selectedRootFolderPath =
                preferencesRepository.getSonarrRootFolderPath().firstOrNull()
                    ?: rootFolders?.first()?.path

            _uiState.update {
                it.copy(
                    isLoading = false,
                    series = seriesDetailResult.getOrNull(),
                    episodes = episodesResult?.getOrNull(),
                    sonarrQualityProfiles = qualityProfiles,
                    sonarrRootFolders = rootFolders,
                    selectedQualityProfileId = selectedQualityProfileId,
                    selectedRootFolderPath = selectedRootFolderPath
                )
            }

            similarSeriesDeferred?.await()
            castDeferred?.await()

            val error = (seriesDetailResult as? ApiResult.Error)
                ?: (episodesResult as? ApiResult.Error)
                ?: (qualityProfilesResult as? ApiResult.Error)
                ?: (rootFoldersResult as? ApiResult.Error)

            if (error != null) {
                _notificationFlow.emitError("Error loading series details: ${error.message}")
            }
        }
    }

    private suspend fun loadSimilarSeries(tmdbId: Long) {
        _uiState.update { it.copy(isLoadingSimilar = true) }
        val result = tmdbRepository.getSimilarSeries(tmdbId)
        _uiState.update {
            it.copy(
                isLoadingSimilar = false,
                similarSeries = result.getOrNull(),
            )
        }
        if (result is ApiResult.Error) {
            _notificationFlow.emitError("Error loading similar series: ${result.message}")
        }
    }

    private suspend fun loadCast(tmdbId: Long) {
        _uiState.update { it.copy(isLoadingCast = true) }
        val result = tmdbRepository.getSeriesCast(tmdbId)
        _uiState.update {
            it.copy(
                isLoadingCast = false,
                cast = result.getOrNull(),
            )
        }
        if (result is ApiResult.Error) {
            _notificationFlow.emitError("Error loading cast: ${result.message}")
        }
    }

    fun onEvent(event: SeriesDetailEvent) {
        when (event) {
            is SeriesDetailEvent.AddSeries -> addSeries(
                qualityProfileId = event.qualityProfileId,
                rootFolderPath = event.rootFolderPath,
                shouldMonitor = event.shouldMonitor,
            )

            is SeriesDetailEvent.RemoveSeries -> removeSeries(
                addToExclusionList = event.addToExclusionList,
                deleteFiles = event.deleteFiles,
            )

            SeriesDetailEvent.ToggleMonitored -> toggleMonitored()
        }
    }

    private fun addSeries(
        qualityProfileId: Long,
        rootFolderPath: String,
        shouldMonitor: Boolean,
    ) {
        viewModelScope.launch {
            val series = _uiState.value.series
            if (series == null) {
                _notificationFlow.emitError("Error adding series: series is not loaded")
                return@launch
            }

            preferencesRepository.setSonarrRootFolderPath(rootFolderPath)
            preferencesRepository.setSonarrQualityProfileId(qualityProfileId)

            _uiState.update { it.copy(isAdding = true) }

            when (
                val result = sonarrRepository.addSeries(
                    series = series,
                    qualityProfileId = qualityProfileId,
                    rootFolderPath = rootFolderPath,
                    shouldMonitor = shouldMonitor
                )
            ) {
                is ApiResult.Success -> {
                    val newSeries = result.data
                    val episodesResult = newSeries.id
                        ?.let { sonarrRepository.loadEpisodesWhenReady(it) }

                    _uiState.update {
                        it.copy(
                            series = newSeries,
                            isAdding = false,
                            episodes = episodesResult?.getOrNull() ?: it.episodes,
                        )
                    }

                    val episodesError = episodesResult as? ApiResult.Error
                    if (episodesError != null) {
                        _notificationFlow.emitError(
                            "Series was added, but its episodes could not be loaded: " +
                                    episodesError.message
                        )
                    }
                }

                is ApiResult.Error -> {
                    _uiState.update { it.copy(isAdding = false) }
                    _notificationFlow.emitError("Error adding series: ${result.message}")
                }
            }
        }
    }

    private fun removeSeries(
        addToExclusionList: Boolean,
        deleteFiles: Boolean,
    ) {
        viewModelScope.launch {
            val currentSeries = _uiState.value.series
            val oldId = currentSeries?.id
            if (oldId == null) {
                _notificationFlow.emitError("Error removing series: series is not loaded")
                return@launch
            }

            _uiState.update { it.copy(isRemoving = true) }

            val removeResult = sonarrRepository.removeSeriesById(
                seriesId = oldId,
                deleteFiles = deleteFiles,
                addImportExclusion = addToExclusionList
            )
            val removeError = when (removeResult) {
                is ApiResult.Error -> "Error removing series: ${removeResult.message}"
                is ApiResult.Success -> if (!removeResult.data) "Error removing series" else null
            }
            if (removeError != null) {
                _uiState.update { it.copy(isRemoving = false) }
                _notificationFlow.emitError(removeError)
                return@launch
            }

            when (
                val seriesDetailResult =
                    sonarrRepository.getSeriesDetail(tvdbId = currentSeries.tvdbId)
            ) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isRemoving = false,
                            series = seriesDetailResult.data,
                            episodes = null,
                        )
                    }
                }

                is ApiResult.Error -> {
                    _uiState.update { it.copy(isRemoving = false) }
                    _notificationFlow.emitError(
                        "Series was removed, but its new details could not be loaded: " +
                                seriesDetailResult.message
                    )
                }
            }
        }
    }

    private fun toggleMonitored() {
        val state = _uiState.value
        val series = state.series
        val seriesId = series?.id
        if (state.isUpdatingMonitored || state.isRemoving || seriesId == null) return

        _uiState.update { it.copy(isUpdatingMonitored = true) }

        viewModelScope.launch {
            when (val result = sonarrRepository.setSeriesMonitored(seriesId, !series.monitored)) {
                is ApiResult.Success -> _uiState.update { current ->
                    current.copy(
                        isUpdatingMonitored = false,
                        series = if (current.series?.id == seriesId) {
                            current.series.copy(monitored = result.data)
                        } else {
                            current.series
                        },
                    )
                }

                is ApiResult.Error -> {
                    _uiState.update { it.copy(isUpdatingMonitored = false) }
                    _notificationFlow.emitError("Error updating monitored status: ${result.message}")
                }
            }
        }
    }
}