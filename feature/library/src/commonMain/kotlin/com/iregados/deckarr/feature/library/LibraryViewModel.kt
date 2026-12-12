package com.iregados.deckarr.feature.library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.iregados.deckarr.core.domain.RadarrRepository
import com.iregados.deckarr.core.domain.SonarrRepository
import com.iregados.deckarr.core.domain.dto.RadarrLibraryState
import com.iregados.deckarr.core.domain.dto.SonarrLibraryState
import com.iregados.deckarr.core.util.dto.Notification
import com.iregados.deckarr.feature.library.utils.filterLibraryMovies
import com.iregados.deckarr.feature.library.utils.filterLibrarySeries
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

class LibraryViewModel(
    private val radarrRepository: RadarrRepository,
    private val sonarrRepository: SonarrRepository,
    private val mediaType: LibraryMediaType,
) : ViewModel() {
    private val _uiState = MutableStateFlow(LibraryState(mediaType = mediaType))

    val notificationFlow: SharedFlow<Notification> = when (mediaType) {
        LibraryMediaType.Movies -> radarrRepository.notificationFlow
        LibraryMediaType.Series -> sonarrRepository.notificationFlow
    }

    val uiState: StateFlow<LibraryState> = when (mediaType) {
        LibraryMediaType.Movies -> combine(
            _uiState,
            radarrRepository.libraryState,
        ) { state, data ->
            state.withMoviesData(data)
        }.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            _uiState.value.withMoviesData(radarrRepository.libraryState.value),
        )

        LibraryMediaType.Series -> combine(
            _uiState,
            sonarrRepository.libraryState,
        ) { state, data ->
            state.withSeriesData(data)
        }.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            _uiState.value.withSeriesData(sonarrRepository.libraryState.value),
        )
    }

    fun onEvent(event: LibraryEvent) {
        when (event) {
            is LibraryEvent.SetSelectedFilter -> {
                if (event.filter in _uiState.value.filters) {
                    _uiState.update { it.copy(selectedFilter = event.filter) }
                }
            }

            is LibraryEvent.SetQuery -> {
                _uiState.update { it.copy(query = event.query) }
            }
        }
    }

    private fun LibraryState.withMoviesData(data: RadarrLibraryState): LibraryState {
        val movieFilter = selectedFilter as? MovieLibraryFilter ?: MovieLibraryFilter.All
        return copy(
            isLoading = data.isLoading,
            needsConfiguration = data.needsConfiguration,
            error = data.error,
            items = data.movies
                ?.filterLibraryMovies(movieFilter, query)
                ?.let { LibraryItems.Movies(it) },
            hasItems = !data.movies.isNullOrEmpty(),
        )
    }

    private fun LibraryState.withSeriesData(data: SonarrLibraryState): LibraryState {
        val seriesFilter = selectedFilter as? SeriesLibraryFilter ?: SeriesLibraryFilter.All
        return copy(
            isLoading = data.isLoading,
            needsConfiguration = data.needsConfiguration,
            error = data.error,
            items = data.series
                ?.filterLibrarySeries(seriesFilter, query)
                ?.let { LibraryItems.SeriesList(it) },
            hasItems = !data.series.isNullOrEmpty(),
        )
    }
}
