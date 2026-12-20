package com.iregados.deckarr.feature.subtitles

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.iregados.deckarr.api.bazarr.dto.BazarrSubtitle
import com.iregados.deckarr.api.common.ApiResult
import com.iregados.deckarr.core.domain.BazarrRepository
import com.iregados.deckarr.core.util.dto.Notification
import com.iregados.deckarr.core.util.extension.emitError
import com.iregados.deckarr.feature.subtitles.navigation.keys.SearchSubtitlesParams
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SearchSubtitlesViewModel(
    private val bazarrRepository: BazarrRepository,
    private val params: SearchSubtitlesParams,
) : ViewModel() {
    private val _uiState = MutableStateFlow(SearchSubtitlesState())
    val uiState = _uiState.asStateFlow()

    private val _notificationFlow =
        MutableSharedFlow<Notification>(replay = 0, extraBufferCapacity = 4)
    val notificationFlow = _notificationFlow.asSharedFlow()

    private var subtitlesByKey: Map<String, BazarrSubtitle> = emptyMap()
    private var loadJob: Job? = null

    init {
        loadData()
    }

    fun onEvent(event: SearchSubtitlesEvent) {
        when (event) {
            is SearchSubtitlesEvent.DownloadSubtitle -> downloadSubtitle(event.subtitleKey)
            is SearchSubtitlesEvent.SelectSort -> selectSort(event.option)
            SearchSubtitlesEvent.Retry -> loadData()
        }
    }

    private fun loadData() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    errorMessage = null,
                    downloadStates = emptyMap(),
                )
            }

            val result = when (params) {
                is SearchSubtitlesParams.Movie ->
                    bazarrRepository.searchMovieSubtitles(params.radarrId)

                is SearchSubtitlesParams.Episode ->
                    bazarrRepository.searchEpisodeSubtitles(params.episodeId)
            }

            when (result) {
                is ApiResult.Success -> {
                    val entries = result.data
                        .map { it.toSubtitleItem() to it }
                        .distinctBy { [item, _] -> item.key }

                    subtitlesByKey = entries.associate { [item, raw] -> item.key to raw }

                    _uiState.update { state ->
                        state.copy(
                            isLoading = false,
                            errorMessage = null,
                            subtitles = entries.map { it.first }.sortSubtitles(state.sort),
                        )
                    }
                }

                is ApiResult.Error -> {
                    subtitlesByKey = emptyMap()
                    _notificationFlow.emitError("Error while searching subtitles: ${result.message}")
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            subtitles = null,
                            errorMessage = result.message,
                        )
                    }
                }
            }
        }
    }

    private fun downloadSubtitle(subtitleKey: String) {
        if (_uiState.value.downloadStates[subtitleKey] == SubtitleDownloadState.Downloading) return
        val subtitle = subtitlesByKey[subtitleKey] ?: return

        _uiState.update { state ->
            state.copy(
                downloadStates = state.downloadStates + (subtitleKey to SubtitleDownloadState.Downloading)
            )
        }

        viewModelScope.launch {
            val result = when (params) {
                is SearchSubtitlesParams.Movie -> bazarrRepository.downloadMovieSubtitle(
                    radarrId = params.radarrId,
                    subtitle = subtitle,
                )

                is SearchSubtitlesParams.Episode -> bazarrRepository.downloadEpisodeSubtitle(
                    seriesId = params.seriesId,
                    episodeId = params.episodeId,
                    subtitle = subtitle,
                )
            }

            when (result) {
                is ApiResult.Success -> _uiState.update { state ->
                    state.copy(
                        downloadStates = state.downloadStates + (subtitleKey to SubtitleDownloadState.Downloaded)
                    )
                }

                is ApiResult.Error -> {
                    _uiState.update { state ->
                        state.copy(
                            downloadStates = state.downloadStates + (subtitleKey to SubtitleDownloadState.Error)
                        )
                    }
                    _notificationFlow.emitError("Error downloading subtitle: ${result.message}")
                }
            }
        }
    }

    private fun selectSort(option: SubtitleSortOption) {
        _uiState.update { state ->
            val nextSort = state.sort.select(option)
            state.copy(
                sort = nextSort,
                subtitles = state.subtitles?.sortSubtitles(nextSort),
            )
        }
    }
}
