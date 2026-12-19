package com.iregados.deckarr.feature.series.series_list

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavKey
import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.outlined.Tv
import com.iregados.deckarr.core.components.MediaGridListScreen
import com.iregados.deckarr.core.components.SeriesCard
import com.iregados.deckarr.feature.series.series_detail.navigation.keys.SeriesDetailKey
import com.iregados.deckarr.feature.series.series_list.navigation.keys.SeriesListSource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun SeriesListScreen(
    source: SeriesListSource,
    title: String,
    popMainBackStack: () -> Unit,
    navigateMainTo: (NavKey) -> Unit,
    seriesListViewModel: SeriesListViewModel = koinViewModel(
        parameters = { parametersOf(source) }
    ),
) {
    val uiState by seriesListViewModel.uiState.collectAsStateWithLifecycle()

    MediaGridListScreen(
        title = title,
        items = uiState.series,
        isLoading = uiState.isLoading,
        loadingMessage = "Loading series...",
        errorMessage = uiState.error ?: "Error while loading series",
        emptyMessage = "No series available",
        emptyIcon = MaterialSymbols.Outlined.Tv,
        notificationFlow = seriesListViewModel.notificationFlow,
        key = { item -> item.tvdbId.takeIf { it != 0L } ?: -item.tmdbId },
        onBack = popMainBackStack,
    ) { item ->
        SeriesCard(
            modifier = Modifier
                .height(120.dp)
                .fillMaxWidth(),
            series = item,
            onClick = {
                navigateMainTo(
                    SeriesDetailKey(
                        tvdbId = item.tvdbId,
                        tmdbId = item.tmdbId,
                        title = item.title,
                    )
                )
            },
        )
    }
}
