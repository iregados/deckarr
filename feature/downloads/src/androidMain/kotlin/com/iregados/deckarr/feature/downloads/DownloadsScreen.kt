package com.iregados.deckarr.feature.downloads

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.iregados.deckarr.api.common.interfaces.Torrent
import com.iregados.deckarr.core.components.FilterBar
import com.iregados.deckarr.core.components.LoadingContent
import com.iregados.deckarr.core.components.ServiceSetupBanner
import com.iregados.deckarr.core.components.SmartSnackBar
import com.iregados.deckarr.core.util.dto.SortSelection
import com.iregados.deckarr.feature.downloads.components.DownloadsList
import com.iregados.deckarr.feature.downloads.components.RemoveTorrentDialog
import com.iregados.deckarr.feature.downloads.components.TrackersDialog
import kotlinx.coroutines.flow.distinctUntilChanged
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun DownloadsScreen(
    onSettingsClick: () -> Unit,
    downloadsViewModel: DownloadsViewModel = koinViewModel(),
) {
    val uiState by downloadsViewModel.uiState.collectAsStateWithLifecycle()

    var torrentToRemove by remember { mutableStateOf<Torrent?>(null) }
    var torrentWithTrackers by remember { mutableStateOf<Torrent?>(null) }
    val queryState = rememberTextFieldState(uiState.query)

    LaunchedEffect(queryState) {
        snapshotFlow { queryState.text.toString() }
            .distinctUntilChanged()
            .collect { query ->
                downloadsViewModel.onEvent(DownloadsEvent.SetQuery(query))
            }
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> {
                    downloadsViewModel.startObserving()
                }

                Lifecycle.Event.ON_STOP -> {
                    downloadsViewModel.stopObserving()
                }

                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            downloadsViewModel.stopObserving()
        }
    }

    if (uiState.isLoading && uiState.torrents == null) {
        LoadingContent(message = "Loading downloads...")
        return
    }

    if (uiState.needsConfiguration) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            contentAlignment = Alignment.TopCenter,
        ) {
            ServiceSetupBanner(
                message = "Connect a torrent client for downloads",
                onClick = onSettingsClick,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            )
        }
        return
    }

    val torrents = uiState.torrents
    if (torrents == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "Error while loading torrents",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
            )
        }
        return
    }

    Box(
        modifier = Modifier.fillMaxSize(),
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
        ) {
            FilterBar(
                queryState = queryState,
                filters = DownloadsFilter.entries,
                selectedFilter = uiState.selectedFilter,
                defaultFilter = DownloadsFilter.All,
                filterLabel = { it.label },
                filterContentDescription = "Filter torrents",
                onFilterSelected = { filter ->
                    downloadsViewModel.onEvent(DownloadsEvent.SetSelectedFilter(filter))
                },
                sortOptions = DownloadsSort.entries,
                selectedSort = uiState.sort,
                defaultSort = SortSelection(DownloadsSort.Added),
                sortContentDescription = "Sort torrents",
                onSortSelected = { sort ->
                    downloadsViewModel.onEvent(DownloadsEvent.SetSort(sort))
                },
            )

            HorizontalDivider(
                thickness = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant,
            )

            DownloadsList(
                torrents = torrents,
                emptyMessage = if (uiState.hasTorrents) "No matching torrents" else "No torrents",
                updatingTorrentIds = uiState.updatingTorrentIds,
                selectedFilter = uiState.selectedFilter,
                sort = uiState.sort,
                query = uiState.query,
                onResumeTorrent = { torrent ->
                    downloadsViewModel.onEvent(DownloadsEvent.SetResumeTorrent(torrent.id))
                },
                onStopTorrent = { torrent ->
                    downloadsViewModel.onEvent(DownloadsEvent.SetStopTorrent(torrent.id))
                },
                onRemoveTorrent = { torrent ->
                    torrentToRemove = torrent
                },
                onShowTrackers = { torrent ->
                    torrentWithTrackers = torrent
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
            )
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 48.dp),
        ) {
            SmartSnackBar(downloadsViewModel.notificationFlow)
        }
    }

    RemoveTorrentDialog(
        showDialog = torrentToRemove != null,
        onRemoveTorrent = { deleteFiles ->
            torrentToRemove?.let { torrent ->
                downloadsViewModel.onEvent(
                    DownloadsEvent.SetRemoveTorrent(torrent.id, deleteFiles)
                )
            }
        },
        onDismiss = { torrentToRemove = null },
    )

    TrackersDialog(
        showDialog = torrentWithTrackers != null,
        trackers = torrentWithTrackers?.trackers.orEmpty(),
        onDismiss = { torrentWithTrackers = null },
    )
}
