package com.iregados.deckarr.core.util

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import coil3.compose.LocalPlatformContext

@Composable
fun rememberDominantColor(imageUrl: String?): State<Color?> {
    val context = LocalPlatformContext.current
    val color = remember { mutableStateOf(imageUrl?.let(::cachedDominantColor)) }

    LaunchedEffect(imageUrl) {
        color.value = imageUrl?.let { extractDominantColor(context, it) }
    }

    return color
}
