package com.iregados.deckarr.feature.series.search_series_release

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.iregados.deckarr.core.components.ReleaseSearchContent
import com.iregados.deckarr.feature.series.search_series_release.navigation.keys.SearchSeriesReleaseParams
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun SearchSeriesRelease(
    params: SearchSeriesReleaseParams,
    viewModel: SearchSeriesReleaseViewModel = koinViewModel(
        parameters = { parametersOf(params) }
    ),
    popMainBackStack: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    ReleaseSearchContent(
        releases = uiState.releases,
        isLoading = uiState.isLoading,
        sort = uiState.sort,
        grabStates = uiState.grabStates,
        notificationFlow = viewModel.notificationFlow,
        onSortSelected = { viewModel.onEvent(SearchSeriesReleaseEvent.SelectSort(it)) },
        onGrabRelease = { viewModel.onEvent(SearchSeriesReleaseEvent.GrabRelease(it.key)) },
        onClose = popMainBackStack,
    )
}
