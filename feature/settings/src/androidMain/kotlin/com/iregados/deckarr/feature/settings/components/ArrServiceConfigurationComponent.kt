package com.iregados.deckarr.feature.settings.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import com.iregados.deckarr.core.util.dto.Notification
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop

@Composable
fun ArrServiceConfigurationComponent(
    title: String,
    serviceName: String,
    savedAddress: String,
    savedApiKey: String,
    testedAddress: String?,
    testedApiKey: String?,
    isTesting: Boolean,
    isSaved: Boolean,
    notificationFlow: SharedFlow<Notification>,
    onTest: (connectionAddress: String, apiKey: String) -> Unit,
    onSave: (connectionAddress: String, apiKey: String) -> Unit,
    onRemove: () -> Unit,
    onResetStatus: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val addressState = rememberTextFieldState(savedAddress)
    val apiKeyState = rememberTextFieldState(savedApiKey)
    val currentOnResetStatus by rememberUpdatedState(onResetStatus)
    val currentIsSaved by rememberUpdatedState(isSaved)

    LaunchedEffect(savedAddress) {
        if (addressState.text.toString() != savedAddress) {
            addressState.setTextAndPlaceCursorAtEnd(savedAddress)
        }
    }

    LaunchedEffect(savedApiKey) {
        if (apiKeyState.text.toString() != savedApiKey) {
            apiKeyState.setTextAndPlaceCursorAtEnd(savedApiKey)
        }
    }

    LaunchedEffect(addressState, apiKeyState) {
        snapshotFlow {
            addressState.text.toString().trim() to apiKeyState.text.toString().trim()
        }
            .distinctUntilChanged()
            .drop(1)
            .collect {
                if (!currentIsSaved) currentOnResetStatus()
            }
    }

    val currentAddress = addressState.text.toString().trim()
    val currentApiKey = apiKeyState.text.toString().trim()
    val isTested = !isTesting &&
        testedAddress != null &&
        testedApiKey != null &&
        currentAddress == testedAddress &&
        currentApiKey == testedApiKey

    val canRemove = savedAddress.isNotBlank() || savedApiKey.isNotBlank()

    ServiceConfigurationSheet(
        title = title,
        serviceName = serviceName,
        isTesting = isTesting,
        isTested = isTested,
        isSaved = isSaved,
        canRemove = canRemove,
        actionEnabled = currentAddress.isNotBlank() && currentApiKey.isNotBlank(),
        notificationFlow = notificationFlow,
        onTest = { onTest(currentAddress, currentApiKey) },
        onSave = { onSave(currentAddress, currentApiKey) },
        onRemove = onRemove,
        onDismiss = onDismiss,
        modifier = modifier,
    ) {
        OutlinedTextField(
            state = addressState,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Connection Address") },
            lineLimits = TextFieldLineLimits.SingleLine,
        )

        OutlinedTextField(
            state = apiKeyState,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("API Key") },
            lineLimits = TextFieldLineLimits.SingleLine,
        )
    }
}
