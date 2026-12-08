package com.iregados.deckarr.feature.downloads

import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.outlinedfilled.Keyboard_arrow_down
import com.composables.icons.materialsymbols.outlinedfilled.Keyboard_arrow_up

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.iregados.deckarr.api.common.interfaces.Torrent
import com.iregados.deckarr.core.components.SmartSnackBar
import com.iregados.deckarr.core.util.extension.toFormatedSpeed
import com.iregados.deckarr.feature.downloads.components.DownloadsPager
import com.iregados.deckarr.feature.downloads.components.RemoveTorrentDialog
import com.iregados.deckarr.feature.downloads.components.TrackersDialog
import org.koin.compose.viewmodel.koinViewModel


@Composable
fun DownloadsScreen(
    downloadsViewModel: DownloadsViewModel = koinViewModel()
) {
    val uiState by downloadsViewModel.uiState.collectAsStateWithLifecycle()

    var torrentToRemove by remember { mutableStateOf<Torrent?>(null) }
    var torrentWithTrackers by remember { mutableStateOf<Torrent?>(null) }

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

    if (uiState.isLoading) {
        Box(
            modifier = Modifier
                .fillMaxSize(),
            contentAlignment = Alignment.TopStart
        ) {
            LinearProgressIndicator(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            )
        }
        return
    }

    if (uiState.needsConfiguration) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Please set up your Torrent server",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error
            )
        }
        return
    }

    if (uiState.torrents == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Error while loading torrents",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error
            )
        }
        return
    }

    val totalDownloadSpeed = remember(uiState.torrents) {
        uiState.torrents?.sumOf { it.rateDownload ?: 0 }
    }
    val totalUploadSpeed = remember(uiState.torrents) {
        uiState.torrents?.sumOf { it.rateUpload ?: 0 }
    }

    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.background)
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    modifier = Modifier.size(18.dp),
                    imageVector = MaterialSymbols.OutlinedFilled.Keyboard_arrow_down,
                    contentDescription = "Download",
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = totalDownloadSpeed.toFormatedSpeed(),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = totalUploadSpeed.toFormatedSpeed(),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    modifier = Modifier.size(18.dp),
                    imageVector = MaterialSymbols.OutlinedFilled.Keyboard_arrow_up,
                    contentDescription = "Upload",
                    tint = MaterialTheme.colorScheme.primary
                )
            }

            DownloadsPager(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                uiState = uiState,
                downloadsViewModel = downloadsViewModel,
                onRemoveTorrent = { torrent ->
                    torrentToRemove = torrent
                },
                onShowTrackers = { torrent ->
                    torrentWithTrackers = torrent
                }
            )
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 48.dp)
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
        onDismiss = { torrentToRemove = null }
    )

    TrackersDialog(
        showDialog = torrentWithTrackers != null,
        trackers = torrentWithTrackers?.trackers.orEmpty(),
        onDismiss = { torrentWithTrackers = null }
    )
}

