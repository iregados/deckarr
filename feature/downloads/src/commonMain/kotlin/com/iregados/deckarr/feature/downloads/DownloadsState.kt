package com.iregados.deckarr.feature.downloads

import com.iregados.deckarr.api.common.interfaces.Torrent

data class DownloadsState(
    val isLoading: Boolean = true,
    val updatingTorrentIds: Set<String> = emptySet(),
    val needsConfiguration: Boolean = false,
    val torrents: List<Torrent>? = null,
    val hasTorrents: Boolean = false,
    val selectedFilter: DownloadsFilter = DownloadsFilter.All,
    val query: String = "",
)
