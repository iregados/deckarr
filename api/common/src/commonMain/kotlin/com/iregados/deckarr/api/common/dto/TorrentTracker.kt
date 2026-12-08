package com.iregados.deckarr.api.common.dto

import kotlinx.serialization.Serializable

@Serializable
data class TorrentTracker(
    val announce: String?,
    val host: String?,
    val tier: Int?,
    val isBackup: Boolean?,
    val status: TrackerStatus,
    val seeders: Int?,
    val leechers: Int?,
    val lastAnnounceResult: String?,
)
