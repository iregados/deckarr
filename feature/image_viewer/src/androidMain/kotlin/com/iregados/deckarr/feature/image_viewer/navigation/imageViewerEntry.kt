package com.iregados.deckarr.feature.image_viewer.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.iregados.deckarr.feature.image_viewer.ImageViewerScreen
import com.iregados.deckarr.feature.image_viewer.navigation.keys.ImageViewerKey

fun EntryProviderScope<NavKey>.imageViewerEntry(
    popMainBackStack: () -> Unit,
) {
    entry<ImageViewerKey> { key ->
        ImageViewerScreen(
            imageUrl = key.imageUrl,
            contentDescription = key.contentDescription,
            aspectRatio = key.aspectRatio,
            onBackClick = popMainBackStack,
        )
    }
}
