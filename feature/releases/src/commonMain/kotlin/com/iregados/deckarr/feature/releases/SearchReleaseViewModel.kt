package com.iregados.deckarr.feature.releases

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.iregados.deckarr.api.common.ApiResult
import com.iregados.deckarr.api.common.util.map
import com.iregados.deckarr.api.radarr.dto.RadarrRelease
import com.iregados.deckarr.api.sonarr.dto.SonarrRelease
import com.iregados.deckarr.core.domain.RadarrRepository
import com.iregados.deckarr.core.domain.SonarrRepository
import com.iregados.deckarr.core.util.dto.Notification
import com.iregados.deckarr.core.util.extension.emitError
import com.iregados.deckarr.feature.releases.navigation.keys.SearchReleaseParams
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SearchReleaseViewModel(
    private val radarrRepository: RadarrRepository,
    private val sonarrRepository: SonarrRepository,
    private val params: SearchReleaseParams,
) : ViewModel() {
    private sealed interface RawRelease {
        data class Radarr(val value: RadarrRelease) : RawRelease
        data class Sonarr(val value: SonarrRelease) : RawRelease
    }

    private val _uiState = MutableStateFlow(SearchReleaseState())
    val uiState = _uiState.asStateFlow()

    private val _notificationFlow =
        MutableSharedFlow<Notification>(replay = 0, extraBufferCapacity = 4)
    val notificationFlow = _notificationFlow.asSharedFlow()

    private var releasesByKey: Map<String, RawRelease> = emptyMap()
    private var loadJob: Job? = null

    init {
        loadData()
    }

    fun onEvent(event: SearchReleaseEvent) {
        when (event) {
            is SearchReleaseEvent.GrabRelease -> grabRelease(event.releaseKey)
            is SearchReleaseEvent.SelectSort -> selectSort(event.option)
            SearchReleaseEvent.ToggleApprovedOnly -> toggleApprovedOnly()
            SearchReleaseEvent.Retry -> loadData()
        }
    }

    private fun loadData() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    errorMessage = null,
                    grabStates = emptyMap(),
                )
            }

            val result: ApiResult<List<Pair<ReleaseItem, RawRelease>>> = when (params) {
                is SearchReleaseParams.Movie ->
                    radarrRepository.getReleases(params.movieId).map {
                        it.filter { r -> r.protocol == "torrent" }
                            .map { r -> r.toReleaseItem() to RawRelease.Radarr(r) }
                    }

                is SearchReleaseParams.Season ->
                    sonarrRepository.getReleases(
                        seriesId = params.seriesId,
                        seasonNumber = params.seasonNumber,
                    ).map {
                        it.filter { r -> r.protocol == "torrent" }
                            .map { r -> r.toReleaseItem() to RawRelease.Sonarr(r) }
                    }

                is SearchReleaseParams.Episode ->
                    sonarrRepository.getReleases(params.episodeId).map {
                        it.filter { r -> r.protocol == "torrent" }
                            .map { r -> r.toReleaseItem() to RawRelease.Sonarr(r) }
                    }
            }

            when (result) {
                is ApiResult.Success -> {
                    val entries = result.data.distinctBy { [item, _] -> item.key }
                    releasesByKey = entries.associate { [item, raw] -> item.key to raw }

                    _uiState.update { state ->
                        state.copy(
                            isLoading = false,
                            errorMessage = null,
                            releases = entries.map { it.first }.sortReleases(state.sort),
                        )
                    }
                }

                is ApiResult.Error -> {
                    releasesByKey = emptyMap()
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            releases = null,
                            errorMessage = result.message,
                            approvedOnly = false,
                        )
                    }
                }
            }
        }
    }

    private fun grabRelease(releaseKey: String) {
        if (_uiState.value.grabStates[releaseKey] == ReleaseGrabState.Grabbing) return
        val release = releasesByKey[releaseKey] ?: return

        _uiState.update { state ->
            state.copy(grabStates = state.grabStates + (releaseKey to ReleaseGrabState.Grabbing))
        }

        viewModelScope.launch {
            val result = when (release) {
                is RawRelease.Radarr -> radarrRepository.addRelease(radarrRelease = release.value)
                is RawRelease.Sonarr -> sonarrRepository.addRelease(sonarrRelease = release.value)
            }

            when (result) {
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

    private fun toggleApprovedOnly() {
        _uiState.update { it.copy(approvedOnly = !it.approvedOnly) }
    }
}
