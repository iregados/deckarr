package com.iregados.deckarr.feature.series.series_detail.components

import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.net.toUri
import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.outlinedfilled.Add
import com.composables.icons.materialsymbols.outlinedfilled.Delete
import com.iregados.deckarr.api.sonarr.dto.Series
import com.iregados.deckarr.core.components.ExpressiveActionButtonGroup
import com.iregados.deckarr.core.components.ExpressiveActionButtonItem
import com.iregados.deckarr.core.components.ExpressiveActionButtonStyle
import deckarr.feature.series.generated.resources.Res
import deckarr.feature.series.generated.resources.imdb_mono
import org.jetbrains.compose.resources.vectorResource

@Composable
fun SeriesDetailActionsRow(
    series: Series,
    isAdding: Boolean,
    isRemoving: Boolean,
    onAddClick: () -> Unit,
    onRemoveClick: () -> Unit,
    modifier: Modifier = Modifier,
    isSonarrConfigured: Boolean = true,
) {
    val context = LocalContext.current
    val imdbIcon = vectorResource(Res.drawable.imdb_mono)

    val items = buildList {
        add(
            ExpressiveActionButtonItem(
                icon = imdbIcon,
                contentDescription = "Open on IMDb",
                enabled = !series.imdbId.isNullOrBlank(),
                onClick = {
                    Intent(
                        Intent.ACTION_VIEW,
                        "https://www.imdb.com/title/${series.imdbId}".toUri()
                    ).apply {
                        context.startActivity(this)
                    }
                },
            )
        )

        if (isSonarrConfigured) {
            if (series.id != null) {
                add(
                    ExpressiveActionButtonItem(
                        icon = MaterialSymbols.OutlinedFilled.Delete,
                        contentDescription = "Delete series",
                        isLoading = isRemoving,
                        style = ExpressiveActionButtonStyle.Destructive,
                        onClick = onRemoveClick,
                    )
                )
            } else {
                add(
                    ExpressiveActionButtonItem(
                        icon = MaterialSymbols.OutlinedFilled.Add,
                        contentDescription = "Add series",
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