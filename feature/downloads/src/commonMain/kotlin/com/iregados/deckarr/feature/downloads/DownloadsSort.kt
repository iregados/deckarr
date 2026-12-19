package com.iregados.deckarr.feature.downloads

import com.iregados.deckarr.api.common.interfaces.Torrent
import com.iregados.deckarr.core.util.dto.SortOption
import com.iregados.deckarr.core.util.dto.SortSelection
import com.iregados.deckarr.core.util.extension.compareByNullable

enum class DownloadsSort(
    override val label: String,
    override val defaultAscending: Boolean,
) : SortOption {
    Added("Added", defaultAscending = false),
    Name("Name", defaultAscending = true),
    Progress("Progress", defaultAscending = false),
    Size("Size", defaultAscending = false),
    Speed("Speed", defaultAscending = false),
    Eta("ETA", defaultAscending = true),
}

internal fun List<Torrent>.sortTorrents(sort: SortSelection<DownloadsSort>): List<Torrent> {
    val primary = when (sort.option) {
        DownloadsSort.Added -> compareByNullable<Torrent, Long>(sort.ascending) {
            it.addedDate
        }

        DownloadsSort.Name -> compareByNullable<Torrent, String>(sort.ascending) {
            it.name?.lowercase()?.takeIf(String::isNotBlank)
        }

        DownloadsSort.Progress -> compareByNullable<Torrent, Float>(sort.ascending) {
            it.percentDone
        }

        DownloadsSort.Size -> compareByNullable<Torrent, Long>(sort.ascending) {
            it.totalSize
        }

        DownloadsSort.Speed -> {
            val speedComparator = compareBy<Torrent> { (it.rateDownload ?: 0) + (it.rateUpload ?: 0) }
                .thenBy { it.rateDownload ?: 0 }
            if (sort.ascending) speedComparator else speedComparator.reversed()
        }

        DownloadsSort.Eta -> compareByNullable<Torrent, Int>(sort.ascending) {
            it.sortableEta()
        }
    }

    return sortedWith(
        primary
            .thenBy { it.name?.lowercase().orEmpty() }
            .thenBy { it.id }
    )
}

private fun Torrent.sortableEta(): Int? {
    val currentEta = eta ?: return null
    if (currentEta < 0 || currentEta >= MAX_DISPLAYED_ETA_SECONDS) return null
    if (percentDone == 1f || isFinished == true) return null
    return currentEta
}

private const val MAX_DISPLAYED_ETA_SECONDS = 8_640_000
