package com.iregados.deckarr.api.qbittorrent.methods

import com.iregados.deckarr.api.common.ApiResult
import com.iregados.deckarr.api.common.interfaces.Torrent
import com.iregados.deckarr.api.qbittorrent.QBitTorrentApi
import com.iregados.deckarr.api.qbittorrent.dto.QBitTorrentTorrent
import com.iregados.deckarr.api.qbittorrent.dto.toTorrent

internal suspend fun QBitTorrentApi.internalGetTorrentsByIds(
    ids: List<String>
): ApiResult<List<Torrent>> {
    val hashes = ids.joinToString(separator = "|")
    return when (
        val response = apiGet<List<QBitTorrentTorrent>>(
            "/api/v2/torrents/info",
            mapOf("hashes" to hashes)
        )
    ) {
        is ApiResult.Success -> ApiResult.Success(
            attachTrackers(response.data.map { it.toTorrent() })
        )

        is ApiResult.Error -> response
    }
}
