package com.iregados.deckarr.api.qbittorrent.methods

import com.iregados.deckarr.api.common.ApiResult
import com.iregados.deckarr.api.common.interfaces.Torrent
import com.iregados.deckarr.api.qbittorrent.QBitTorrentApi
import com.iregados.deckarr.api.qbittorrent.dto.internal.QBitTorrentMainDataResponse
import com.iregados.deckarr.api.qbittorrent.dto.toTorrent

suspend fun QBitTorrentApi.internalGetTorrentList(): ApiResult<List<Torrent>> {
    val response = apiGet<
            QBitTorrentMainDataResponse
            >("/api/v2/sync/maindata?rid=0")

    return when (response) {
        is ApiResult.Success -> {
            this.rid = response.data.rid
            ApiResult.Success(
                attachTrackers(
                    response.data.torrents.entries.map { (hash, qBitTorrentTorrent) ->
                        qBitTorrentTorrent.toTorrent().copy(id = hash)
                    }
                )
            )
        }

        is ApiResult.Error -> ApiResult.Error(response.message)
    }
}
