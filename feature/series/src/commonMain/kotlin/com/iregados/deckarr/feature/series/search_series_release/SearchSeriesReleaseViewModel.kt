package com.iregados.deckarr.feature.series.search_series_release

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.iregados.deckarr.api.common.ApiResult
import com.iregados.deckarr.api.sonarr.dto.SonarrRelease
import com.iregados.deckarr.core.domain.SonarrRepository
import com.iregados.deckarr.core.util.dto.Notification
import com.iregados.deckarr.core.util.dto.ReleaseSortOption
import com.iregados.deckarr.core.util.extension.emitError
import com.iregados.deckarr.feature.series.search_series_release.navigation.keys.SearchSeriesReleaseParams
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SearchSeriesReleaseViewModel(
    private val sonarrRepository: SonarrRepository,
    private val params: SearchSeriesReleaseParams
) : ViewModel() {
    private val _uiState: MutableStateFlow<SearchSeriesReleaseState> =
        MutableStateFlow(SearchSeriesReleaseState())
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
            _uiState.update {
                it.copy(
                    isLoading = true,
                )
            }

            val result = when (params) {
                is SearchSeriesReleaseParams.ByEpisode -> {
                    sonarrRepository.getReleases(params.episodeId)
                }

                is SearchSeriesReleaseParams.BySeriesAndSeason -> {
                    sonarrRepository.getReleases(
                        seriesId = params.seriesId,
                        seasonNumber = params.seasonNumber
                    )
                }
            }

            when (result) {
                is ApiResult.Success -> {
                    val torrentReleases = result.data.filter { it.protocol == "torrent" }
                    _uiState.update { state ->
                        state.copy(
                            isLoading = false,
                            sonarrReleases = sortReleases(
                                torrentReleases,
                                state.sortOption,
                                state.sortAscending,
                            ),
                        )
                    }
                }

                is ApiResult.Error -> {
                    _notificationFlow.emitError("Error while loading releases: ${result.message}")
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            sonarrReleases = null,
                        )
                    }
                }
            }
        }
    }

    fun addRelease(
        sonarrRelease: SonarrRelease,
    ) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    grabbingReleasesIds = it.grabbingReleasesIds + sonarrRelease.guid
                )
            }

            sonarrRepository.addRelease(
                sonarrRelease = sonarrRelease
            ).getOrNull()?.let {
                _uiState.update {
                    it.copy(
                        grabbingReleasesIds = it.grabbingReleasesIds - sonarrRelease.guid,
                        grabbedReleasesIds = it.grabbedReleasesIds + sonarrRelease.guid
                    )
                }

            } ?: run {
                _uiState.update {
                    it.copy(
                        grabbingReleasesIds = it.grabbingReleasesIds - sonarrRelease.guid,
                        errorWhileGrabbingReleasesIds = it.errorWhileGrabbingReleasesIds + sonarrRelease.guid
                    )
                }
            }
        }
    }

    fun onSortSelected(option: ReleaseSortOption) {
        _uiState.update { state ->
            val ascending = if (state.sortOption == option) {
                !state.sortAscending
            } else {
                option.defaultAscending
            }
            state.copy(
                sortOption = option,
                sortAscending = ascending,
                sonarrReleases = state.sonarrReleases?.let { sortReleases(it, option, ascending) },
            )
        }
    }

    private fun sortReleases(
        releases: List<SonarrRelease>,
        option: ReleaseSortOption,
        ascending: Boolean,
    ): List<SonarrRelease> {
        val primary: Comparator<SonarrRelease> = when (option) {
            ReleaseSortOption.APPROVED -> compareBy { it.approved }
            ReleaseSortOption.SEEDERS -> compareBy { it.seeders }
            ReleaseSortOption.SIZE -> compareBy { it.size }
            ReleaseSortOption.QUALITY -> compareBy<SonarrRelease> { it.quality.quality.resolution }
                .thenBy { it.qualityWeight }

            ReleaseSortOption.INDEXER -> compareBy { it.indexer.lowercase() }
            ReleaseSortOption.AGE -> compareBy { it.ageMinutes }
        }
        val ordered = if (ascending) primary else primary.reversed()
        return releases.sortedWith(
            ordered.thenBy { it.size }.thenBy { it.indexer.lowercase() }
        )
    }
}
