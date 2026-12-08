package com.iregados.deckarr.feature.navigation

import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.outlined.Download_2
import com.composables.icons.materialsymbols.outlined.Home
import com.composables.icons.materialsymbols.outlined.Movie
import com.composables.icons.materialsymbols.outlinedfilled.Download_2
import com.composables.icons.materialsymbols.outlinedfilled.Home
import com.composables.icons.materialsymbols.outlinedfilled.Movie

import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation3.runtime.NavKey
import com.composables.icons.materialsymbols.outlined.Tv
import com.composables.icons.materialsymbols.outlinedfilled.Tv
import com.iregados.deckarr.feature.downloads.navigation.keys.DownloadsKey
import com.iregados.deckarr.feature.home.navigation.keys.HomeKey
import com.iregados.deckarr.feature.movies.movies.navigation.keys.MoviesKey
import com.iregados.deckarr.feature.series.series.navigation.keys.SeriesKey

enum class BottomNavTab(
    val key: NavKey,
    val label: String,
    val icon: ImageVector,
    val selectedIcon: ImageVector,
) {
    HOME(HomeKey, "Home", MaterialSymbols.Outlined.Home, MaterialSymbols.OutlinedFilled.Home),
    MOVIES(MoviesKey, "Movies", MaterialSymbols.Outlined.Movie, MaterialSymbols.OutlinedFilled.Movie),
    SERIES(
        SeriesKey,
        "Series",
        MaterialSymbols.Outlined.Tv,
        MaterialSymbols.OutlinedFilled.Tv
    ),
    DOWNLOADS(
        DownloadsKey,
        "Downloads",
        MaterialSymbols.Outlined.Download_2,
        MaterialSymbols.OutlinedFilled.Download_2
    );

    companion object {
        fun fromKey(key: NavKey?): BottomNavTab? = entries.find { it.key == key }
    }
}