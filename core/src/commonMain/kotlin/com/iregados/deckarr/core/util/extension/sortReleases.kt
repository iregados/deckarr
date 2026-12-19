package com.iregados.deckarr.core.util.extension

import com.iregados.deckarr.core.util.dto.ReleaseItem
import com.iregados.deckarr.core.util.dto.ReleaseSortOption
import com.iregados.deckarr.core.util.dto.SortSelection

fun List<ReleaseItem>.sortReleases(
    sort: SortSelection<ReleaseSortOption>,
): List<ReleaseItem> {
    val primary: Comparator<ReleaseItem> = when (sort.option) {
        ReleaseSortOption.APPROVED -> compareBy { it.approved }
        ReleaseSortOption.QUALITY -> compareBy<ReleaseItem> { it.qualityWeight }
            .thenBy { it.resolution }

        ReleaseSortOption.SEEDERS -> compareBy { it.seeders }
        ReleaseSortOption.SIZE -> compareBy { it.size }
        ReleaseSortOption.AGE -> compareBy { it.ageMinutes }
        ReleaseSortOption.INDEXER -> compareBy { it.indexer.lowercase() }
    }
    val ordered = if (sort.ascending) primary else primary.reversed()
    val comparator = if (sort.option == ReleaseSortOption.APPROVED) {
        ordered
            .thenByDescending { it.qualityWeight }
            .thenByDescending { it.seeders }
            .thenByDescending { it.size }
    } else {
        ordered
            .thenByDescending { it.approved }
            .thenByDescending { it.seeders }
            .thenByDescending { it.size }
    }
        .thenBy { it.indexer.lowercase() }
        .thenBy { it.title.lowercase() }
        .thenBy { it.key }

    return sortedWith(comparator)
}
