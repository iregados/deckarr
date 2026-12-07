package com.iregados.deckarr.feature.movies.movie_detail.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.iregados.deckarr.api.tmdb.dto.TmdbCastMember
import com.iregados.deckarr.feature.movies.movie_detail.MovieDetailScreen
import com.iregados.deckarr.feature.movies.movie_detail.navigation.keys.MovieDetailKey

fun EntryProviderScope<NavKey>.movieDetailEntry(
    popMainBackStack: () -> Unit,
    navigateMainTo: (NavKey) -> Unit,
    onPersonClick: (Long) -> Unit,
    onPeopleListClick: (people: List<TmdbCastMember>, title: String) -> Unit,
    onPosterClick: (imageUrl: String, contentDescription: String, aspectRatio: Float) -> Unit,
) {
    entry<MovieDetailKey> { key ->
        MovieDetailScreen(
            tmdbId = key.tmdbId,
            popMainBackStack = popMainBackStack,
            navigateMainTo = navigateMainTo,
            onPersonClick = onPersonClick,
            onPeopleListClick = onPeopleListClick,
            onPosterClick = onPosterClick,
        )
    }
}
