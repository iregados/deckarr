package com.iregados.deckarr.feature.series.series_detail.components

import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.outlined.Do_not_disturb_on
import com.composables.icons.materialsymbols.outlined.Visibility
import com.composables.icons.materialsymbols.outlined.Visibility_off
import com.composables.icons.materialsymbols.outlinedfilled.Check_circle

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.iregados.deckarr.api.sonarr.dto.Episode
import com.iregados.deckarr.api.sonarr.dto.Series
import com.iregados.deckarr.core.components.MediaSpecPill
import com.iregados.deckarr.core.theme.successGreen
import com.iregados.deckarr.core.theme.warningYellow
import com.iregados.deckarr.core.util.extension.toFormatedSize
import com.iregados.deckarr.core.util.extension.toFormattedDate
import com.iregados.deckarr.feature.series.series_detail.utils.formatSonarrStatus

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SeriesLibraryCard(
    series: Series,
    episodes: List<Episode>?,
    qualityProfileName: String?,
    modifier: Modifier = Modifier,
) {
    AnimatedVisibility(
        visible = series.id != null,
        modifier = modifier,
        enter = fadeIn(MaterialTheme.motionScheme.defaultEffectsSpec()) +
            expandVertically(MaterialTheme.motionScheme.defaultSpatialSpec()),
        exit = fadeOut(MaterialTheme.motionScheme.fastEffectsSpec()) +
            shrinkVertically(MaterialTheme.motionScheme.defaultSpatialSpec()),
    ) {
        val regularEpisodes = episodes?.filter { it.seasonNumber > 0L }
        val episodeCount = series.statistics.episodeCount
            .takeIf { it > 0L }
            ?: regularEpisodes?.size?.toLong()
            ?: 0L
        val episodeFileCount = series.statistics.episodeFileCount
            .takeIf { it > 0L }
            ?: regularEpisodes?.count { it.hasFile }?.toLong()
            ?: 0L
        val isComplete = episodeCount > 0L && episodeFileCount >= episodeCount
        val hasAnyFile = episodeFileCount > 0L

        val successColor = MaterialTheme.colorScheme.successGreen
        val warningColor = MaterialTheme.colorScheme.warningYellow
        val badgeColor = when {
            isComplete -> successColor
            hasAnyFile -> MaterialTheme.colorScheme.primary
            else -> warningColor
        }

        val episodeStatusLabel = when {
            isComplete -> "All $episodeFileCount/$episodeCount episodes"
            episodeCount > 0L -> "$episodeFileCount/$episodeCount episodes"
            hasAnyFile -> "$episodeFileCount downloaded"
            else -> "No episodes yet"
        }
        val addedLabel = series.added.toFormattedDate()
            .takeIf { it != "Unknown" }
            ?.let { "Added $it" }
        val subtitle = listOfNotNull(episodeStatusLabel, addedLabel).joinToString(" · ")

        val resolvedQuality = qualityProfileName
            ?: series.qualityProfileId.takeIf { it > 0L }?.let { "Profile #$it" }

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
                        color = badgeColor.copy(alpha = 0.16f),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (hasAnyFile) {
                                    MaterialSymbols.OutlinedFilled.Check_circle
                                } else {
                                    MaterialSymbols.Outlined.Do_not_disturb_on
                                },
                                contentDescription = null,
                                modifier = Modifier.size(20.dp),
                                tint = badgeColor,
                            )
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = "In Sonarr",
                            style = MaterialTheme.typography.titleMediumEmphasized,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                    MediaSpecPill(
                        text = if (series.monitored) "Monitored" else "Unmonitored",
                        icon = if (series.monitored) {
                            MaterialSymbols.Outlined.Visibility
                        } else {
                            MaterialSymbols.Outlined.Visibility_off
                        },
                        containerColor = if (series.monitored) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerHighest
                        },
                        contentColor = if (series.monitored) {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                    )
                }

                if (episodeCount > 0L) {
                    LinearProgressIndicator(
                        progress = {
                            (episodeFileCount.toFloat() / episodeCount.toFloat()).coerceIn(0f, 1f)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp),
                        color = if (isComplete) successColor else MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                    )
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    resolvedQuality?.let { quality ->
                        MediaSpecPill(text = quality)
                    }
                    series.seriesType.takeIf { it.isNotBlank() }?.let { seriesType ->
                        MediaSpecPill(
                            text = formatSonarrStatus(seriesType),
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        )
                    }
                    if (series.statistics.sizeOnDisk > 0L) {
                        MediaSpecPill(
                            text = series.statistics.sizeOnDisk.toFormatedSize(),
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                            contentColor = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    if (episodeCount > 0L && !isComplete) {
                        val percent = ((episodeFileCount * 100) / episodeCount).coerceIn(0L, 100L)
                        MediaSpecPill(
                            text = "$percent%",
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    }
                }

                SeriesLibraryPathDetails(series = series)
            }
        }
    }
}
