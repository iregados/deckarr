package com.iregados.deckarr.feature.movies.search_movie_release

import com.iregados.deckarr.core.util.dto.ReleaseSortOption

sealed class SearchMovieReleaseEvent {
    data class GrabRelease(val releaseKey: String) : SearchMovieReleaseEvent()

    data class SelectSort(val option: ReleaseSortOption) : SearchMovieReleaseEvent()
}
