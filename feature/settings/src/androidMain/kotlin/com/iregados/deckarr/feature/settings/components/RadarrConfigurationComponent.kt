package com.iregados.deckarr.feature.settings.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.iregados.deckarr.core.components.SmartSnackBar
import com.iregados.deckarr.feature.settings.SettingsEvent
import com.iregados.deckarr.feature.settings.SettingsViewModel

@Composable
fun RadarrConfigurationComponent(
    modifier: Modifier = Modifier,
    onDismiss: () -> Unit,
    settingsViewModel: SettingsViewModel
) {
    val uiState by settingsViewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.radarrSettingsState.isSaved) {
        if (uiState.radarrSettingsState.isSaved) {
            settingsViewModel.onEvent(SettingsEvent.ResetRadarrStatus)
            onDismiss()
        }
    }

    var connectionAddress by rememberSaveable(uiState.radarrSettingsState.connectionAddress) {
        mutableStateOf(
            uiState.radarrSettingsState.connectionAddress
        )
    }
    var apiKey by rememberSaveable(uiState.radarrSettingsState.apiKey) {
        mutableStateOf(
            uiState.radarrSettingsState.apiKey
        )
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
    ) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                modifier = Modifier
                    .fillMaxWidth(),
                text = "Radarr Configuration",
                style = MaterialTheme.typography.titleLarge
            )

            OutlinedTextField(
                modifier = Modifier
                    .fillMaxWidth(),
                value = connectionAddress,
                onValueChange = {
                    connectionAddress = it
                    settingsViewModel.onEvent(
                        SettingsEvent.ResetRadarrStatus
                    )
                },
                label = { Text("Connection Address") },
                singleLine = true
            )

            OutlinedTextField(
                modifier = Modifier
                    .fillMaxWidth(),
                value = apiKey,
                onValueChange = {
                    apiKey = it
                    settingsViewModel.onEvent(
                        SettingsEvent.ResetRadarrStatus
                    )
                },
                label = { Text("API Key") },
                singleLine = true
            )

            Button(
                modifier = Modifier
                    .height(48.dp)
                    .width(120.dp)
                    .align(Alignment.End),
                onClick = {
                    if (uiState.radarrSettingsState.isEnabled) {
                        settingsViewModel.onEvent(
                            SettingsEvent.SaveRadarrSettings(
                                connectionAddress = connectionAddress,
                                apiKey = apiKey
                            )
                        )
                    } else {
                        settingsViewModel.onEvent(
                            SettingsEvent.TestRadarrConnection(
                                connectionAddress = connectionAddress,
                                apiKey = apiKey
                            )
                        )
                    }
                }
            ) {
                Box(
                    contentAlignment = Alignment.Center
                ) {
                    if (uiState.radarrSettingsState.isTesting) {
                        CircularProgressIndicator(
                            modifier = Modifier
                                .size(24.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text(
                            if (uiState.radarrSettingsState.isEnabled) "Save" else "Test"
                        )
                    }
                }
            }
        }

        SmartSnackBar(
            settingsViewModel.notificationFlow,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}
