package com.iregados.deckarr.api.qbittorrent.dto

import com.iregados.deckarr.api.common.dto.TorrentImpl
import com.iregados.deckarr.api.common.dto.TorrentStatus
import com.iregados.deckarr.api.common.util.normalizeEta
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class QBitTorrentTorrent(
    @SerialName("hash") val id: String = "",
    val name: String?,
    @SerialName("added_on") val addedDate: Long?,
    val state: String?,
    @SerialName("size") val totalSize: Long?,
    @SerialName("progress") val percentDone: Float?,
    @SerialName("dlspeed") val rateDownload: Int?,
    @SerialName("upspeed") val rateUpload: Int?,
    @SerialName("uploaded") val uploadedEver: Long?,
    @SerialName("downloaded") val downloadedEver: Long?,
    val eta: Int? = null,
)

internal fun QBitTorrentTorrent.toTorrent() = TorrentImpl(
    id = id,
    name = name,
    addedDate = addedDate,
    status = mapQBitTorrentStatus(state),
    totalSize = totalSize,
    percentDone = percentDone,
    rateDownload = rateDownload,
    rateUpload = rateUpload,
    uploadedEver = uploadedEver,
    downloadedEver = downloadedEver,
    eta = eta.normalizeEta(),
    isFinished = percentDone == 1f,
    isStalled = when (state) {
        "stalledDL", "stalledUP" -> true
        else -> false
    }
)

internal fun mapQBitTorrentStatus(
    status: String?,
): TorrentStatus {
    return when (status) {
        // The engine did not report a state, so nothing better than "unknown" can be claimed
        null -> TorrentStatus.UNKNOWN

        // Stopped / Paused
        "stoppedUP", "stoppedDL", "pausedUP", "pausedDL", "error", "missingFiles" -> TorrentStatus.STOPPED

        // Verifying Data
        "checkingUP", "checkingDL", "checkingResumeData" -> TorrentStatus.VERIFYING_LOCAL_DATA

        // Queued to Download
        "queuedDL" -> TorrentStatus.QUEUED_TO_DOWNLOAD

        // Downloading
        "downloading", "stalledDL", "forcedDL", "metaDL", "allocating", "moving" -> TorrentStatus.DOWNLOADING

        // Queued to Seed
        "queuedUP" -> TorrentStatus.QUEUED_TO_SEED

        // Seeding
        "uploading", "stalledUP", "forcedUP" -> TorrentStatus.SEEDING

        // Unknown states stay unknown instead of silently reporting a wrong status
        else -> TorrentStatus.UNKNOWN
    }
}
