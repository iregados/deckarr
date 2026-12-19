package com.iregados.deckarr.core.data.repository

import com.iregados.deckarr.api.common.ApiResult
import com.iregados.deckarr.api.common.dto.TorrentActivityResponseImpl
import com.iregados.deckarr.api.common.dto.TorrentImpl
import com.iregados.deckarr.api.common.interfaces.Torrent
import com.iregados.deckarr.api.common.interfaces.TorrentActivityResponse
import com.iregados.deckarr.api.common.interfaces.TorrentClientApi
import com.iregados.deckarr.api.common.util.map
import com.iregados.deckarr.core.data.ApiClientProvider
import com.iregados.deckarr.core.domain.DownloadsRepository
import com.iregados.deckarr.core.domain.dto.DownloadsDataState
import com.iregados.deckarr.core.domain.dto.DownloadsSettings
import com.iregados.deckarr.core.domain.util.TorrentClientOption
import com.iregados.deckarr.core.util.dto.Notification
import com.iregados.deckarr.core.util.extension.emitError
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class DownloadsRepositoryImpl(
    private val clientProvider: ApiClientProvider<DownloadsSettings, TorrentClientApi>,
    private val scope: CoroutineScope,
) : DownloadsRepository {
    private val _dataState = MutableStateFlow(DownloadsDataState())
    override val dataState = _dataState.asStateFlow()

    private val _notificationFlow = MutableSharedFlow<Notification>(
        replay = 0,
        extraBufferCapacity = 4
    )
    override val notificationFlow = _notificationFlow.asSharedFlow()

    private val _mutatingIds = MutableStateFlow<Set<String>>(emptySet())
    private val _mutationVersion = MutableStateFlow(0L)

    init {
        scope.launch {
            clientProvider.clientFlow.filterNotNull().collectLatest { api ->
                _mutatingIds.value = emptySet()
                _mutationVersion.update { it + 1 }
                if (api.config.host.isEmpty()) {
                    _dataState.update {
                        DownloadsDataState(
                            isLoading = false,
                            needsConfiguration = true,
                        )
                    }
                } else {
                    _dataState.update {
                        DownloadsDataState(
                            isLoading = true,
                            needsConfiguration = false,
                        )
                    }
                    refresh()
                }
            }
        }
    }

    override suspend fun refresh(showLoading: Boolean): ApiResult<Boolean> =
        withContext(Dispatchers.IO) {
            if (_dataState.value.needsConfiguration) {
                return@withContext ApiResult.Success(false)
            }

            if (showLoading || _dataState.value.torrents == null) {
                _dataState.update { it.copy(isLoading = true, error = null) }
            }

            val startedVersion = _mutationVersion.value
            val result = getTorrents()
            val incoming = result.getOrNull()

            if (_mutationVersion.value == startedVersion) {
                val mutating = _mutatingIds.value
                _dataState.update { state ->
                    val torrents = when {
                        incoming == null -> state.torrents
                        mutating.isEmpty() || state.torrents == null -> incoming
                        else -> {
                            val currentById = state.torrents.associateBy { it.id }
                            incoming
                                .mapNotNull { if (it.id in mutating) currentById[it.id] else it }
                                .sortedByDescending { it.addedDate }
                        }
                    }
                    state.copy(
                        isLoading = false,
                        torrents = torrents,
                        error = (result as? ApiResult.Error)?.message
                    )
                }
            } else {
                _dataState.update { it.copy(isLoading = false) }
            }

            val error = result as? ApiResult.Error
            if (error != null && _dataState.value.torrents != null) {
                _notificationFlow.emitError("Error while loading torrents: ${error.message}")
            }

            when (result) {
                is ApiResult.Success -> ApiResult.Success(true)
                is ApiResult.Error -> result
            }
        }

    override suspend fun refreshUpdate(): ApiResult<Boolean> = withContext(Dispatchers.IO) {
        if (_dataState.value.needsConfiguration || _dataState.value.torrents == null) {
            return@withContext ApiResult.Success(false)
        }

        val startedVersion = _mutationVersion.value
        val result = getTorrentsUpdate()
        val update = result.getOrNull() ?: return@withContext when (result) {
            is ApiResult.Success -> ApiResult.Success(false)
            is ApiResult.Error -> result
        }

        if (_mutationVersion.value != startedVersion) {
            return@withContext ApiResult.Success(false)
        }

        val mutating = _mutatingIds.value
        val filteredUpdate = if (mutating.isEmpty()) {
            update
        } else {
            TorrentActivityResponseImpl(
                torrents = update.torrents.filterNot { it.id in mutating },
                removed = update.removed.filterNot { it in mutating },
            )
        }

        _dataState.update { state ->
            state.copy(torrents = state.torrents?.mergeTorrents(filteredUpdate))
        }
        ApiResult.Success(true)
    }

    override suspend fun testConnection(
        selectedClient: TorrentClientOption,
        connectionAddress: String,
        username: String,
        password: String
    ): ApiResult<Boolean> = withContext(Dispatchers.IO) {
        clientProvider
            .createTransient(
                DownloadsSettings(
                    selectedClient = selectedClient,
                    connectionAddress = connectionAddress,
                    username = username,
                    password = password
                )
            )
            .use { it.ping() }
    }

    override suspend fun getTorrents(): ApiResult<List<Torrent>> = withContext(Dispatchers.IO) {
        clientProvider.withClient { api ->
            api.getTorrentList()
                .map { torrents -> torrents.sortedByDescending { it.addedDate } }
        }
    }

    override suspend fun getTorrentsUpdate() =
        clientProvider.withClient { it.getTorrentListRecentlyActive() }

    override suspend fun stopTorrent(ids: List<String>) = applyTorrentUpdate(ids) {
        clientProvider.withClient { it.stopTorrent(ids) }
    }

    override suspend fun resumeTorrent(ids: List<String>) = applyTorrentUpdate(ids) {
        clientProvider.withClient { it.resumeTorrent(ids) }
    }

    override suspend fun removeTorrent(
        ids: List<String>,
        deleteLocalData: Boolean
    ): ApiResult<Boolean> {
        _mutatingIds.update { it + ids }
        return try {
            val result = clientProvider.withClient { it.removeTorrent(ids, deleteLocalData) }
            if (result is ApiResult.Success && result.data) {
                _mutationVersion.update { it + 1 }
                _dataState.update { state ->
                    state.copy(torrents = state.torrents?.filterNot { it.id in ids })
                }
            }
            result
        } finally {
            _mutatingIds.update { it - ids.toSet() }
        }
    }

    private suspend fun applyTorrentUpdate(
        ids: List<String>,
        action: suspend () -> ApiResult<List<Torrent>>,
    ): ApiResult<Boolean> {
        _mutatingIds.update { it + ids }
        return try {
            when (val result = action()) {
                is ApiResult.Success -> {
                    _mutationVersion.update { it + 1 }
                    _dataState.update { state ->
                        state.copy(
                            torrents = state.torrents?.mergeTorrents(
                                TorrentActivityResponseImpl(
                                    torrents = result.data,
                                    removed = emptyList(),
                                )
                            )
                        )
                    }
                    ApiResult.Success(true)
                }

                is ApiResult.Error -> result
            }
        } finally {
            _mutatingIds.update { it - ids.toSet() }
        }
    }

    private fun List<Torrent>.mergeTorrents(update: TorrentActivityResponse): List<Torrent> {
        val updatesById = update.torrents.associateBy { it.id }

        val existing = map { torrent ->
            val updated = updatesById[torrent.id]
            if (updated == null) {
                torrent
            } else {
                TorrentImpl(
                    id = torrent.id,
                    name = updated.name ?: torrent.name,
                    addedDate = updated.addedDate ?: torrent.addedDate,
                    status = updated.status ?: torrent.status,
                    totalSize = updated.totalSize ?: torrent.totalSize,
                    percentDone = updated.percentDone ?: torrent.percentDone,
                    isFinished = updated.isFinished ?: torrent.isFinished,
                    isStalled = updated.isStalled ?: torrent.isStalled,
                    rateDownload = updated.rateDownload ?: torrent.rateDownload,
                    rateUpload = updated.rateUpload ?: torrent.rateUpload,
                    uploadedEver = updated.uploadedEver ?: torrent.uploadedEver,
                    downloadedEver = updated.downloadedEver ?: torrent.downloadedEver,
                    eta = updated.eta ?: torrent.eta,
                    trackers = updated.trackers ?: torrent.trackers,
                )
            }
        }

        val added = update.torrents.filter { newTorrent ->
            this.none { it.id == newTorrent.id }
        }

        return (existing + added)
            .filter { torrent -> torrent.id !in update.removed }
            .sortedByDescending { it.addedDate }
    }
}
