package com.iregados.deckarr.api.qbittorrent.dto

import com.iregados.deckarr.api.common.dto.TorrentTracker
import com.iregados.deckarr.api.common.dto.TrackerStatus
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class QBitTorrentTracker(
    val url: String? = null,
    val status: Int? = null,
    val tier: Int? = null,
    @SerialName("num_seeds") val seeders: Int? = null,
    @SerialName("num_leeches") val leechers: Int? = null,
    val msg: String? = null,
)

internal fun QBitTorrentTracker.toTorrentTracker(): TorrentTracker? {
    val announce = url?.takeIf { it.isNotBlank() } ?: return null
    // qBittorrent exposes DHT/PeX/LSD as pseudo trackers with a "** [NAME] **" url
    if (announce.startsWith("**")) return null

    return TorrentTracker(
        announce = announce,
        host = announce.toTrackerHost(),
        tier = tier?.takeIf { it >= 0 },
        isBackup = null,
        status = when (status) {
            2 -> TrackerStatus.WORKING
            1 -> TrackerStatus.NOT_WORKING
            else -> TrackerStatus.UNKNOWN
        },
        seeders = seeders?.takeIf { it >= 0 },
        leechers = leechers?.takeIf { it >= 0 },
        lastAnnounceResult = msg?.takeIf { it.isNotBlank() },
    )
}

private fun String.toTrackerHost(): String? =
    substringAfter("://", this)
        .substringBefore('/')
        .substringBefore('?')
        .substringAfter('@')
        .takeIf { it.isNotBlank() }
