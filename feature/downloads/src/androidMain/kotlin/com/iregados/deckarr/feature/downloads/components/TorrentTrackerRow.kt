package com.iregados.deckarr.feature.downloads.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
            .height(16.dp)
            .fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .background(
                    statusColor,
                    shape = MaterialTheme.shapes.extraSmall
                )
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
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
