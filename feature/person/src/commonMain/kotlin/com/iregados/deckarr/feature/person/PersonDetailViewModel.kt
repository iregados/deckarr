package com.iregados.deckarr.feature.person

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.iregados.deckarr.api.common.ApiResult
import com.iregados.deckarr.core.domain.TmdbRepository
import com.iregados.deckarr.core.util.dto.Notification
import com.iregados.deckarr.core.util.extension.emitError
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class PersonDetailViewModel(
    private val tmdbRepository: TmdbRepository,
    private val personId: Long,
) : ViewModel() {
    private val _uiState = MutableStateFlow(PersonDetailState())
    val uiState = _uiState.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        _uiState.value,
    )

    private val _notificationFlow = MutableSharedFlow<Notification>(replay = 0)
    val notificationFlow = _notificationFlow.asSharedFlow()

    init {
        loadPersonDetail()
        loadPersonMovies()
        loadPersonSeries()
    }

    private fun loadPersonDetail() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            when (val result = tmdbRepository.getPersonDetail(personId)) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(
                        isLoading = false,
                        person = result.data,
                    )
                }

                is ApiResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = result.message,
                        )
                    }
                    _notificationFlow.emitError("Error loading person details: ${result.message}")
                }
            }
        }
    }

    private fun loadPersonMovies() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingMovies = true) }
            val result = tmdbRepository.getPersonMovies(personId)
            _uiState.update {
                it.copy(
                    isLoadingMovies = false,
                    movies = result.getOrNull(),
                )
            }
            if (result is ApiResult.Error) {
                _notificationFlow.emitError("Error loading person movies: ${result.message}")
            }
        }
    }

    private fun loadPersonSeries() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingSeries = true) }
            val result = tmdbRepository.getPersonSeries(personId)
            _uiState.update {
                it.copy(
                    isLoadingSeries = false,
                    series = result.getOrNull(),
                )
            }
            if (result is ApiResult.Error) {
                _notificationFlow.emitError("Error loading person series: ${result.message}")
            }
        }
    }
}
