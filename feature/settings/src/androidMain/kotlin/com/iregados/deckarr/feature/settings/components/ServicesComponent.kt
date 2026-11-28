package com.iregados.deckarr.feature.settings.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.iregados.deckarr.feature.settings.SettingsEvent
import com.iregados.deckarr.feature.settings.SettingsViewModel
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel

private enum class ServiceSheet {
    Radarr,
    Sonarr,
    Downloads,
}

@Composable
fun ServicesComponent(
    modifier: Modifier = Modifier,
    settingsViewModel: SettingsViewModel = koinViewModel()
) {
    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
    )
    var activeSheet by rememberSaveable { mutableStateOf<ServiceSheet?>(null) }
    val coroutineScope = rememberCoroutineScope()

    fun resetSheetStatus(sheet: ServiceSheet) {
        val event = when (sheet) {
            ServiceSheet.Radarr -> SettingsEvent.ResetRadarrStatus
            ServiceSheet.Sonarr -> SettingsEvent.ResetSonarrStatus
            ServiceSheet.Downloads -> SettingsEvent.ResetDownloadsStatus
        }
        settingsViewModel.onEvent(event)
    }

    fun dismissSheet() {
        coroutineScope.launch {
            sheetState.hide()
        }.invokeOnCompletion {
            if (!sheetState.isVisible) {
                activeSheet = null
            }
        }
    }

    activeSheet?.let { sheet ->
        ModalBottomSheet(
            sheetState = sheetState,
            onDismissRequest = {
                resetSheetStatus(sheet)
                activeSheet = null
            }
        ) {
            when (sheet) {
                ServiceSheet.Radarr -> RadarrConfigurationComponent(
                    onDismiss = ::dismissSheet,
                    settingsViewModel = settingsViewModel
                )

                ServiceSheet.Sonarr -> SonarrConfigurationComponent(
                    onDismiss = ::dismissSheet,
                    settingsViewModel = settingsViewModel
                )

                ServiceSheet.Downloads -> DownloadsConfigurationComponent(
                    onDismiss = ::dismissSheet,
                    settingsViewModel = settingsViewModel
                )
            }
        }
    }

    Text(
        modifier = Modifier
            .height(56.dp)
            .fillMaxWidth()
            .padding(16.dp)
            .padding(start = 16.dp),
        text = "Services",
        style = MaterialTheme.typography.titleMedium
    )

    Card(
        modifier = modifier
            .padding(horizontal = 16.dp)
    ) {
        Column {
            ServiceRow(
                label = "Radarr",
                onClick = { activeSheet = ServiceSheet.Radarr }
            )
            ServiceRow(
                label = "Sonarr",
                onClick = { activeSheet = ServiceSheet.Sonarr }
            )
            ServiceRow(
                label = "Downloads",
                onClick = { activeSheet = ServiceSheet.Downloads }
            )
        }
    }
}

@Composable
private fun ServiceRow(
    label: String,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .height(56.dp)
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(start = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge
        )
    }
}