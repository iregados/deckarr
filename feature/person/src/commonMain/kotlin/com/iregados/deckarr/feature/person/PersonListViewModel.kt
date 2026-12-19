package com.iregados.deckarr.feature.person

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.iregados.deckarr.api.common.ApiResult
import com.iregados.deckarr.core.domain.TmdbRepository
import com.iregados.deckarr.core.util.dto.Notification
import com.iregados.deckarr.core.util.extension.emitError
import com.iregados.deckarr.feature.person.navigation.keys.PersonListSource
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class PersonListViewModel(
    private val tmdbRepository: TmdbRepository,
    private val source: PersonListSource,
) : ViewModel() {
    private val _uiState = MutableStateFlow(PersonListState())
    val uiState = _uiState.asStateFlow()

    private val _notificationFlow = MutableSharedFlow<Notification>(replay = 0, extraBufferCapacity = 4)
    val notificationFlow = _notificationFlow.asSharedFlow()

    init {
        loadCast()
    }

    private fun loadCast() {
        viewModelScope.launch {
            val result = when (source) {
                is PersonListSource.MovieCast -> tmdbRepository.getMovieCast(source.tmdbId)
                is PersonListSource.SeriesCast -> tmdbRepository.getSeriesCast(source.tmdbId)
            }

            when (result) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(
                        isLoading = false,
                        people = result.data,
                        error = null,
                    )
                }

                is ApiResult.Error -> {
                    _notificationFlow.emitError("Error while loading cast: ${result.message}")
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            people = null,
                            error = result.message,
                        )
                    }
                }
            }
        }
    }
}
