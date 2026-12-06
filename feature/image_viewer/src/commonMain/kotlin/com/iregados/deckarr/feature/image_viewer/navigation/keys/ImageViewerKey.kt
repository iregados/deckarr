package com.iregados.deckarr.feature.image_viewer.navigation.keys

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data class ImageViewerKey(
    val imageUrl: String,
    val contentDescription: String? = null,
    val aspectRatio: Float? = null,
) : NavKey
