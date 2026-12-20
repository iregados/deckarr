package com.iregados.deckarr.feature.releases.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.outlinedfilled.Check_circle
import com.composables.icons.materialsymbols.outlinedfilled.Do_not_disturb_on
import com.iregados.deckarr.core.components.MediaSpecPill
import com.iregados.deckarr.core.theme.successGreen
import com.iregados.deckarr.core.util.extension.toFormatedSize
import com.iregados.deckarr.core.util.extension.toFormattedAge
import com.iregados.deckarr.feature.releases.ReleaseGrabState
import com.iregados.deckarr.feature.releases.ReleaseItem

@Composable
internal fun ReleaseRow(
    item: ReleaseItem,
    grabState: ReleaseGrabState?,
    onClick: () -> Unit,
) {
    val successColor = MaterialTheme.colorScheme.successGreen
    val hasResolution = item.resolution > 0L &&
        !item.qualityName.contains(item.resolution.toString())

    Surface(
        modifier = Modifier
            .padding(horizontal = 16.dp)
            .fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(
                    enabled = grabState != ReleaseGrabState.Grabbing,
                    onClick = onClick,
                )
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Top,
            ) {
                Icon(
                    modifier = Modifier
                        .padding(top = 2.dp)
                        .size(18.dp),
                    imageVector = if (item.approved) {
                        MaterialSymbols.OutlinedFilled.Check_circle
                    } else {
                        MaterialSymbols.OutlinedFilled.Do_not_disturb_on
                    },
                    contentDescription = if (item.approved) "Approved" else "Rejected",
                    tint = if (item.approved) {
                        successColor
                    } else {
                        MaterialTheme.colorScheme.error
                    },
                )
                Text(
                    modifier = Modifier.weight(1f),
                    text = item.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                MediaSpecPill(
                    text = item.qualityName,
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                )
                if (hasResolution) {
                    MediaSpecPill(
                        text = "${item.resolution}p",
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    )
                }
                MediaSpecPill(
                    text = item.size.toFormatedSize(),
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                )
                MediaSpecPill(
                    text = "${item.seeders} S · ${item.leechers} L",
                    containerColor = if (item.seeders > 0L) {
                        successColor.copy(alpha = 0.16f)
                    } else {
                        MaterialTheme.colorScheme.errorContainer
                    },
                    contentColor = if (item.seeders > 0L) {
                        successColor
                    } else {
                        MaterialTheme.colorScheme.onErrorContainer
                    },
                )
            }

            Text(
                text = "${item.indexer} · ${item.ageMinutes.toFormattedAge()}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            if (!item.approved && item.rejections.isNotEmpty()) {
                val extraCount = item.rejections.size - 1
                val rejectionText = if (extraCount > 0) {
                    "${item.rejections.first()} (+$extraCount more)"
                } else {
                    item.rejections.first()
                }
                Text(
                    text = rejectionText,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            if (grabState != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    when (grabState) {
                        ReleaseGrabState.Grabbing -> LoadingIndicator(
                            modifier = Modifier.size(24.dp),
                        )

                        ReleaseGrabState.Grabbed -> Text(
                            text = "Grabbed",
                            color = successColor,
                            style = MaterialTheme.typography.titleSmall,
                        )

                        ReleaseGrabState.Error -> Text(
                            text = "Error while grabbing",
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.titleSmall,
                        )
                    }
                }
            }
        }
    }
}
