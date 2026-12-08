package com.iregados.deckarr.feature.search.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.iregados.deckarr.api.common.dto.CoverType
import com.iregados.deckarr.api.radarr.dto.Movie
import com.iregados.deckarr.core.util.extension.toHourAndMinute
import deckarr.feature.search.generated.resources.Res
import deckarr.feature.search.generated.resources.radarr
import org.jetbrains.compose.resources.vectorResource

@Composable
fun MoviesListResult(
    movies: List<Movie>?,
    query: String,
    onRetry: () -> Unit,
    onSelect: (movie: Movie) -> Unit,
    modifier: Modifier = Modifier,
    error: String? = null,
) {
    val radarrIcon = vectorResource(Res.drawable.radarr)

    SearchResultList(
        items = movies,
        query = query,
        sectionTitle = "Movies",
        emptyItemLabel = "movies",
        error = error,
        onRetry = onRetry,
        itemKey = { movie -> movie.tmdbId },
        itemContent = { movie, shape ->
            val metadata = listOfNotNull(
                movie.year.takeIf { it > 0L }?.toString(),
                movie.runtime.takeIf { it > 0L }?.toHourAndMinute(),
                movie.ratings?.imdb?.value?.takeIf { it > 0.0 }?.let { "IMDb $it" },
            ).joinToString(" · ")

            SearchResultItem(
                title = movie.title,
                posterUrl = movie.images
                    .firstOrNull { it.coverType == CoverType.Poster }
                    ?.remoteUrl
                    .orEmpty(),
                metadata = metadata,
                overview = movie.overview,
                inLibrary = movie.id != null,
                serviceIcon = radarrIcon,
                serviceContentDescription = "Radarr",
                shape = shape,
                onClick = { onSelect(movie) },
            )
        },
        modifier = modifier,
    )
}
