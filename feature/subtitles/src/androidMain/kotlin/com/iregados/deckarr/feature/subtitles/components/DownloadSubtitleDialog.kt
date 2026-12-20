package com.iregados.deckarr.feature.subtitles.components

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
import com.iregados.deckarr.feature.subtitles.SubtitleItem
import kotlin.math.roundToInt

@Composable
internal fun DownloadSubtitleDialog(
    item: SubtitleItem,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    val details = buildList {
        add("Score" to "${item.score.roundToInt()}%")
        add("Language" to item.language)
        add("Provider" to item.provider)
        add("Hearing Impaired" to if (item.isHearingImpaired) "Yes" else "No")
        add("Forced" to if (item.isForced) "Yes" else "No")
        item.uploader?.let { add("Uploader" to it) }
        if (item.matches.isNotEmpty()) {
            add("Matches" to item.matches.joinToString(", "))
        }
        if (item.dontMatches.isNotEmpty()) {
            add("Missing" to item.dontMatches.joinToString(", "))
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Download Subtitle") },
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
                onClick = onDismiss,
            ) {
                Text("Cancel")
            }
        },
    )
}
