package com.iregados.deckarr.feature.image_viewer.components

import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.outlinedfilled.Broken_image

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImagePainter
import coil3.compose.rememberAsyncImagePainter
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

private const val MIN_DISMISS_SCALE = 0.8f
private val DISMISS_THRESHOLD = 120.dp
private val MIN_FLING_DISMISS_DISTANCE = 24.dp
private val DISMISS_VELOCITY_THRESHOLD = 600.dp

@Composable
fun ZoomableImage(
    modifier: Modifier = Modifier,
    model: String,
    contentDescription: String? = null,
    aspectRatio: Float? = null,
    imageModifier: Modifier = Modifier,
    onDismiss: () -> Unit,
    onDismissProgressChange: (Float) -> Unit = {},
    minScale: Float = 1f,
    maxScale: Float = 5f,
    doubleTapScale: Float = 2.5f,
) {
    val asyncPainter = rememberAsyncImagePainter(model = model)
    val painterState by asyncPainter.state.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val currentOnDismiss by rememberUpdatedState(onDismiss)
    val currentOnDismissProgressChange by rememberUpdatedState(onDismissProgressChange)

    val scale = remember { Animatable(minScale) }
    val offset = remember { Animatable(Offset.Zero, Offset.VectorConverter) }
    val dismissOffset = remember { Animatable(Offset.Zero, Offset.VectorConverter) }
    var imageSize by remember { mutableStateOf(Size.Zero) }
    var viewportSize by remember { mutableStateOf(Size.Zero) }
    var isDismissing by remember { mutableStateOf(false) }

    LaunchedEffect(model) {
        isDismissing = false
        dismissOffset.snapTo(Offset.Zero)
        offset.snapTo(Offset.Zero)
        scale.snapTo(minScale)
    }

    LaunchedEffect(Unit) {
        snapshotFlow { calculateDismissProgress(dismissOffset.value, viewportSize.height) }
            .collect { currentOnDismissProgressChange(it) }
    }

    val transformableState = rememberTransformableState { centroid, zoomChange, panChange, _ ->
        scope.launch {
            if (dismissOffset.value != Offset.Zero) {
                dismissOffset.snapTo(Offset.Zero)
            }
            val newScale = (scale.value * zoomChange).coerceIn(minScale, maxScale)
            val anchor = if (centroid == Offset.Unspecified) {
                Offset.Zero
            } else {
                centroid - Offset(viewportSize.width / 2f, viewportSize.height / 2f)
            }
            val ratio = newScale / scale.value
            offset.snapTo(
                clampOffset(
                    offset = (panChange + anchor) - ((anchor - offset.value) * ratio),
                    scale = newScale,
                    imageSize = imageSize,
                    viewport = viewportSize,
                )
            )
            scale.snapTo(newScale)
        }
    }

    val intrinsicSize = asyncPainter.intrinsicSize
    val resolvedAspectRatio = aspectRatio ?: intrinsicSize
        .takeIf { size ->
            size.minDimension > 0f && size.width.isFinite() && size.height.isFinite()
        }
        ?.let { it.width / it.height }

    Box(
        modifier = modifier
            .clipToBounds()
            .onSizeChanged { viewportSize = Size(it.width.toFloat(), it.height.toFloat()) }
            .dismissDrag(
                enabled = { (scale.value <= minScale) && !isDismissing },
                onDrag = { delta ->
                    scope.launch { dismissOffset.snapTo(dismissOffset.value + delta) }
                },
                onDragCanceled = {
                    scope.launch {
                        dismissOffset.animateTo(
                            targetValue = Offset.Zero,
                            animationSpec = tween(),
                        )
                    }
                },
                onDragStopped = { velocity ->
                    val currentOffset = dismissOffset.value
                    if (isDismissing || (currentOffset == Offset.Zero)) return@dismissDrag

                    val shouldDismiss = shouldDismissDrag(
                        offset = currentOffset,
                        velocity = velocity,
                        dismissThresholdPx = with(density) { DISMISS_THRESHOLD.toPx() },
                        minFlingDistancePx = with(density) { MIN_FLING_DISMISS_DISTANCE.toPx() },
                        minFlingVelocityPx = with(density) { DISMISS_VELOCITY_THRESHOLD.toPx() },
                    )

                    if (shouldDismiss) {
                        isDismissing = true
                        scope.launch {
                            withFrameNanos { }
                            withFrameNanos { }
                            currentOnDismiss()
                        }
                    } else {
                        scope.launch {
                            dismissOffset.animateTo(
                                targetValue = Offset.Zero,
                                animationSpec = tween(),
                            )
                        }
                    }
                },
            )
            .transformable(
                state = transformableState,
                canPan = { scale.value > minScale },
                enabled = !isDismissing,
            )
            .pointerInput(minScale, maxScale, doubleTapScale) {
                detectTapGestures(
                    onDoubleTap = { tap ->
                        if (isDismissing) return@detectTapGestures
                        val targetScale = if (scale.value > minScale) minScale else doubleTapScale
                        val viewport = Size(size.width.toFloat(), size.height.toFloat())
                        val anchor = tap - Offset(viewport.width / 2f, viewport.height / 2f)
                        val targetOffset = if (targetScale == minScale) {
                            Offset.Zero
                        } else {
                            clampOffset(
                                offset = anchor - ((anchor - offset.value) * (targetScale / scale.value)),
                                scale = targetScale,
                                imageSize = imageSize,
                                viewport = viewport,
                            )
                        }

                        scope.launch {
                            coroutineScope {
                                launch { dismissOffset.snapTo(Offset.Zero) }
                                launch {
                                    scale.animateTo(
                                        targetValue = targetScale,
                                        animationSpec = tween(),
                                    )
                                }
                                launch {
                                    offset.animateTo(
                                        targetValue = targetOffset,
                                        animationSpec = tween(),
                                    )
                                }
                            }
                        }
                    },
                )
            },
        contentAlignment = Alignment.Center,
    ) {
        if (painterState !is AsyncImagePainter.State.Error) {
            resolvedAspectRatio?.let { ratio ->
                Image(
                    painter = asyncPainter,
                    contentDescription = contentDescription,
                    contentScale = ContentScale.FillWidth,
                    modifier = Modifier
                        .dismissableLayout(
                            dismissOffset = { dismissOffset.value },
                            viewportHeight = { viewportSize.height },
                            minScale = MIN_DISMISS_SCALE,
                        )
                        .then(imageModifier)
                        .aspectRatio(ratio)
                        .onSizeChanged {
                            if (dismissOffset.value == Offset.Zero) {
                                imageSize = Size(it.width.toFloat(), it.height.toFloat())
                            }
                        }
                        .graphicsLayer {
                            val currentScale = scale.value
                            scaleX = currentScale
                            scaleY = currentScale
                            translationX = offset.value.x
                            translationY = offset.value.y
                        },
                )
            }
        }

        when (painterState) {
            is AsyncImagePainter.State.Loading -> {
                CircularProgressIndicator(modifier = Modifier.padding(16.dp))
            }

            is AsyncImagePainter.State.Error -> {
                Image(
                    painter = rememberVectorPainter(MaterialSymbols.OutlinedFilled.Broken_image),
                    contentDescription = null,
                    modifier = Modifier.size(48.dp),
                )
            }

            else -> Unit
        }
    }
}
