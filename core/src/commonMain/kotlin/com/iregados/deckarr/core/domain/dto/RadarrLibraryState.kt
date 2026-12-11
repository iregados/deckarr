package com.iregados.deckarr.core.domain.dto

import com.iregados.deckarr.api.radarr.dto.Movie

data class RadarrLibraryState(
    val isLoading: Boolean = true,
    val isConfigLoaded: Boolean = false,
    val needsConfiguration: Boolean = false,
    val error: String? = null,
    val movies: List<Movie>? = null,
)