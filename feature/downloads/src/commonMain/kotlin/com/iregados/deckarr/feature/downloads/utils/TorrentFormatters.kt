package com.iregados.deckarr.feature.downloads.utils

import com.iregados.deckarr.api.common.dto.TorrentStatus
import com.iregados.deckarr.api.common.dto.TorrentTracker
import com.iregados.deckarr.api.common.dto.TrackerStatus

fun Int?.toEtaString(): String {
    val eta = this ?: return "Unknown"
    if (eta < 0) return "\u221E"
    val months = eta / (30 * 24 * 3600)
    val days = (eta % (30 * 24 * 3600)) / (24 * 3600)
    val hours = (eta % (24 * 3600)) / 3600
    val minutes = (eta % 3600) / 60
    val seconds = eta % 60

    return buildString {
        if (months > 0) append("$months mo ")
        if (days > 0) append("$days d ")
        if (hours > 0) append("$hours h ")
        if (minutes > 0) append("$minutes m ")
        if (seconds > 0 || isEmpty()) append("$seconds s")
    }.trim()
}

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

fun TrackerStatus.toFormatedTrackerStatus(): String = when (this) {
    TrackerStatus.WORKING -> "Working"
    TrackerStatus.NOT_WORKING -> "Not working"
    TrackerStatus.UNKNOWN -> "Unknown"
}

fun List<TorrentTracker>?.mainTracker(): TorrentTracker? =
    this?.minWithOrNull(
        compareBy<TorrentTracker>(
            { it.status != TrackerStatus.WORKING },
            { it.isBackup == true },
            { it.tier ?: Int.MAX_VALUE },
        )
    )
