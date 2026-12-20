package com.iregados.deckarr.feature.subtitles

import com.iregados.deckarr.core.util.dto.SortSelection

internal fun List<SubtitleItem>.sortSubtitles(
    sort: SortSelection<SubtitleSortOption>,
): List<SubtitleItem> {
    val primary: Comparator<SubtitleItem> = when (sort.option) {
        SubtitleSortOption.SCORE -> compareBy { it.score }
        SubtitleSortOption.LANGUAGE -> compareBy { it.language.lowercase() }
        SubtitleSortOption.PROVIDER -> compareBy { it.provider.lowercase() }
    }
    val ordered = if (sort.ascending) primary else primary.reversed()
    val comparator = ordered
        .thenByDescending { it.score }
        .thenBy { it.language.lowercase() }
        .thenBy { it.provider.lowercase() }
        .thenBy { it.title.lowercase() }
        .thenBy { it.key }

    return sortedWith(comparator)
}
