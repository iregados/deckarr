package com.iregados.deckarr.feature.series.series_detail.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.iregados.deckarr.api.common.dto.CoverType
import com.iregados.deckarr.api.sonarr.dto.Series
import com.iregados.deckarr.core.components.CustomAsyncImage
import com.iregados.deckarr.core.util.extension.sharedImageElement

private const val POSTER_ASPECT_RATIO = 0.667f

@Composable
fun SeriesDetailHeader(
    modifier: Modifier = Modifier,
    series: Series,
    paddingValues: PaddingValues,
    onPosterClick: (imageUrl: String, contentDescription: String, aspectRatio: Float) -> Unit,
) {
    val topPadding = paddingValues.calculateTopPadding()
    val height = topPadding + 210.dp
    val posterUrl = series.images.firstOrNull { it.coverType == CoverType.Poster }?.remoteUrl.orEmpty()
    val backgroundColor = MaterialTheme.colorScheme.background

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
    ) {
        CustomAsyncImage(
            modifier = Modifier.fillMaxSize(),
            model = series.images.firstOrNull { it.coverType == CoverType.FanArt }?.remoteUrl ?: "",
            contentDescription = series.title,
            contentScale = ContentScale.Crop
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to backgroundColor.copy(alpha = 0f),
                        0.30f to backgroundColor.copy(alpha = 0f),
                        0.45f to backgroundColor.copy(alpha = 0.06f),
                        0.62f to backgroundColor.copy(alpha = 0.26f),
                        0.76f to backgroundColor.copy(alpha = 0.60f),
                        0.88f to backgroundColor.copy(alpha = 0.90f),
                        0.97f to backgroundColor,
                        1.0f to backgroundColor,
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
            verticalAlignment = Alignment.Bottom
        ) {
            CustomAsyncImage(
                modifier = Modifier
                    .sharedImageElement(posterUrl)
                    .height(150.dp)
                    .aspectRatio(POSTER_ASPECT_RATIO)
                    .clip(MaterialTheme.shapes.large)
                    .clickable(enabled = posterUrl.isNotBlank()) {
                        onPosterClick(posterUrl, series.title, POSTER_ASPECT_RATIO)
                    },
                model = posterUrl,
                contentDescription = series.title
            )

            Text(
                text = series.title,
                style = MaterialTheme.typography.headlineMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}