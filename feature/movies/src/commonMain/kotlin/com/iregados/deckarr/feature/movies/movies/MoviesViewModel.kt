package com.iregados.deckarr.feature.movies.movies

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.iregados.deckarr.core.domain.RadarrRepository
import com.iregados.deckarr.core.domain.TmdbRepository
import com.iregados.deckarr.feature.movies.movies.utils.withMovies
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

class MoviesViewModel(
    private val radarrRepository: RadarrRepository,
    private val tmdbRepository: TmdbRepository,
) : ViewModel() {
    val uiState: StateFlow<MoviesState> = combine(
        radarrRepository.libraryState,
        tmdbRepository.movieDiscoveryState,
    ) { radarr, tmdb ->
        radarr.withMovies(tmdb)
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        radarrRepository.libraryState.value.withMovies(
            tmdbRepository.movieDiscoveryState.value
        )
    )
}
