package com.iregados.deckarr.feature.search.navigation.keys

import androidx.navigation3.runtime.NavKey
import com.iregados.deckarr.feature.search.SearchType
import kotlinx.serialization.Serializable

@Serializable
data class SearchKey(
    val initialSearchType: SearchType = SearchType.Movies,
) : NavKey