package com.iregados.deckarr.feature.downloads.utils

import com.iregados.deckarr.api.common.dto.TorrentStatus
import com.iregados.deckarr.api.common.interfaces.Torrent
import com.iregados.deckarr.feature.downloads.DownloadsFilter

fun List<Torrent>.filterTorrents(
    filter: DownloadsFilter,
    query: String,
): List<Torrent> {
    val trimmedQuery = query.trim()
    if (filter == DownloadsFilter.All && trimmedQuery.isEmpty()) return this

    return filter { torrent ->
        val matchesFilter = when (filter) {
            DownloadsFilter.All -> true
            DownloadsFilter.Active -> (torrent.rateDownload ?: 0) > 0 || (torrent.rateUpload ?: 0) > 0
            DownloadsFilter.Downloading -> (torrent.percentDone ?: 0f) < 1f
            DownloadsFilter.Seeding -> torrent.status == TorrentStatus.SEEDING
            DownloadsFilter.Stopped -> torrent.status == TorrentStatus.STOPPED
        }
        val matchesQuery = trimmedQuery.isEmpty() ||
            (torrent.name?.contains(trimmedQuery, ignoreCase = true) == true)

        matchesFilter && matchesQuery
    }
}
