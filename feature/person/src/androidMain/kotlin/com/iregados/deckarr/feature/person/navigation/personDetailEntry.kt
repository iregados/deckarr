package com.iregados.deckarr.feature.person.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.iregados.deckarr.api.radarr.dto.Movie
import com.iregados.deckarr.api.sonarr.dto.Series
import com.iregados.deckarr.feature.person.PersonDetailScreen
import com.iregados.deckarr.feature.person.navigation.keys.PersonDetailKey

fun EntryProviderScope<NavKey>.personDetailEntry(
    popMainBackStack: () -> Unit,
    onMovieClick: (Movie) -> Unit,
    onMoviesListClick: (movies: List<Movie>, title: String) -> Unit,
    onSeriesClick: (Series) -> Unit,
    onSeriesListClick: (series: List<Series>, title: String) -> Unit,
    onPhotoClick: (imageUrl: String, contentDescription: String, aspectRatio: Float) -> Unit,
) {
    entry<PersonDetailKey> { key ->
        PersonDetailScreen(
            personId = key.personId,
            popMainBackStack = popMainBackStack,
            onMovieClick = onMovieClick,
            onMoviesListClick = onMoviesListClick,
            onSeriesClick = onSeriesClick,
            onSeriesListClick = onSeriesListClick,
            onPhotoClick = onPhotoClick,
        )
    }
}
