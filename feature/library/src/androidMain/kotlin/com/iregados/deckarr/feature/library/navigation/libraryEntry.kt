package com.iregados.deckarr.feature.library.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.iregados.deckarr.api.radarr.dto.Movie
import com.iregados.deckarr.api.sonarr.dto.Series
import com.iregados.deckarr.feature.library.LibraryScreen
import com.iregados.deckarr.feature.library.navigation.keys.LibraryKey

fun EntryProviderScope<NavKey>.libraryEntry(
    popMainBackStack: () -> Unit,
    onMovieClick: (Movie) -> Unit,
    onSeriesClick: (Series) -> Unit,
) {
    entry<LibraryKey> { key ->
        LibraryScreen(
            mediaType = key.mediaType,
            popMainBackStack = popMainBackStack,
            onMovieClick = onMovieClick,
            onSeriesClick = onSeriesClick,
        )
    }
}
