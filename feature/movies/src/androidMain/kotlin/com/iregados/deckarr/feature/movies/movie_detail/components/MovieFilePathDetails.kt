package com.iregados.deckarr.feature.movies.movie_detail.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.iregados.deckarr.api.radarr.dto.MovieFile
import com.iregados.deckarr.core.util.extension.toFormattedDate

@Composable
fun MovieFilePathDetails(
    movieFile: MovieFile,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = "File",
                style = MaterialTheme.typography.labelLargeEmphasized,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            FileDetailRow(
                label = "Filename",
                value = movieFile.relativePath.ifBlank { movieFile.path },
            )
            movieFile.dateAdded.toFormattedDate().takeIf { it != "Unknown" }?.let { added ->
                FileDetailRow(
                    label = "Added",
                    value = added,
                )
            }
            movieFile.releaseGroup?.takeIf { it.isNotBlank() }?.let { group ->
                FileDetailRow(
                    label = "Release Group",
                    value = group,
                )
            }
            movieFile.sceneName?.takeIf { it.isNotBlank() }?.let { scene ->
                FileDetailRow(
                    label = "Scene Name",
                    value = scene,
                )
            }
            if (movieFile.path.isNotBlank() && movieFile.path != movieFile.relativePath) {
                FileDetailRow(
                    label = "Full Path",
                    value = movieFile.path,
                )
            }
            val originalPath = movieFile.originalFilePath?.takeIf {
                it.isNotBlank() &&
                    it != movieFile.path &&
                    it != movieFile.relativePath
            }
            if (originalPath != null) {
                FileDetailRow(
                    label = "Original Path",
                    value = originalPath,
                )
            }
        }
    }
}

@Composable
private fun FileDetailRow(
    label: String,
    value: String,
) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}
