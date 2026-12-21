package com.iregados.deckarr.core.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.carousel.CarouselItemScope
import androidx.compose.material3.carousel.HorizontalCenteredHeroCarousel
import androidx.compose.material3.carousel.rememberCarouselState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.changedToUpIgnoreConsumed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.iregados.deckarr.core.theme.onScrim
import com.iregados.deckarr.core.util.LocalAmbientImageUpdater
import kotlinx.coroutines.flow.distinctUntilChanged

private val CarouselHeight = 210.dp
private val PeekingSkeletonWidth = 48.dp

@Composable
fun <T> TrendingMediaCarousel(
    items: List<T>,
    isLoading: Boolean,
    itemKey: (T) -> Any,
    itemTitle: (T) -> String,
    itemImageUrl: (T) -> String,
    onItemClick: (T) -> Unit,
    modifier: Modifier = Modifier,
) {
    val setAmbientImageUrl = LocalAmbientImageUpdater.current

    if (items.isEmpty()) {
        if (setAmbientImageUrl != null) {
            LaunchedEffect(setAmbientImageUrl) { setAmbientImageUrl(null) }
        }
        if (isLoading) {
            TrendingMediaCarouselSkeleton(
                carouselHeight = CarouselHeight,
                modifier = modifier,
            )
        }
        return
    }

    val carouselState = rememberCarouselState { items.size }
    if (setAmbientImageUrl != null) {
        val currentItems by rememberUpdatedState(items)
        val currentItemImageUrl by rememberUpdatedState(itemImageUrl)
        LaunchedEffect(carouselState, setAmbientImageUrl) {
            snapshotFlow {
                currentItems.getOrNull(carouselState.currentItem)
                    ?.let(currentItemImageUrl)
                    ?.takeIf { it.isNotBlank() }
            }
                .distinctUntilChanged()
                .collect(setAmbientImageUrl)
        }
    }
    val scrimColor = MaterialTheme.colorScheme.scrim
    val scrimBrush = remember(scrimColor) {
        Brush.verticalGradient(
            colorStops = arrayOf(
                0.0f to scrimColor.copy(alpha = 0f),
                0.28f to scrimColor.copy(alpha = 0f),
                0.45f to scrimColor.copy(alpha = 0.16f),
                0.60f to scrimColor.copy(alpha = 0.48f),
                0.75f to scrimColor.copy(alpha = 0.74f),
                0.88f to scrimColor.copy(alpha = 0.86f),
                1.0f to scrimColor.copy(alpha = 0.90f),
            )
        )
    }
    val baseTitleStyle = MaterialTheme.typography.titleLargeEmphasized
    val titleStyle = remember(baseTitleStyle, scrimColor) {
        baseTitleStyle.copy(
            shadow = Shadow(
                color = scrimColor.copy(alpha = 0.55f),
                offset = Offset(0f, 2f),
                blurRadius = 8f,
            ),
        )
    }

    HorizontalCenteredHeroCarousel(
        state = carouselState,
        modifier = modifier
            .fillMaxWidth()
            .height(CarouselHeight),
        itemSpacing = 8.dp,
        contentPadding = PaddingValues(horizontal = 16.dp),
    ) { index ->
        val item = items[index]
        val title = itemTitle(item)
        val currentOnClick by rememberUpdatedState({ onItemClick(item) })

        Box(
            modifier = Modifier
                .fillMaxSize()
                .maskClip(MaterialTheme.shapes.extraLarge)
                .carouselItemClickable(
                    carouselItemScope = this,
                    key = itemKey(item),
                    label = title,
                    onClick = { currentOnClick() },
                ),
        ) {
            CustomAsyncImage(
                modifier = Modifier.fillMaxSize(),
                model = itemImageUrl(item),
                contentDescription = title,
                contentScale = ContentScale.Crop,
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(scrimBrush),
            )

            Text(
                text = title,
                style = titleStyle,
                color = MaterialTheme.colorScheme.onScrim,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(16.dp)
                    .graphicsLayer {
                        val range = carouselItemDrawInfo.maxSize - carouselItemDrawInfo.minSize
                        val fraction = if (range <= 1f) {
                            1f
                        } else {
                            ((carouselItemDrawInfo.size - carouselItemDrawInfo.minSize) / range)
                                .coerceIn(0f, 1f)
                        }
                        alpha = ((fraction - 0.5f) * 2f).coerceIn(0f, 1f)
                    },
            )
        }
    }
}

private fun Modifier.carouselItemClickable(
    carouselItemScope: CarouselItemScope,
    key: Any,
    label: String,
    onClick: () -> Unit,
): Modifier = this
    .semantics(mergeDescendants = true) {
        role = Role.Button
        onClick(label = label) {
            onClick.invoke()
            true
        }
    }
    .pointerInput(key) {
        awaitEachGesture {
            val down = awaitFirstDown(
                requireUnconsumed = false,
                pass = PointerEventPass.Initial,
            )
            val maskRect = carouselItemScope.carouselItemDrawInfo.maskRect
            if (!maskRect.isEmpty && !maskRect.contains(down.position)) {
                return@awaitEachGesture
            }

            while (true) {
                val event = awaitPointerEvent(PointerEventPass.Initial)
                val change = event.changes.firstOrNull { it.id == down.id } ?: break
                val moved =
                    (change.position - down.position).getDistance() > viewConfiguration.touchSlop
                if (moved || event.changes.count { it.pressed } > 1) break
                if (change.changedToUpIgnoreConsumed()) {
                    onClick()
                    break
                }
                if (!change.pressed) break
            }
        }
    }

@Composable
private fun TrendingMediaCarouselSkeleton(
    carouselHeight: Dp,
    modifier: Modifier = Modifier,
) {
    val transition = rememberInfiniteTransition(label = "trendingCarouselShimmer")
    val shimmerOffsetState = transition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "shimmerOffset",
    )
    val baseColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
    val highlightColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.16f)
    val shimmerColors = remember(baseColor, highlightColor) {
        listOf(baseColor, highlightColor, baseColor)
    }
    val shimmerOffset = remember(shimmerOffsetState) { { shimmerOffsetState.value } }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(carouselHeight)
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .clip(MaterialTheme.shapes.extraLarge)
                .background(MaterialTheme.colorScheme.surfaceContainerLow)
                .shimmerBackground(shimmerColors, shimmerOffset),
        )
        Box(
            modifier = Modifier
                .width(PeekingSkeletonWidth)
                .fillMaxHeight()
                .clip(MaterialTheme.shapes.extraLarge)
                .background(MaterialTheme.colorScheme.surfaceContainerLow)
                .shimmerBackground(shimmerColors, shimmerOffset),
        )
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
