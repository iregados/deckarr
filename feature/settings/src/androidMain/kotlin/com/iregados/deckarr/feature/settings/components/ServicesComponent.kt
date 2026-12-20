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
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.iregados.deckarr.core.domain.dto.BazarrSettings
import com.iregados.deckarr.core.domain.dto.RadarrSettings
import com.iregados.deckarr.core.domain.dto.SonarrSettings
import com.iregados.deckarr.feature.settings.SettingsEvent
import com.iregados.deckarr.feature.settings.SettingsViewModel
import kotlinx.coroutines.launch

private enum class ServiceSheet {
    Radarr,
    Sonarr,
    Bazarr,
    Downloads,
}

@Composable
fun ServicesComponent(
    modifier: Modifier = Modifier,
    settingsViewModel: SettingsViewModel,
) {
    val uiState by settingsViewModel.uiState.collectAsStateWithLifecycle()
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
            ServiceSheet.Bazarr -> SettingsEvent.ResetBazarrStatus
            ServiceSheet.Downloads -> SettingsEvent.ResetDownloadsStatus
        }
        settingsViewModel.onEvent(event)
    }

    fun openSheet(sheet: ServiceSheet) {
        resetSheetStatus(sheet)
        activeSheet = sheet
    }

    fun dismissSheet(sheet: ServiceSheet) {
        resetSheetStatus(sheet)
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
            },
        ) {
            key(sheet) {
                when (sheet) {
                    ServiceSheet.Radarr -> ArrServiceConfigurationComponent(
                        title = "Radarr Configuration",
                        serviceName = "Radarr",
                        savedAddress = uiState.radarr.savedConfig.connectionAddress,
                        savedApiKey = uiState.radarr.savedConfig.apiKey,
                        testedAddress = uiState.radarr.testedConfig?.connectionAddress,
                        testedApiKey = uiState.radarr.testedConfig?.apiKey,
                        isTesting = uiState.radarr.isTesting,
                        isSaved = uiState.radarr.isSaved,
                        notificationFlow = settingsViewModel.notificationFlow,
                        onTest = { address, apiKey ->
                            settingsViewModel.onEvent(
                                SettingsEvent.TestRadarrConnection(RadarrSettings(address, apiKey))
                            )
                        },
                        onSave = { address, apiKey ->
                            settingsViewModel.onEvent(
                                SettingsEvent.SaveRadarrSettings(RadarrSettings(address, apiKey))
                            )
                        },
                        onRemove = {
                            settingsViewModel.onEvent(SettingsEvent.RemoveRadarrSettings)
                        },
                        onResetStatus = {
                            settingsViewModel.onEvent(SettingsEvent.ResetRadarrStatus)
                        },
                        onDismiss = { dismissSheet(ServiceSheet.Radarr) },
                    )

                    ServiceSheet.Sonarr -> ArrServiceConfigurationComponent(
                        title = "Sonarr Configuration",
                        serviceName = "Sonarr",
                        savedAddress = uiState.sonarr.savedConfig.connectionAddress,
                        savedApiKey = uiState.sonarr.savedConfig.apiKey,
                        testedAddress = uiState.sonarr.testedConfig?.connectionAddress,
                        testedApiKey = uiState.sonarr.testedConfig?.apiKey,
                        isTesting = uiState.sonarr.isTesting,
                        isSaved = uiState.sonarr.isSaved,
                        notificationFlow = settingsViewModel.notificationFlow,
                        onTest = { address, apiKey ->
                            settingsViewModel.onEvent(
                                SettingsEvent.TestSonarrConnection(SonarrSettings(address, apiKey))
                            )
                        },
                        onSave = { address, apiKey ->
                            settingsViewModel.onEvent(
                                SettingsEvent.SaveSonarrSettings(SonarrSettings(address, apiKey))
                            )
                        },
                        onRemove = {
                            settingsViewModel.onEvent(SettingsEvent.RemoveSonarrSettings)
                        },
                        onResetStatus = {
                            settingsViewModel.onEvent(SettingsEvent.ResetSonarrStatus)
                        },
                        onDismiss = { dismissSheet(ServiceSheet.Sonarr) },
                    )

                    ServiceSheet.Bazarr -> ArrServiceConfigurationComponent(
                        title = "Bazarr Configuration",
                        serviceName = "Bazarr",
                        savedAddress = uiState.bazarr.savedConfig.connectionAddress,
                        savedApiKey = uiState.bazarr.savedConfig.apiKey,
                        testedAddress = uiState.bazarr.testedConfig?.connectionAddress,
                        testedApiKey = uiState.bazarr.testedConfig?.apiKey,
                        isTesting = uiState.bazarr.isTesting,
                        isSaved = uiState.bazarr.isSaved,
                        notificationFlow = settingsViewModel.notificationFlow,
                        onTest = { address, apiKey ->
                            settingsViewModel.onEvent(
                                SettingsEvent.TestBazarrConnection(BazarrSettings(address, apiKey))
                            )
                        },
                        onSave = { address, apiKey ->
                            settingsViewModel.onEvent(
                                SettingsEvent.SaveBazarrSettings(BazarrSettings(address, apiKey))
                            )
                        },
                        onRemove = {
                            settingsViewModel.onEvent(SettingsEvent.RemoveBazarrSettings)
                        },
                        onResetStatus = {
                            settingsViewModel.onEvent(SettingsEvent.ResetBazarrStatus)
                        },
                        onDismiss = { dismissSheet(ServiceSheet.Bazarr) },
                    )

                    ServiceSheet.Downloads -> DownloadsConfigurationComponent(
                        state = uiState.downloads,
                        notificationFlow = settingsViewModel.notificationFlow,
                        onTest = { settings ->
                            settingsViewModel.onEvent(SettingsEvent.TestDownloadsConnection(settings))
                        },
                        onSave = { settings ->
                            settingsViewModel.onEvent(SettingsEvent.SaveDownloadsSettings(settings))
                        },
                        onRemove = {
                            settingsViewModel.onEvent(SettingsEvent.RemoveDownloadsSettings)
                        },
                        onResetStatus = {
                            settingsViewModel.onEvent(SettingsEvent.ResetDownloadsStatus)
                        },
                        onDismiss = { dismissSheet(ServiceSheet.Downloads) },
                    )
                }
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
        style = MaterialTheme.typography.titleMedium,
    )

    Card(
        modifier = modifier.padding(horizontal = 16.dp),
    ) {
        Column {
            ServiceRow(
                label = "Radarr",
                onClick = { openSheet(ServiceSheet.Radarr) },
            )
            ServiceRow(
                label = "Sonarr",
                onClick = { openSheet(ServiceSheet.Sonarr) },
            )
            ServiceRow(
                label = "Bazarr",
                onClick = { openSheet(ServiceSheet.Bazarr) },
            )
            ServiceRow(
                label = "Downloads",
                onClick = { openSheet(ServiceSheet.Downloads) },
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
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
        )
    }
}
