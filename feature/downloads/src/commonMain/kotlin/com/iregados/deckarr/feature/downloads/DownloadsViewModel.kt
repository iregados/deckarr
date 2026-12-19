package com.iregados.deckarr.feature.downloads

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.iregados.deckarr.api.common.ApiResult
import com.iregados.deckarr.api.common.dto.TorrentStatus
import com.iregados.deckarr.api.common.interfaces.Torrent
import com.iregados.deckarr.core.domain.DownloadsRepository
import com.iregados.deckarr.core.domain.dto.DownloadsDataState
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
    private val _uiState = MutableStateFlow(DownloadsState())

    val uiState: StateFlow<DownloadsState> = combine(
        _uiState,
        downloadsRepository.dataState,
    ) { state, data ->
        state.withData(data)
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        _uiState.value.withData(downloadsRepository.dataState.value),
    )

    private val _notificationFlow = MutableSharedFlow<Notification>(replay = 0, extraBufferCapacity = 4)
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

            is DownloadsEvent.SetSelectedFilter -> {
                _uiState.update { it.copy(selectedFilter = event.filter) }
            }

            is DownloadsEvent.SetSort -> {
                _uiState.update { it.copy(sort = it.sort.select(event.sort)) }
            }

            is DownloadsEvent.SetQuery -> {
                _uiState.update { it.copy(query = event.query) }
            }
        }
    }

    private fun DownloadsState.withData(data: DownloadsDataState): DownloadsState = copy(
        isLoading = data.isLoading,
        needsConfiguration = data.needsConfiguration,
        torrents = data.torrents
            ?.filterTorrents(selectedFilter, query)
            ?.sortTorrents(sort),
        hasTorrents = !data.torrents.isNullOrEmpty(),
    )

    private fun updateTorrent(
        torrentId: String,
        errorPrefix: String,
        action: suspend () -> ApiResult<Boolean>,
    ) {
        if (torrentId in _uiState.value.updatingTorrentIds) return
        viewModelScope.launch {
            _uiState.update { it.copy(updatingTorrentIds = it.updatingTorrentIds + torrentId) }
            try {
                val result = action()
                if (result is ApiResult.Error) {
                    _notificationFlow.emitError("$errorPrefix: ${result.message}")
                }
            } finally {
                _uiState.update { it.copy(updatingTorrentIds = it.updatingTorrentIds - torrentId) }
            }
        }
    }

    private companion object {
        private val REFRESH_INTERVAL = 2.seconds
        private val FULL_REFRESH_INTERVAL = 60.seconds
    }

    private fun List<Torrent>.filterTorrents(
        filter: DownloadsFilter,
        query: String,
    ): List<Torrent> {
        val trimmedQuery = query.trim()
        if (filter == DownloadsFilter.All && trimmedQuery.isEmpty()) return this

        return filter { torrent ->
            val matchesFilter = when (filter) {
                DownloadsFilter.All -> true
                DownloadsFilter.Active -> (torrent.rateDownload ?: 0) > 0 || (torrent.rateUpload ?: 0) > 0
                DownloadsFilter.Downloading -> (torrent.percentDone ?: 0f) < 1f
                DownloadsFilter.Seeding -> torrent.status == TorrentStatus.SEEDING
                DownloadsFilter.Stopped -> torrent.status == TorrentStatus.STOPPED
            }
            val matchesQuery = trimmedQuery.isEmpty() ||
                (torrent.name?.contains(trimmedQuery, ignoreCase = true) == true)

            matchesFilter && matchesQuery
        }
    }
}
