package com.iregados.deckarr.core.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.outlinedfilled.Check_circle
import com.composables.icons.materialsymbols.outlinedfilled.Do_not_disturb_on
import com.iregados.deckarr.core.theme.successGreen
import com.iregados.deckarr.core.util.dto.ReleaseGrabState
import com.iregados.deckarr.core.util.dto.ReleaseItem
import com.iregados.deckarr.core.util.extension.toFormatedSize
import com.iregados.deckarr.core.util.extension.toFormattedAge

@Composable
internal fun ReleaseRow(
    item: ReleaseItem,
    grabState: ReleaseGrabState?,
    onClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .padding(horizontal = 16.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .clickable(
                enabled = grabState != ReleaseGrabState.Grabbing,
                onClick = onClick,
            )
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            modifier = Modifier.fillMaxWidth(),
            text = item.title,
            style = MaterialTheme.typography.titleSmall,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                modifier = Modifier.size(18.dp),
                imageVector = if (item.approved) {
                    MaterialSymbols.OutlinedFilled.Check_circle
                } else {
                    MaterialSymbols.OutlinedFilled.Do_not_disturb_on
                },
                contentDescription = if (item.approved) "Approved" else "Deny",
                tint = if (item.approved) {
                    MaterialTheme.colorScheme.successGreen
                } else {
                    MaterialTheme.colorScheme.error
                },
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Text(
                        text = "Size: ${item.size.toFormatedSize()}",
                        style = MaterialTheme.typography.bodySmall,
                    )
                    Text(
                        modifier = Modifier.weight(1f),
                        text = item.indexer,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "Age: ${item.ageMinutes.toFormattedAge()}",
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Text(
                        text = item.qualityName,
                        style = MaterialTheme.typography.bodySmall,
                    )
                    Text(
                        modifier = Modifier.weight(1f),
                        text = "Res.: " + if (item.resolution == 0L) "Unknown" else item.resolution,
                        style = MaterialTheme.typography.bodySmall,
                    )
                    Text(
                        text = "S-${item.seeders} / L-${item.leechers}",
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
        }

        when (grabState) {
            ReleaseGrabState.Grabbing -> Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 14.dp),
                contentAlignment = Alignment.Center,
            ) {
                ContainedLoadingIndicator()
            }

            ReleaseGrabState.Grabbed -> Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 14.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "Grabbed",
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.titleSmall,
                )
            }

            ReleaseGrabState.Error -> Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 14.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "Error while grabbing",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.titleSmall,
                )
            }

            null -> Unit
        }
    }
}
