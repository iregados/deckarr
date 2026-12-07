package com.iregados.deckarr.feature.series.series_detail.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.iregados.deckarr.api.tmdb.dto.TmdbCastMember
import com.iregados.deckarr.feature.series.series_detail.SeriesDetailScreen
import com.iregados.deckarr.feature.series.series_detail.navigation.keys.SeriesDetailKey

fun EntryProviderScope<NavKey>.seriesDetailEntry(
    popMainBackStack: () -> Unit,
    navigateMainTo: (NavKey) -> Unit,
    onPersonClick: (Long) -> Unit,
    onPeopleListClick: (people: List<TmdbCastMember>, title: String) -> Unit,
    onPosterClick: (imageUrl: String, contentDescription: String, aspectRatio: Float) -> Unit,
) {
    entry<SeriesDetailKey> { key ->
        SeriesDetailScreen(
            seriesKey = key,
            popMainBackStack = popMainBackStack,
            navigateMainTo = navigateMainTo,
            onPersonClick = onPersonClick,
            onPeopleListClick = onPeopleListClick,
            onPosterClick = onPosterClick,
        )
    }
}
