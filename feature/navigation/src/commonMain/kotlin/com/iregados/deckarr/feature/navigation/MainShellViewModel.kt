package com.iregados.deckarr.feature.navigation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.iregados.deckarr.core.domain.DownloadsRepository
import com.iregados.deckarr.core.domain.RadarrRepository
import com.iregados.deckarr.core.domain.SonarrRepository
import com.iregados.deckarr.core.domain.TmdbRepository
import com.iregados.deckarr.core.util.dto.Notification
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.flow.shareIn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MainShellViewModel(
    private val radarrRepository: RadarrRepository,
    private val sonarrRepository: SonarrRepository,
    private val downloadsRepository: DownloadsRepository,
    private val tmdbRepository: TmdbRepository,
) : ViewModel() {
    val notificationFlow: SharedFlow<Notification> = merge(
        radarrRepository.notificationFlow,
        sonarrRepository.notificationFlow,
        downloadsRepository.notificationFlow,
        tmdbRepository.notificationFlow,
    ).shareIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        replay = 0,
    )

    private val inFlightTabs = mutableSetOf<BottomNavTab>()
    private val _refreshingTabs = MutableStateFlow<Set<BottomNavTab>>(emptySet())
    val refreshingTabs: StateFlow<Set<BottomNavTab>> = _refreshingTabs.asStateFlow()

    val downloadsSpeedSummary: StateFlow<DownloadsSpeedSummary> = downloadsRepository.dataState
        .map { data ->
            val torrents = data.torrents
            if (data.needsConfiguration || torrents == null) {
                DownloadsSpeedSummary(isVisible = false)
            } else {
                DownloadsSpeedSummary(
                    isVisible = true,
                    totalDownloadSpeed = torrents.sumOf { it.rateDownload ?: 0 },
                    totalUploadSpeed = torrents.sumOf { it.rateUpload ?: 0 },
                )
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = DownloadsSpeedSummary(),
        )

    fun refresh(currentTab: BottomNavTab) {
        viewModelScope.launch {
            if (!inFlightTabs.add(currentTab)) return@launch
            val showIndicator = hasDataForTab(currentTab)
            if (showIndicator) {
                _refreshingTabs.update { it + currentTab }
            }
            try {
                when (currentTab) {
                    BottomNavTab.MOVIES -> {
                        radarrRepository.refresh()
                        tmdbRepository.refreshMovieDiscovery()
                    }
                    BottomNavTab.SERIES -> {
                        sonarrRepository.refresh()
                        tmdbRepository.refreshSeriesDiscovery()
                    }
                    BottomNavTab.DOWNLOADS -> downloadsRepository.refresh()
                }
            } finally {
                inFlightTabs.remove(currentTab)
                if (showIndicator) {
                    _refreshingTabs.update { it - currentTab }
                }
            }
        }
    }

    private fun hasDataForTab(tab: BottomNavTab): Boolean = when (tab) {
        BottomNavTab.MOVIES ->
            radarrRepository.libraryState.value.movies != null ||
                tmdbRepository.movieDiscoveryState.value.let {
                    it.recommendedMovies != null || it.popularMovies != null || it.trendingMovies != null
                }

        BottomNavTab.SERIES ->
            sonarrRepository.libraryState.value.series != null ||
                tmdbRepository.seriesDiscoveryState.value.let {
                    it.recommendedSeries != null || it.popularSeries != null || it.trendingSeries != null
                }

        BottomNavTab.DOWNLOADS ->
            downloadsRepository.dataState.value.torrents != null
    }
}
