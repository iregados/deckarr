package com.iregados.deckarr.feature.subtitles

sealed class SearchSubtitlesEvent {
    data class DownloadSubtitle(val subtitleKey: String) : SearchSubtitlesEvent()

    data class SelectSort(val option: SubtitleSortOption) : SearchSubtitlesEvent()

    data object Retry : SearchSubtitlesEvent()
}
