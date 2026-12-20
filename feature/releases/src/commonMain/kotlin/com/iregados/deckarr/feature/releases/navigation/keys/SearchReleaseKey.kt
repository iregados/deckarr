package com.iregados.deckarr.feature.releases.navigation.keys

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data class SearchReleaseKey(
    val params: SearchReleaseParams,
) : NavKey
