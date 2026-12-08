package com.iregados.deckarr.api.transmission.methods

import com.iregados.deckarr.api.common.ApiError
import com.iregados.deckarr.api.common.ApiResult
import com.iregados.deckarr.api.common.dto.TorrentStatus
import com.iregados.deckarr.api.common.interfaces.Torrent
import com.iregados.deckarr.api.common.util.confirmTorrentState
import com.iregados.deckarr.api.transmission.TransmissionApi
import com.iregados.deckarr.api.transmission.dto.internal.TorrentStopRequest
import kotlinx.serialization.json.JsonObject

suspend fun TransmissionApi.internalStopTorrent(ids: List<String>): ApiResult<List<Torrent>> {
    if (ids.isEmpty()) return ApiResult.Success(emptyList())

    val intIds = ids.mapNotNull { it.toIntOrNull() }
    if (intIds.size != ids.size) return ApiResult.Error(ApiError.NotFound())
    val request = TorrentStopRequest(
        arguments = TorrentStopRequest.Arguments(intIds)
    )
    return when (val response = rpcCall<TorrentStopRequest, JsonObject>(request)) {
        is ApiResult.Error -> response
        is ApiResult.Success -> confirmTorrentState(
            fetchTorrents = { internalGetTorrentsByIds(intIds) }
        ) { torrents ->
            ids.all { id -> torrents.find { it.id == id }?.status == TorrentStatus.STOPPED }
        }
    }
}
