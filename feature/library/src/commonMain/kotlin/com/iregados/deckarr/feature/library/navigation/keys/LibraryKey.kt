package com.iregados.deckarr.feature.library.navigation.keys

import androidx.navigation3.runtime.NavKey
import com.iregados.deckarr.feature.library.LibraryMediaType
import kotlinx.serialization.Serializable

@Serializable
data class LibraryKey(
    val mediaType: LibraryMediaType,
) : NavKey
