package com.iregados.deckarr.feature.series.series_list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.iregados.deckarr.api.common.ApiResult
import com.iregados.deckarr.api.sonarr.dto.Series
import com.iregados.deckarr.core.domain.TmdbRepository
import com.iregados.deckarr.core.domain.dto.TmdbSeriesDiscoveryState
import com.iregados.deckarr.core.util.dto.Notification
import com.iregados.deckarr.core.util.extension.emitError
import com.iregados.deckarr.feature.series.series_list.navigation.keys.SeriesListSource
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SeriesListViewModel(
    private val tmdbRepository: TmdbRepository,
    private val source: SeriesListSource,
) : ViewModel() {
    private val _notificationFlow = MutableSharedFlow<Notification>(replay = 0, extraBufferCapacity = 4)
    val notificationFlow: SharedFlow<Notification> = when (source) {
        SeriesListSource.Recommended,
        SeriesListSource.Popular -> tmdbRepository.notificationFlow

        is SeriesListSource.Similar,
        is SeriesListSource.ByPerson -> _notificationFlow.asSharedFlow()
    }

    private val _uiState = MutableStateFlow(initialState())
    val uiState: StateFlow<SeriesListState> = _uiState.asStateFlow()

    init {
        when (source) {
            SeriesListSource.Recommended -> observeDiscovery { it.recommendedSeries }
            SeriesListSource.Popular -> observeDiscovery { it.popularSeries }
            is SeriesListSource.Similar -> loadSeries { tmdbRepository.getSimilarSeries(source.tmdbId) }
            is SeriesListSource.ByPerson -> loadSeries { tmdbRepository.getPersonSeries(source.personId) }
        }
    }

    private fun initialState(): SeriesListState = when (source) {
        SeriesListSource.Recommended -> tmdbRepository.seriesDiscoveryState.value.let {
            SeriesListState(isLoading = it.isLoading, series = it.recommendedSeries)
        }

        SeriesListSource.Popular -> tmdbRepository.seriesDiscoveryState.value.let {
            SeriesListState(isLoading = it.isLoading, series = it.popularSeries)
        }

        is SeriesListSource.Similar,
        is SeriesListSource.ByPerson -> SeriesListState()
    }

    private fun observeDiscovery(select: (TmdbSeriesDiscoveryState) -> List<Series>?) {
        viewModelScope.launch {
            tmdbRepository.seriesDiscoveryState.collect { discovery ->
                _uiState.update {
                    it.copy(
                        isLoading = discovery.isLoading,
                        series = select(discovery),
                    )
                }
            }
        }
    }

    private fun loadSeries(fetch: suspend () -> ApiResult<List<Series>>) {
        viewModelScope.launch {
            when (val result = fetch()) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(
                        isLoading = false,
                        series = result.data,
                        error = null,
                    )
                }

                is ApiResult.Error -> {
                    _notificationFlow.emitError("Error while loading series: ${result.message}")
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            series = null,
                            error = result.message,
                        )
                    }
                }
            }
        }
    }
}
