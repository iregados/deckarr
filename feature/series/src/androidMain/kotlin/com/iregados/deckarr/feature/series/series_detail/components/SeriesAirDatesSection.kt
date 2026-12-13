package com.iregados.deckarr.feature.series.series_detail.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.iregados.deckarr.api.sonarr.dto.Series
import com.iregados.deckarr.core.util.extension.toFormattedDate

private data class AirDateEntry(
    val label: String,
    val value: String,
)

@Composable
fun SeriesAirDatesSection(
    series: Series,
    modifier: Modifier = Modifier,
) {
    val airDates = remember(
        series.firstAired,
        series.lastAired,
        series.previousAiring,
        series.nextAiring,
        series.ended,
    ) {
        buildAirDateEntries(series)
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            airDates.forEachIndexed { index, entry ->
                if (index > 0) {
                    VerticalDivider(
                        modifier = Modifier
                            .padding(horizontal = 8.dp)
                            .height(24.dp),
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(1.dp),
                ) {
                    Text(
                        text = entry.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = entry.value,
                        style = MaterialTheme.typography.labelMediumEmphasized,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

private fun buildAirDateEntries(series: Series): List<AirDateEntry> {
    val firstAired = series.firstAired.toFormattedDate()
    val lastAired = series.lastAired.toFormattedDate().takeIf { it != "Unknown" }
        ?: series.previousAiring.toFormattedDate().takeIf { it != "Unknown" }
    val nextAiring = series.nextAiring.toFormattedDate()

    val entries = buildList {
        if (firstAired != "Unknown") {
            add(AirDateEntry("First Aired", firstAired))
        }
        if (lastAired != null && (firstAired == "Unknown" || lastAired != firstAired)) {
            add(AirDateEntry("Last Aired", lastAired))
        }
        if (!series.ended && nextAiring != "Unknown") {
            add(AirDateEntry("Next Airing", nextAiring))
        }
    }

    return entries.ifEmpty {
        listOf(AirDateEntry("First Aired", "TBA"))
    }
}
