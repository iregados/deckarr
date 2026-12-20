package com.iregados.deckarr.feature.series.series_detail.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavKey
import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.outlinedfilled.Expand_more
import com.composables.icons.materialsymbols.outlinedfilled.Search
import com.iregados.deckarr.api.sonarr.dto.Episode
import com.iregados.deckarr.api.sonarr.dto.Season
import com.iregados.deckarr.core.components.MediaSpecPill
import com.iregados.deckarr.core.theme.successGreen
import com.iregados.deckarr.core.util.extension.toFormatedSize
import com.iregados.deckarr.feature.series.search_series_release.navigation.keys.SearchSeriesReleaseKey
import com.iregados.deckarr.feature.series.search_series_release.navigation.keys.SearchSeriesReleaseParams

@Composable
fun EpisodeBySeasonList(
    episodes: List<Episode>,
    seasons: List<Season> = emptyList(),
    navigateMainTo: (NavKey) -> Unit,
    modifier: Modifier = Modifier,
    isBazarrConfigured: Boolean = false,
    onSearchEpisodeSubtitlesClick: (seriesId: Long, episodeId: Long) -> Unit = { _, _ -> },
) {
    if (episodes.isEmpty()) return

    val episodesBySeason = remember(episodes) {
        episodes
            .sortedByDescending { it.seasonNumber }
            .groupBy { it.seasonNumber }
    }
    val seasonsByNumber = remember(seasons) {
        seasons.associateBy { it.seasonNumber }
    }
    val expandedSeasons = remember { mutableStateMapOf<Long, Boolean>() }
    var expandedEpisodeId by remember { mutableStateOf<Long?>(null) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Seasons",
                style = MaterialTheme.typography.titleMediumEmphasized,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = "${episodesBySeason.size} ${if (episodesBySeason.size == 1) "season" else "seasons"}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        episodesBySeason.forEach { [seasonNumber, seasonEpisodes] ->
            val expanded = expandedSeasons[seasonNumber] ?: false
            val seasonInfo = seasonsByNumber[seasonNumber]
            val totalEpisodes = seasonEpisodes.size
            val downloadedEpisodes = seasonEpisodes.count { it.hasFile }
            val isSeasonComplete = totalEpisodes > 0 && downloadedEpisodes >= totalEpisodes
            val chevronRotation by animateFloatAsState(
                targetValue = if (expanded) 180f else 0f,
                animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
                label = "seasonChevronRotation",
            )

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .animateContentSize(MaterialTheme.motionScheme.defaultSpatialSpec()),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                val nextExpanded = !expanded
                                expandedSeasons[seasonNumber] = nextExpanded
                                if (!nextExpanded && seasonEpisodes.any { it.id == expandedEpisodeId }) {
                                    expandedEpisodeId = null
                                }
                            }
                            .padding(start = 16.dp, top = 12.dp, end = 8.dp, bottom = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = if (seasonNumber == 0L) "Specials" else "Season $seasonNumber",
                                style = MaterialTheme.typography.titleSmallEmphasized,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                MediaSpecPill(
                                    text = "$downloadedEpisodes/$totalEpisodes",
                                    containerColor = when {
                                        isSeasonComplete ->
                                            MaterialTheme.colorScheme.successGreen.copy(alpha = 0.16f)

                                        downloadedEpisodes > 0 ->
                                            MaterialTheme.colorScheme.primaryContainer

                                        else -> MaterialTheme.colorScheme.surfaceContainerHighest
                                    },
                                    contentColor = when {
                                        isSeasonComplete -> MaterialTheme.colorScheme.successGreen
                                        downloadedEpisodes > 0 ->
                                            MaterialTheme.colorScheme.onPrimaryContainer

                                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                )
                                val seasonSize = seasonInfo?.statistics?.sizeOnDisk ?: 0L
                                if (seasonSize > 0L) {
                                    MediaSpecPill(text = seasonSize.toFormatedSize())
                                }
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = {
                                    seasonEpisodes.firstOrNull()?.seriesId?.let { seriesId ->
                                        navigateMainTo(
                                            SearchSeriesReleaseKey(
                                                SearchSeriesReleaseParams.BySeriesAndSeason(
                                                    seriesId = seriesId,
                                                    seasonNumber = seasonNumber,
                                                )
                                            )
                                        )
                                    }
                                },
                            ) {
                                Icon(
                                    imageVector = MaterialSymbols.OutlinedFilled.Search,
                                    contentDescription = "Search season releases",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Icon(
                                imageVector = MaterialSymbols.OutlinedFilled.Expand_more,
                                contentDescription = if (expanded) "Collapse" else "Expand",
                                modifier = Modifier
                                    .padding(end = 8.dp)
                                    .rotate(chevronRotation),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    AnimatedVisibility(
                        visible = expanded,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically(),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 12.dp, end = 12.dp, bottom = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            seasonEpisodes.sortedBy { it.episodeNumber }.forEach { episode ->
                                SeasonEpisodeRow(
                                    episode = episode,
                                    expanded = expandedEpisodeId == episode.id,
                                    onToggleExpanded = {
                                        expandedEpisodeId = if (expandedEpisodeId == episode.id) {
                                            null
                                        } else {
                                            episode.id
                                        }
                                    },
                                    onSearchClick = {
                                        navigateMainTo(
                                            SearchSeriesReleaseKey(
                                                SearchSeriesReleaseParams.ByEpisode(episode.id)
                                            )
                                        )
                                    },
                                    showSubtitlesButton = isBazarrConfigured && episode.hasFile,
                                    onSearchSubtitlesClick = {
                                        onSearchEpisodeSubtitlesClick(episode.seriesId, episode.id)
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
