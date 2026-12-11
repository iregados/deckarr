package com.iregados.deckarr.core.data.repository

import com.iregados.deckarr.api.common.ApiResult
import com.iregados.deckarr.api.common.dto.CoverType
import com.iregados.deckarr.api.sonarr.dto.Series
import com.iregados.deckarr.api.sonarr.dto.SonarrImage
import com.iregados.deckarr.api.tmdb.TmdbApi
import com.iregados.deckarr.api.tmdb.methods.getPopularSeries
import com.iregados.deckarr.api.tmdb.methods.getSeriesRecommendations
import com.iregados.deckarr.api.tmdb.methods.getTrendingSeries
import com.iregados.deckarr.core.util.extension.mergeSeriesRecommendations
import com.iregados.deckarr.core.util.extension.toSonarrSeries
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope

internal suspend fun TmdbApi.fetchSeriesDiscovery(
    librarySeries: List<Series>?,
): TmdbDiscoveryResult<Series> = coroutineScope {
    val libraryByTmdbId = librarySeries
        .orEmpty()
        .filter { it.tmdbId != 0L }
        .associateBy { it.tmdbId }

    val seedIds = librarySeries
        .orEmpty()
        .filter { it.tmdbId != 0L }
        .sortedByDescending { it.added }
        .take(10)
        .map { it.tmdbId }

    val popularDeferred = async { getPopularSeries() }
    val trendingDeferred = async { getTrendingSeries() }
    val recommendationDeferreds = seedIds
        .map { tmdbId -> async { getSeriesRecommendations(tmdbId) } }

    val popularResult = popularDeferred.await()
    val trendingResult = trendingDeferred.await()
    val recommendationResults = recommendationDeferreds.awaitAll()

    val successfulRecommendations = recommendationResults
        .mapNotNull { it.getOrNull()?.results }

    val recommendedSeries = when {
        librarySeries == null -> null
        seedIds.isEmpty() -> emptyList()
        successfulRecommendations.isNotEmpty() ->
            successfulRecommendations.mergeSeriesRecommendations(libraryByTmdbId.keys)

        else -> null
    }

    val popularSeries = popularResult.getOrNull()?.results
        ?.distinctBy { it.id }
        ?.map { tmdbSeries -> libraryByTmdbId[tmdbSeries.id] ?: tmdbSeries.toSonarrSeries() }
    val trendingSeries = trendingResult.getOrNull()?.results
        ?.distinctBy { it.id }
        ?.map { tmdbSeries ->
            val librarySeriesItem = libraryByTmdbId[tmdbSeries.id]
            when {
                librarySeriesItem == null -> tmdbSeries.toSonarrSeries()
                librarySeriesItem.images.any {
                    it.coverType == CoverType.FanArt && it.remoteUrl.isNotBlank()
                } -> librarySeriesItem

                tmdbSeries.backdropUrl.isNotBlank() -> librarySeriesItem.copy(
                    images = librarySeriesItem.images + SonarrImage(
                        coverType = CoverType.FanArt,
                        url = null,
                        remoteUrl = tmdbSeries.backdropUrl,
                    )
                )

                else -> librarySeriesItem
            }
        }

    val recommendationError =
        if (seedIds.isNotEmpty() && successfulRecommendations.isEmpty()) {
            recommendationResults.firstNotNullOfOrNull { it as? ApiResult.Error }
        } else {
            null
        }

    val error = (popularResult as? ApiResult.Error)
        ?: (trendingResult as? ApiResult.Error)
        ?: recommendationError

    TmdbDiscoveryResult(
        recommended = recommendedSeries,
        popular = popularSeries,
        trending = trendingSeries,
        error = error,
    )
}
