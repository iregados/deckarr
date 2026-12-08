package com.iregados.deckarr.api.qbittorrent.methods

import com.iregados.deckarr.api.common.ApiResult
import com.iregados.deckarr.api.common.dto.TorrentTracker
import com.iregados.deckarr.api.qbittorrent.QBitTorrentApi
import com.iregados.deckarr.api.qbittorrent.dto.QBitTorrentTracker
import com.iregados.deckarr.api.qbittorrent.dto.toTorrentTracker

internal suspend fun QBitTorrentApi.internalGetTorrentTrackers(
    hash: String
): ApiResult<List<TorrentTracker>> = when (
    val response = apiGet<List<QBitTorrentTracker>>(
        "/api/v2/torrents/trackers",
        mapOf("hash" to hash)
    )
) {
    is ApiResult.Success -> ApiResult.Success(
        response.data.mapNotNull { it.toTorrentTracker() }
    )

    is ApiResult.Error -> response
}
