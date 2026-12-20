package com.iregados.deckarr.feature.movies.movie_detail.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.iregados.deckarr.feature.movies.movie_detail.MovieDetailScreen
import com.iregados.deckarr.feature.movies.movie_detail.navigation.keys.MovieDetailKey

fun EntryProviderScope<NavKey>.movieDetailEntry(
    popMainBackStack: () -> Unit,
    navigateMainTo: (NavKey) -> Unit,
    onSearchReleasesClick: (movieId: Long) -> Unit,
    onSearchSubtitlesClick: (radarrId: Long) -> Unit,
    onPersonClick: (Long) -> Unit,
    onPeopleListClick: (tmdbId: Long, title: String) -> Unit,
    onPosterClick: (imageUrl: String, contentDescription: String, aspectRatio: Float) -> Unit,
) {
    entry<MovieDetailKey> { key ->
        MovieDetailScreen(
            tmdbId = key.tmdbId,
            popMainBackStack = popMainBackStack,
            navigateMainTo = navigateMainTo,
            onSearchReleasesClick = onSearchReleasesClick,
            onSearchSubtitlesClick = onSearchSubtitlesClick,
            onPersonClick = onPersonClick,
            onPeopleListClick = onPeopleListClick,
            onPosterClick = onPosterClick,
        )
    }
}
