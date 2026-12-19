package com.iregados.deckarr.feature.downloads.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.iregados.deckarr.api.common.interfaces.Torrent
import com.iregados.deckarr.core.components.EmptyListPlaceholder
import com.iregados.deckarr.core.util.LocalNavigationBarInset
import com.iregados.deckarr.core.util.dto.SortSelection
import com.iregados.deckarr.feature.downloads.DownloadsFilter
import com.iregados.deckarr.feature.downloads.DownloadsSort

@Composable
fun DownloadsList(
    torrents: List<Torrent>,
    emptyMessage: String,
    updatingTorrentIds: Set<String>,
    selectedFilter: DownloadsFilter,
    sort: SortSelection<DownloadsSort>,
    query: String,
    onResumeTorrent: (Torrent) -> Unit,
    onStopTorrent: (Torrent) -> Unit,
    onRemoveTorrent: (Torrent) -> Unit,
    onShowTrackers: (Torrent) -> Unit,
    modifier: Modifier = Modifier,
) {
    var expandedTorrentId by remember { mutableStateOf<String?>(null) }
    val listState = rememberLazyListState()

    LaunchedEffect(selectedFilter, query, sort) {
        expandedTorrentId = null
        if (listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 0) {
            listState.scrollToItem(0)
        }
    }

    if (torrents.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 24.dp),
            contentAlignment = Alignment.TopCenter,
        ) {
            EmptyListPlaceholder(
                message = emptyMessage,
            )
        }
        return
    }

    LazyColumn(
        state = listState,
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            bottom = LocalNavigationBarInset.current + 16.dp,
        ),
    ) {
        itemsIndexed(
            items = torrents,
            key = { _, torrent -> torrent.id },
        ) { index, torrent ->
            val isExpanded = expandedTorrentId == torrent.id
            TorrentItem(
                torrent = torrent,
                isExpanded = isExpanded,
                isUpdating = torrent.id in updatingTorrentIds,
                onExpand = {
                    expandedTorrentId = if (isExpanded) null else torrent.id
                },
                onResumeTorrent = onResumeTorrent,
                onStopTorrent = onStopTorrent,
                onRemoveTorrent = onRemoveTorrent,
                onShowTrackers = onShowTrackers,
            )
            if (index < torrents.lastIndex) {
                HorizontalDivider(
                    thickness = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant,
                )
            }
        }
    }
}
