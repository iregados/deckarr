package com.iregados.deckarr.feature.releases.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.iregados.deckarr.feature.releases.SearchReleaseScreen
import com.iregados.deckarr.feature.releases.navigation.keys.SearchReleaseKey

fun EntryProviderScope<NavKey>.searchReleaseEntry(
    popMainBackStack: () -> Unit,
) {
    entry<SearchReleaseKey> { key ->
        SearchReleaseScreen(
            params = key.params,
            popMainBackStack = popMainBackStack,
        )
    }
}
