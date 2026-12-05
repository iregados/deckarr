package com.iregados.deckarr.feature.series.series

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Tv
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

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(bottom = 16.dp),
    ) {
        if (uiState.isLoading || uiState.isLoadingRecommended) {
            LinearProgressIndicator(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
            )
        }

        val missingFileSeries = uiState.missingFileSeries.orEmpty()
        if (missingFileSeries.isNotEmpty()) {
            MediaListHeader(
                title = "Missing file",
                onClick = { title ->
                    navigateMainTo(
                        SeriesListKey(
                            series = missingFileSeries,
                            title = title
                        )
                    )
                }
            )

            LazyRow(
                modifier = Modifier,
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

        val recentlyAddedSeries = uiState.recentlyAddedSeries.orEmpty()
        MediaListHeader(
            title = "Recently added",
            enabled = recentlyAddedSeries.isNotEmpty(),
            onClick = { title ->
                navigateMainTo(
                    SeriesListKey(
                        series = recentlyAddedSeries,
                        title = title
                    )
                )
            }
        )

        when {
            uiState.isLoading && recentlyAddedSeries.isEmpty() -> MediaListSkeleton()
            recentlyAddedSeries.isEmpty() -> EmptyListPlaceholder(
                message = "No recently added series",
                icon = Icons.Outlined.Tv
            )

            else -> {
                LazyRow(
                    modifier = Modifier,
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

        val recommendedSeries = uiState.recommendedSeries.orEmpty()
        MediaListHeader(
            title = "Recommended",
            enabled = recommendedSeries.isNotEmpty(),
            onClick = { title ->
                navigateMainTo(
                    SeriesListKey(
                        series = recommendedSeries,
                        title = title
                    )
                )
            }
        )

        when {
            (uiState.isLoading || uiState.isLoadingRecommended) && recommendedSeries.isEmpty() ->
                MediaListSkeleton()
            recommendedSeries.isEmpty() -> EmptyListPlaceholder(
                message = "No recommended series available",
                icon = Icons.Outlined.Tv
            )

            else -> {
                LazyRow(
                    modifier = Modifier,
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