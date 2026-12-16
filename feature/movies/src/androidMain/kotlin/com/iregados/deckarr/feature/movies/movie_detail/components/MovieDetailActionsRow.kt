package com.iregados.deckarr.feature.movies.movie_detail.components

import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.net.toUri
import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.outlinedfilled.Add
import com.composables.icons.materialsymbols.outlinedfilled.Delete
import com.composables.icons.materialsymbols.outlinedfilled.Search
import com.iregados.deckarr.api.radarr.dto.Movie
import com.iregados.deckarr.core.components.ExpressiveActionButtonGroup
import com.iregados.deckarr.core.components.ExpressiveActionButtonItem
import com.iregados.deckarr.core.components.ExpressiveActionButtonStyle
import deckarr.feature.movies.generated.resources.Res
import deckarr.feature.movies.generated.resources.imdb_mono
import deckarr.feature.movies.generated.resources.youtube
import org.jetbrains.compose.resources.vectorResource

@Composable
fun MovieDetailActionsRow(
    movie: Movie,
    isAdding: Boolean,
    isRemoving: Boolean,
    onSearchReleaseClick: () -> Unit,
    onAddClick: () -> Unit,
    onRemoveClick: () -> Unit,
    modifier: Modifier = Modifier,
    isRadarrConfigured: Boolean = true,
) {
    val context = LocalContext.current
    val youtubeIcon = vectorResource(Res.drawable.youtube)
    val imdbIcon = vectorResource(Res.drawable.imdb_mono)

    val items = buildList {
        add(
            ExpressiveActionButtonItem(
                icon = youtubeIcon,
                contentDescription = "Watch trailer",
                enabled = movie.youTubeTrailerId.isNotBlank(),
                onClick = {
                    Intent(
                        Intent.ACTION_VIEW,
                        "https://www.youtube.com/watch?v=${movie.youTubeTrailerId}".toUri()
                    ).apply {
                        context.startActivity(this)
                    }
                },
            )
        )

        add(
            ExpressiveActionButtonItem(
                icon = imdbIcon,
                contentDescription = "Open on IMDb",
                enabled = !movie.imdbId.isNullOrBlank(),
                onClick = {
                    Intent(
                        Intent.ACTION_VIEW,
                        "https://www.imdb.com/title/${movie.imdbId}".toUri()
                    ).apply {
                        context.startActivity(this)
                    }
                },
            )
        )

        if (isRadarrConfigured) {
            if (movie.id != null) {
                add(
                    ExpressiveActionButtonItem(
                        icon = MaterialSymbols.OutlinedFilled.Search,
                        contentDescription = "Search releases",
                        onClick = onSearchReleaseClick,
                    )
                )

                add(
                    ExpressiveActionButtonItem(
                        icon = MaterialSymbols.OutlinedFilled.Delete,
                        contentDescription = "Delete movie",
                        isLoading = isRemoving,
                        style = ExpressiveActionButtonStyle.Destructive,
                        onClick = onRemoveClick,
                    )
                )
            } else {
                add(
                    ExpressiveActionButtonItem(
                        icon = MaterialSymbols.OutlinedFilled.Add,
                        contentDescription = "Add movie",
                        isLoading = isAdding,
                        style = ExpressiveActionButtonStyle.Primary,
                        onClick = onAddClick,
                    )
                )
            }
        }
    }

    ExpressiveActionButtonGroup(
        items = items,
        modifier = modifier,
    )
}