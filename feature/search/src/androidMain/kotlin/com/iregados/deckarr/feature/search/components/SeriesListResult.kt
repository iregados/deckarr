package com.iregados.deckarr.feature.search.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.iregados.deckarr.api.common.dto.CoverType
import com.iregados.deckarr.api.sonarr.dto.Series
import deckarr.feature.search.generated.resources.Res
import deckarr.feature.search.generated.resources.sonarr
import org.jetbrains.compose.resources.vectorResource

@Composable
fun SeriesListResult(
    series: List<Series>?,
    query: String,
    onRetry: () -> Unit,
    onSelect: (series: Series) -> Unit,
    modifier: Modifier = Modifier,
    error: String? = null,
) {
    val sonarrIcon = vectorResource(Res.drawable.sonarr)

    SearchResultList(
        items = series,
        query = query,
        sectionTitle = "Series",
        emptyItemLabel = "series",
        error = error,
        onRetry = onRetry,
        itemKey = { item -> item.tvdbId.takeIf { it != 0L } ?: -item.tmdbId },
        itemContent = { item, shape ->
            val metadata = listOfNotNull(
                item.year.takeIf { it > 0L }?.toString(),
                item.statistics.seasonCount.takeIf { it > 0L }?.let { seasons ->
                    if (seasons == 1L) "1 season" else "$seasons seasons"
                },
                item.network?.takeIf { it.isNotBlank() },
            ).joinToString(" · ")

            SearchResultItem(
                title = item.title,
                posterUrl = item.images
                    .firstOrNull { it.coverType == CoverType.Poster }
                    ?.remoteUrl
                    .orEmpty(),
                metadata = metadata,
                overview = item.overview.orEmpty(),
                inLibrary = item.id != null,
                serviceIcon = sonarrIcon,
                serviceContentDescription = "Sonarr",
                shape = shape,
                onClick = { onSelect(item) },
            )
        },
        modifier = modifier,
    )
}
