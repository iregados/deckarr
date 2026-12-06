package com.iregados.deckarr.core.util.extension

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation3.ui.LocalNavAnimatedContentScope
import com.iregados.deckarr.core.util.LocalSharedTransitionScope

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
