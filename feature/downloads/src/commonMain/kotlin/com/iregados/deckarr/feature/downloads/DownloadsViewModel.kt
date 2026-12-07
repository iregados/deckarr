package com.iregados.deckarr.feature.downloads

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.iregados.deckarr.api.common.ApiResult
import com.iregados.deckarr.core.domain.DownloadsRepository
import com.iregados.deckarr.core.util.dto.Notification
import com.iregados.deckarr.core.util.extension.emitError
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.time.Clock
import kotlin.time.Duration.Companion.seconds

class DownloadsViewModel(
    private val downloadsRepository: DownloadsRepository
) : ViewModel() {
    private val _updatingTorrentIds = MutableStateFlow<Set<String>>(emptySet())
    private val _selectedTab = MutableStateFlow(DownloadsTab.All)

    val uiState: StateFlow<DownloadsState> = combine(
        downloadsRepository.dataState,
        _updatingTorrentIds,
        _selectedTab,
    ) { data, updatingTorrentIds, selectedTab ->
        DownloadsState(
            isLoading = data.isLoading,
            updatingTorrentIds = updatingTorrentIds,
            needsConfiguration = data.needsConfiguration,
            torrents = data.torrents,
            selectedTab = selectedTab,
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        DownloadsState(
            isLoading = downloadsRepository.dataState.value.isLoading,
            needsConfiguration = downloadsRepository.dataState.value.needsConfiguration,
            torrents = downloadsRepository.dataState.value.torrents,
        )
    )

    private val _notificationFlow = MutableSharedFlow<Notification>(replay = 0)
    val notificationFlow = _notificationFlow.asSharedFlow()

    private var observerJob: Job? = null
    private var lastFullRefreshTime = Clock.System.now()

    fun startObserving() {
        observerJob?.cancel()
        observerJob = viewModelScope.launch {
            while (true) {
                delay(REFRESH_INTERVAL)
                refreshPeriodically()
            }
        }
    }

    fun stopObserving() {
        observerJob?.cancel()
    }

    private suspend fun refreshPeriodically() {
        if (Clock.System.now() >= lastFullRefreshTime.plus(FULL_REFRESH_INTERVAL)) {
            lastFullRefreshTime = Clock.System.now()
            downloadsRepository.refresh(showLoading = false)
        } else {
            downloadsRepository.refreshUpdate()
        }
    }

    fun onEvent(event: DownloadsEvent) {
        when (event) {
            is DownloadsEvent.SetStopTorrent -> {
                updateTorrent(
                    torrentId = event.torrentId,
                    errorPrefix = "Error while stopping torrent",
                ) {
                    downloadsRepository.stopTorrent(listOf(event.torrentId))
                }
            }

            is DownloadsEvent.SetResumeTorrent -> {
                updateTorrent(
                    torrentId = event.torrentId,
                    errorPrefix = "Error while resuming torrent",
                ) {
                    downloadsRepository.resumeTorrent(listOf(event.torrentId))
                }
            }

            is DownloadsEvent.SetRemoveTorrent -> {
                viewModelScope.launch {
                    val result = downloadsRepository.removeTorrent(
                        listOf(event.torrentId),
                        event.deleteFiles
                    )
                    if (result is ApiResult.Error) {
                        _notificationFlow.emitError(
                            "Error while removing torrent: ${result.message}"
                        )
                    }
                }
            }

            is DownloadsEvent.SetSelectedTab -> {
                _selectedTab.value = event.tab
            }
        }
    }

    private fun updateTorrent(
        torrentId: String,
        errorPrefix: String,
        action: suspend () -> ApiResult<Boolean>,
    ) {
        if (torrentId in _updatingTorrentIds.value) return
        viewModelScope.launch {
            _updatingTorrentIds.update { it + torrentId }
            try {
                val result = action()
                if (result is ApiResult.Error) {
                    _notificationFlow.emitError("$errorPrefix: ${result.message}")
                }
            } finally {
                _updatingTorrentIds.update { it - torrentId }
            }
        }
    }

    private companion object {
        private val REFRESH_INTERVAL = 2.seconds
        private val FULL_REFRESH_INTERVAL = 60.seconds
    }
}
