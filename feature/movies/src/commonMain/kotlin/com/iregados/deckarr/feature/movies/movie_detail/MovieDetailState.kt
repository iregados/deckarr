package com.iregados.deckarr.feature.movies.movie_detail

import com.iregados.deckarr.api.radarr.dto.Movie
import com.iregados.deckarr.api.radarr.dto.RadarrQualityProfile
import com.iregados.deckarr.api.radarr.dto.RadarrRootFolder
import com.iregados.deckarr.api.tmdb.dto.TmdbCastMember

data class MovieDetailState(
    val isLoading: Boolean = true,
    val radarrNeedsConfiguration: Boolean = false,
    val isBazarrConfigured: Boolean = false,
    val isLoadingSimilar: Boolean = false,
    val isLoadingCast: Boolean = false,
    val isAdding: Boolean = false,
    val isRemoving: Boolean = false,
    val isUpdatingMonitored: Boolean = false,
    val movie: Movie? = null,
    val similarMovies: List<Movie>? = null,
    val cast: List<TmdbCastMember>? = null,
    val radarrQualityProfiles: List<RadarrQualityProfile>? = null,
    val radarrRootFolders: List<RadarrRootFolder>? = null,
    val selectedQualityProfileId: Long? = null,
    val selectedRootFolderPath: String? = null,
)