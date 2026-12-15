package com.iregados.deckarr.feature.library

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.outlined.Movie
import com.composables.icons.materialsymbols.outlined.Tv
import com.composables.icons.materialsymbols.outlinedfilled.Arrow_back
import com.iregados.deckarr.api.radarr.dto.Movie
import com.iregados.deckarr.api.sonarr.dto.Series
import com.iregados.deckarr.core.components.FilterBar
import com.iregados.deckarr.core.components.LoadingContent
import com.iregados.deckarr.core.components.SmartSnackBar
import com.iregados.deckarr.feature.library.components.LibraryGrid
import kotlinx.coroutines.flow.distinctUntilChanged
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun LibraryScreen(
    mediaType: LibraryMediaType,
    popMainBackStack: () -> Unit,
    onMovieClick: (Movie) -> Unit,
    onSeriesClick: (Series) -> Unit,
    libraryViewModel: LibraryViewModel = koinViewModel(
        parameters = { parametersOf(mediaType) }
    ),
) {
    val uiState by libraryViewModel.uiState.collectAsStateWithLifecycle()
    val queryState = rememberTextFieldState(uiState.query)

    LaunchedEffect(queryState) {
        snapshotFlow { queryState.text.toString() }
            .distinctUntilChanged()
            .collect { query ->
                libraryViewModel.onEvent(LibraryEvent.SetQuery(query))
            }
    }

    val title = when (uiState.mediaType) {
        LibraryMediaType.Movies -> "Radarr movies"
        LibraryMediaType.Series -> "Sonarr series"
    }
    val loadingMessage = when (uiState.mediaType) {
        LibraryMediaType.Movies -> "Loading movies..."
        LibraryMediaType.Series -> "Loading series..."
    }
    val configurationMessage = when (uiState.mediaType) {
        LibraryMediaType.Movies -> "Please set up your Radarr server"
        LibraryMediaType.Series -> "Please set up your Sonarr server"
    }
    val defaultErrorMessage = when (uiState.mediaType) {
        LibraryMediaType.Movies -> "Error while loading movies"
        LibraryMediaType.Series -> "Error while loading series"
    }
    val filterContentDescription = when (uiState.mediaType) {
        LibraryMediaType.Movies -> "Filter movies"
        LibraryMediaType.Series -> "Filter series"
    }
    val emptyMessage = when (uiState.mediaType) {
        LibraryMediaType.Movies -> if (uiState.hasItems) "No matching movies" else "No available movies"
        LibraryMediaType.Series -> if (uiState.hasItems) "No matching series" else "No available series"
    }
    val emptyIcon = when (uiState.mediaType) {
        LibraryMediaType.Movies -> MaterialSymbols.Outlined.Movie
        LibraryMediaType.Series -> MaterialSymbols.Outlined.Tv
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                title = { Text(title) },
                navigationIcon = {
                    IconButton(onClick = popMainBackStack) {
                        Icon(
                            imageVector = MaterialSymbols.OutlinedFilled.Arrow_back,
                            contentDescription = "Back",
                        )
                    }
                },
            )
        },
        snackbarHost = {
            SmartSnackBar(
                libraryViewModel.notificationFlow,
                modifier = Modifier.navigationBarsPadding(),
            )
        },
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
        ) {
            if (uiState.isLoading && uiState.items == null) {
                LoadingContent(message = loadingMessage)
                return@Box
            }

            if (uiState.needsConfiguration) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = configurationMessage,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
                return@Box
            }

            val items = uiState.items
            if (items == null) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = uiState.error ?: defaultErrorMessage,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
                return@Box
            }

            Column(
                modifier = Modifier.fillMaxSize(),
            ) {
                FilterBar(
                    queryState = queryState,
                    filters = uiState.filters,
                    selectedFilter = uiState.selectedFilter,
                    defaultFilter = uiState.defaultFilter,
                    filterLabel = { it.label },
                    filterContentDescription = filterContentDescription,
                    onFilterSelected = { filter ->
                        libraryViewModel.onEvent(LibraryEvent.SetSelectedFilter(filter))
                    },
                )

                HorizontalDivider(
                    thickness = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant,
                )

                LibraryGrid(
                    items = items,
                    selectedFilter = uiState.selectedFilter,
                    query = uiState.query,
                    emptyMessage = emptyMessage,
                    emptyIcon = emptyIcon,
                    onMovieClick = onMovieClick,
                    onSeriesClick = onSeriesClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                )
            }
        }
    }
}
