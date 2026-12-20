package com.iregados.deckarr.feature.subtitles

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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.outlined.Search_off
import com.composables.icons.materialsymbols.outlinedfilled.Close
import com.iregados.deckarr.core.components.EmptyListPlaceholder
import com.iregados.deckarr.core.components.LoadingContent
import com.iregados.deckarr.core.components.SmartSnackBar
import com.iregados.deckarr.core.components.SortMenu
import com.iregados.deckarr.core.util.dto.SortSelection
import com.iregados.deckarr.feature.subtitles.components.DownloadSubtitleDialog
import com.iregados.deckarr.feature.subtitles.components.SubtitleRow
import com.iregados.deckarr.feature.subtitles.navigation.keys.SearchSubtitlesParams
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun SearchSubtitlesScreen(
    params: SearchSubtitlesParams,
    viewModel: SearchSubtitlesViewModel = koinViewModel(
        parameters = { parametersOf(params) }
    ),
    popMainBackStack: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var subtitleToDownload by remember { mutableStateOf<SubtitleItem?>(null) }
    val listState = rememberLazyListState()

    LaunchedEffect(uiState.sort) {
        if (listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 0) {
            listState.scrollToItem(0)
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                title = { Text(text = "Subtitles") },
                navigationIcon = {
                    IconButton(onClick = popMainBackStack) {
                        Icon(MaterialSymbols.OutlinedFilled.Close, "Close")
                    }
                },
                actions = {
                    if (!uiState.subtitles.isNullOrEmpty()) {
                        SortMenu(
                            options = SubtitleSortOption.entries,
                            selected = uiState.sort,
                            defaultSort = SortSelection(SubtitleSortOption.SCORE),
                            contentDescription = "Sort subtitles",
                            onSortSelected = {
                                viewModel.onEvent(SearchSubtitlesEvent.SelectSort(it))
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
        val subtitles = uiState.subtitles

        when {
            uiState.isLoading -> LoadingContent(
                message = "Searching subtitles...",
                modifier = Modifier.padding(paddingValues),
            )

            subtitles == null -> Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "Error while searching subtitles",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center,
                )
            }

            subtitles.isEmpty() -> Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp),
                contentAlignment = Alignment.Center,
            ) {
                EmptyListPlaceholder(
                    message = "No subtitles found",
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
                    items = subtitles,
                    key = { it.key },
                ) { item ->
                    SubtitleRow(
                        item = item,
                        downloadState = uiState.downloadStates[item.key],
                        onClick = { subtitleToDownload = item },
                    )
                }
            }
        }
    }

    subtitleToDownload?.let { subtitle ->
        DownloadSubtitleDialog(
            item = subtitle,
            onConfirm = {
                viewModel.onEvent(SearchSubtitlesEvent.DownloadSubtitle(subtitle.key))
                subtitleToDownload = null
            },
            onDismiss = { subtitleToDownload = null },
        )
    }
}
