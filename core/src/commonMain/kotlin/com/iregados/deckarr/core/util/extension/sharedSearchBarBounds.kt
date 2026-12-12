package com.iregados.deckarr.core.util.extension

import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.navigation3.ui.LocalNavAnimatedContentScope
import com.iregados.deckarr.core.util.LocalSharedTransitionScope

private const val HOME_SEARCH_BAR_SHARED_KEY = "home-search-bar"

@Composable
fun Modifier.sharedSearchBarBounds(): Modifier {
    val sharedTransitionScope = LocalSharedTransitionScope.current ?: return this
    val animatedVisibilityScope = LocalNavAnimatedContentScope.current
    val boundsSpec = MaterialTheme.motionScheme.defaultSpatialSpec<Rect>()
    val effectsSpec = MaterialTheme.motionScheme.fastEffectsSpec<Float>()

    return with(sharedTransitionScope) {
        this@sharedSearchBarBounds.sharedBounds(
            sharedContentState = rememberSharedContentState(key = HOME_SEARCH_BAR_SHARED_KEY),
            animatedVisibilityScope = animatedVisibilityScope,
            enter = fadeIn(effectsSpec),
            exit = fadeOut(effectsSpec),
            boundsTransform = { _, _ -> boundsSpec },
            resizeMode = SharedTransitionScope.ResizeMode.RemeasureToBounds,
        )
    }
}
