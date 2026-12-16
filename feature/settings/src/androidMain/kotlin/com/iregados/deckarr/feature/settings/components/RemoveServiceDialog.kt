package com.iregados.deckarr.feature.settings.components

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.iregados.deckarr.core.components.DeckarrButton
import com.iregados.deckarr.core.components.DeckarrButtonStyle

@Composable
fun RemoveServiceDialog(
    showDialog: Boolean,
    serviceName: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    if (!showDialog) return

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Remove $serviceName") },
        text = {
            Text(
                "This will clear your saved $serviceName configuration and disable the service until you set it up again."
            )
        },
        confirmButton = {
            DeckarrButton(
                style = DeckarrButtonStyle.Destructive,
                onClick = {
                    onConfirm()
                    onDismiss()
                },
            ) {
                Text("Remove")
            }
        },
        dismissButton = {
            DeckarrButton(
                style = DeckarrButtonStyle.Text,
                onClick = onDismiss,
            ) {
                Text("Cancel")
            }
        },
    )
}
