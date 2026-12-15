package com.iregados.deckarr.feature.series.series_detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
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
import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.outlined.Tv
import com.iregados.deckarr.api.tmdb.dto.TmdbCastMember
import com.iregados.deckarr.core.components.CastSection
import com.iregados.deckarr.core.components.DetailTopAppBar
import com.iregados.deckarr.core.components.LoadingContent
import com.iregados.deckarr.core.components.MediaGenresRow
import com.iregados.deckarr.core.components.MediaOverviewSection
import com.iregados.deckarr.core.components.MediaSpecPill
import com.iregados.deckarr.core.components.SeriesCard
import com.iregados.deckarr.core.components.SimilarMediaSection
import com.iregados.deckarr.core.components.SmartSnackBar
import com.iregados.deckarr.core.util.extension.toHourAndMinute
import com.iregados.deckarr.feature.series.series_detail.components.AddSeriesDialog
import com.iregados.deckarr.feature.series.series_detail.components.EpisodeBySeasonList
import com.iregados.deckarr.feature.series.series_detail.components.RemoveSeriesDialog
import com.iregados.deckarr.feature.series.series_detail.components.SeriesAirDatesSection
import com.iregados.deckarr.feature.series.series_detail.components.SeriesDetailActionsRow
import com.iregados.deckarr.feature.series.series_detail.components.SeriesDetailHeader
import com.iregados.deckarr.feature.series.series_detail.components.SeriesHighlightsSection
import com.iregados.deckarr.feature.series.series_detail.components.SeriesLibraryCard
import com.iregados.deckarr.feature.series.series_detail.navigation.keys.SeriesDetailKey
import com.iregados.deckarr.feature.series.series_detail.utils.formatSonarrStatus
import com.iregados.deckarr.feature.series.series_list.navigation.keys.SeriesListKey
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@OptIn(ExperimentalLayoutApi::class)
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
                    LoadingContent(
                        message = "Loading series...",
                        modifier = Modifier.padding(paddingValues),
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
                            val qualityProfileName = remember(
                                series.qualityProfileId,
                                uiState.sonarrQualityProfiles,
                            ) {
                                uiState.sonarrQualityProfiles
                                    ?.firstOrNull { it.id == series.qualityProfileId }
                                    ?.name
                                    ?.takeIf { it.isNotBlank() }
                            }

                            val hasSpecPills = series.year > 0L ||
                                    series.runtime > 0L ||
                                    series.status.isNotBlank() ||
                                    !series.certification.isNullOrBlank()
                            val hasGenres = series.genres.any { it.isNotBlank() }
                            if (hasSpecPills || hasGenres) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    if (hasSpecPills) {
                                        FlowRow(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp),
                                        ) {
                                            if (series.year > 0L) {
                                                MediaSpecPill(text = series.year.toString())
                                            }
                                            if (series.runtime > 0L) {
                                                MediaSpecPill(text = series.runtime.toHourAndMinute())
                                            }
                                            if (series.status.isNotBlank()) {
                                                MediaSpecPill(
                                                    text = formatSonarrStatus(series.status),
                                                    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                                                    contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                                                )
                                            }
                                        }
                                    }

                                    MediaGenresRow(genres = series.genres)
                                }
                            }

                            SeriesDetailActionsRow(
                                series = series,
                                isAdding = uiState.isAdding,
                                isRemoving = uiState.isRemoving,
                                onAddClick = { showAddNewSeriesDialog = true },
                                onRemoveClick = { showRemoveSeriesDialog = true },
                            )

                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                SeriesHighlightsSection(series = series)
                                SeriesAirDatesSection(series = series)
                            }

                            SeriesLibraryCard(
                                series = series,
                                episodes = uiState.episodes,
                                qualityProfileName = qualityProfileName,
                                isUpdatingMonitored = uiState.isUpdatingMonitored,
                                onToggleMonitored = {
                                    seriesDetailViewModel.onEvent(SeriesDetailEvent.ToggleMonitored)
                                },
                            )

                            MediaOverviewSection(
                                overview = series.overview.orEmpty(),
                                contentKey = series.tvdbId.takeIf { it != 0L } ?: series.tmdbId,
                            )

                            uiState.episodes?.takeIf { it.isNotEmpty() }?.let { episodes ->
                                EpisodeBySeasonList(
                                    episodes = episodes,
                                    seasons = series.seasons,
                                    navigateMainTo = navigateMainTo,
                                )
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

                            Spacer(
                                modifier = Modifier.height(paddingValues.calculateBottomPadding())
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