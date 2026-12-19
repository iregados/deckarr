package com.iregados.deckarr.feature.downloads

import com.iregados.deckarr.api.common.dto.TorrentStatus
import com.iregados.deckarr.api.common.dto.TorrentTracker
import com.iregados.deckarr.api.common.interfaces.Torrent
import com.iregados.deckarr.core.util.dto.SortSelection
import kotlin.test.Test
import kotlin.test.assertEquals

class DownloadsSortTest {
    @Test
    fun sortTorrentsHandlesAddedNameProgressSizeSpeedAndEta() {
        val fastActive = torrent(
            id = "1",
            name = "ubuntu.iso",
            addedDate = 200,
            totalSize = 2_000,
            percentDone = 0.5f,
            rateDownload = 500,
            rateUpload = 100,
            eta = 300,
        )
        val slowActive = torrent(
            id = "2",
            name = "arch.iso",
            addedDate = 300,
            totalSize = 5_000,
            percentDone = 0.25f,
            rateDownload = 100,
            rateUpload = 50,
            eta = 120,
        )
        val finished = torrent(
            id = "3",
            name = "debian.iso",
            addedDate = 100,
            totalSize = 1_000,
            percentDone = 1.0f,
            isFinished = true,
            rateDownload = 0,
            rateUpload = 200,
            eta = 0,
        )
        val stalled = torrent(
            id = "4",
            name = null,
            addedDate = null,
            totalSize = 3_000,
            percentDone = 0.1f,
            rateDownload = 0,
            rateUpload = 0,
            eta = 9_000_000,
        )
        val list = listOf(fastActive, slowActive, finished, stalled)

        assertEquals(
            listOf("2", "1", "3", "4"),
            list.sortTorrents(SortSelection(DownloadsSort.Added)).map { it.id },
        )
        assertEquals(
            listOf("2", "3", "1", "4"),
            list.sortTorrents(SortSelection(DownloadsSort.Name)).map { it.id },
        )
        assertEquals(
            listOf("3", "1", "2", "4"),
            list.sortTorrents(SortSelection(DownloadsSort.Progress)).map { it.id },
        )
        assertEquals(
            listOf("2", "4", "1", "3"),
            list.sortTorrents(SortSelection(DownloadsSort.Size)).map { it.id },
        )
        assertEquals(
            listOf("1", "3", "2", "4"),
            list.sortTorrents(SortSelection(DownloadsSort.Speed)).map { it.id },
        )
        assertEquals(
            listOf("2", "1", "3", "4"),
            list.sortTorrents(SortSelection(DownloadsSort.Eta, ascending = true)).map { it.id },
        )
        assertEquals(
            listOf("1", "2", "3", "4"),
            list.sortTorrents(SortSelection(DownloadsSort.Eta, ascending = false)).map { it.id },
        )
    }

    private fun torrent(
        id: String,
        name: String?,
        addedDate: Long?,
        totalSize: Long?,
        percentDone: Float?,
        isFinished: Boolean = false,
        rateDownload: Int = 0,
        rateUpload: Int = 0,
        eta: Int? = null,
    ): Torrent = FakeTorrent(
        id = id,
        name = name,
        addedDate = addedDate,
        status = TorrentStatus.DOWNLOADING,
        totalSize = totalSize,
        percentDone = percentDone,
        isFinished = isFinished,
        isStalled = false,
        rateDownload = rateDownload,
        rateUpload = rateUpload,
        uploadedEver = 0L,
        downloadedEver = 0L,
        eta = eta,
        trackers = null,
    )

    private data class FakeTorrent(
        override val id: String,
        override val name: String?,
        override val addedDate: Long?,
        override val status: TorrentStatus?,
        override val totalSize: Long?,
        override val percentDone: Float?,
        override val isFinished: Boolean?,
        override val isStalled: Boolean?,
        override val rateDownload: Int?,
        override val rateUpload: Int?,
        override val uploadedEver: Long?,
        override val downloadedEver: Long?,
        override val eta: Int?,
        override val trackers: List<TorrentTracker>?,
    ) : Torrent
}
