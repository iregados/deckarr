package com.iregados.deckarr.feature.movies.movie_detail.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.iregados.deckarr.api.radarr.dto.Movie
import com.iregados.deckarr.core.components.MediaGenresRow
import com.iregados.deckarr.core.components.MediaSpecPill
import com.iregados.deckarr.core.util.extension.toHourAndMinute

@Composable
fun MovieDetailSpecsSection(
    movie: Movie,
    modifier: Modifier = Modifier,
) {
    val hasSpecPills = movie.year > 0L ||
            movie.runtime > 0L ||
            movie.status.isNotBlank()
    val hasGenres = movie.genres.any { it.isNotBlank() }
    val originalTitle = movie.originalTitle?.takeIf {
        it.isNotBlank() && !it.equals(movie.title, ignoreCase = true)
    }
    if (!hasSpecPills && !hasGenres && originalTitle == null) return

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (hasSpecPills) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (movie.year > 0L) {
                    MediaSpecPill(text = movie.year.toString())
                }
                if (movie.runtime > 0L) {
                    MediaSpecPill(text = movie.runtime.toHourAndMinute())
                }
                if (movie.status.isNotBlank()) {
                    MediaSpecPill(
                        text = formatRadarrStatus(movie.status),
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                        contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                    )
                }
            }
        }

        MediaGenresRow(genres = movie.genres)
    }
}

private fun formatRadarrStatus(raw: String?): String {
    val trimmed = raw?.trim().orEmpty()
    if (trimmed.isEmpty()) return "Unknown"

    return when (trimmed.lowercase()) {
        "incinemas" -> "In Cinemas"
        "released" -> "Released"
        "announced" -> "Announced"
        "predb" -> "PreDB"
        "tba" -> "TBA"
        "deleted" -> "Deleted"
        else -> {
            val spaced = trimmed
                .replace('_', ' ')
                .replace(Regex("([a-z])([A-Z])"), "$1 $2")
                .trim()
            spaced.replaceFirstChar { char ->
                if (char.isLowerCase()) char.titlecase() else char.toString()
            }
        }
    }
}
