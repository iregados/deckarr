package com.iregados.deckarr.feature.downloads.components

import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.outlinedfilled.Arrow_drop_down
import com.composables.icons.materialsymbols.outlinedfilled.Arrow_drop_up
import com.composables.icons.materialsymbols.outlinedfilled.Delete
import com.composables.icons.materialsymbols.outlinedfilled.Pause
import com.composables.icons.materialsymbols.outlinedfilled.Play_arrow
import com.composables.icons.materialsymbols.outlinedfilled.Public

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ProgressIndicatorDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.iregados.deckarr.api.common.dto.TorrentStatus
import com.iregados.deckarr.api.common.interfaces.Torrent
import com.iregados.deckarr.core.theme.warningYellow
import com.iregados.deckarr.core.util.extension.round
import com.iregados.deckarr.core.util.extension.toEtaString
import com.iregados.deckarr.core.util.extension.toFormatedSize
import com.iregados.deckarr.core.util.extension.toFormatedSpeed
import com.iregados.deckarr.core.util.extension.toFormatedStatus
import com.iregados.deckarr.feature.downloads.utils.mainTracker

@Composable
fun TorrentItem(
    torrent: Torrent,
    isExpanded: Boolean,
    isUpdating: Boolean,
    onExpand: () -> Unit,
    onResumeTorrent: (torrent: Torrent) -> Unit,
    onStopTorrent: (torrent: Torrent) -> Unit,
    onRemoveTorrent: (torrent: Torrent) -> Unit,
    onShowTrackers: (torrent: Torrent) -> Unit
) {
    val statusColor = when (torrent.status) {
        TorrentStatus.DOWNLOADING,
        TorrentStatus.SEEDING -> MaterialTheme.colorScheme.primary

        TorrentStatus.STOPPED -> MaterialTheme.colorScheme.error

        TorrentStatus.QUEUED_TO_DOWNLOAD,
        TorrentStatus.QUEUED_TO_SEED,
        TorrentStatus.QUEUED_TO_VERIFY_LOCAL_DATA,
        TorrentStatus.VERIFYING_LOCAL_DATA -> MaterialTheme.colorScheme.warningYellow

        TorrentStatus.UNKNOWN,
        null -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onExpand)
            .padding(vertical = 8.dp, horizontal = 16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .background(statusColor, shape = MaterialTheme.shapes.small)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = torrent.name ?: "Unknown",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row {
            Text(
                text = torrent.status.toFormatedStatus(),
                style = MaterialTheme.typography.bodySmall,
                color = statusColor
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = torrent.percentDone?.let { percentDone ->
                    when (percentDone) {
                        in 0.0..<0.1 -> (percentDone * 100).round(2)
                        in 0.1..<1.0 -> (percentDone * 100).round(1)
                        else -> (percentDone * 100).round(0)
                    }.toString() + "%"
                } ?: run { "-" },
                style = MaterialTheme.typography.bodySmall,
                color = statusColor
            )
            if (torrent.percentDone != 1f) {
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = torrent.eta.toEtaString(),
                    style = MaterialTheme.typography.bodySmall,
                    color = statusColor
                )
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { torrent.percentDone ?: 0f },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp),
            color = MaterialTheme.colorScheme.primary,
            trackColor = ProgressIndicatorDefaults.linearTrackColor,
            strokeCap = ProgressIndicatorDefaults.LinearStrokeCap,
            drawStopIndicator = {}
        )
        Spacer(modifier = Modifier.height(4.dp))
        Row(
            modifier = Modifier
                .height(16.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${
                    ((torrent.totalSize ?: 0L) * (torrent.percentDone ?: 0f)).toLong()
                        .toFormatedSize()
                } / ${torrent.totalSize?.toFormatedSize() ?: "-"}",
                style = MaterialTheme.typography.bodySmall
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Row(
            modifier = Modifier
                .height(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Ratio: ${
                    torrent.uploadedEver
                        ?.toFloat()
                        ?.div(torrent.downloadedEver?.toFloat() ?: 1f)
                        ?.round(2) ?: "-"
                }",
                style = MaterialTheme.typography.bodySmall
            )
            Text(
                text = " (uploaded ${torrent.uploadedEver?.toFormatedSize()})",
                style = MaterialTheme.typography.bodySmall,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.weight(1f))

            torrent.rateDownload?.let {
                if (it != 0) {
                    Icon(
                        imageVector = MaterialSymbols.OutlinedFilled.Arrow_drop_down,
                        contentDescription = "Download",
                    )
                    Text(
                        text = it.toFormatedSpeed(),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
            if ((torrent.rateDownload ?: 0.0) != 0 && (torrent.rateUpload ?: 0.0) != 0) {
                Text(" | ")
            }
            torrent.rateUpload?.let {
                if (it != 0) {
                    Icon(
                        imageVector = MaterialSymbols.OutlinedFilled.Arrow_drop_up,
                        contentDescription = "Upload",
                    )
                    Text(
                        text = it.toFormatedSpeed(),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }

        val mainTracker = remember(torrent.trackers) { torrent.trackers.mainTracker() }
        if (mainTracker != null) {
            Spacer(modifier = Modifier.height(4.dp))
            TorrentTrackerRow(
                tracker = mainTracker,
                extraCount = ((torrent.trackers?.size ?: 1) - 1).coerceAtLeast(0),
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        AnimatedVisibility(
            visible = isExpanded,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .height(56.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val isStopped = torrent.status == TorrentStatus.STOPPED
                OutlinedButton(
                    modifier = Modifier
                        .height(48.dp)
                        .width(80.dp),
                    onClick = {
                        if (!isUpdating) {
                            if (isStopped) {
                                onResumeTorrent(torrent)
                            } else {
                                onStopTorrent(torrent)
                            }
                        }
                    }
                ) {
                    Crossfade(
                        targetState = if (isUpdating) null else isStopped,
                        label = "TorrentActionButtonContent"
                    ) { stoppedState ->
                        when (stoppedState) {
                            null -> CircularProgressIndicator(
                                modifier = Modifier.size(24.dp),
                                strokeWidth = 2.dp
                            )

                            true -> Icon(
                                imageVector = MaterialSymbols.OutlinedFilled.Play_arrow,
                                contentDescription = "Play"
                            )

                            false -> Icon(
                                imageVector = MaterialSymbols.OutlinedFilled.Pause,
                                contentDescription = "Pause"
                            )
                        }
                    }
                }
                if (!torrent.trackers.isNullOrEmpty()) {
                    OutlinedButton(
                        modifier = Modifier
                            .height(48.dp)
                            .width(80.dp),
                        onClick = {
                            onShowTrackers(torrent)
                        }
                    ) {
                        Icon(
                            imageVector = MaterialSymbols.OutlinedFilled.Public,
                            contentDescription = "Trackers"
                        )
                    }
                }
                OutlinedButton(
                    modifier = Modifier
                        .height(48.dp)
                        .width(80.dp),
                    onClick = {
                        onRemoveTorrent(torrent)
                    }
                ) {
                    Icon(
                        imageVector = MaterialSymbols.OutlinedFilled.Delete,
                        contentDescription = "Remove",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}