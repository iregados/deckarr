package com.iregados.deckarr.feature.movies.movie_detail.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.iregados.deckarr.api.radarr.dto.Ratings
import com.iregados.deckarr.core.components.MediaDetailTile
import com.iregados.deckarr.core.util.extension.round
import com.iregados.deckarr.core.util.extension.toCompactCount

private const val MAX_STATIC_RATING_CARDS = 3
private const val VISIBLE_SCROLLABLE_RATING_CARDS = 3.15f
private val RATING_CARD_SPACING = 8.dp
private val MIN_SCROLLABLE_RATING_CARD_WIDTH = 112.dp

private data class RatingEntry(
    val label: String,
    val value: String,
    val supportingText: String,
)

@Composable
fun MovieRatingsSection(
    ratings: Ratings?,
    modifier: Modifier = Modifier,
) {
    val entries = remember(ratings) { buildRatingEntries(ratings) }
    if (entries.isEmpty()) return

    if (entries.size <= MAX_STATIC_RATING_CARDS) {
        Row(
            modifier = modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Max),
            horizontalArrangement = Arrangement.spacedBy(RATING_CARD_SPACING),
        ) {
            entries.forEach { entry ->
                MediaDetailTile(
                    label = entry.label,
                    value = entry.value,
                    supportingText = entry.supportingText,
                    reserveSupportingTextSpace = true,
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                )
            }
        }
    } else {
        BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
            val cardWidth = (
                    (maxWidth - RATING_CARD_SPACING * MAX_STATIC_RATING_CARDS) /
                            VISIBLE_SCROLLABLE_RATING_CARDS
                    ).coerceAtLeast(MIN_SCROLLABLE_RATING_CARD_WIDTH)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(RATING_CARD_SPACING),
            ) {
                entries.forEach { entry ->
                    MediaDetailTile(
                        label = entry.label,
                        value = entry.value,
                        supportingText = entry.supportingText,
                        reserveSupportingTextSpace = true,
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier
                            .width(cardWidth)
                            .fillMaxHeight(),
                    )
                }
            }
        }
    }
}

private fun buildRatingEntries(ratings: Ratings?): List<RatingEntry> {
    if (ratings == null) return emptyList()

    return buildList {
        ratings.imdb?.takeIf { it.value > 0.0 }?.let { imdb ->
            add(
                RatingEntry(
                    label = "IMDb",
                    value = "${imdb.value.toFloat().round(1)}/10",
                    supportingText = formatRatingSupportingText(
                        votes = imdb.votes,
                        type = imdb.type,
                    ),
                )
            )
        }
        ratings.tmdb?.takeIf { it.value > 0.0 }?.let { tmdb ->
            add(
                RatingEntry(
                    label = "TMDB",
                    value = "${tmdb.value.toFloat().round(1)}/10",
                    supportingText = formatRatingSupportingText(
                        votes = tmdb.votes,
                        type = tmdb.type,
                    ),
                )
            )
        }
        ratings.rottenTomatoes?.takeIf { it.value > 0L }?.let { rt ->
            add(
                RatingEntry(
                    label = "Rotten Tomatoes",
                    value = "${rt.value}%",
                    supportingText = formatRatingSupportingText(
                        votes = rt.votes,
                        type = rt.type,
                    ),
                )
            )
        }
        ratings.metacritic?.takeIf { it.value > 0L }?.let { mc ->
            add(
                RatingEntry(
                    label = "Metacritic",
                    value = "${mc.value}/100",
                    supportingText = formatRatingSupportingText(
                        votes = mc.votes,
                        type = mc.type,
                    ),
                )
            )
        }
        ratings.trakt?.takeIf { it.value > 0.0 }?.let { trakt ->
            add(
                RatingEntry(
                    label = "Trakt",
                    value = "${trakt.value.toFloat().round(1)}/10",
                    supportingText = formatRatingSupportingText(
                        votes = trakt.votes,
                        type = trakt.type,
                    ),
                )
            )
        }
    }
}

private fun formatRatingSupportingText(
    votes: Long,
    type: String,
): String {
    if (votes > 0L) return "${votes.toCompactCount()} votes"

    return when (type.trim().lowercase()) {
        "critic" -> "Critics"
        "user" -> "Rating"
        else -> "Rating"
    }
}
