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

private const val TRENDING_SERIES_LIMIT = 10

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
        isLoadingDiscovery = tmdb.isLoading,
        needsConfiguration = needsConfiguration,
        error = error,
        series = series,
        recommendedSeries = tmdb.recommendedSeries,
        popularSeries = tmdb.popularSeries,
        trendingSeries = tmdb.trendingSeries?.take(TRENDING_SERIES_LIMIT),
    )
}
