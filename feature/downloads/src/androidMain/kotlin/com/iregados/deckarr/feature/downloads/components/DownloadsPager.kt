package com.iregados.deckarr.feature.downloads.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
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
import com.iregados.deckarr.core.util.LocalNavigationBarInset
import com.iregados.deckarr.feature.downloads.DownloadsEvent
import com.iregados.deckarr.feature.downloads.DownloadsState
import com.iregados.deckarr.feature.downloads.DownloadsTab
import com.iregados.deckarr.feature.downloads.DownloadsViewModel
import com.iregados.deckarr.feature.downloads.utils.forTab

@Composable
fun DownloadsPager(
    uiState: DownloadsState,
    modifier: Modifier = Modifier,
    downloadsViewModel: DownloadsViewModel,
    onRemoveTorrent: (torrent: Torrent) -> Unit,
    onShowTrackers: (torrent: Torrent) -> Unit
) {
    var expandedTorrentId by remember { mutableStateOf<String?>(null) }

    val tabs = DownloadsTab.entries
    val torrentsByTab = remember(uiState.torrents) {
        tabs.associateWith { tab -> uiState.torrents.forTab(tab) }
    }
    val selectedTabIndex = tabs.indexOf(uiState.selectedTab)
    val pagerState = rememberPagerState(
        initialPage = selectedTabIndex,
    ) { tabs.size }

    LaunchedEffect(uiState.selectedTab) {
        expandedTorrentId = null
        pagerState.animateScrollToPage(selectedTabIndex)
    }

    LaunchedEffect(pagerState.currentPage, pagerState.isScrollInProgress) {
        if (!pagerState.isScrollInProgress) {
            if (pagerState.currentPage != selectedTabIndex) {
                downloadsViewModel.onEvent(
                    DownloadsEvent.SetSelectedTab(tabs[pagerState.currentPage])
                )
            }
        }
    }

    Column(
        modifier = modifier
    ) {
        PrimaryTabRow(
            selectedTabIndex = selectedTabIndex
        ) {
            tabs.forEach { tab ->
                Tab(
                    modifier = Modifier,
                    selected = tab == uiState.selectedTab,
                    onClick = {
                        if (tab != uiState.selectedTab) {
                            downloadsViewModel.onEvent(
                                DownloadsEvent.SetSelectedTab(tab)
                            )
                        }
                    },
                    text = {
                        Text(
                            text = tab.title,
                            style = MaterialTheme.typography.labelLarge,
                        )
                    },
                )
            }
        }

        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalAlignment = Alignment.Top,
        ) {
            torrentsByTab[tabs[it]]?.let { torrentList ->
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize(),
                    contentPadding = PaddingValues(
                        bottom = LocalNavigationBarInset.current + 16.dp
                    ),
                ) {
                    itemsIndexed(
                        items = torrentList,
                        key = { _, torrent -> torrent.id }
                    ) { index, torrent ->
                        val isExpanded = expandedTorrentId == torrent.id
                        TorrentItem(
                            torrent = torrent,
                            isExpanded = isExpanded,
                            isUpdating = torrent.id in uiState.updatingTorrentIds,
                            onExpand = {
                                expandedTorrentId = if (isExpanded) null else torrent.id
                            },
                            onResumeTorrent = { torrent ->
                                downloadsViewModel.onEvent(
                                    DownloadsEvent.SetResumeTorrent(torrent.id)
                                )
                            },
                            onStopTorrent = { torrent ->
                                downloadsViewModel.onEvent(
                                    DownloadsEvent.SetStopTorrent(torrent.id)
                                )
                            },
                            onRemoveTorrent = { torrent ->
                                onRemoveTorrent(torrent)
                            },
                            onShowTrackers = { torrent ->
                                onShowTrackers(torrent)
                            }
                        )
                        if (index < torrentList.lastIndex) {
                            HorizontalDivider(
                                thickness = 1.dp,
                                color = MaterialTheme.colorScheme.outlineVariant
                            )
                        }
                    }
                }
            }
        }
    }
}
