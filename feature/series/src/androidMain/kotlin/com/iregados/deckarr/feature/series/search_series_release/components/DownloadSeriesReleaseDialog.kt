package com.iregados.deckarr.feature.series.search_series_release.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.iregados.deckarr.api.sonarr.dto.SonarrRelease
import com.iregados.deckarr.core.components.DeckarrButton
import com.iregados.deckarr.core.components.DeckarrButtonStyle
import com.iregados.deckarr.core.util.extension.toFormatedSize
import com.iregados.deckarr.core.util.extension.toFormattedAge

@Composable
fun DownloadSeriesReleaseDialog(
    release: SonarrRelease,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    val resolution = release.quality.quality.resolution
    val details = listOf(
        "Quality" to release.quality.quality.name,
        "Resolution" to if (resolution == 0L) "Unknown" else resolution.toString(),
        "Size" to release.size.toFormatedSize(),
        "Indexer" to release.indexer,
        "Age" to release.ageMinutes.toFormattedAge(),
        "Seeders / Leechers" to "${release.seeders} / ${release.leechers}",
        "Status" to if (release.approved) "Approved" else "Rejected",
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Download Release") },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = release.title,
                    style = MaterialTheme.typography.titleSmall
                )
                details.forEach { [label, value] ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            modifier = Modifier.weight(1f),
                            text = label,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            modifier = Modifier.weight(1f),
                            text = value,
                            style = MaterialTheme.typography.bodySmall,
                            textAlign = TextAlign.End
                        )
                    }
                }
            }
        },
        confirmButton = {
            DeckarrButton(onClick = onConfirm) {
                Text("Download")
            }
        },
        dismissButton = {
            DeckarrButton(
                style = DeckarrButtonStyle.Text,
                onClick = onDismiss
            ) {
                Text("Cancel")
            }
        }
    )
}
