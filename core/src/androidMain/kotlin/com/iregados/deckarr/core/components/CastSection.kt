package com.iregados.deckarr.core.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Person
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.iregados.deckarr.api.tmdb.dto.TmdbCastMember

@Composable
fun CastSection(
    cast: List<TmdbCastMember>,
    isLoading: Boolean,
    onPersonClick: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        MediaListHeader(
            title = "Cast",
            enabled = false,
            onClick = {},
        )

        when {
            isLoading && cast.isEmpty() -> MediaListSkeleton()
            cast.isEmpty() -> EmptyListPlaceholder(
                message = "No cast available",
                icon = Icons.Outlined.Person,
            )

            else -> {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(
                        items = cast,
                        key = { it.id },
                    ) { castMember ->
                        CastCard(
                            modifier = Modifier
                                .height(120.dp)
                                .width(200.dp),
                            castMember = castMember,
                            onClick = { onPersonClick(castMember.id) },
                        )
                    }
                }
            }
        }
    }
}
