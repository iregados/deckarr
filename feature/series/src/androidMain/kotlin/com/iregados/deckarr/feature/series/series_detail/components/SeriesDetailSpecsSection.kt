package com.iregados.deckarr.feature.series.series_detail.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.iregados.deckarr.api.sonarr.dto.Series
import com.iregados.deckarr.core.components.MediaGenresRow
import com.iregados.deckarr.core.components.MediaSpecPill
import com.iregados.deckarr.core.util.extension.toHourAndMinute
import com.iregados.deckarr.feature.series.series_detail.utils.formatSonarrStatus

@Composable
fun SeriesDetailSpecsSection(
    series: Series,
    modifier: Modifier = Modifier,
) {
    val hasSpecPills = series.year > 0L ||
            series.runtime > 0L ||
            series.status.isNotBlank() ||
            !series.certification.isNullOrBlank()
    val hasGenres = series.genres.any { it.isNotBlank() }
    if (!hasSpecPills && !hasGenres) return

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (hasSpecPills) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (series.year > 0L) {
                    MediaSpecPill(text = series.year.toString())
                }
                if (series.runtime > 0L) {
                    MediaSpecPill(text = series.runtime.toHourAndMinute())
                }
                if (series.status.isNotBlank()) {
                    MediaSpecPill(
                        text = formatSonarrStatus(series.status),
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                        contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                    )
                }
            }
        }

        MediaGenresRow(genres = series.genres)
    }
}
