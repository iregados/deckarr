package com.iregados.deckarr.feature.releases

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.outlined.Search_off
import com.composables.icons.materialsymbols.outlinedfilled.Close
import com.composables.icons.materialsymbols.outlinedfilled.Refresh
import com.iregados.deckarr.core.components.DeckarrButton
import com.iregados.deckarr.core.components.DeckarrButtonStyle
import com.iregados.deckarr.core.components.EmptyListPlaceholder
import com.iregados.deckarr.core.components.ErrorPlaceholder
import com.iregados.deckarr.core.components.LoadingContent
import com.iregados.deckarr.core.components.SmartSnackBar
import com.iregados.deckarr.core.components.SortMenu
import com.iregados.deckarr.core.util.dto.SortSelection
import com.iregados.deckarr.feature.releases.components.DownloadReleaseDialog
import com.iregados.deckarr.feature.releases.components.ReleaseRow
import com.iregados.deckarr.feature.releases.navigation.keys.SearchReleaseParams
import kotlinx.coroutines.delay
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import kotlin.time.Duration.Companion.seconds

@Composable
fun SearchReleaseScreen(
    params: SearchReleaseParams,
    viewModel: SearchReleaseViewModel = koinViewModel(
        parameters = { parametersOf(params) }
    ),
    popMainBackStack: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var releaseToDownload by remember { mutableStateOf<ReleaseItem?>(null) }
    var showSlowHint by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()

    LaunchedEffect(uiState.isLoading) {
        showSlowHint = false
        if (uiState.isLoading) {
            delay(6.seconds)
            showSlowHint = true
        }
    }

    LaunchedEffect(uiState.sort, uiState.approvedOnly) {
        if (listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 0) {
            listState.scrollToItem(0)
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                title = { Text(text = "Releases") },
                navigationIcon = {
                    IconButton(onClick = popMainBackStack) {
                        Icon(MaterialSymbols.OutlinedFilled.Close, "Close")
                    }
                },
                actions = {
                    if (!uiState.isLoading) {
                        IconButton(onClick = { viewModel.onEvent(SearchReleaseEvent.Retry) }) {
                            Icon(MaterialSymbols.OutlinedFilled.Refresh, "Refresh")
                        }
                    }
                    if (!uiState.releases.isNullOrEmpty()) {
                        SortMenu(
                            options = ReleaseSortOption.entries,
                            selected = uiState.sort,
                            defaultSort = SortSelection(ReleaseSortOption.APPROVED),
                            contentDescription = "Sort releases",
                            onSortSelected = {
                                viewModel.onEvent(SearchReleaseEvent.SelectSort(it))
                            },
                            buttonSize = 40.dp,
                            modifier = Modifier.padding(end = 8.dp),
                        )
                    }
                },
            )
        },
        snackbarHost = {
            SmartSnackBar(
                viewModel.notificationFlow,
                modifier = Modifier.navigationBarsPadding(),
            )
        },
    ) { paddingValues ->
        val releases = uiState.releases

        when {
            uiState.isLoading -> LoadingContent(
                message = "Searching releases...",
                secondaryMessage = if (showSlowHint) {
                    "Querying indexers — this can take a minute"
                } else {
                    null
                },
                modifier = Modifier.padding(paddingValues),
            )

            releases == null -> Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp),
                contentAlignment = Alignment.Center,
            ) {
                ErrorPlaceholder(
                    title = "Couldn't search releases",
                    detail = uiState.errorMessage,
                    onRetry = { viewModel.onEvent(SearchReleaseEvent.Retry) },
                )
            }

            releases.isEmpty() -> Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp),
                contentAlignment = Alignment.Center,
            ) {
                EmptyListPlaceholder(
                    message = "No releases found",
                    icon = MaterialSymbols.Outlined.Search_off,
                )
            }

            else -> {
                val approvedCount = remember(releases) { releases.count { it.approved } }
                val visibleReleases = remember(releases, uiState.approvedOnly) {
                    if (uiState.approvedOnly) releases.filter { it.approved } else releases
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = if (uiState.approvedOnly) {
                                "${visibleReleases.size} of ${releases.size} releases"
                            } else {
                                "${releases.size} releases · $approvedCount approved"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        FilterChip(
                            selected = uiState.approvedOnly,
                            onClick = { viewModel.onEvent(SearchReleaseEvent.ToggleApprovedOnly) },
                            label = { Text("Approved only") },
                        )
                    }

                    if (visibleReleases.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                EmptyListPlaceholder(
                                    message = "No approved releases found",
                                    icon = MaterialSymbols.Outlined.Search_off,
                                )
                                DeckarrButton(
                                    onClick = {
                                        viewModel.onEvent(SearchReleaseEvent.ToggleApprovedOnly)
                                    },
                                    style = DeckarrButtonStyle.Tonal,
                                ) {
                                    Text("Show all releases")
                                }
                            }
                        }
                    } else {
                        LazyColumn(
                            state = listState,
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(
                                top = 8.dp,
                                bottom = WindowInsets.navigationBars.asPaddingValues()
                                    .calculateBottomPadding() + 16.dp,
                            ),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            items(
                                items = visibleReleases,
                                key = { it.key },
                            ) { item ->
                                ReleaseRow(
                                    item = item,
                                    grabState = uiState.grabStates[item.key],
                                    onClick = { releaseToDownload = item },
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    releaseToDownload?.let { release ->
        DownloadReleaseDialog(
            item = release,
            onConfirm = {
                viewModel.onEvent(SearchReleaseEvent.GrabRelease(release.key))
                releaseToDownload = null
            },
            onDismiss = { releaseToDownload = null },
        )
    }
}
