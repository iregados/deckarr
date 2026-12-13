package com.iregados.deckarr.feature.movies.movie_detail.components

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
import com.iregados.deckarr.api.radarr.dto.Movie
import com.iregados.deckarr.core.util.extension.toFormattedDate

private data class ReleaseDateEntry(
    val label: String,
    val value: String,
)

@Composable
fun MovieReleaseDatesSection(
    movie: Movie,
    modifier: Modifier = Modifier,
) {
    val releaseDates = remember(
        movie.inCinemas,
        movie.digitalRelease,
        movie.physicalRelease,
        movie.releaseDate,
    ) {
        buildReleaseDateEntries(movie)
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
            releaseDates.forEachIndexed { index, entry ->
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

private fun buildReleaseDateEntries(movie: Movie): List<ReleaseDateEntry> {
    val primary = listOf(
        ReleaseDateEntry("In Cinemas", movie.inCinemas.toFormattedDate()),
        ReleaseDateEntry("Digital", movie.digitalRelease.toFormattedDate()),
        ReleaseDateEntry("Physical", movie.physicalRelease.toFormattedDate()),
    ).filter { it.value != "Unknown" }

    if (primary.isNotEmpty()) return primary

    val fallback = movie.releaseDate.toFormattedDate()
    if (fallback != "Unknown") {
        return listOf(ReleaseDateEntry("Release", fallback))
    }

    return listOf(
        ReleaseDateEntry("In Cinemas", "TBA"),
        ReleaseDateEntry("Digital", "TBA"),
    )
}
