package com.iregados.deckarr.feature.series.series

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavKey
import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.outlined.Tv
import com.iregados.deckarr.api.common.dto.CoverType
import com.iregados.deckarr.api.sonarr.dto.Series
import com.iregados.deckarr.core.components.EmptyListPlaceholder
import com.iregados.deckarr.core.components.MediaHorizontalGrid
import com.iregados.deckarr.core.components.MediaListHeader
import com.iregados.deckarr.core.components.MediaListSkeleton
import com.iregados.deckarr.core.components.SeriesCard
import com.iregados.deckarr.core.components.ServiceSetupBanner
import com.iregados.deckarr.core.components.TrendingMediaCarousel
import com.iregados.deckarr.core.util.LocalNavigationBarInset
import com.iregados.deckarr.feature.series.series_detail.navigation.keys.SeriesDetailKey
import com.iregados.deckarr.feature.series.series_list.navigation.keys.SeriesListKey
import com.iregados.deckarr.feature.series.series_list.navigation.keys.SeriesListSource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun SeriesScreen(
    navigateMainTo: (NavKey) -> Unit,
    onAvailableSeriesClick: () -> Unit,
    onSettingsClick: () -> Unit,
    seriesViewModel: SeriesViewModel = koinViewModel(),
) {
    val uiState by seriesViewModel.uiState.collectAsStateWithLifecycle()

    if (!uiState.needsConfiguration && !uiState.isLoading && uiState.series == null) {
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

    val series = uiState.series.orEmpty()
    val availableSeries = remember(series) {
        series.sortedByDescending { it.added }
    }
    val recommendedSeries = uiState.recommendedSeries.orEmpty()
    val popularSeries = uiState.popularSeries.orEmpty()
    val trendingSeries = uiState.trendingSeries.orEmpty()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            top = 8.dp,
            bottom = LocalNavigationBarInset.current + 16.dp,
        ),
    ) {
        if (trendingSeries.isNotEmpty() || uiState.isLoading || uiState.isLoadingDiscovery) {
            item(key = "trending_carousel") {
                TrendingMediaCarousel(
                    items = trendingSeries,
                    isLoading = uiState.isLoading || uiState.isLoadingDiscovery,
                    itemKey = { it.stableKey() },
                    itemTitle = { it.title },
                    itemImageUrl = { it.carouselImageUrl() },
                    onItemClick = { item ->
                        navigateMainTo(item.toDetailKey())
                    },
                    modifier = Modifier.padding(bottom = 8.dp),
                )
            }
        }

        if (uiState.needsConfiguration) {
            item(key = "sonarr_setup_banner") {
                ServiceSetupBanner(
                    message = "Connect Sonarr for your library",
                    onClick = onSettingsClick,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                )
            }
        } else {
            item(key = "available_series_header") {
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                    MediaListHeader(
                        title = "Sonarr series",
                        enabled = availableSeries.isNotEmpty(),
                        onClick = onAvailableSeriesClick
                    )
                }
            }

            when {
                uiState.isLoading && availableSeries.isEmpty() -> item(key = "available_series_loading") {
                    MediaListSkeleton(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        itemCount = 6,
                        rows = 2,
                    )
                }

                availableSeries.isEmpty() -> item(key = "available_series_empty") {
                    EmptyListPlaceholder(
                        message = "No available series",
                        icon = MaterialSymbols.Outlined.Tv,
                        modifier = Modifier.padding(horizontal = 16.dp),
                    )
                }

                else -> item(key = "available_series_grid") {
                    MediaHorizontalGrid(
                        items = availableSeries,
                        key = { it.stableKey() },
                    ) { item ->
                        SeriesCard(
                            modifier = Modifier
                                .height(120.dp)
                                .width(200.dp),
                            series = item,
                            onClick = { navigateMainTo(item.toDetailKey()) },
                        )
                    }
                }
            }

            item(key = "recommended_header") {
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                    MediaListHeader(
                        title = "Recommended",
                        enabled = recommendedSeries.isNotEmpty(),
                        onClick = {
                            navigateMainTo(
                                SeriesListKey(
                                    source = SeriesListSource.Recommended,
                                    title = "Recommended",
                                )
                            )
                        }
                    )
                }
            }

            when {
                (uiState.isLoading || uiState.isLoadingDiscovery) && recommendedSeries.isEmpty() ->
                    item(key = "recommended_loading") {
                        MediaListSkeleton(modifier = Modifier.padding(horizontal = 16.dp))
                    }

                recommendedSeries.isEmpty() -> item(key = "recommended_empty") {
                    EmptyListPlaceholder(
                        message = "No recommended series available",
                        icon = MaterialSymbols.Outlined.Tv,
                        modifier = Modifier.padding(horizontal = 16.dp),
                    )
                }

                else -> item(key = "recommended_row") {
                    SeriesHorizontalRow(
                        series = recommendedSeries,
                        onSeriesClick = { item ->
                            navigateMainTo(item.toDetailKey())
                        },
                    )
                }
            }
        }

        item(key = "popular_header") {
            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                MediaListHeader(
                    title = "Popular",
                    enabled = popularSeries.isNotEmpty(),
                    onClick = {
                        navigateMainTo(
                            SeriesListKey(
                                source = SeriesListSource.Popular,
                                title = "Popular",
                            )
                        )
                    }
                )
            }
        }

        when {
            (uiState.isLoading || uiState.isLoadingDiscovery) && popularSeries.isEmpty() ->
                item(key = "popular_loading") {
                    MediaListSkeleton(modifier = Modifier.padding(horizontal = 16.dp))
                }

            popularSeries.isEmpty() -> item(key = "popular_empty") {
                EmptyListPlaceholder(
                    message = "No popular series available",
                    icon = MaterialSymbols.Outlined.Tv,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            }

            else -> item(key = "popular_row") {
                SeriesHorizontalRow(
                    series = popularSeries,
                    onSeriesClick = { item ->
                        navigateMainTo(item.toDetailKey())
                    },
                )
            }
        }
    }
}

@Composable
private fun SeriesHorizontalRow(
    series: List<Series>,
    onSeriesClick: (Series) -> Unit,
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(
            series.size,
            key = { index -> series[index].stableKey() },
        ) { index ->
            val item = series[index]
            SeriesCard(
                modifier = Modifier
                    .height(120.dp)
                    .width(200.dp),
                series = item,
                onClick = { onSeriesClick(item) },
            )
        }
    }
}

private fun Series.stableKey(): Long = tvdbId.takeIf { it != 0L } ?: -tmdbId

private fun Series.toDetailKey(): SeriesDetailKey = SeriesDetailKey(
    tvdbId = tvdbId,
    tmdbId = tmdbId,
    title = title,
)

private fun Series.carouselImageUrl(): String =
    images.firstOrNull { it.coverType == CoverType.FanArt }
        ?.remoteUrl
        ?.takeIf { it.isNotBlank() }
        ?: images.firstOrNull { it.coverType == CoverType.Poster }
            ?.remoteUrl
            .orEmpty()
