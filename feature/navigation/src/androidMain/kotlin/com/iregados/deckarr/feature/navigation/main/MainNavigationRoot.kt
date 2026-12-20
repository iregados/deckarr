package com.iregados.deckarr.feature.navigation.main

import androidx.compose.animation.ExitTransition
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import com.iregados.deckarr.core.util.LocalSharedTransitionScope
import com.iregados.deckarr.feature.downloads.navigation.downloadsEntry
import com.iregados.deckarr.feature.image_viewer.navigation.imageViewerEntry
import com.iregados.deckarr.feature.image_viewer.navigation.keys.ImageViewerKey
import com.iregados.deckarr.feature.library.LibraryMediaType
import com.iregados.deckarr.feature.library.navigation.keys.LibraryKey
import com.iregados.deckarr.feature.library.navigation.libraryEntry
import com.iregados.deckarr.feature.movies.movies_list.navigation.keys.MoviesListKey
import com.iregados.deckarr.feature.movies.movies_list.navigation.keys.MoviesListSource
import com.iregados.deckarr.feature.movies.movie_detail.navigation.keys.MovieDetailKey
import com.iregados.deckarr.feature.movies.movie_detail.navigation.movieDetailEntry
import com.iregados.deckarr.feature.movies.movies.navigation.moviesEntry
import com.iregados.deckarr.feature.movies.movies_list.navigation.moviesListEntry
import com.iregados.deckarr.feature.navigation.BottomNavTab
import com.iregados.deckarr.feature.navigation.MainShellViewModel
import com.iregados.deckarr.feature.navigation.shell.rememberMainShellNavigationSceneDecoratorStrategy
import com.iregados.deckarr.feature.navigation.shell.topLevelChrome
import com.iregados.deckarr.feature.navigation.rememberNavigationState
import com.iregados.deckarr.feature.navigation.rememberNavigator
import com.iregados.deckarr.feature.navigation.toEntries
import com.iregados.deckarr.feature.person.navigation.keys.PersonDetailKey
import com.iregados.deckarr.feature.person.navigation.keys.PersonListKey
import com.iregados.deckarr.feature.person.navigation.keys.PersonListSource
import com.iregados.deckarr.feature.person.navigation.personDetailEntry
import com.iregados.deckarr.feature.person.navigation.personListEntry
import com.iregados.deckarr.feature.releases.navigation.keys.SearchReleaseKey
import com.iregados.deckarr.feature.releases.navigation.keys.SearchReleaseParams
import com.iregados.deckarr.feature.releases.navigation.searchReleaseEntry
import com.iregados.deckarr.feature.search.navigation.searchEntry
import com.iregados.deckarr.feature.series.series.navigation.seriesEntry
import com.iregados.deckarr.feature.series.series_detail.navigation.keys.SeriesDetailKey
import com.iregados.deckarr.feature.series.series_detail.navigation.seriesDetailEntry
import com.iregados.deckarr.feature.series.series_list.navigation.keys.SeriesListKey
import com.iregados.deckarr.feature.series.series_list.navigation.keys.SeriesListSource
import com.iregados.deckarr.feature.series.series_list.navigation.seriesListEntry
import com.iregados.deckarr.feature.settings.navigation.keys.SettingsKey
import com.iregados.deckarr.feature.settings.navigation.settingsEntry
import com.iregados.deckarr.feature.subtitles.navigation.keys.SearchSubtitlesKey
import com.iregados.deckarr.feature.subtitles.navigation.keys.SearchSubtitlesParams
import com.iregados.deckarr.feature.subtitles.navigation.searchSubtitlesEntry
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun MainNavigationRoot(
    shellViewModel: MainShellViewModel = koinViewModel(),
) {
    val navigationState = rememberNavigationState()
    val navigator = rememberNavigator(navigationState)

    val mainShellSceneDecorator = rememberMainShellNavigationSceneDecoratorStrategy(
        onTabSelect = { navigator.selectTab(it) },
        onNavigate = { navigator.navigate(it) },
        notificationFlow = shellViewModel.notificationFlow,
        refreshingTabs = shellViewModel.refreshingTabs,
        downloadsSpeedSummary = shellViewModel.downloadsSpeedSummary,
        onRefresh = { tab -> shellViewModel.refresh(tab) },
    )

    val entryProvider = remember(navigator) {
        entryProvider {
            moviesEntry(
                navigateMainTo = { navigator.navigate(it) },
                onAvailableMoviesClick = { navigator.navigate(LibraryKey(LibraryMediaType.Movies)) },
                onSettingsClick = { navigator.navigate(SettingsKey) },
                metadata = topLevelChrome(BottomNavTab.MOVIES),
            )
            seriesEntry(
                navigateMainTo = { navigator.navigate(it) },
                onAvailableSeriesClick = { navigator.navigate(LibraryKey(LibraryMediaType.Series)) },
                onSettingsClick = { navigator.navigate(SettingsKey) },
                metadata = topLevelChrome(BottomNavTab.SERIES),
            )
            downloadsEntry(
                onSettingsClick = { navigator.navigate(SettingsKey) },
                metadata = topLevelChrome(BottomNavTab.DOWNLOADS),
            )

            libraryEntry(
                popMainBackStack = { navigator.goBack() },
                onMovieClick = { movie -> navigator.navigate(MovieDetailKey(movie.tmdbId)) },
                onSeriesClick = { series ->
                    navigator.navigate(
                        SeriesDetailKey(
                            tvdbId = series.tvdbId,
                            tmdbId = series.tmdbId,
                            title = series.title,
                        )
                    )
                },
            )

            settingsEntry(popMainBackStack = { navigator.goBack() })

            searchEntry(
                popMainBackStack = { navigator.goBack() },
                onMovieClick = { movie -> navigator.navigate(MovieDetailKey(movie.tmdbId)) },
                onSeriesClick = { series ->
                    navigator.navigate(
                        SeriesDetailKey(
                            tvdbId = series.tvdbId,
                            tmdbId = series.tmdbId,
                            title = series.title,
                        )
                    )
                },
            )

            seriesDetailEntry(
                popMainBackStack = { navigator.goBack() },
                navigateMainTo = { navigator.navigate(it) },
                onSearchSeasonReleasesClick = { seriesId, seasonNumber ->
                    navigator.navigate(
                        SearchReleaseKey(
                            SearchReleaseParams.Season(
                                seriesId = seriesId,
                                seasonNumber = seasonNumber,
                            )
                        )
                    )
                },
                onSearchEpisodeReleasesClick = { episodeId ->
                    navigator.navigate(
                        SearchReleaseKey(SearchReleaseParams.Episode(episodeId))
                    )
                },
                onSearchEpisodeSubtitlesClick = { seriesId, episodeId ->
                    navigator.navigate(
                        SearchSubtitlesKey(
                            SearchSubtitlesParams.Episode(
                                seriesId = seriesId,
                                episodeId = episodeId,
                            )
                        )
                    )
                },
                onPersonClick = { personId -> navigator.navigate(PersonDetailKey(personId)) },
                onPeopleListClick = { tmdbId, title ->
                    navigator.navigate(
                        PersonListKey(
                            source = PersonListSource.SeriesCast(tmdbId),
                            title = title,
                        )
                    )
                },
                onPosterClick = { imageUrl, contentDescription, aspectRatio ->
                    navigator.navigate(
                        ImageViewerKey(
                            imageUrl = imageUrl,
                            contentDescription = contentDescription,
                            aspectRatio = aspectRatio,
                        )
                    )
                },
            )

            movieDetailEntry(
                popMainBackStack = { navigator.goBack() },
                navigateMainTo = { navigator.navigate(it) },
                onSearchReleasesClick = { movieId ->
                    navigator.navigate(SearchReleaseKey(SearchReleaseParams.Movie(movieId)))
                },
                onSearchSubtitlesClick = { radarrId ->
                    navigator.navigate(
                        SearchSubtitlesKey(SearchSubtitlesParams.Movie(radarrId))
                    )
                },
                onPersonClick = { personId -> navigator.navigate(PersonDetailKey(personId)) },
                onPeopleListClick = { tmdbId, title ->
                    navigator.navigate(
                        PersonListKey(
                            source = PersonListSource.MovieCast(tmdbId),
                            title = title,
                        )
                    )
                },
                onPosterClick = { imageUrl, contentDescription, aspectRatio ->
                    navigator.navigate(
                        ImageViewerKey(
                            imageUrl = imageUrl,
                            contentDescription = contentDescription,
                            aspectRatio = aspectRatio,
                        )
                    )
                },
            )

            imageViewerEntry(
                popMainBackStack = { navigator.goBack() },
            )

            personDetailEntry(
                popMainBackStack = { navigator.goBack() },
                onMovieClick = { movie -> navigator.navigate(MovieDetailKey(movie.tmdbId)) },
                onMoviesListClick = { personId, title ->
                    navigator.navigate(
                        MoviesListKey(
                            source = MoviesListSource.ByPerson(personId),
                            title = title,
                        )
                    )
                },
                onSeriesClick = { series ->
                    navigator.navigate(
                        SeriesDetailKey(
                            tvdbId = series.tvdbId,
                            tmdbId = series.tmdbId,
                            title = series.title,
                        )
                    )
                },
                onSeriesListClick = { personId, title ->
                    navigator.navigate(
                        SeriesListKey(
                            source = SeriesListSource.ByPerson(personId),
                            title = title,
                        )
                    )
                },
                onPhotoClick = { imageUrl, contentDescription, aspectRatio ->
                    navigator.navigate(
                        ImageViewerKey(
                            imageUrl = imageUrl,
                            contentDescription = contentDescription,
                            aspectRatio = aspectRatio,
                        )
                    )
                },
            )

            personListEntry(
                popMainBackStack = { navigator.goBack() },
                navigateMainTo = { navigator.navigate(it) },
            )

            searchReleaseEntry(popMainBackStack = { navigator.goBack() })

            searchSubtitlesEntry(popMainBackStack = { navigator.goBack() })

            moviesListEntry(
                popMainBackStack = { navigator.goBack() },
                navigateMainTo = { navigator.navigate(it) },
            )

            seriesListEntry(
                popMainBackStack = { navigator.goBack() },
                navigateMainTo = { navigator.navigate(it) },
            )
        }
    }

    SharedTransitionLayout(
        modifier = Modifier.fillMaxSize()
    ) {
        CompositionLocalProvider(LocalSharedTransitionScope provides this) {
            NavDisplay(
                modifier = Modifier.fillMaxSize(),
                entries = navigationState.toEntries(entryProvider),
                onBack = { navigator.goBack() },
                transitionSpec = { fadeIn() togetherWith ExitTransition.KeepUntilTransitionsFinished },
                popTransitionSpec = {
                    fadeIn(animationSpec = tween(), initialAlpha = 0.99f) togetherWith fadeOut()
                },
                predictivePopTransitionSpec = {
                    fadeIn(animationSpec = tween(), initialAlpha = 0.99f) togetherWith fadeOut()
                },
                sceneDecoratorStrategies = listOf(mainShellSceneDecorator),
            )
        }
    }
}
