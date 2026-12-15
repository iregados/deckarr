package com.iregados.deckarr.core.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun MediaGenresRow(
    genres: List<String>,
    modifier: Modifier = Modifier,
) {
    val visibleGenres = remember(genres) {
        genres.map { it.trim() }.filter { it.isNotBlank() }.distinct()
    }
    if (visibleGenres.isEmpty()) return

    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        visibleGenres.forEach { genre ->
            MediaSpecPill(text = genre)
        }
    }
}
