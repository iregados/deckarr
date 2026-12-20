package com.iregados.deckarr.feature.subtitles

import com.iregados.deckarr.core.util.dto.SortSelection

data class SearchSubtitlesState(
    val isLoading: Boolean = true,
    val subtitles: List<SubtitleItem>? = null,
    val downloadStates: Map<String, SubtitleDownloadState> = emptyMap(),
    val sort: SortSelection<SubtitleSortOption> = SortSelection(SubtitleSortOption.SCORE),
)
