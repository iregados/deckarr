package com.iregados.deckarr.feature.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.iregados.deckarr.api.common.ApiResult
import com.iregados.deckarr.core.domain.RadarrRepository
import com.iregados.deckarr.core.domain.SonarrRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SearchViewModel(
    val radarrRepository: RadarrRepository,
    val sonarrRepository: SonarrRepository,
) : ViewModel() {
    private val _uiState: MutableStateFlow<SearchState> = MutableStateFlow(SearchState())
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
                _uiState.update {
                    it.copy(
                        query = event.query
                    )
                }
                if (event.query.isEmpty()) {
                    _uiState.update {
                        it.copy(
                            movies = null,
                            series = null,
                            error = null
                        )
                    }
                } else {

                    when (_uiState.value.searchType) {
                        SearchType.Movies -> searchMovies(event.query)
                        SearchType.Series -> searchSeries(event.query)
                    }
                }
            }

            is SearchEvent.SetSearchType -> {
                _uiState.update {
                    it.copy(
                        searchType = event.searchType
                    )
                }
                if (_uiState.value.query.isEmpty()) {
                    _uiState.update {
                        it.copy(
                            movies = null,
                            series = null,
                            error = null
                        )
                    }
                } else {
                    when (event.searchType) {
                        SearchType.Movies -> searchMovies(_uiState.value.query)
                        SearchType.Series -> searchSeries(_uiState.value.query)
                    }
                }
            }
        }
    }

    fun searchMovies(
        query: String
    ) {
        searchJob?.cancel()
        if (radarrRepository.libraryState.value.needsConfiguration) return

        searchJob = viewModelScope.launch {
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
    }


    fun searchSeries(
        query: String
    ) {
        searchJob?.cancel()
        if (sonarrRepository.libraryState.value.needsConfiguration) return

        searchJob = viewModelScope.launch {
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
