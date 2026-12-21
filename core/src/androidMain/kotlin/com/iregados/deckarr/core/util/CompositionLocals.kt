package com.iregados.deckarr.core.util

import androidx.compose.animation.SharedTransitionScope
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

val LocalNavigationBarInset = staticCompositionLocalOf<Dp> { 0.dp }

val LocalSharedTransitionScope = staticCompositionLocalOf<SharedTransitionScope?> { null }

val LocalAmbientImageUpdater = staticCompositionLocalOf<((String?) -> Unit)?> { null }
