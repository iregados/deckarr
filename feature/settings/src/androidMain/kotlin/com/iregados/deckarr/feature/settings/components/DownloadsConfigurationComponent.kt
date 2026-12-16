package com.iregados.deckarr.feature.settings.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextObfuscationMode
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedSecureTextField
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.outlinedfilled.Visibility
import com.composables.icons.materialsymbols.outlinedfilled.Visibility_off
import com.iregados.deckarr.core.components.ExpressiveSegmentedButtonGroup
import com.iregados.deckarr.core.components.ExpressiveSegmentedButtonItem
import com.iregados.deckarr.core.domain.dto.DownloadsSettings
import com.iregados.deckarr.core.domain.util.TorrentClientOption
import com.iregados.deckarr.core.util.dto.Notification
import com.iregados.deckarr.feature.settings.ServiceConfigurationState
import com.iregados.deckarr.feature.settings.util.normalized
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop

@Composable
fun DownloadsConfigurationComponent(
    state: ServiceConfigurationState<DownloadsSettings>,
    notificationFlow: SharedFlow<Notification>,
    onTest: (DownloadsSettings) -> Unit,
    onSave: (DownloadsSettings) -> Unit,
    onRemove: () -> Unit,
    onResetStatus: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val torrentClientItems = remember {
        listOf<ExpressiveSegmentedButtonItem<TorrentClientOption>>(
            ExpressiveSegmentedButtonItem(
                value = TorrentClientOption.QBitTorrent,
                label = "qBittorrent",
            ),
            ExpressiveSegmentedButtonItem(
                value = TorrentClientOption.Transmission,
                label = "Transmission",
            ),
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
            },
        )
    }

    var selectedClient by rememberSaveable(
        state.savedConfig.selectedClient,
        stateSaver = torrentClientSaver,
    ) {
        mutableStateOf(state.savedConfig.selectedClient)
    }
    val addressState = rememberTextFieldState(state.savedConfig.connectionAddress)
    val usernameState = rememberTextFieldState(state.savedConfig.username)
    val passwordState = rememberTextFieldState(state.savedConfig.password)
    var passwordVisible by rememberSaveable { mutableStateOf(false) }
    val currentOnResetStatus by rememberUpdatedState(onResetStatus)
    val currentIsSaved by rememberUpdatedState(state.isSaved)

    LaunchedEffect(state.savedConfig.connectionAddress) {
        if (addressState.text.toString() != state.savedConfig.connectionAddress) {
            addressState.setTextAndPlaceCursorAtEnd(state.savedConfig.connectionAddress)
        }
    }

    LaunchedEffect(state.savedConfig.username) {
        if (usernameState.text.toString() != state.savedConfig.username) {
            usernameState.setTextAndPlaceCursorAtEnd(state.savedConfig.username)
        }
    }

    LaunchedEffect(state.savedConfig.password) {
        if (passwordState.text.toString() != state.savedConfig.password) {
            passwordState.setTextAndPlaceCursorAtEnd(state.savedConfig.password)
        }
    }

    LaunchedEffect(addressState, usernameState, passwordState) {
        snapshotFlow {
            DownloadsSettings(
                selectedClient = selectedClient,
                connectionAddress = addressState.text.toString(),
                username = usernameState.text.toString(),
                password = passwordState.text.toString(),
            ).normalized()
        }
            .distinctUntilChanged()
            .drop(1)
            .collect {
                if (!currentIsSaved) currentOnResetStatus()
            }
    }

    val currentConfig = DownloadsSettings(
        selectedClient = selectedClient,
        connectionAddress = addressState.text.toString(),
        username = usernameState.text.toString(),
        password = passwordState.text.toString(),
    ).normalized()
    val isTested = state.isTestedFor(currentConfig)
    val canRemove = state.savedConfig.connectionAddress.isNotBlank()

    ServiceConfigurationSheet(
        title = "Torrent Configuration",
        serviceName = "Torrent Client",
        isTesting = state.isTesting,
        isTested = isTested,
        isSaved = state.isSaved,
        canRemove = canRemove,
        actionEnabled = currentConfig.connectionAddress.isNotBlank(),
        notificationFlow = notificationFlow,
        onTest = { onTest(currentConfig) },
        onSave = { onSave(currentConfig) },
        onRemove = onRemove,
        onDismiss = onDismiss,
        modifier = modifier,
    ) {
        ExpressiveSegmentedButtonGroup(
            items = torrentClientItems,
            selectedValue = selectedClient,
            onSelect = { selectedClient = it },
            modifier = Modifier.fillMaxWidth(),
        )

        OutlinedTextField(
            state = addressState,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Connection Address") },
            lineLimits = TextFieldLineLimits.SingleLine,
        )

        OutlinedTextField(
            state = usernameState,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Username") },
            lineLimits = TextFieldLineLimits.SingleLine,
        )

        OutlinedSecureTextField(
            state = passwordState,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Password") },
            textObfuscationMode = if (passwordVisible) {
                TextObfuscationMode.Visible
            } else {
                TextObfuscationMode.RevealLastTyped
            },
            trailingIcon = {
                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                    Icon(
                        imageVector = if (passwordVisible) {
                            MaterialSymbols.OutlinedFilled.Visibility_off
                        } else {
                            MaterialSymbols.OutlinedFilled.Visibility
                        },
                        contentDescription = if (passwordVisible) {
                            "Hide password"
                        } else {
                            "Show password"
                        },
                    )
                }
            },
        )
    }
}
