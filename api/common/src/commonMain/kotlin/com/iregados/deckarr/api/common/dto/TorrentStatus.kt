package com.iregados.deckarr.api.common.dto

import kotlinx.serialization.Serializable

@Serializable
enum class TorrentStatus {
    STOPPED,
    QUEUED_TO_VERIFY_LOCAL_DATA,
    VERIFYING_LOCAL_DATA,
    QUEUED_TO_DOWNLOAD,
    DOWNLOADING,
    QUEUED_TO_SEED,
    SEEDING,
    UNKNOWN
}
