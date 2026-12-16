package com.iregados.deckarr.feature.movies.movie_detail.utils

import com.iregados.deckarr.api.common.ApiResult
import com.iregados.deckarr.api.radarr.dto.Movie
import com.iregados.deckarr.api.radarr.dto.RadarrQualityProfile
import com.iregados.deckarr.api.radarr.dto.RadarrRootFolder
import com.iregados.deckarr.core.domain.PreferencesRepository
import com.iregados.deckarr.core.domain.RadarrRepository
import com.iregados.deckarr.core.domain.TmdbRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.firstOrNull

internal data class MovieDetailLoadResult(
    val movie: Movie?,
    val qualityProfiles: List<RadarrQualityProfile>? = null,
    val rootFolders: List<RadarrRootFolder>? = null,
    val selectedQualityProfileId: Long? = null,
    val selectedRootFolderPath: String? = null,
    val errorMessage: String? = null,
)

internal suspend fun loadMovieDetailData(
    radarrNeedsConfiguration: Boolean,
    tmdbId: Long,
    radarrRepository: RadarrRepository,
    tmdbRepository: TmdbRepository,
    preferencesRepository: PreferencesRepository,
): MovieDetailLoadResult = coroutineScope {
    if (radarrNeedsConfiguration) {
        val result = tmdbRepository.getMovieDetail(tmdbId)
        return@coroutineScope MovieDetailLoadResult(
            movie = result.getOrNull(),
            errorMessage = (result as? ApiResult.Error)?.message,
        )
    }

    val qualityProfilesDeferred = async { radarrRepository.getQualityProfiles() }
    val rootFoldersDeferred = async { radarrRepository.getRootFolders() }
    val movieDetailDeferred = async { radarrRepository.getMovieDetail(tmdbId) }

    val qualityProfilesResult = qualityProfilesDeferred.await()
    val rootFoldersResult = rootFoldersDeferred.await()
    val movieDetailResult = movieDetailDeferred.await()

    val qualityProfiles = qualityProfilesResult.getOrNull()
    val rootFolders = rootFoldersResult.getOrNull()

    val selectedQualityProfileId =
        preferencesRepository.getRadarrQualityProfileId().firstOrNull()
            ?: qualityProfiles?.lastOrNull()?.id
    val selectedRootFolderPath =
        preferencesRepository.getRadarrRootFolderPath().firstOrNull()
            ?: rootFolders?.firstOrNull()?.path

    val error = (movieDetailResult as? ApiResult.Error)
        ?: (rootFoldersResult as? ApiResult.Error)
        ?: (qualityProfilesResult as? ApiResult.Error)

    MovieDetailLoadResult(
        movie = movieDetailResult.getOrNull(),
        qualityProfiles = qualityProfiles,
        rootFolders = rootFolders,
        selectedQualityProfileId = selectedQualityProfileId,
        selectedRootFolderPath = selectedRootFolderPath,
        errorMessage = error?.message,
    )
}
