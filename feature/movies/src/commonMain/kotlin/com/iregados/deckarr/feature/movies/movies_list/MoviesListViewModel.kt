package com.iregados.deckarr.feature.movies.movies_list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.iregados.deckarr.api.common.ApiResult
import com.iregados.deckarr.api.radarr.dto.Movie
import com.iregados.deckarr.core.domain.TmdbRepository
import com.iregados.deckarr.core.domain.dto.TmdbMovieDiscoveryState
import com.iregados.deckarr.core.util.dto.Notification
import com.iregados.deckarr.core.util.extension.emitError
import com.iregados.deckarr.feature.movies.movies_list.navigation.keys.MoviesListSource
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MoviesListViewModel(
    private val tmdbRepository: TmdbRepository,
    private val source: MoviesListSource,
) : ViewModel() {
    private val _notificationFlow = MutableSharedFlow<Notification>(replay = 0, extraBufferCapacity = 4)
    val notificationFlow: SharedFlow<Notification> = when (source) {
        MoviesListSource.Recommended,
        MoviesListSource.Popular -> tmdbRepository.notificationFlow

        is MoviesListSource.Similar,
        is MoviesListSource.ByPerson -> _notificationFlow.asSharedFlow()
    }

    private val _uiState = MutableStateFlow(initialState())
    val uiState: StateFlow<MoviesListState> = _uiState.asStateFlow()

    init {
        when (source) {
            MoviesListSource.Recommended -> observeDiscovery { it.recommendedMovies }
            MoviesListSource.Popular -> observeDiscovery { it.popularMovies }
            is MoviesListSource.Similar -> loadMovies { tmdbRepository.getSimilarMovies(source.tmdbId) }
            is MoviesListSource.ByPerson -> loadMovies { tmdbRepository.getPersonMovies(source.personId) }
        }
    }

    private fun initialState(): MoviesListState = when (source) {
        MoviesListSource.Recommended -> tmdbRepository.movieDiscoveryState.value.let {
            MoviesListState(isLoading = it.isLoading, movies = it.recommendedMovies)
        }

        MoviesListSource.Popular -> tmdbRepository.movieDiscoveryState.value.let {
            MoviesListState(isLoading = it.isLoading, movies = it.popularMovies)
        }

        is MoviesListSource.Similar,
        is MoviesListSource.ByPerson -> MoviesListState()
    }

    private fun observeDiscovery(select: (TmdbMovieDiscoveryState) -> List<Movie>?) {
        viewModelScope.launch {
            tmdbRepository.movieDiscoveryState.collect { discovery ->
                _uiState.update {
                    it.copy(
                        isLoading = discovery.isLoading,
                        movies = select(discovery),
                    )
                }
            }
        }
    }

    private fun loadMovies(fetch: suspend () -> ApiResult<List<Movie>>) {
        viewModelScope.launch {
            when (val result = fetch()) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(
                        isLoading = false,
                        movies = result.data,
                        error = null,
                    )
                }

                is ApiResult.Error -> {
                    _notificationFlow.emitError("Error while loading movies: ${result.message}")
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            movies = null,
                            error = result.message,
                        )
                    }
                }
            }
        }
    }
}
