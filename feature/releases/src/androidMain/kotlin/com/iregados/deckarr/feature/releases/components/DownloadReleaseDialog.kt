package com.iregados.deckarr.feature.releases.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.iregados.deckarr.core.components.DeckarrButton
import com.iregados.deckarr.core.components.DeckarrButtonStyle
import com.iregados.deckarr.core.util.extension.toFormatedSize
import com.iregados.deckarr.core.util.extension.toFormattedAge
import com.iregados.deckarr.feature.releases.ReleaseItem

@Composable
internal fun DownloadReleaseDialog(
    item: ReleaseItem,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    val details = listOf(
        "Quality" to item.qualityName,
        "Resolution" to if (item.resolution == 0L) "Unknown" else "${item.resolution}p",
        "Size" to item.size.toFormatedSize(),
        "Indexer" to item.indexer,
        "Age" to item.ageMinutes.toFormattedAge(),
        "Seeders / Leechers" to "${item.seeders} / ${item.leechers}",
        "Status" to if (item.approved) "Approved" else "Rejected",
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Download Release") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleSmall,
                )
                details.forEach { [label, value] ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        Text(
                            modifier = Modifier.weight(1f),
                            text = label,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            modifier = Modifier.weight(1f),
                            text = value,
                            style = MaterialTheme.typography.bodySmall,
                            textAlign = TextAlign.End,
                        )
                    }
                }
                if (item.rejections.isNotEmpty()) {
                    Text(
                        text = "Rejections",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.error,
                    )
                    item.rejections.forEach { reason ->
                        Text(
                            text = "• $reason",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                }
            }
        },
        confirmButton = {
            DeckarrButton(onClick = onConfirm) {
                Text(if (item.approved) "Download" else "Download anyway")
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
