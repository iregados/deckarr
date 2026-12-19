package com.iregados.deckarr.core.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.outlined.Search_off
import com.composables.icons.materialsymbols.outlinedfilled.Close
import com.iregados.deckarr.core.util.dto.Notification
import com.iregados.deckarr.core.util.dto.ReleaseGrabState
import com.iregados.deckarr.core.util.dto.ReleaseItem
import com.iregados.deckarr.core.util.dto.ReleaseSortOption
import com.iregados.deckarr.core.util.dto.SortSelection
import kotlinx.coroutines.flow.SharedFlow

@Composable
fun ReleaseSearchContent(
    releases: List<ReleaseItem>?,
    isLoading: Boolean,
    sort: SortSelection<ReleaseSortOption>,
    grabStates: Map<String, ReleaseGrabState>,
    notificationFlow: SharedFlow<Notification>,
    onSortSelected: (ReleaseSortOption) -> Unit,
    onGrabRelease: (ReleaseItem) -> Unit,
    onClose: () -> Unit,
    errorMessage: String = "Error while searching releases",
) {
    var releaseToDownload by remember { mutableStateOf<ReleaseItem?>(null) }
    val listState = rememberLazyListState()

    LaunchedEffect(sort) {
        if (listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 0) {
            listState.scrollToItem(0)
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                title = { Text(text = "Search") },
                navigationIcon = {
                    IconButton(onClick = onClose) {
                        Icon(MaterialSymbols.OutlinedFilled.Close, "Close")
                    }
                },
                actions = {
                    if (!releases.isNullOrEmpty()) {
                        SortMenu(
                            options = ReleaseSortOption.entries,
                            selected = sort,
                            defaultSort = SortSelection(ReleaseSortOption.APPROVED),
                            contentDescription = "Sort releases",
                            onSortSelected = onSortSelected,
                            buttonSize = 40.dp,
                            modifier = Modifier.padding(end = 8.dp),
                        )
                    }
                },
            )
        },
        snackbarHost = {
            SmartSnackBar(
                notificationFlow,
                modifier = Modifier.navigationBarsPadding(),
            )
        },
    ) { paddingValues ->
        when {
            isLoading -> LoadingContent(
                message = "Searching releases...",
                modifier = Modifier.padding(paddingValues),
            )

            releases == null -> Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = errorMessage,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center,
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

            else -> LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentPadding = PaddingValues(
                    top = 8.dp,
                    bottom = WindowInsets.navigationBars.asPaddingValues()
                        .calculateBottomPadding() + 16.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(
                    items = releases,
                    key = { it.key },
                ) { item ->
                    ReleaseRow(
                        item = item,
                        grabState = grabStates[item.key],
                        onClick = { releaseToDownload = item },
                    )
                }
            }
        }
    }

    releaseToDownload?.let { release ->
        DownloadReleaseDialog(
            item = release,
            onConfirm = {
                onGrabRelease(release)
                releaseToDownload = null
            },
            onDismiss = { releaseToDownload = null },
        )
    }
}
