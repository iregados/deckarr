package com.iregados.deckarr.feature.subtitles

import com.iregados.deckarr.core.util.dto.SortOption

enum class SubtitleSortOption(
    override val label: String,
    override val defaultAscending: Boolean,
) : SortOption {
    SCORE("Score", defaultAscending = false),
    LANGUAGE("Language", defaultAscending = true),
    PROVIDER("Provider", defaultAscending = true),
}
