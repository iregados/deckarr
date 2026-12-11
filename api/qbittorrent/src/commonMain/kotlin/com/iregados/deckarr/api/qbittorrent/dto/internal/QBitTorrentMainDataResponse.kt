package com.iregados.deckarr.api.qbittorrent.dto.internal

import com.iregados.deckarr.api.qbittorrent.dto.QBitTorrentTorrent
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class QBitTorrentMainDataResponse(
    val rid: Long,
    val torrents: Map<String, QBitTorrentTorrent> = emptyMap(),
    @SerialName("torrents_removed") val torrentsRemoved: List<String> = emptyList()
)

