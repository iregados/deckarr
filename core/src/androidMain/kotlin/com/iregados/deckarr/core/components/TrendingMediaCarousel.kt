package com.iregados.deckarr.core.components

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.carousel.CarouselItemScope
import androidx.compose.material3.carousel.HorizontalCenteredHeroCarousel
import androidx.compose.material3.carousel.rememberCarouselState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
import androidx.compose.ui.unit.dp

private val CarouselHeight = 210.dp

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
    if (isLoading && items.isEmpty()) {
        TrendingMediaCarouselSkeleton(
            carouselHeight = CarouselHeight,
            modifier = modifier,
        )
        return
    }

    if (items.isEmpty()) return

    val carouselState = rememberCarouselState { items.size }
    val surfaceColor = MaterialTheme.colorScheme.surface
    val scrimBrush = remember(surfaceColor) {
        Brush.verticalGradient(
            colorStops = arrayOf(
                0.4f to Color.Transparent,
                0.75f to surfaceColor.copy(alpha = 0.7f),
                1f to surfaceColor.copy(alpha = 0.92f),
            )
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
                style = MaterialTheme.typography.titleLargeEmphasized,
                color = MaterialTheme.colorScheme.onSurface,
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
                val moved = (change.position - down.position).getDistance() > viewConfiguration.touchSlop
                if (moved || event.changes.count { it.pressed } > 1) break
                if (change.changedToUpIgnoreConsumed()) {
                    onClick()
                    break
                }
                if (!change.pressed) break
            }
        }
    }
