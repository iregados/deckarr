package com.iregados.deckarr.feature.series.series_detail

import com.iregados.deckarr.api.sonarr.dto.Episode
import com.iregados.deckarr.api.sonarr.dto.Series
import com.iregados.deckarr.api.sonarr.dto.SonarrQualityProfile
import com.iregados.deckarr.api.sonarr.dto.SonarrRootFolder
import com.iregados.deckarr.api.tmdb.dto.TmdbCastMember

data class SeriesDetailState(
    val isLoading: Boolean = true,
    val sonarrNeedsConfiguration: Boolean = false,
    val isBazarrConfigured: Boolean = false,
    val isLoadingSimilar: Boolean = false,
    val isLoadingCast: Boolean = false,
    val isAdding: Boolean = false,
    val isRemoving: Boolean = false,
    val isUpdatingMonitored: Boolean = false,
    val resolvedTmdbId: Long = 0L,
    val series: Series? = null,
    val similarSeries: List<Series>? = null,
    val cast: List<TmdbCastMember>? = null,
    val episodes: List<Episode>? = null,
    val sonarrQualityProfiles: List<SonarrQualityProfile>? = null,
    val sonarrRootFolders: List<SonarrRootFolder>? = null,
    val selectedQualityProfileId: Long? = null,
    val selectedRootFolderPath: String? = null,
)