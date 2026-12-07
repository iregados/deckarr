package com.iregados.deckarr.feature.series.search_series_release

import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.outlined.Search_off
import com.composables.icons.materialsymbols.outlinedfilled.Check_circle
import com.composables.icons.materialsymbols.outlinedfilled.Close
import com.composables.icons.materialsymbols.outlinedfilled.Do_not_disturb_on

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.iregados.deckarr.api.sonarr.dto.SonarrRelease
import com.iregados.deckarr.core.components.EmptyListPlaceholder
import com.iregados.deckarr.core.components.ReleaseSortMenu
import com.iregados.deckarr.core.components.SmartSnackBar
import com.iregados.deckarr.core.theme.successGreen
import com.iregados.deckarr.core.util.extension.toFormatedSize
import com.iregados.deckarr.core.util.extension.toFormattedAge
import com.iregados.deckarr.feature.series.search_series_release.components.DownloadSeriesReleaseDialog
import com.iregados.deckarr.feature.series.search_series_release.navigation.keys.SearchSeriesReleaseParams
import org.koin.androidx.compose.koinViewModel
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
    var releaseToDownload by remember { mutableStateOf<SonarrRelease?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "Search") },
                navigationIcon = {
                    IconButton(
                        onClick = { popMainBackStack() }
                    ) {
                        Icon(
                            MaterialSymbols.OutlinedFilled.Close,
                            "Close"
                        )
                    }
                },
                actions = {
                    if (!uiState.sonarrReleases.isNullOrEmpty()) {
                        ReleaseSortMenu(
                            selectedOption = uiState.sortOption,
                            ascending = uiState.sortAscending,
                            onSortSelected = { viewModel.onSortSelected(it) },
                        )
                    }
                },
            )
        },
        snackbarHost = { SmartSnackBar(viewModel.notificationFlow) }
    ) { paddingValues ->
        if (uiState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.TopStart
            ) {
                LinearProgressIndicator(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                )
            }
            return@Scaffold
        }

        if (uiState.sonarrReleases == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Error while loading releases",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error
                )
            }
            return@Scaffold
        }

        uiState.sonarrReleases?.let { releases ->
            if (releases.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    EmptyListPlaceholder(
                        message = "No releases found",
                        icon = MaterialSymbols.Outlined.Search_off,
                    )
                }
                return@Scaffold
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
            ) {
                key(uiState.sortOption, uiState.sortAscending) {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(releases, key = { it.guid + it.infoUrl }) { release ->
                            Column(
                                modifier = Modifier
                                    .padding(horizontal = 16.dp)
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                                    .clickable {
                                        releaseToDownload = release
                                    }
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    modifier = Modifier
                                        .fillMaxWidth(),
                                    text = release.title,
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (release.approved) {
                                        Icon(
                                            modifier = Modifier
                                                .size(18.dp),
                                            imageVector = MaterialSymbols.OutlinedFilled.Check_circle,
                                            contentDescription = "Approved",
                                            tint = MaterialTheme.colorScheme.successGreen
                                        )
                                    } else {
                                        Icon(
                                            modifier = Modifier
                                                .size(18.dp),
                                            imageVector = MaterialSymbols.OutlinedFilled.Do_not_disturb_on,
                                            contentDescription = "Deny",
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                    }
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                                        ) {
                                            Text(
                                                modifier = Modifier,
                                                text = "Size: ${release.size.toFormatedSize()}",
                                                style = MaterialTheme.typography.bodySmall
                                            )
                                            Text(
                                                modifier = Modifier.weight(1f),
                                                text = release.indexer,
                                                style = MaterialTheme.typography.bodySmall,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                modifier = Modifier,
                                                text = "Age: ${release.ageMinutes.toFormattedAge()}",
                                                style = MaterialTheme.typography.bodySmall
                                            )
                                        }
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                                        ) {
                                            Text(
                                                modifier = Modifier,
                                                text = release.quality.quality.name,
                                                style = MaterialTheme.typography.bodySmall
                                            )
                                            Text(
                                                modifier = Modifier
                                                    .weight(1f),
                                                text = "Res.: " + (if (release.quality.quality.resolution == 0L) "Unknown" else release.quality.quality.resolution),
                                                style = MaterialTheme.typography.bodySmall
                                            )
                                            Text(
                                                modifier = Modifier,
                                                text = "S-${release.seeders} / L-${release.leechers}",
                                                style = MaterialTheme.typography.bodySmall
                                            )
                                        }
                                    }
                                }

                                if (uiState.grabbingReleasesIds.contains(release.guid)) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 14.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        CircularProgressIndicator()
                                    }
                                }
                                if (uiState.grabbedReleasesIds.contains(release.guid)) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 14.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "Grabbed",
                                            color = MaterialTheme.colorScheme.primary,
                                            style = MaterialTheme.typography.titleSmall
                                        )
                                    }
                                }
                                if (uiState.errorWhileGrabbingReleasesIds.contains(release.guid)) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 14.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "Error while grabbing",
                                            color = MaterialTheme.colorScheme.error,
                                            style = MaterialTheme.typography.titleSmall
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    releaseToDownload?.let { release ->
        DownloadSeriesReleaseDialog(
            release = release,
            onConfirm = {
                viewModel.addRelease(sonarrRelease = release)
                releaseToDownload = null
            },
            onDismiss = { releaseToDownload = null }
        )
    }
}
