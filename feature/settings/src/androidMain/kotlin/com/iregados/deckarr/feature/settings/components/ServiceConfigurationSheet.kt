package com.iregados.deckarr.feature.settings.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.iregados.deckarr.core.components.DeckarrButton
import com.iregados.deckarr.core.components.DeckarrButtonStyle
import com.iregados.deckarr.core.components.SmartSnackBar
import com.iregados.deckarr.core.util.dto.Notification
import kotlinx.coroutines.flow.SharedFlow

@Composable
fun ServiceConfigurationSheet(
    title: String,
    serviceName: String,
    isTesting: Boolean,
    isTested: Boolean,
    isSaved: Boolean,
    canRemove: Boolean,
    actionEnabled: Boolean,
    notificationFlow: SharedFlow<Notification>,
    onTest: () -> Unit,
    onSave: () -> Unit,
    onRemove: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val currentOnDismiss by rememberUpdatedState(onDismiss)
    var showRemoveDialog by remember { mutableStateOf(false) }

    LaunchedEffect(isSaved) {
        if (isSaved) {
            currentOnDismiss()
        }
    }

    Box(
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                modifier = Modifier.fillMaxWidth(),
                text = title,
                style = MaterialTheme.typography.titleLarge,
            )

            content()

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = if (canRemove) {
                    Arrangement.SpaceBetween
                } else {
                    Arrangement.End
                },
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (canRemove) {
                    DeckarrButton(
                        modifier = Modifier
                            .height(48.dp)
                            .widthIn(min = 120.dp),
                        enabled = !isTesting,
                        style = DeckarrButtonStyle.Destructive,
                        onClick = { showRemoveDialog = true },
                    ) {
                        Text("Remove")
                    }
                }

                DeckarrButton(
                    modifier = Modifier
                        .height(48.dp)
                        .width(120.dp),
                    enabled = actionEnabled,
                    isLoading = isTesting,
                    onClick = {
                        if (isTested) {
                            onSave()
                        } else {
                            onTest()
                        }
                    },
                ) {
                    Text(if (isTested) "Save" else "Test")
                }
            }
        }

        SmartSnackBar(
            notificationFlow,
            modifier = Modifier.align(Alignment.BottomCenter),
        )
    }

    RemoveServiceDialog(
        showDialog = showRemoveDialog,
        serviceName = serviceName,
        onConfirm = onRemove,
        onDismiss = { showRemoveDialog = false },
    )
}
