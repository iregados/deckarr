package com.iregados.deckarr.feature.series.series_detail.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.outlined.Do_not_disturb_on
import com.composables.icons.materialsymbols.outlinedfilled.Check_circle
import com.composables.icons.materialsymbols.outlinedfilled.Search
import com.iregados.deckarr.api.sonarr.dto.Episode
import com.iregados.deckarr.core.components.MediaSpecPill
import com.iregados.deckarr.core.theme.successGreen
import com.iregados.deckarr.core.theme.warningYellow
import com.iregados.deckarr.core.util.extension.toFormattedDate
import com.iregados.deckarr.core.util.extension.toHourAndMinute
import kotlinx.datetime.TimeZoneContext
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock
import kotlin.time.Instant

@Composable
fun SeasonEpisodeRow(
    episode: Episode,
    onSearchClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val airDateText = episode.airDate.toFormattedDate().takeIf { it != "Unknown" }
    val runtimeText = episode.runtime?.takeIf { it > 0L }?.toHourAndMinute()
    val metaText = listOfNotNull(airDateText, runtimeText).joinToString(" · ")

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, top = 8.dp, end = 4.dp, bottom = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            MediaSpecPill(
                text = "E${episode.episodeNumber.toString().padStart(2, '0')}",
                containerColor = if (episode.hasFile) {
                    MaterialTheme.colorScheme.primaryContainer
                } else {
                    MaterialTheme.colorScheme.surfaceContainerHighest
                },
                contentColor = if (episode.hasFile) {
                    MaterialTheme.colorScheme.onPrimaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = episode.title?.takeIf { it.isNotBlank() } ?: "Untitled",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (metaText.isNotEmpty()) {
                    Text(
                        text = metaText,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                when {
                    episode.hasFile -> {
                        Icon(
                            imageVector = MaterialSymbols.OutlinedFilled.Check_circle,
                            contentDescription = "Downloaded",
                            modifier = Modifier.size(18.dp),
                            tint = MaterialTheme.colorScheme.successGreen,
                        )
                    }

                    episode.airDate?.takeIf { it.isNotBlank() }.hasDatePassed() -> {
                        Icon(
                            imageVector = MaterialSymbols.Outlined.Do_not_disturb_on,
                            contentDescription = "Missing",
                            modifier = Modifier.size(18.dp),
                            tint = MaterialTheme.colorScheme.error,
                        )
                    }

                    else -> {
                        Icon(
                            imageVector = MaterialSymbols.Outlined.Do_not_disturb_on,
                            contentDescription = "Unaired",
                            modifier = Modifier.size(18.dp),
                            tint = MaterialTheme.colorScheme.warningYellow,
                        )
                    }
                }
                IconButton(onClick = onSearchClick) {
                    Icon(
                        imageVector = MaterialSymbols.OutlinedFilled.Search,
                        contentDescription = "Search episode releases",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

private fun String?.hasDatePassed(): Boolean {
    return this?.let {
        val instantString = when {
            it.contains("T") && it.contains("Z") -> it
            it.contains("T") -> "${it}Z"
            else -> "${it}T00:00:00Z"
        }
        val date = Instant.parse(instantString)
            .toLocalDateTime(TimeZoneContext.System.currentTimeZone())
            .date
        val today =
            Clock.System.now().toLocalDateTime(TimeZoneContext.System.currentTimeZone()).date
        date < today
    } ?: false
}
