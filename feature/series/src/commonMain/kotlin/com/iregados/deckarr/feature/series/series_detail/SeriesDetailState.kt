package com.iregados.deckarr.feature.series.series_detail

import com.iregados.deckarr.api.tmdb.dto.TmdbCastMember

data class SeriesDetailState(
    val isLoading: Boolean = false,
    val isLoadingSimilar: Boolean = false,
    val isLoadingCast: Boolean = false,
    val isAdding: Boolean = false,
    val isRemoving: Boolean = false,
    val error: String? = null,
    val series: com.iregados.deckarr.api.sonarr.dto.Series? = null,
    val similarSeries: List<com.iregados.deckarr.api.sonarr.dto.Series>? = null,
    val cast: List<TmdbCastMember>? = null,
    val episodes: List<com.iregados.deckarr.api.sonarr.dto.Episode>? = null,
    val sonarrQualityProfiles: List<com.iregados.deckarr.api.sonarr.dto.SonarrQualityProfile>? = null,
    val sonarrRootFolders: List<com.iregados.deckarr.api.sonarr.dto.SonarrRootFolder>? = null,
    val selectedQualityProfileId: Long? = null,
    val selectedRootFolderPath: String? = null,
)