package com.iregados.deckarr.feature.series.series_detail.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.outlined.Do_not_disturb_on
import com.composables.icons.materialsymbols.outlinedfilled.Check_circle
import com.composables.icons.materialsymbols.outlinedfilled.Expand_more
import com.iregados.deckarr.api.sonarr.dto.Episode
import com.iregados.deckarr.core.components.MediaSearchActionsRow
import com.iregados.deckarr.core.components.MediaSpecPill
import com.iregados.deckarr.core.theme.successGreen
import com.iregados.deckarr.core.theme.warningYellow
import com.iregados.deckarr.core.util.extension.toFormattedDate
import com.iregados.deckarr.core.util.extension.toHourAndMinute
import kotlinx.datetime.TimeZoneContext
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock
import kotlin.time.Instant

@Composable
fun SeasonEpisodeRow(
    episode: Episode,
    expanded: Boolean,
    onToggleExpanded: () -> Unit,
    onSearchClick: () -> Unit,
    modifier: Modifier = Modifier,
    showSubtitlesButton: Boolean = false,
    onSearchSubtitlesClick: () -> Unit = {},
) {
    val airDateText = episode.airDate.toFormattedDate().takeIf { it != "Unknown" }
    val runtimeText = episode.runtime?.takeIf { it > 0L }?.toHourAndMinute()
    val metaText = listOfNotNull(airDateText, runtimeText).joinToString(" · ")
    val chevronRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
        label = "episodeChevronRotation",
    )

    Surface(
        onClick = onToggleExpanded,
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize(MaterialTheme.motionScheme.defaultSpatialSpec()),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                MediaSpecPill(
                    text = "E${episode.episodeNumber.toString().padStart(2, '0')}",
                    containerColor = if (episode.hasFile) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerHighest
                    },
                    contentColor = if (episode.hasFile) {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                )

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = episode.title?.takeIf { it.isNotBlank() } ?: "Untitled",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = if (expanded) Int.MAX_VALUE else 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (metaText.isNotEmpty()) {
                        Text(
                            text = metaText,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    when {
                        episode.hasFile -> {
                            Icon(
                                imageVector = MaterialSymbols.OutlinedFilled.Check_circle,
                                contentDescription = "Downloaded",
                                modifier = Modifier.size(18.dp),
                                tint = MaterialTheme.colorScheme.successGreen,
                            )
                        }

                        episode.airDate?.takeIf { it.isNotBlank() }.hasDatePassed() -> {
                            Icon(
                                imageVector = MaterialSymbols.Outlined.Do_not_disturb_on,
                                contentDescription = "Missing",
                                modifier = Modifier.size(18.dp),
                                tint = MaterialTheme.colorScheme.error,
                            )
                        }

                        else -> {
                            Icon(
                                imageVector = MaterialSymbols.Outlined.Do_not_disturb_on,
                                contentDescription = "Unaired",
                                modifier = Modifier.size(18.dp),
                                tint = MaterialTheme.colorScheme.warningYellow,
                            )
                        }
                    }

                    Icon(
                        imageVector = MaterialSymbols.OutlinedFilled.Expand_more,
                        contentDescription = if (expanded) {
                            "Collapse episode actions"
                        } else {
                            "Expand episode actions"
                        },
                        modifier = Modifier
                            .size(20.dp)
                            .rotate(chevronRotation),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            AnimatedVisibility(
                visible = expanded,
                enter = fadeIn(MaterialTheme.motionScheme.defaultEffectsSpec()) +
                    expandVertically(MaterialTheme.motionScheme.defaultSpatialSpec()),
                exit = fadeOut(MaterialTheme.motionScheme.fastEffectsSpec()) +
                    shrinkVertically(MaterialTheme.motionScheme.defaultSpatialSpec()),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 12.dp, end = 12.dp, bottom = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    episode.overview?.trim()?.takeIf { it.isNotEmpty() }?.let { overview ->
                        Text(
                            text = overview,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                    MediaSearchActionsRow(
                        onSearchReleasesClick = onSearchClick,
                        showSubtitlesButton = showSubtitlesButton,
                        onSearchSubtitlesClick = onSearchSubtitlesClick,
                    )
                }
            }
        }
    }
}

private fun String?.hasDatePassed(): Boolean {
    return this?.let {
        val instantString = when {
            it.contains("T") && it.contains("Z") -> it
            it.contains("T") -> "${it}Z"
            else -> "${it}T00:00:00Z"
        }
        val date = Instant.parse(instantString)
            .toLocalDateTime(TimeZoneContext.System.currentTimeZone())
            .date
        val today =
            Clock.System.now().toLocalDateTime(TimeZoneContext.System.currentTimeZone()).date
        date < today
    } ?: false
}
