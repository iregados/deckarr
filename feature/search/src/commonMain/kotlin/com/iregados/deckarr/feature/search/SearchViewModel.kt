package com.iregados.deckarr.feature.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.iregados.deckarr.api.common.ApiResult
import com.iregados.deckarr.core.domain.RadarrRepository
import com.iregados.deckarr.core.domain.SonarrRepository
import com.iregados.deckarr.core.domain.TmdbRepository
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
    private val tmdbRepository: TmdbRepository,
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
        val librarySeriesByTvdbId = sonarrLibrary.series
            ?.filter { it.tvdbId != 0L }
            ?.associateBy { it.tvdbId }
        val librarySeriesByTmdbId = sonarrLibrary.series
            ?.filter { it.tmdbId != 0L }
            ?.associateBy { it.tmdbId }

        state.copy(
            movies = when {
                radarrLibrary.needsConfiguration -> state.movies?.map { it.copy(id = null) }
                libraryMoviesByTmdbId != null -> state.movies?.map { movie ->
                    libraryMoviesByTmdbId[movie.tmdbId] ?: movie.copy(id = null)
                }
                else -> state.movies
            },
            series = when {
                sonarrLibrary.needsConfiguration -> state.series?.map { it.copy(id = null) }
                librarySeriesByTvdbId != null || librarySeriesByTmdbId != null ->
                    state.series?.map { series ->
                        series.tvdbId.takeIf { it != 0L }?.let { librarySeriesByTvdbId?.get(it) }
                            ?: series.tmdbId.takeIf { it != 0L }?.let { librarySeriesByTmdbId?.get(it) }
                            ?: series.copy(id = null)
                    }
                else -> state.series
            },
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

    private suspend fun performSearch(query: String) {
        when (_uiState.value.searchType) {
            SearchType.Movies -> {
                _uiState.update {
                    it.copy(
                        isLoading = true,
                        error = null
                    )
                }
                val result = if (radarrRepository.libraryState.value.needsConfiguration) {
                    tmdbRepository.searchMovies(query)
                } else {
                    radarrRepository.lookupMovies(query)
                }
                _uiState.update {
                    it.copy(
                        movies = result.getOrNull(),
                        isLoading = false,
                        error = (result as? ApiResult.Error)?.message
                    )
                }
            }

            SearchType.Series -> {
                _uiState.update {
                    it.copy(
                        isLoading = true,
                        error = null
                    )
                }
                val result = if (sonarrRepository.libraryState.value.needsConfiguration) {
                    tmdbRepository.searchSeries(query)
                } else {
                    sonarrRepository.lookupSeries(query)
                }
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
