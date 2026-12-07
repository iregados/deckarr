package com.iregados.deckarr.feature.person.components

import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.outlined.Person

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.iregados.deckarr.api.tmdb.dto.TmdbPerson
import com.iregados.deckarr.core.components.CustomAsyncImage
import com.iregados.deckarr.core.util.extension.sharedImageElement

private const val PHOTO_ASPECT_RATIO = 0.667f

@Composable
fun PersonDetailHeader(
    person: TmdbPerson,
    paddingValues: PaddingValues,
    modifier: Modifier = Modifier,
    onPhotoClick: (imageUrl: String, contentDescription: String, aspectRatio: Float) -> Unit,
) {
    val topPadding = paddingValues.calculateTopPadding()
    val height = topPadding + 210.dp

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.surfaceContainerHighest,
                            MaterialTheme.colorScheme.surface,
                        )
                    )
                )
        )

        Row(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(top = topPadding)
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            if (person.profileUrl.isBlank()) {
                Surface(
                    modifier = Modifier
                        .height(150.dp)
                        .aspectRatio(PHOTO_ASPECT_RATIO)
                        .clip(MaterialTheme.shapes.large),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = MaterialSymbols.Outlined.Person,
                            contentDescription = person.name,
                            modifier = Modifier.size(48.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            } else {
                CustomAsyncImage(
                    modifier = Modifier
                        .sharedImageElement(person.profileUrl)
                        .height(150.dp)
                        .aspectRatio(PHOTO_ASPECT_RATIO)
                        .clip(MaterialTheme.shapes.large)
                        .clickable {
                            onPhotoClick(person.profileUrl, person.name, PHOTO_ASPECT_RATIO)
                        },
                    model = person.profileUrl,
                    contentDescription = person.name,
                )
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = person.name,
                    style = MaterialTheme.typography.headlineMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                person.knownForDepartment
                    ?.takeIf { it.isNotBlank() }
                    ?.let { department ->
                        Text(
                            text = department,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
            }
        }
    }
}
