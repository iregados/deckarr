package com.iregados.deckarr.feature.downloads.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.iregados.deckarr.api.common.dto.TorrentTracker
import com.iregados.deckarr.api.common.dto.TrackerStatus
import com.iregados.deckarr.core.components.DeckarrButton
import com.iregados.deckarr.core.components.DeckarrButtonStyle
import com.iregados.deckarr.core.theme.successGreen
import com.iregados.deckarr.feature.downloads.utils.toFormatedTrackerStatus

@Composable
fun TrackersDialog(
    showDialog: Boolean,
    trackers: List<TorrentTracker>,
    onDismiss: () -> Unit
) {
    if (!showDialog) return

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Trackers")
        },
        text = {
            if (trackers.isEmpty()) {
                Text(
                    text = "No trackers available",
                    style = MaterialTheme.typography.bodyMedium
                )
            } else {
                Column(
                    modifier = Modifier
                        .heightIn(max = 360.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    trackers.forEachIndexed { index, tracker ->
                        val statusColor = when (tracker.status) {
                            TrackerStatus.WORKING -> MaterialTheme.colorScheme.successGreen
                            TrackerStatus.NOT_WORKING -> MaterialTheme.colorScheme.error
                            TrackerStatus.UNKNOWN -> MaterialTheme.colorScheme.onSurfaceVariant
                        }
                        val details = buildList {
                            if (tracker.isBackup == true) add("Backup")
                            tracker.seeders?.let { add("Seeders $it") }
                            tracker.leechers?.let { add("Leechers $it") }
                        }
                        val announce = tracker.announce

                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .background(
                                            statusColor,
                                            shape = MaterialTheme.shapes.extraSmall
                                        )
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = tracker.host ?: announce ?: "Unknown tracker",
                                    style = MaterialTheme.typography.bodyMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 16.dp, top = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = tracker.status.toFormatedTrackerStatus(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = statusColor
                                )
                                if (details.isNotEmpty()) {
                                    Text(
                                        text = " · " + details.joinToString(" · "),
                                        modifier = Modifier.weight(1f),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            if (tracker.host != null && announce != null && announce != tracker.host) {
                                Text(
                                    text = announce,
                                    modifier = Modifier.padding(start = 16.dp, top = 2.dp),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            tracker.lastAnnounceResult
                                ?.takeIf { it.isNotBlank() }
                                ?.let { lastAnnounceResult ->
                                    Text(
                                        text = lastAnnounceResult,
                                        modifier = Modifier.padding(start = 16.dp, top = 2.dp),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = statusColor,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                        }

                        if (index < trackers.lastIndex) {
                            HorizontalDivider(
                                modifier = Modifier.padding(vertical = 8.dp),
                                thickness = 1.dp,
                                color = MaterialTheme.colorScheme.outlineVariant
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            DeckarrButton(
                style = DeckarrButtonStyle.Text,
                onClick = onDismiss
            ) {
                Text("Close")
            }
        }
    )
}
