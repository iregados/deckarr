package com.iregados.deckarr.feature.downloads

sealed class DownloadsEvent {
    data class SetStopTorrent(
        val torrentId: String,
    ) : DownloadsEvent()

    data class SetResumeTorrent(
        val torrentId: String,
    ) : DownloadsEvent()

    data class SetRemoveTorrent(
        val torrentId: String,
        val deleteFiles: Boolean,
    ) : DownloadsEvent()

    data class SetSelectedFilter(
        val filter: DownloadsFilter,
    ) : DownloadsEvent()

    data class SetSort(
        val sort: DownloadsSort,
    ) : DownloadsEvent()

    data class SetQuery(
        val query: String,
    ) : DownloadsEvent()
}
