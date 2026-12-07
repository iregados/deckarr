package com.iregados.deckarr.api.transmission.dto

import com.iregados.deckarr.api.common.dto.TorrentStatus

internal fun Int.toTorrentStatus(): TorrentStatus = when (this) {
    0 -> TorrentStatus.STOPPED
    1 -> TorrentStatus.QUEUED_TO_VERIFY_LOCAL_DATA
    2 -> TorrentStatus.VERIFYING_LOCAL_DATA
    3 -> TorrentStatus.QUEUED_TO_DOWNLOAD
    4 -> TorrentStatus.DOWNLOADING
    5 -> TorrentStatus.QUEUED_TO_SEED
    6 -> TorrentStatus.SEEDING
    else -> TorrentStatus.UNKNOWN
}
