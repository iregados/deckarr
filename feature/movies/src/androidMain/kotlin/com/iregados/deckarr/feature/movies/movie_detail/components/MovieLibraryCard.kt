package com.iregados.deckarr.feature.movies.movie_detail.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.outlined.Do_not_disturb_on
import com.composables.icons.materialsymbols.outlinedfilled.Check_circle
import com.iregados.deckarr.api.radarr.dto.Movie
import com.iregados.deckarr.core.components.MediaSearchActionsRow
import com.iregados.deckarr.core.components.MediaSpecPill
import com.iregados.deckarr.core.components.MonitoredToggleButton
import com.iregados.deckarr.core.theme.successGreen
import com.iregados.deckarr.core.theme.warningYellow
import com.iregados.deckarr.core.util.extension.toFormatedSize
import com.iregados.deckarr.core.util.extension.toFormattedDate

@Composable
fun MovieLibraryCard(
    movie: Movie,
    qualityProfileName: String?,
    isUpdatingMonitored: Boolean,
    isRadarrConfigured: Boolean,
    isBazarrConfigured: Boolean,
    onToggleMonitored: () -> Unit,
    onSearchReleaseClick: () -> Unit,
    onSearchSubtitlesClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AnimatedVisibility(
        visible = movie.id != null,
        modifier = modifier,
        enter = fadeIn(MaterialTheme.motionScheme.defaultEffectsSpec()) +
                expandVertically(MaterialTheme.motionScheme.defaultSpatialSpec()),
        exit = fadeOut(MaterialTheme.motionScheme.fastEffectsSpec()) +
                shrinkVertically(MaterialTheme.motionScheme.defaultSpatialSpec()),
    ) {
        val movieFile = movie.movieFile
        val hasFile = movieFile != null || movie.hasFile == true
        val successColor = MaterialTheme.colorScheme.successGreen
        val warningColor = MaterialTheme.colorScheme.warningYellow

        val statusLabel = when {
            movieFile != null -> "Downloaded"
            movie.hasFile == true -> "File on disk"
            else -> "Missing file"
        }
        val addedLabel = movie.added.toFormattedDate()
            .takeIf { it != "Unknown" }
            ?.let { "Added $it" }

        val resolvedQuality = qualityProfileName
            ?: movie.qualityProfileId?.takeIf { it > 0L }?.let { "Profile #$it" }

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .animateContentSize(MaterialTheme.motionScheme.defaultSpatialSpec()),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        modifier = Modifier.size(40.dp),
                        shape = MaterialShapes.Cookie9Sided.toShape(),
                        color = (if (hasFile) successColor else warningColor).copy(alpha = 0.16f),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (hasFile) {
                                    MaterialSymbols.OutlinedFilled.Check_circle
                                } else {
                                    MaterialSymbols.Outlined.Do_not_disturb_on
                                },
                                contentDescription = null,
                                modifier = Modifier.size(20.dp),
                                tint = if (hasFile) successColor else warningColor,
                            )
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = "In Radarr",
                            style = MaterialTheme.typography.titleMediumEmphasized,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = statusLabel,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        addedLabel?.let { added ->
                            Text(
                                text = added,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    movie.monitored?.let { monitored ->
                        MonitoredToggleButton(
                            monitored = monitored,
                            isLoading = isUpdatingMonitored,
                            onClick = onToggleMonitored,
                        )
                    }
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    resolvedQuality?.let { quality ->
                        MediaSpecPill(text = quality)
                    }

                    if (movieFile != null) {
                        val mediaInfo = movieFile.mediaInfo
                        val dynamicRange = mediaInfo?.let {
                            it.videoDynamicRangeType.ifBlank { it.videoDynamicRange }.takeIf { dr ->
                                dr.isNotBlank() && !dr.equals("SDR", ignoreCase = true)
                            }
                        }

                        formatResolutionBadge(mediaInfo?.resolution)?.let { badge ->
                            MediaSpecPill(
                                text = badge,
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                        }
                        dynamicRange?.let { hdr ->
                            MediaSpecPill(
                                text = hdr,
                                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                                contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                            )
                        }
                        mediaInfo?.videoCodec?.takeIf { it.isNotBlank() }?.let { codec ->
                            MediaSpecPill(
                                text = codec,
                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                            )
                        }
                        MediaSpecPill(
                            text = movieFile.size.toFormatedSize(),
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                            contentColor = MaterialTheme.colorScheme.onSurface,
                        )
                    } else {
                        movie.isAvailable?.let { available ->
                            MediaSpecPill(
                                text = if (available) "Available" else "Waiting",
                                containerColor = (if (available) successColor else warningColor).copy(
                                    alpha = 0.16f
                                ),
                                contentColor = if (available) successColor else warningColor,
                            )
                        }
                        if (movie.hasFile == true && (movie.sizeOnDisk ?: 0L) > 0L) {
                            MediaSpecPill(
                                text = movie.sizeOnDisk.toFormatedSize(),
                                containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                                contentColor = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }

                if (isRadarrConfigured) {
                    MediaSearchActionsRow(
                        onSearchReleasesClick = onSearchReleaseClick,
                        showSubtitlesButton = isBazarrConfigured && hasFile,
                        onSearchSubtitlesClick = onSearchSubtitlesClick,
                    )
                }

                movieFile?.let { file ->
                    MovieFileCard(movieFile = file)
                }
            }
        }
    }
}

private fun formatResolutionBadge(resolution: String?): String? {
    val trimmed = resolution?.trim().orEmpty()
    if (trimmed.isEmpty()) return null

    val parts = trimmed.lowercase().split('x')
    if (parts.size == 2) {
        val width = parts[0].trim().toIntOrNull()
        val height = parts[1].trim().toIntOrNull()
        if (width != null && height != null) {
            return when {
                width >= 3800 || height >= 2100 -> "4K"
                width >= 2500 || height >= 1400 -> "1440p"
                width >= 1900 || height >= 1000 -> "1080p"
                width >= 1200 || height >= 700 -> "720p"
                width >= 700 || height >= 480 -> "480p"
                else -> trimmed
            }
        }
    }

    return trimmed
}
