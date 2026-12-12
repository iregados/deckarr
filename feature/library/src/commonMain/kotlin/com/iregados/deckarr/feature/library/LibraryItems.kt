package com.iregados.deckarr.feature.library

import com.iregados.deckarr.api.radarr.dto.Movie
import com.iregados.deckarr.api.sonarr.dto.Series

sealed interface LibraryItems {
    data class Movies(val items: List<Movie>) : LibraryItems
    data class SeriesList(val items: List<Series>) : LibraryItems
}
