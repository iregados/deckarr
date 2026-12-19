package com.iregados.deckarr.core.util.extension

import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.navigation3.ui.LocalNavAnimatedContentScope
import com.iregados.deckarr.core.util.LocalSharedTransitionScope

private const val SEARCH_BAR_SHARED_KEY_PREFIX = "search-bar-"
private val PillHorizontalInset = 16.dp
private val PillCornerRadius = 28.dp

@Composable
fun Modifier.sharedImageElement(imageUrl: String): Modifier {
    val sharedTransitionScope = LocalSharedTransitionScope.current
    if (sharedTransitionScope == null || imageUrl.isBlank()) return this

    val animatedVisibilityScope = LocalNavAnimatedContentScope.current
    return with(sharedTransitionScope) {
        this@sharedImageElement.sharedElement(
            sharedContentState = rememberSharedContentState(key = "image-$imageUrl"),
            animatedVisibilityScope = animatedVisibilityScope,
        )
    }
}

@Composable
fun Modifier.sharedSearchBarBounds(key: String): Modifier {
    val sharedTransitionScope = LocalSharedTransitionScope.current ?: return this
    val animatedVisibilityScope = LocalNavAnimatedContentScope.current
    val effectsSpec = MaterialTheme.motionScheme.fastEffectsSpec<Float>()
    val overlayClip = remember { SearchBarOverlayClip() }

    return with(sharedTransitionScope) {
        this@sharedSearchBarBounds.sharedBounds(
            sharedContentState = rememberSharedContentState(key = "$SEARCH_BAR_SHARED_KEY_PREFIX$key"),
            animatedVisibilityScope = animatedVisibilityScope,
            enter = fadeIn(effectsSpec),
            exit = fadeOut(effectsSpec),
            resizeMode = SharedTransitionScope.ResizeMode.RemeasureToBounds,
            clipInOverlayDuringTransition = overlayClip,
        )
    }
}

private class SearchBarOverlayClip : SharedTransitionScope.OverlayClip {
    private val clipPath = Path()

    override fun getClipPath(
        sharedContentState: SharedTransitionScope.SharedContentState,
        bounds: Rect,
        layoutDirection: LayoutDirection,
        density: Density,
    ): Path {
        val insetPx = with(density) { PillHorizontalInset.toPx() }
        val maxRadiusPx = with(density) { PillCornerRadius.toPx() }
        val fraction = if (insetPx > 0f) (bounds.left / insetPx).coerceIn(0f, 1f) else 0f
        val radiusPx = maxRadiusPx * fraction

        clipPath.reset()
        clipPath.addRoundRect(
            RoundRect(
                rect = bounds,
                cornerRadius = CornerRadius(radiusPx, radiusPx),
            )
        )
        return clipPath
    }
}
