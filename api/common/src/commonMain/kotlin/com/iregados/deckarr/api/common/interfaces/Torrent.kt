package com.iregados.deckarr.api.common.interfaces

import com.iregados.deckarr.api.common.dto.TorrentStatus
import com.iregados.deckarr.api.common.dto.TorrentTracker

interface Torrent {
    val id: String
    val name: String?
    val addedDate: Long?
    val status: TorrentStatus?
    val totalSize: Long?
    val percentDone: Float?
    val isFinished: Boolean?
    val isStalled: Boolean?
    val rateDownload: Int?
    val rateUpload: Int?
    val uploadedEver: Long?
    val downloadedEver: Long?
    val eta: Int?
    val trackers: List<TorrentTracker>?
}