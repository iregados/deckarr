package com.iregados.deckarr.feature.movies.movie_detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.iregados.deckarr.api.common.ApiResult
import com.iregados.deckarr.core.domain.BazarrRepository
import com.iregados.deckarr.core.domain.PreferencesRepository
import com.iregados.deckarr.core.domain.RadarrRepository
import com.iregados.deckarr.core.domain.TmdbRepository
import com.iregados.deckarr.core.util.dto.Notification
import com.iregados.deckarr.core.util.extension.emitError
import com.iregados.deckarr.feature.movies.movie_detail.utils.loadMovieDetailData
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MovieDetailViewModel(
    private val radarrRepository: RadarrRepository,
    private val bazarrRepository: BazarrRepository,
    private val tmdbRepository: TmdbRepository,
    private val preferencesRepository: PreferencesRepository,
    private val tmdbId: Long
) : ViewModel() {
    private val _uiState: MutableStateFlow<MovieDetailState> =
        MutableStateFlow(MovieDetailState())
    val uiState = _uiState.asStateFlow()

    private val _notificationFlow = MutableSharedFlow<Notification>(replay = 0, extraBufferCapacity = 4)
    val notificationFlow = _notificationFlow.asSharedFlow()

    init {
        observeRadarrConfig()
        observeBazarrConfig()
        loadSimilarMovies()
        loadCast()
    }

    private fun observeBazarrConfig() {
        viewModelScope.launch {
            bazarrRepository.isConfigured.collect { isConfigured ->
                _uiState.update { it.copy(isBazarrConfigured = isConfigured) }
            }
        }
    }

    private fun observeRadarrConfig() {
        viewModelScope.launch {
            radarrRepository.libraryState
                .filter { !it.isLoading }
                .map { it.needsConfiguration }
                .distinctUntilChanged()
                .collectLatest { needsConfig ->
                    loadData(needsConfig)
                }
        }
    }

    private suspend fun loadData(radarrNeedsConfiguration: Boolean) {
        _uiState.update {
            it.copy(
                isLoading = true,
                radarrNeedsConfiguration = radarrNeedsConfiguration,
            )
        }

        val loaded = loadMovieDetailData(
            radarrNeedsConfiguration = radarrNeedsConfiguration,
            tmdbId = tmdbId,
            radarrRepository = radarrRepository,
            tmdbRepository = tmdbRepository,
            preferencesRepository = preferencesRepository,
        )

        _uiState.update {
            it.copy(
                isLoading = false,
                movie = loaded.movie,
                radarrQualityProfiles = loaded.qualityProfiles,
                radarrRootFolders = loaded.rootFolders,
                selectedQualityProfileId = loaded.selectedQualityProfileId,
                selectedRootFolderPath = loaded.selectedRootFolderPath,
            )
        }

        loaded.errorMessage?.let { message ->
            _notificationFlow.emitError("Error loading movie details: $message")
        }
    }

    private fun loadSimilarMovies() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingSimilar = true) }
            val result = tmdbRepository.getSimilarMovies(tmdbId)
            _uiState.update {
                it.copy(
                    isLoadingSimilar = false,
                    similarMovies = result.getOrNull(),
                )
            }
            if (result is ApiResult.Error) {
                _notificationFlow.emitError("Error loading similar movies: ${result.message}")
            }
        }
    }

    private fun loadCast() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingCast = true) }
            val result = tmdbRepository.getMovieCast(tmdbId)
            _uiState.update {
                it.copy(
                    isLoadingCast = false,
                    cast = result.getOrNull(),
                )
            }
            if (result is ApiResult.Error) {
                _notificationFlow.emitError("Error loading cast: ${result.message}")
            }
        }
    }

    fun onEvent(event: MovieDetailEvent) {
        when (event) {
            is MovieDetailEvent.AddMovie -> addMovie(
                qualityProfileId = event.qualityProfileId,
                rootFolderPath = event.rootFolderPath,
                shouldMonitor = event.shouldMonitor,
            )

            is MovieDetailEvent.RemoveMovie -> removeMovie(
                addToExclusionList = event.addToExclusionList,
                deleteFiles = event.deleteFiles,
            )

            MovieDetailEvent.ToggleMonitored -> toggleMonitored()
        }
    }

    private fun addMovie(
        qualityProfileId: Long,
        rootFolderPath: String,
        shouldMonitor: Boolean,
    ) {
        if (_uiState.value.isAdding) return
        viewModelScope.launch {
            val movie = _uiState.value.movie
            if (movie == null) {
                _notificationFlow.emitError("Error adding movie: movie is not loaded")
                return@launch
            }

            _uiState.update {
                it.copy(
                    isAdding = true,
                )
            }
            preferencesRepository.setRadarrRootFolderPath(rootFolderPath)
            preferencesRepository.setRadarrQualityProfileId(qualityProfileId)

            val result = radarrRepository.addMovie(
                movie = movie,
                qualityProfileId = qualityProfileId,
                rootFolderPath = rootFolderPath,
                shouldMonitor = shouldMonitor
            )

            when (result) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(
                        movie = result.data,
                        isAdding = false,
                    )
                }

                is ApiResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isAdding = false,
                        )
                    }
                    _notificationFlow.emitError("Error adding movie: ${result.message}")
                }
            }
        }
    }

    private fun removeMovie(
        addToExclusionList: Boolean,
        deleteFiles: Boolean,
    ) {
        if (_uiState.value.isRemoving) return
        viewModelScope.launch {
            val oldId = _uiState.value.movie?.id
            if (oldId == null) {
                _notificationFlow.emitError("Error removing movie: movie is not loaded")
                return@launch
            }

            _uiState.update {
                it.copy(
                    isRemoving = true,
                )
            }

            val removeResult = radarrRepository.removeMovieById(
                movieId = oldId,
                deleteFiles = deleteFiles,
                addImportExclusion = addToExclusionList
            )
            val removeError = when (removeResult) {
                is ApiResult.Error -> "Error removing movie: ${removeResult.message}"
                is ApiResult.Success -> if (!removeResult.data) "Error removing movie" else null
            }
            if (removeError != null) {
                _uiState.update {
                    it.copy(
                        isRemoving = false,
                    )
                }
                _notificationFlow.emitError(removeError)
                return@launch
            }

            when (val movieDetail = radarrRepository.getMovieDetail(tmdbId)) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(
                        isRemoving = false,
                        movie = movieDetail.data,
                    )
                }

                is ApiResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isRemoving = false,
                        )
                    }
                    _notificationFlow.emitError(
                        "Movie was removed, but its new details could not be loaded: ${movieDetail.message}"
                    )
                }
            }
        }
    }

    private fun toggleMonitored() {
        val state = _uiState.value
        val movie = state.movie
        val movieId = movie?.id
        val currentMonitored = movie?.monitored
        if (state.isUpdatingMonitored || state.isRemoving || movieId == null || currentMonitored == null) {
            return
        }

        _uiState.update { it.copy(isUpdatingMonitored = true) }

        viewModelScope.launch {
            when (val result = radarrRepository.setMovieMonitored(movieId, !currentMonitored)) {
                is ApiResult.Success -> _uiState.update { current ->
                    current.copy(
                        isUpdatingMonitored = false,
                        movie = if (current.movie?.id == movieId) {
                            current.movie.copy(monitored = result.data)
                        } else {
                            current.movie
                        },
                    )
                }

                is ApiResult.Error -> {
                    _uiState.update { it.copy(isUpdatingMonitored = false) }
                    _notificationFlow.emitError("Error updating monitored status: ${result.message}")
                }
            }
        }
    }
}