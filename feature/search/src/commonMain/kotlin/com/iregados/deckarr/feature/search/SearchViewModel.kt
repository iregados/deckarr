package com.iregados.deckarr.feature.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.iregados.deckarr.api.common.ApiResult
import com.iregados.deckarr.core.domain.RadarrRepository
import com.iregados.deckarr.core.domain.SonarrRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

class SearchViewModel(
    private val radarrRepository: RadarrRepository,
    private val sonarrRepository: SonarrRepository,
    initialSearchType: SearchType,
) : ViewModel() {
    private val _uiState: MutableStateFlow<SearchState> = MutableStateFlow(
        SearchState(searchType = initialSearchType)
    )
    val uiState = combine(
        _uiState,
        radarrRepository.libraryState,
        sonarrRepository.libraryState,
    ) { state, radarrLibrary, sonarrLibrary ->
        val libraryMoviesByTmdbId = radarrLibrary.movies?.associateBy { it.tmdbId }
        val librarySeriesByTvdbId = sonarrLibrary.series?.associateBy { it.tvdbId }

        state.copy(
            radarrNeedsConfiguration = radarrLibrary.needsConfiguration,
            sonarrNeedsConfiguration = sonarrLibrary.needsConfiguration,
            movies = libraryMoviesByTmdbId?.let { byTmdb ->
                state.movies?.map { movie -> byTmdb[movie.tmdbId] ?: movie.copy(id = null) }
            } ?: state.movies,
            series = librarySeriesByTvdbId?.let { byTvdb ->
                state.series?.map { series -> byTvdb[series.tvdbId] ?: series.copy(id = null) }
            } ?: state.series,
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        _uiState.value
    )

    private var searchJob: Job? = null

    fun onEvent(
        event: SearchEvent
    ) {
        when (event) {
            is SearchEvent.SetQuery -> {
                if (event.query == _uiState.value.query) return

                _uiState.update {
                    it.copy(
                        query = event.query
                    )
                }
                if (event.query.isBlank()) {
                    searchJob?.cancel()
                    _uiState.update {
                        it.copy(
                            movies = null,
                            series = null,
                            error = null,
                            isLoading = false,
                        )
                    }
                } else {
                    searchDebounced(event.query.trim())
                }
            }

            is SearchEvent.SetSearchType -> {
                if (event.searchType == _uiState.value.searchType) return

                _uiState.update {
                    it.copy(
                        searchType = event.searchType
                    )
                }
                if (_uiState.value.query.isBlank()) {
                    searchJob?.cancel()
                    _uiState.update {
                        it.copy(
                            movies = null,
                            series = null,
                            error = null,
                            isLoading = false,
                        )
                    }
                } else {
                    searchJob?.cancel()
                    searchJob = viewModelScope.launch {
                        performSearch(_uiState.value.query.trim())
                    }
                }
            }

            SearchEvent.SubmitSearch -> {
                val trimmedQuery = _uiState.value.query.trim()
                if (trimmedQuery.isEmpty()) return

                searchJob?.cancel()
                searchJob = viewModelScope.launch {
                    performSearch(trimmedQuery)
                }
            }
        }
    }

    private fun searchDebounced(query: String) {
        searchJob?.cancel()
        if (currentNeedsConfiguration()) {
            _uiState.update { it.copy(isLoading = false, error = null) }
            return
        }

        _uiState.update {
            it.copy(
                isLoading = true,
                error = null,
            )
        }
        searchJob = viewModelScope.launch {
            delay(SEARCH_DEBOUNCE_MILLIS.milliseconds)
            performSearch(query)
        }
    }

    private fun currentNeedsConfiguration(): Boolean = when (_uiState.value.searchType) {
        SearchType.Movies -> radarrRepository.libraryState.value.needsConfiguration
        SearchType.Series -> sonarrRepository.libraryState.value.needsConfiguration
    }

    private suspend fun performSearch(query: String) {
        when (_uiState.value.searchType) {
            SearchType.Movies -> {
                if (radarrRepository.libraryState.value.needsConfiguration) {
                    _uiState.update { it.copy(isLoading = false) }
                    return
                }

                _uiState.update {
                    it.copy(
                        isLoading = true,
                        error = null
                    )
                }
                val result = radarrRepository.lookupMovies(query)
                _uiState.update {
                    it.copy(
                        movies = result.getOrNull(),
                        isLoading = false,
                        error = (result as? ApiResult.Error)?.message
                    )
                }
            }

            SearchType.Series -> {
                if (sonarrRepository.libraryState.value.needsConfiguration) {
                    _uiState.update { it.copy(isLoading = false) }
                    return
                }

                _uiState.update {
                    it.copy(
                        isLoading = true,
                        error = null
                    )
                }
                val result = sonarrRepository.lookupSeries(query)
                _uiState.update {
                    it.copy(
                        series = result.getOrNull(),
                        isLoading = false,
                        error = (result as? ApiResult.Error)?.message
                    )
                }
            }
        }
    }

    private companion object {
        private const val SEARCH_DEBOUNCE_MILLIS = 350L
    }
}
