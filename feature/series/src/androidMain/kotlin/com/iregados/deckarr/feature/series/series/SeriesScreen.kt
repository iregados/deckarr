package com.iregados.deckarr.feature.series.series

import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.outlined.Tv

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavKey
import com.iregados.deckarr.core.components.EmptyListPlaceholder
import com.iregados.deckarr.core.components.MediaListHeader
import com.iregados.deckarr.core.components.MediaListSkeleton
import com.iregados.deckarr.core.components.SeriesCard
import com.iregados.deckarr.core.util.LocalNavigationBarInset
import com.iregados.deckarr.feature.series.series_detail.navigation.keys.SeriesDetailKey
import com.iregados.deckarr.feature.series.series_list.navigation.keys.SeriesListKey
import org.koin.compose.viewmodel.koinViewModel


@Composable
fun SeriesScreen(
    navigateMainTo: (NavKey) -> Unit,
    seriesViewModel: SeriesViewModel = koinViewModel(),
) {
    val uiState by seriesViewModel.uiState.collectAsStateWithLifecycle()

    if (uiState.needsConfiguration) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Please set up your Sonarr server",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error
            )
        }
        return
    }

    if (!uiState.isLoading && uiState.series == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = uiState.error ?: "Error while loading series",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error
            )
        }
        return
    }

    val missingFileSeries = uiState.missingFileSeries.orEmpty()
    val recentlyAddedSeries = uiState.recentlyAddedSeries.orEmpty()
    val recommendedSeries = uiState.recommendedSeries.orEmpty()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            bottom = LocalNavigationBarInset.current + 16.dp,
        ),
    ) {
        if (uiState.isLoading || uiState.isLoadingRecommended) {
            item(key = "loading") {
                LinearProgressIndicator(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                )
            }
        }

        if (missingFileSeries.isNotEmpty()) {
            item(key = "missing_file_header") {
                MediaListHeader(
                    title = "Missing file",
                    onClick = {
                        navigateMainTo(
                            SeriesListKey(
                                series = missingFileSeries,
                                title = "Missing file"
                            )
                        )
                    }
                )
            }

            item(key = "missing_file_row") {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(
                        missingFileSeries.size,
                        key = { index -> missingFileSeries[index].tvdbId }
                    ) { index ->
                        SeriesCard(
                            modifier = Modifier
                                .height(120.dp)
                                .width(200.dp),
                            series = missingFileSeries[index],
                            onClick = {
                                val item = missingFileSeries[index]
                                navigateMainTo(
                                    SeriesDetailKey(
                                        tvdbId = item.tvdbId,
                                        tmdbId = item.tmdbId,
                                        title = item.title,
                                    )
                                )
                            }
                        )
                    }
                }
            }
        }

        item(key = "recently_added_header") {
            MediaListHeader(
                title = "Recently added",
                enabled = recentlyAddedSeries.isNotEmpty(),
                onClick = {
                    navigateMainTo(
                        SeriesListKey(
                            series = recentlyAddedSeries,
                            title = "Recently added"
                        )
                    )
                }
            )
        }

        when {
            uiState.isLoading && recentlyAddedSeries.isEmpty() -> item(key = "recently_added_loading") {
                MediaListSkeleton()
            }

            recentlyAddedSeries.isEmpty() -> item(key = "recently_added_empty") {
                EmptyListPlaceholder(
                    message = "No recently added series",
                    icon = MaterialSymbols.Outlined.Tv
                )
            }

            else -> item(key = "recently_added_row") {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(
                        recentlyAddedSeries.size,
                        key = { index -> recentlyAddedSeries[index].tvdbId }
                    ) { index ->
                        SeriesCard(
                            modifier = Modifier
                                .height(120.dp)
                                .width(200.dp),
                            series = recentlyAddedSeries[index],
                            onClick = {
                                val item = recentlyAddedSeries[index]
                                navigateMainTo(
                                    SeriesDetailKey(
                                        tvdbId = item.tvdbId,
                                        tmdbId = item.tmdbId,
                                        title = item.title,
                                    )
                                )
                            }
                        )
                    }
                }
            }
        }

        item(key = "recommended_header") {
            MediaListHeader(
                title = "Recommended",
                enabled = recommendedSeries.isNotEmpty(),
                onClick = {
                    navigateMainTo(
                        SeriesListKey(
                            series = recommendedSeries,
                            title = "Recommended"
                        )
                    )
                }
            )
        }

        when {
            (uiState.isLoading || uiState.isLoadingRecommended) && recommendedSeries.isEmpty() ->
                item(key = "recommended_loading") {
                    MediaListSkeleton()
                }

            recommendedSeries.isEmpty() -> item(key = "recommended_empty") {
                EmptyListPlaceholder(
                    message = "No recommended series available",
                    icon = MaterialSymbols.Outlined.Tv
                )
            }

            else -> item(key = "recommended_row") {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(
                        recommendedSeries.size,
                        key = { index ->
                            val item = recommendedSeries[index]
                            item.tvdbId.takeIf { it != 0L } ?: -item.tmdbId
                        }
                    ) { index ->
                        SeriesCard(
                            modifier = Modifier
                                .height(120.dp)
                                .width(200.dp),
                            series = recommendedSeries[index],
                            onClick = {
                                val item = recommendedSeries[index]
                                navigateMainTo(
                                    SeriesDetailKey(
                                        tvdbId = item.tvdbId,
                                        tmdbId = item.tmdbId,
                                        title = item.title,
                                    )
                                )
                            }
                        )
                    }
                }
            }
        }
    }
}
