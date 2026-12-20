package com.iregados.deckarr.feature.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberDecoratedNavEntries
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.savedstate.serialization.SavedStateConfiguration
import com.iregados.deckarr.feature.downloads.navigation.keys.DownloadsKey
import com.iregados.deckarr.feature.image_viewer.navigation.keys.ImageViewerKey
import com.iregados.deckarr.feature.library.navigation.keys.LibraryKey
import com.iregados.deckarr.feature.movies.movie_detail.navigation.keys.MovieDetailKey
import com.iregados.deckarr.feature.movies.movies.navigation.keys.MoviesKey
import com.iregados.deckarr.feature.movies.movies_list.navigation.keys.MoviesListKey
import com.iregados.deckarr.feature.movies.search_movie_release.navigation.keys.SearchMovieReleaseKey
import com.iregados.deckarr.feature.person.navigation.keys.PersonDetailKey
import com.iregados.deckarr.feature.person.navigation.keys.PersonListKey
import com.iregados.deckarr.feature.search.navigation.keys.SearchKey
import com.iregados.deckarr.feature.series.search_series_release.navigation.keys.SearchSeriesReleaseKey
import com.iregados.deckarr.feature.series.series.navigation.keys.SeriesKey
import com.iregados.deckarr.feature.series.series_detail.navigation.keys.SeriesDetailKey
import com.iregados.deckarr.feature.series.series_list.navigation.keys.SeriesListKey
import com.iregados.deckarr.feature.settings.navigation.keys.SettingsKey
import com.iregados.deckarr.feature.subtitles.navigation.keys.SearchSubtitlesKey
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic

private val navSavedStateConfig = SavedStateConfiguration {
    serializersModule = SerializersModule {
        polymorphic(NavKey::class) {
            subclass(ImageViewerKey::class, ImageViewerKey.serializer())
            subclass(LibraryKey::class, LibraryKey.serializer())
            subclass(MoviesKey::class, MoviesKey.serializer())
            subclass(MovieDetailKey::class, MovieDetailKey.serializer())
            subclass(MoviesListKey::class, MoviesListKey.serializer())
            subclass(SearchMovieReleaseKey::class, SearchMovieReleaseKey.serializer())
            subclass(SeriesKey::class, SeriesKey.serializer())
            subclass(SeriesDetailKey::class, SeriesDetailKey.serializer())
            subclass(SeriesListKey::class, SeriesListKey.serializer())
            subclass(SearchSeriesReleaseKey::class, SearchSeriesReleaseKey.serializer())
            subclass(PersonDetailKey::class, PersonDetailKey.serializer())
            subclass(PersonListKey::class, PersonListKey.serializer())
            subclass(DownloadsKey::class, DownloadsKey.serializer())
            subclass(SearchKey::class, SearchKey.serializer())
            subclass(SettingsKey::class, SettingsKey.serializer())
            subclass(SearchSubtitlesKey::class, SearchSubtitlesKey.serializer())
        }
    }
}

@Composable
fun rememberNavigationState(
    startTab: BottomNavTab = BottomNavTab.MOVIES,
): NavigationState {
    val activeTabState = rememberSaveable(
        stateSaver = Saver(
            save = { it.name },
            restore = { name -> BottomNavTab.entries.find { it.name == name } ?: startTab }
        )
    ) {
        mutableStateOf(startTab)
    }

    val backStacks = BottomNavTab.entries.associateWith { tab ->
        key(tab) {
            rememberNavBackStack(navSavedStateConfig, tab.key)
        }
    }

    return remember(startTab, activeTabState, backStacks) {
        NavigationState(
            startTab = startTab,
            activeTabState = activeTabState,
            backStacks = backStacks,
        )
    }
}

@Stable
class NavigationState(
    val startTab: BottomNavTab,
    activeTabState: MutableState<BottomNavTab>,
    val backStacks: Map<BottomNavTab, NavBackStack<NavKey>>,
) {
    var activeTab: BottomNavTab by activeTabState

    val stacksInUse: List<BottomNavTab>
        get() = if (activeTab == startTab) {
            listOf(startTab)
        } else {
            listOf(startTab, activeTab)
        }

}

@Composable
fun NavigationState.toEntries(
    entryProvider: (NavKey) -> NavEntry<NavKey>,
): List<NavEntry<NavKey>> {
    val decoratedEntries = backStacks.mapValues { (tab, stack) ->
        key(tab) {
            val decorators = listOf(
                rememberSaveableStateHolderNavEntryDecorator<NavKey>(),
                rememberViewModelStoreNavEntryDecorator<NavKey>(),
            )

            rememberDecoratedNavEntries(
                backStack = stack,
                entryDecorators = decorators,
                entryProvider = entryProvider,
            )
        }
    }

    return stacksInUse.flatMap { decoratedEntries.getValue(it) }
}