package com.iregados.deckarr.feature.settings.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.iregados.deckarr.core.components.SmartSnackBar
import com.iregados.deckarr.core.domain.util.TorrentClientOption
import com.iregados.deckarr.core.util.dto.RadioOption
import com.iregados.deckarr.feature.settings.SettingsEvent
import com.iregados.deckarr.feature.settings.SettingsViewModel

@Composable
fun DownloadsConfigurationComponent(
    modifier: Modifier = Modifier,
    onDismiss: () -> Unit,
    settingsViewModel: SettingsViewModel
) {
    val uiState by settingsViewModel.uiState.collectAsStateWithLifecycle()
    val torrentClientOptionList = remember {
        listOf(
            RadioOption(label = "QBitTorrent", value = TorrentClientOption.QBitTorrent),
            RadioOption(label = "Transmission", value = TorrentClientOption.Transmission)
        )
    }


    val torrentClientSaver = remember {
        Saver<TorrentClientOption, String>(
            save = {
                when (it) {
                    TorrentClientOption.QBitTorrent -> "QBitTorrent"
                    TorrentClientOption.Transmission -> "Transmission"
                }
            },
            restore = {
                when (it) {
                    "QBitTorrent" -> TorrentClientOption.QBitTorrent
                    else -> TorrentClientOption.Transmission
                }
            }
        )
    }

    var selectedClient by rememberSaveable(
        uiState.downloadsSettingsState.selectedClient,
        stateSaver = torrentClientSaver
    ) {
        mutableStateOf(
            uiState.downloadsSettingsState.selectedClient
        )
    }
    var connectionAddress by rememberSaveable(uiState.downloadsSettingsState.connectionAddress) {
        mutableStateOf(
            uiState.downloadsSettingsState.connectionAddress
        )
    }
    var username by rememberSaveable(uiState.downloadsSettingsState.username) {
        mutableStateOf(
            uiState.downloadsSettingsState.username
        )
    }
    var password by rememberSaveable(uiState.downloadsSettingsState.password) {
        mutableStateOf(
            uiState.downloadsSettingsState.password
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
                text = "Torrent Configuration",
                style = MaterialTheme.typography.titleLarge
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                torrentClientOptionList.forEach {
                    val interactionSource = remember { MutableInteractionSource() }
                    val onSelectClient = {
                        if (selectedClient != it.value) {
                            selectedClient = it.value
                            settingsViewModel.onEvent(SettingsEvent.ResetDownloadsStatus)
                        }
                    }
                    Row(
                        modifier = Modifier
                            .clickable(
                                interactionSource = interactionSource,
                                indication = null,
                                onClick = onSelectClient
                            ),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            modifier = Modifier,
                            selected = it.value == selectedClient,
                            onClick = onSelectClient,
                            interactionSource = interactionSource
                        )
                        Text(
                            modifier = Modifier,
                            text = it.label,
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            OutlinedTextField(
                modifier = Modifier
                    .fillMaxWidth(),
                value = connectionAddress,
                onValueChange = {
                    connectionAddress = it
                    settingsViewModel.onEvent(
                        SettingsEvent.ResetDownloadsStatus
                    )
                },
                label = { Text("Connection Address") },
                singleLine = true
            )

            OutlinedTextField(
                modifier = Modifier
                    .fillMaxWidth(),
                value = username,
                onValueChange = {
                    username = it
                    settingsViewModel.onEvent(
                        SettingsEvent.ResetDownloadsStatus
                    )
                },
                label = { Text("Username") },
                singleLine = true
            )

            OutlinedTextField(
                modifier = Modifier
                    .fillMaxWidth(),
                value = password,
                onValueChange = {
                    password = it
                    settingsViewModel.onEvent(
                        SettingsEvent.ResetDownloadsStatus
                    )
                },
                label = { Text("Password") },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
            )

            Button(
                modifier = Modifier
                    .height(48.dp)
                    .width(120.dp)
                    .align(Alignment.End),
                onClick = {
                    if (uiState.downloadsSettingsState.isEnabled) {
                        settingsViewModel.onEvent(
                            SettingsEvent.SaveDownloadsSettings(
                                selectedClient = selectedClient,
                                connectionAddress = connectionAddress,
                                username = username,
                                password = password,
                                onDismiss = onDismiss
                            )
                        )
                    } else {
                        settingsViewModel.onEvent(
                            SettingsEvent.TestDownloadsConnection(
                                selectedClient = selectedClient,
                                connectionAddress = connectionAddress,
                                username = username,
                                password = password
                            )
                        )
                    }
                }
            ) {
                Box(
                    contentAlignment = Alignment.Center
                ) {
                    if (uiState.downloadsSettingsState.isTesting) {
                        CircularProgressIndicator(
                            modifier = Modifier
                                .size(24.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text(
                            if (uiState.downloadsSettingsState.isEnabled) "Save" else "Test"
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