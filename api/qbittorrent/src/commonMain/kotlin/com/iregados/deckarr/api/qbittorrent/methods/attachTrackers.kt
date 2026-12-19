package com.iregados.deckarr.api.qbittorrent.methods

import com.iregados.deckarr.api.common.ApiResult
import com.iregados.deckarr.api.common.dto.TorrentImpl
import com.iregados.deckarr.api.qbittorrent.QBitTorrentApi
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit

private const val TRACKER_REQUEST_CONCURRENCY = 4

internal suspend fun QBitTorrentApi.attachTrackers(
    torrents: List<TorrentImpl>
): List<TorrentImpl> = coroutineScope {
    val semaphore = Semaphore(TRACKER_REQUEST_CONCURRENCY)
    torrents.map { torrent ->
        async {
            semaphore.withPermit {
                when (val response = internalGetTorrentTrackers(torrent.id)) {
                    is ApiResult.Success -> torrent.copy(trackers = response.data)
                    is ApiResult.Error -> {
                        logWarning("Failed to load trackers for ${torrent.id}: ${response.message}")
                        torrent
                    }
                }
            }
        }
    }.awaitAll()
}
