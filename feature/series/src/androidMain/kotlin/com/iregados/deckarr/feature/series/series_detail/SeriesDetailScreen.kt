package com.iregados.deckarr.feature.series.series_detail

import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.outlined.Tv

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavKey
import com.iregados.deckarr.api.tmdb.dto.TmdbCastMember
import com.iregados.deckarr.core.components.CastSection
import com.iregados.deckarr.core.components.DetailTopAppBar
import com.iregados.deckarr.core.components.SeriesCard
import com.iregados.deckarr.core.components.SimilarMediaSection
import com.iregados.deckarr.core.components.SmartSnackBar
import com.iregados.deckarr.feature.series.series_detail.components.AddSeriesDialog
import com.iregados.deckarr.feature.series.series_detail.components.EpisodeBySeasonList
import com.iregados.deckarr.feature.series.series_detail.components.RemoveSeriesDialog
import com.iregados.deckarr.feature.series.series_detail.components.SeriesDetailHeader
import com.iregados.deckarr.feature.series.series_detail.components.SeriesDetailInfoSection
import com.iregados.deckarr.feature.series.series_detail.navigation.keys.SeriesDetailKey
import com.iregados.deckarr.feature.series.series_list.navigation.keys.SeriesListKey
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun SeriesDetailScreen(
    seriesKey: SeriesDetailKey,
    seriesDetailViewModel: SeriesDetailViewModel = koinViewModel(
        parameters = { parametersOf(seriesKey) }
    ),
    popMainBackStack: () -> Unit,
    navigateMainTo: (NavKey) -> Unit,
    onPersonClick: (Long) -> Unit,
    onPeopleListClick: (people: List<TmdbCastMember>, title: String) -> Unit,
    onPosterClick: (imageUrl: String, contentDescription: String, aspectRatio: Float) -> Unit,
) {
    val uiState by seriesDetailViewModel.uiState.collectAsStateWithLifecycle()

    var showAddNewSeriesDialog by remember { mutableStateOf(false) }
    var showRemoveSeriesDialog by remember { mutableStateOf(false) }
    val scrollState = rememberScrollState()

    Scaffold(
        modifier = Modifier
            .fillMaxSize(),
        snackbarHost = { SmartSnackBar(seriesDetailViewModel.notificationFlow) }
    ) { paddingValues ->
        val series = uiState.series

        Box(modifier = Modifier.fillMaxSize()) {
            when {
                uiState.isLoading -> {
                    LinearProgressIndicator(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                top = paddingValues.calculateTopPadding() +
                                    TopAppBarDefaults.TopAppBarExpandedHeight,
                                start = 16.dp,
                                end = 16.dp,
                            )
                    )
                }

                series == null -> {
                    Text(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(paddingValues),
                        text = "Error while loading series",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                else -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(scrollState),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        SeriesDetailHeader(
                            modifier = Modifier,
                            series = series,
                            paddingValues = paddingValues,
                            onPosterClick = onPosterClick,
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            SeriesDetailInfoSection(
                                series = series,
                                isAdding = uiState.isAdding,
                                isRemoving = uiState.isRemoving,
                                onAddClick = { showAddNewSeriesDialog = true },
                                onRemoveClick = { showRemoveSeriesDialog = true },
                            )

                            uiState.episodes?.let { episodes ->
                                Card {
                                    EpisodeBySeasonList(
                                        episodes = episodes,
                                        navigateMainTo = navigateMainTo
                                    )
                                }
                            }

                            CastSection(
                                cast = uiState.cast.orEmpty(),
                                isLoading = uiState.isLoadingCast,
                                onPersonClick = onPersonClick,
                                onHeaderClick = {
                                    onPeopleListClick(uiState.cast.orEmpty(), "Cast")
                                },
                            )

                            val similarSeries = uiState.similarSeries.orEmpty()
                            SimilarMediaSection(
                                title = "Similar Series",
                                items = similarSeries,
                                isLoading = uiState.isLoadingSimilar,
                                emptyMessage = "No similar series available",
                                emptyIcon = MaterialSymbols.Outlined.Tv,
                                key = { item -> item.tvdbId.takeIf { it != 0L } ?: -item.tmdbId },
                                onHeaderClick = {
                                    navigateMainTo(
                                        SeriesListKey(
                                            series = similarSeries,
                                            title = "Similar Series",
                                        )
                                    )
                                },
                                itemContent = { similarItem ->
                                    SeriesCard(
                                        modifier = Modifier
                                            .height(120.dp)
                                            .width(200.dp),
                                        series = similarItem,
                                        onClick = {
                                            navigateMainTo(
                                                SeriesDetailKey(
                                                    tvdbId = similarItem.tvdbId,
                                                    tmdbId = similarItem.tmdbId,
                                                    title = similarItem.title,
                                                )
                                            )
                                        },
                                    )
                                },
                            )
                        }
                    }
                }
            }

            DetailTopAppBar(
                title = series?.title.orEmpty(),
                scrollState = if (!uiState.isLoading && series != null) scrollState else null,
                onBackClick = popMainBackStack,
                modifier = Modifier.align(Alignment.TopCenter),
            )
        }
    }

    AddSeriesDialog(
        showDialog = showAddNewSeriesDialog,
        uiState = uiState,
        onAddSeries = { qualityProfileId, rootFolderPath, shouldMonitor ->
            showAddNewSeriesDialog = false
            seriesDetailViewModel.onEvent(
                SeriesDetailEvent.AddSeries(
                    qualityProfileId = qualityProfileId,
                    rootFolderPath = rootFolderPath,
                    shouldMonitor = shouldMonitor,
                )
            )
        },
        onDismiss = { showAddNewSeriesDialog = false }
    )

    RemoveSeriesDialog(
        showDialog = showRemoveSeriesDialog,
        onRemoveSeries = { addToExclusionList, deleteFiles ->
            showRemoveSeriesDialog = false
            seriesDetailViewModel.onEvent(
                SeriesDetailEvent.RemoveSeries(
                    addToExclusionList = addToExclusionList,
                    deleteFiles = deleteFiles,
                )
            )
        },
        onDismiss = { showRemoveSeriesDialog = false }
    )
}