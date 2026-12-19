package com.iregados.deckarr.feature.series.series_detail.utils

import com.iregados.deckarr.api.common.ApiResult
import com.iregados.deckarr.api.sonarr.dto.Episode
import com.iregados.deckarr.api.sonarr.dto.Series
import com.iregados.deckarr.api.sonarr.dto.SonarrQualityProfile
import com.iregados.deckarr.api.sonarr.dto.SonarrRootFolder
import com.iregados.deckarr.core.domain.PreferencesRepository
import com.iregados.deckarr.core.domain.SonarrRepository
import com.iregados.deckarr.core.domain.TmdbRepository
import com.iregados.deckarr.feature.series.series_detail.navigation.keys.SeriesDetailKey
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.firstOrNull
import kotlin.time.Duration.Companion.milliseconds

private const val EPISODES_LOAD_ATTEMPTS = 5
private val EPISODES_LOAD_RETRY_DELAY = 500.milliseconds

internal data class SeriesDetailLoadResult(
    val series: Series?,
    val resolvedTmdbId: Long,
    val episodes: List<Episode>? = null,
    val qualityProfiles: List<SonarrQualityProfile>? = null,
    val rootFolders: List<SonarrRootFolder>? = null,
    val selectedQualityProfileId: Long? = null,
    val selectedRootFolderPath: String? = null,
    val errorMessage: String? = null,
)

internal suspend fun loadSeriesDetailData(
    sonarrNeedsConfiguration: Boolean,
    seriesKey: SeriesDetailKey,
    sonarrRepository: SonarrRepository,
    tmdbRepository: TmdbRepository,
    preferencesRepository: PreferencesRepository,
): SeriesDetailLoadResult = coroutineScope {
    if (sonarrNeedsConfiguration) {
        val tmdbId = seriesKey.tmdbId.takeIf { it != 0L }
            ?: seriesKey.title.takeIf { it.isNotBlank() }?.let { title ->
                tmdbRepository.searchSeries(title).getOrNull()?.firstOrNull()?.tmdbId
            }
            ?: 0L
        if (tmdbId == 0L) {
            return@coroutineScope SeriesDetailLoadResult(
                series = null,
                resolvedTmdbId = 0L,
                errorMessage = "Series not found on TMDB",
            )
        }
        val result = tmdbRepository.getSeriesDetail(tmdbId)
        return@coroutineScope SeriesDetailLoadResult(
            series = result.getOrNull(),
            resolvedTmdbId = tmdbId,
            errorMessage = (result as? ApiResult.Error)?.message,
        )
    }

    val qualityProfilesDeferred = async { sonarrRepository.getQualityProfiles() }
    val rootFoldersDeferred = async { sonarrRepository.getRootFolders() }
    val seriesDetailDeferred = async {
        sonarrRepository.getSeriesDetail(
            tvdbId = seriesKey.tvdbId,
            tmdbId = seriesKey.tmdbId,
            title = seriesKey.title,
        )
    }

    val seriesDetailResult = seriesDetailDeferred.await()
    val resolvedSeries = seriesDetailResult.getOrNull()
    val resolvedTmdbId = resolvedSeries?.tmdbId?.takeIf { it != 0L } ?: seriesKey.tmdbId
    val episodesResult = resolvedSeries?.id?.let { sonarrId ->
        sonarrRepository.getEpisodesBySonarrId(sonarrId)
    }
    val qualityProfilesResult = qualityProfilesDeferred.await()
    val rootFoldersResult = rootFoldersDeferred.await()

    val qualityProfiles = qualityProfilesResult.getOrNull()
    val rootFolders = rootFoldersResult.getOrNull()

    val selectedQualityProfileId =
        preferencesRepository.getSonarrQualityProfileId().firstOrNull()
            ?: qualityProfiles?.lastOrNull()?.id
    val selectedRootFolderPath =
        preferencesRepository.getSonarrRootFolderPath().firstOrNull()
            ?: rootFolders?.firstOrNull()?.path

    val error = (seriesDetailResult as? ApiResult.Error)
        ?: (episodesResult as? ApiResult.Error)
        ?: (qualityProfilesResult as? ApiResult.Error)
        ?: (rootFoldersResult as? ApiResult.Error)

    SeriesDetailLoadResult(
        series = resolvedSeries,
        resolvedTmdbId = resolvedTmdbId,
        episodes = episodesResult?.getOrNull(),
        qualityProfiles = qualityProfiles,
        rootFolders = rootFolders,
        selectedQualityProfileId = selectedQualityProfileId,
        selectedRootFolderPath = selectedRootFolderPath,
        errorMessage = error?.message,
    )
}

internal suspend fun SonarrRepository.loadEpisodesWhenReady(
    sonarrId: Long
): ApiResult<List<Episode>> {
    var result = getEpisodesBySonarrId(sonarrId)
    var attempt = 1
    while (result is ApiResult.Success && result.data.isEmpty()) {
        if (attempt >= EPISODES_LOAD_ATTEMPTS) break
        delay(EPISODES_LOAD_RETRY_DELAY)
        result = getEpisodesBySonarrId(sonarrId)
        attempt++
    }
    return result
}
