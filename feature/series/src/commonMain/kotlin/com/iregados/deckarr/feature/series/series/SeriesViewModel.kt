package com.iregados.deckarr.feature.series.series

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.iregados.deckarr.core.domain.SonarrRepository
import com.iregados.deckarr.core.domain.TmdbRepository
import com.iregados.deckarr.core.domain.dto.SonarrLibraryState
import com.iregados.deckarr.core.domain.dto.TmdbSeriesDiscoveryState
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

class SeriesViewModel(
    private val sonarrRepository: SonarrRepository,
    private val tmdbRepository: TmdbRepository,
) : ViewModel() {
    val uiState: StateFlow<SeriesState> = combine(
        sonarrRepository.libraryState,
        tmdbRepository.seriesDiscoveryState,
    ) { sonarr, tmdb ->
        sonarr.toSeriesState(tmdb)
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        sonarrRepository.libraryState.value.toSeriesState(
            tmdbRepository.seriesDiscoveryState.value
        )
    )

    private fun SonarrLibraryState.toSeriesState(
        tmdb: TmdbSeriesDiscoveryState,
    ) = SeriesState(
        isLoading = isLoading,
        isLoadingRecommended = tmdb.isLoading,
        needsConfiguration = needsConfiguration,
        error = error,
        recommendedSeries = tmdb.recommendedSeries,
        rootFolders = rootFolders,
    ).withSeries(series)
}