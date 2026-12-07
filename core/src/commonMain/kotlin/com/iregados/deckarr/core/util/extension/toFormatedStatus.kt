package com.iregados.deckarr.core.util.extension

import com.iregados.deckarr.api.common.dto.TorrentStatus

fun TorrentStatus?.toFormatedStatus(): String = when (this) {
    TorrentStatus.STOPPED -> "Stopped"
    TorrentStatus.DOWNLOADING -> "Downloading"
    TorrentStatus.SEEDING -> "Seeding"
    TorrentStatus.QUEUED_TO_DOWNLOAD -> "Queued to download"
    TorrentStatus.QUEUED_TO_SEED -> "Queued to seed"
    TorrentStatus.QUEUED_TO_VERIFY_LOCAL_DATA -> "Queued to verify local data"
    TorrentStatus.VERIFYING_LOCAL_DATA -> "Verifying local data"
    TorrentStatus.UNKNOWN,
    null -> "Unknown"
}
