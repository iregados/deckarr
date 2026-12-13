package com.iregados.deckarr.feature.series.series_detail.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.iregados.deckarr.api.sonarr.dto.Series
import com.iregados.deckarr.core.components.MediaDetailTile
import com.iregados.deckarr.core.util.extension.round
import com.iregados.deckarr.core.util.extension.toCompactCount
import com.iregados.deckarr.feature.series.series_detail.utils.formatSonarrStatus

private data class SeriesHighlightEntry(
    val label: String,
    val value: String,
    val supportingText: String,
)

@Composable
fun SeriesHighlightsSection(
    series: Series,
    modifier: Modifier = Modifier,
) {
    val entries = remember(
        series.ratings,
        series.network,
        series.airTime,
        series.originalLanguage,
        series.seasons,
        series.statistics,
        series.seriesType,
    ) {
        buildSeriesHighlightEntries(series)
    }
    if (entries.isEmpty()) return

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Max),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        entries.forEach { entry ->
            MediaDetailTile(
                label = entry.label,
                value = entry.value,
                supportingText = entry.supportingText,
                reserveSupportingTextSpace = true,
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
            )
        }
    }
}

private fun buildSeriesHighlightEntries(series: Series): List<SeriesHighlightEntry> {
    return buildList {
        if (series.ratings.value > 0.0) {
            add(
                SeriesHighlightEntry(
                    label = "Rating",
                    value = "${series.ratings.value.toFloat().round(1)}/10",
                    supportingText = if (series.ratings.votes > 0L) {
                        "${series.ratings.votes.toCompactCount()} votes"
                    } else {
                        "Community"
                    },
                )
            )
        }

        series.network?.takeIf { it.isNotBlank() }?.let { network ->
            val supporting = series.airTime?.takeIf { it.isNotBlank() }
                ?: series.originalLanguage.name.takeIf {
                    it.isNotBlank() && !it.equals("Unknown", ignoreCase = true)
                }.orEmpty()
            add(
                SeriesHighlightEntry(
                    label = "Network",
                    value = network,
                    supportingText = supporting,
                )
            )
        }

        val regularSeasons = series.seasons.count { it.seasonNumber > 0L }
            .takeIf { it > 0 }
            ?: series.statistics.seasonCount.toInt()
        if (regularSeasons > 0) {
            val supporting = series.statistics.totalEpisodeCount
                .takeIf { it > 0L }
                ?.let { "$it episodes" }
                ?: series.seriesType.takeIf { it.isNotBlank() }
                    ?.let { formatSonarrStatus(it) }
                    .orEmpty()
            add(
                SeriesHighlightEntry(
                    label = if (regularSeasons == 1) "Season" else "Seasons",
                    value = regularSeasons.toString(),
                    supportingText = supporting,
                )
            )
        }
    }
}
