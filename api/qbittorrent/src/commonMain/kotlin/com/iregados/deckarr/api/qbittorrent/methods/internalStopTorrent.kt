package com.iregados.deckarr.api.qbittorrent.methods

import com.iregados.deckarr.api.common.ApiError
import com.iregados.deckarr.api.common.ApiResult
import com.iregados.deckarr.api.common.dto.TorrentStatus
import com.iregados.deckarr.api.common.interfaces.Torrent
import com.iregados.deckarr.api.common.util.confirmTorrentState
import com.iregados.deckarr.api.qbittorrent.QBitTorrentApi

suspend fun QBitTorrentApi.internalStopTorrent(
    ids: List<String>
): ApiResult<List<Torrent>> {
    if (ids.isEmpty()) return ApiResult.Success(emptyList())

    val hashes = ids.joinToString(separator = "|")
    val body = mapOf("hashes" to hashes)
    val response = apiPost<Map<String, String>, String>("/api/v2/torrents/stop", body)

    // qBittorrent 4.x has no torrents/stop, only torrents/pause
    val finalResponse =
        if (response is ApiResult.Error && (response.error as? ApiError.Server)?.code == 404) {
            apiPost<Map<String, String>, String>("/api/v2/torrents/pause", body)
        } else {
            response
        }

    return when (finalResponse) {
        is ApiResult.Error -> finalResponse
        is ApiResult.Success -> confirmTorrentState(
            fetchTorrents = { internalGetTorrentsByIds(ids) }
        ) { torrents ->
            ids.all { id -> torrents.find { it.id == id }?.status == TorrentStatus.STOPPED }
        }
    }
}
