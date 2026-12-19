package com.iregados.deckarr.feature.downloads.components

import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.outlinedfilled.Public

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.iregados.deckarr.api.common.dto.TorrentTracker
import com.iregados.deckarr.api.common.dto.TrackerStatus
import com.iregados.deckarr.core.theme.successGreen
import com.iregados.deckarr.feature.downloads.utils.toFormatedTrackerStatus

@Composable
fun TorrentTrackerRow(
    tracker: TorrentTracker,
    extraCount: Int,
) {
    val statusColor = when (tracker.status) {
        TrackerStatus.WORKING -> MaterialTheme.colorScheme.successGreen
        TrackerStatus.NOT_WORKING -> MaterialTheme.colorScheme.error
        TrackerStatus.UNKNOWN -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    val trackerLabel = tracker.host?.takeIf { it.isNotBlank() }
        ?: tracker.announce?.takeIf { it.isNotBlank() }
        ?: "Unknown tracker"

    Row(
        modifier = Modifier
            .heightIn(min = 16.dp)
            .fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = MaterialSymbols.OutlinedFilled.Public,
                contentDescription = "Tracker",
                modifier = Modifier.size(14.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = trackerLabel,
                modifier = Modifier.weight(1f, fill = false),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (extraCount > 0) {
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "+$extraCount",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = tracker.status.toFormatedTrackerStatus(),
            style = MaterialTheme.typography.bodySmall,
            color = statusColor,
            maxLines = 1
        )
    }
}
