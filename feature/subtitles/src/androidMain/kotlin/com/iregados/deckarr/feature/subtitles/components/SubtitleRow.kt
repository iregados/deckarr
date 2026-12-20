package com.iregados.deckarr.feature.subtitles.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.iregados.deckarr.core.components.MediaSpecPill
import com.iregados.deckarr.core.theme.successGreen
import com.iregados.deckarr.core.theme.warningYellow
import com.iregados.deckarr.feature.subtitles.SubtitleDownloadState
import com.iregados.deckarr.feature.subtitles.SubtitleItem
import kotlin.math.roundToInt

@Composable
internal fun SubtitleRow(
    item: SubtitleItem,
    downloadState: SubtitleDownloadState?,
    onClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .padding(horizontal = 16.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .clickable(
                enabled = downloadState != SubtitleDownloadState.Downloading,
                onClick = onClick,
            )
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            modifier = Modifier.fillMaxWidth(),
            text = item.title,
            style = MaterialTheme.typography.titleSmall,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "${item.score.roundToInt()}%",
                style = MaterialTheme.typography.labelLarge,
                color = when {
                    item.score >= 80.0 -> MaterialTheme.colorScheme.successGreen
                    item.score >= 50.0 -> MaterialTheme.colorScheme.warningYellow
                    else -> MaterialTheme.colorScheme.error
                },
            )
            Text(
                text = item.language,
                style = MaterialTheme.typography.bodySmall,
            )
            Text(
                modifier = Modifier.weight(1f),
                text = item.provider,
                style = MaterialTheme.typography.bodySmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (item.isHearingImpaired) {
                MediaSpecPill(text = "HI")
            }
            if (item.isForced) {
                MediaSpecPill(text = "Forced")
            }
        }

        if (downloadState != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 14.dp),
                contentAlignment = Alignment.Center,
            ) {
                when (downloadState) {
                    SubtitleDownloadState.Downloading -> ContainedLoadingIndicator()

                    SubtitleDownloadState.Downloaded -> Text(
                        text = "Downloaded",
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.titleSmall,
                    )

                    SubtitleDownloadState.Error -> Text(
                        text = "Error while downloading",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.titleSmall,
                    )
                }
            }
        }
    }
}
