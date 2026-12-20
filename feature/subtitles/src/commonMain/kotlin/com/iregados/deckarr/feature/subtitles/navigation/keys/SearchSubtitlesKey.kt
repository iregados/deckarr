package com.iregados.deckarr.feature.subtitles.navigation.keys

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data class SearchSubtitlesKey(
    val params: SearchSubtitlesParams,
) : NavKey
