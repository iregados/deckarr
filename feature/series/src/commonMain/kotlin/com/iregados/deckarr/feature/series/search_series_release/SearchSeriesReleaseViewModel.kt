package com.iregados.deckarr.feature.series.search_series_release

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.iregados.deckarr.api.common.ApiResult
import com.iregados.deckarr.api.sonarr.dto.SonarrRelease
import com.iregados.deckarr.core.domain.SonarrRepository
import com.iregados.deckarr.core.util.dto.Notification
import com.iregados.deckarr.core.util.dto.ReleaseGrabState
import com.iregados.deckarr.core.util.dto.ReleaseSortOption
import com.iregados.deckarr.core.util.extension.emitError
import com.iregados.deckarr.core.util.extension.sortReleases
import com.iregados.deckarr.feature.series.search_series_release.navigation.keys.SearchSeriesReleaseParams
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SearchSeriesReleaseViewModel(
    private val sonarrRepository: SonarrRepository,
    private val params: SearchSeriesReleaseParams,
) : ViewModel() {
    private val _uiState = MutableStateFlow(SearchSeriesReleaseState())
    val uiState = _uiState.asStateFlow()

    private val _notificationFlow = MutableSharedFlow<Notification>(replay = 0, extraBufferCapacity = 4)
    val notificationFlow = _notificationFlow.asSharedFlow()

    private var releasesByKey: Map<String, SonarrRelease> = emptyMap()

    init {
        loadData()
    }

    fun onEvent(event: SearchSeriesReleaseEvent) {
        when (event) {
            is SearchSeriesReleaseEvent.GrabRelease -> grabRelease(event.releaseKey)
            is SearchSeriesReleaseEvent.SelectSort -> selectSort(event.option)
        }
    }

    private fun loadData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            val result = when (params) {
                is SearchSeriesReleaseParams.ByEpisode ->
                    sonarrRepository.getReleases(params.episodeId)

                is SearchSeriesReleaseParams.BySeriesAndSeason ->
                    sonarrRepository.getReleases(
                        seriesId = params.seriesId,
                        seasonNumber = params.seasonNumber,
                    )
            }

            when (result) {
                is ApiResult.Success -> {
                    val entries = result.data
                        .filter { it.protocol == "torrent" }
                        .map { it.toReleaseItem() to it }
                        .distinctBy { [item, _] -> item.key }

                    releasesByKey = entries.associate { [item, raw] -> item.key to raw }

                    _uiState.update { state ->
                        state.copy(
                            isLoading = false,
                            releases = entries.map { it.first }.sortReleases(state.sort),
                        )
                    }
                }

                is ApiResult.Error -> {
                    releasesByKey = emptyMap()
                    _notificationFlow.emitError("Error while searching releases: ${result.message}")
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            releases = null,
                        )
                    }
                }
            }
        }
    }

    private fun grabRelease(releaseKey: String) {
        if (_uiState.value.grabStates[releaseKey] == ReleaseGrabState.Grabbing) return
        val sonarrRelease = releasesByKey[releaseKey] ?: return

        viewModelScope.launch {
            _uiState.update { state ->
                state.copy(grabStates = state.grabStates + (releaseKey to ReleaseGrabState.Grabbing))
            }

            when (val result = sonarrRepository.addRelease(sonarrRelease = sonarrRelease)) {
                is ApiResult.Success -> _uiState.update { state ->
                    state.copy(grabStates = state.grabStates + (releaseKey to ReleaseGrabState.Grabbed))
                }

                is ApiResult.Error -> {
                    _uiState.update { state ->
                        state.copy(grabStates = state.grabStates + (releaseKey to ReleaseGrabState.Error))
                    }
                    _notificationFlow.emitError("Error grabbing release: ${result.message}")
                }
            }
        }
    }

    private fun selectSort(option: ReleaseSortOption) {
        _uiState.update { state ->
            val nextSort = state.sort.select(option)
            state.copy(
                sort = nextSort,
                releases = state.releases?.sortReleases(nextSort),
            )
        }
    }
}
