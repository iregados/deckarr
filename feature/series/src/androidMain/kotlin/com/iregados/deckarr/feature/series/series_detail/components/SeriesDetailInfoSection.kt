package com.iregados.deckarr.feature.series.series_detail.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.iregados.deckarr.api.sonarr.dto.Series
import com.iregados.deckarr.core.util.extension.toFormattedDate
import com.iregados.deckarr.core.util.extension.toHourAndMinute

@Composable
fun SeriesDetailInfoSection(
    series: Series,
    isAdding: Boolean,
    isRemoving: Boolean,
    onAddClick: () -> Unit,
    onRemoveClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                series.year.toString(),
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                series.genres.take(2).joinToString(", "),
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                series.runtime.toHourAndMinute(),
                style = MaterialTheme.typography.titleMedium,
            )
        }

        SeriesDetailActionsRow(
            series = series,
            isAdding = isAdding,
            isRemoving = isRemoving,
            onAddClick = onAddClick,
            onRemoveClick = onRemoveClick,
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "Running date",
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    series.firstAired.toFormattedDate() + " - " + series.lastAired.toFormattedDate(),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "IMDB",
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    "${if (series.ratings.votes == 0L) "N/A" else series.ratings.value}",
                    style = MaterialTheme.typography.bodyMedium,
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "Network",
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    series.network ?: "N/A",
                    style = MaterialTheme.typography.bodyMedium,
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "Status",
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    series.status.firstOrNull()?.uppercase().orEmpty() +
                        series.status.drop(1),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }

        Text(
            series.overview ?: "",
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}
