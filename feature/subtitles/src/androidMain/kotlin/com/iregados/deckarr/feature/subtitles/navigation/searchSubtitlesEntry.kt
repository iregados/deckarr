package com.iregados.deckarr.feature.subtitles.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.iregados.deckarr.feature.subtitles.SearchSubtitlesScreen
import com.iregados.deckarr.feature.subtitles.navigation.keys.SearchSubtitlesKey

fun EntryProviderScope<NavKey>.searchSubtitlesEntry(
    popMainBackStack: () -> Unit,
) {
    entry<SearchSubtitlesKey> { key ->
        SearchSubtitlesScreen(
            params = key.params,
            popMainBackStack = popMainBackStack,
        )
    }
}
