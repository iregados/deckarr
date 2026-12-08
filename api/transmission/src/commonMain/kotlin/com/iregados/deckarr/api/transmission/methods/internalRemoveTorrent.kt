package com.iregados.deckarr.api.transmission.methods

import com.iregados.deckarr.api.common.ApiError
import com.iregados.deckarr.api.common.ApiResult
import com.iregados.deckarr.api.common.util.confirmTorrentState
import com.iregados.deckarr.api.common.util.map
import com.iregados.deckarr.api.transmission.TransmissionApi
import com.iregados.deckarr.api.transmission.dto.internal.TorrentRemoveRequest
import kotlinx.serialization.json.JsonObject

suspend fun TransmissionApi.internalRemoveTorrent(
    ids: List<String>,
    deleteLocalData: Boolean
): ApiResult<Boolean> {
    if (ids.isEmpty()) return ApiResult.Success(true)

    val intIds = ids.mapNotNull { it.toIntOrNull() }
    if (intIds.size != ids.size) return ApiResult.Error(ApiError.NotFound())
    val request = TorrentRemoveRequest(
        arguments = TorrentRemoveRequest.Arguments(
            ids = intIds,
            deleteLocalData = deleteLocalData
        )
    )
    return when (val response = rpcCall<TorrentRemoveRequest, JsonObject>(request)) {
        is ApiResult.Error -> response
        is ApiResult.Success -> confirmTorrentState(
            fetchTorrents = { internalGetTorrentsByIds(intIds) }
        ) { torrents ->
            ids.none { id -> torrents.any { it.id == id } }
        }.map { true }
    }
}
