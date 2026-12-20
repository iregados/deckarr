package com.iregados.deckarr.feature.series.series_detail.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.iregados.deckarr.feature.series.series_detail.SeriesDetailScreen
import com.iregados.deckarr.feature.series.series_detail.navigation.keys.SeriesDetailKey

fun EntryProviderScope<NavKey>.seriesDetailEntry(
    popMainBackStack: () -> Unit,
    navigateMainTo: (NavKey) -> Unit,
    onSearchSeasonReleasesClick: (seriesId: Long, seasonNumber: Long) -> Unit,
    onSearchEpisodeReleasesClick: (episodeId: Long) -> Unit,
    onSearchEpisodeSubtitlesClick: (seriesId: Long, episodeId: Long) -> Unit,
    onPersonClick: (Long) -> Unit,
    onPeopleListClick: (tmdbId: Long, title: String) -> Unit,
    onPosterClick: (imageUrl: String, contentDescription: String, aspectRatio: Float) -> Unit,
) {
    entry<SeriesDetailKey> { key ->
        SeriesDetailScreen(
            seriesKey = key,
            popMainBackStack = popMainBackStack,
            navigateMainTo = navigateMainTo,
            onSearchSeasonReleasesClick = onSearchSeasonReleasesClick,
            onSearchEpisodeReleasesClick = onSearchEpisodeReleasesClick,
            onSearchEpisodeSubtitlesClick = onSearchEpisodeSubtitlesClick,
            onPersonClick = onPersonClick,
            onPeopleListClick = onPeopleListClick,
            onPosterClick = onPosterClick,
        )
    }
}
