package com.iregados.deckarr.core.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyHorizontalGrid
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val SkeletonBarShape = RoundedCornerShape(4.dp)
private val MediaCardHeight = 120.dp
private val MediaCardWidth = 200.dp
private val MediaCardSpacing = 8.dp

@Composable
fun MediaListSkeleton(
    modifier: Modifier = Modifier,
    itemCount: Int = 3,
    rows: Int = 1,
) {
    val transition = rememberInfiniteTransition(label = "mediaSkeletonShimmer")
    val shimmerOffsetState = transition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmerOffset"
    )
    val baseColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
    val highlightColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.16f)
    val shimmerColors = remember(baseColor, highlightColor) {
        listOf(baseColor, highlightColor, baseColor)
    }
    val shimmerOffset = remember(shimmerOffsetState) { { shimmerOffsetState.value } }
    val rowCount = rows.coerceAtLeast(1)

    if (rowCount == 1) {
        LazyRow(
            modifier = modifier,
            horizontalArrangement = Arrangement.spacedBy(MediaCardSpacing),
            userScrollEnabled = false
        ) {
            items(itemCount) {
                MediaCardSkeleton(
                    modifier = Modifier
                        .height(MediaCardHeight)
                        .width(MediaCardWidth),
                    shimmerColors = shimmerColors,
                    shimmerOffset = shimmerOffset,
                )
            }
        }
    } else {
        val gridHeight = MediaCardHeight * rowCount + MediaCardSpacing * (rowCount - 1)
        LazyHorizontalGrid(
            rows = GridCells.Fixed(rowCount),
            modifier = modifier
                .fillMaxWidth()
                .height(gridHeight),
            horizontalArrangement = Arrangement.spacedBy(MediaCardSpacing),
            verticalArrangement = Arrangement.spacedBy(MediaCardSpacing),
            userScrollEnabled = false,
        ) {
            items(itemCount) {
                MediaCardSkeleton(
                    modifier = Modifier
                        .height(MediaCardHeight)
                        .width(MediaCardWidth),
                    shimmerColors = shimmerColors,
                    shimmerOffset = shimmerOffset,
                )
            }
        }
    }
}

@Composable
private fun MediaCardSkeleton(
    shimmerColors: List<Color>,
    shimmerOffset: () -> Float,
    modifier: Modifier = Modifier,
) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        )
    ) {
        Row(
            modifier = modifier,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .aspectRatio(0.667f)
                    .shimmerBackground(shimmerColors, shimmerOffset)
            )
            Column(
                modifier = Modifier
                    .fillMaxHeight()
                    .padding(vertical = 8.dp)
                    .padding(end = 8.dp)
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.9f)
                        .height(14.dp)
                        .clip(SkeletonBarShape)
                        .shimmerBackground(shimmerColors, shimmerOffset)
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.6f)
                        .height(14.dp)
                        .clip(SkeletonBarShape)
                        .shimmerBackground(shimmerColors, shimmerOffset)
                )
                Spacer(modifier = Modifier.weight(1f))
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.35f)
                        .height(12.dp)
                        .clip(SkeletonBarShape)
                        .shimmerBackground(shimmerColors, shimmerOffset)
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.5f)
                        .height(14.dp)
                        .clip(SkeletonBarShape)
                        .shimmerBackground(shimmerColors, shimmerOffset)
                )
            }
        }
    }
}

private fun Modifier.shimmerBackground(
    colors: List<Color>,
    shimmerOffset: () -> Float,
): Modifier = drawBehind {
    val offset = shimmerOffset()
    drawRect(
        brush = Brush.linearGradient(
            colors = colors,
            start = Offset(offset - 300f, 0f),
            end = Offset(offset, 300f),
        )
    )
}