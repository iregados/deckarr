package com.iregados.deckarr.core.data.repository

import com.iregados.deckarr.api.common.ApiResult
import com.iregados.deckarr.api.common.dto.CoverType
import com.iregados.deckarr.api.radarr.dto.Movie
import com.iregados.deckarr.api.radarr.dto.RadarrImage
import com.iregados.deckarr.api.sonarr.dto.Series
import com.iregados.deckarr.api.sonarr.dto.SonarrImage
import com.iregados.deckarr.api.tmdb.TmdbApi
import com.iregados.deckarr.api.tmdb.dto.TmdbPagedResponse
import com.iregados.deckarr.api.tmdb.methods.getMovieRecommendations
import com.iregados.deckarr.api.tmdb.methods.getPopularMovies
import com.iregados.deckarr.api.tmdb.methods.getPopularSeries
import com.iregados.deckarr.api.tmdb.methods.getSeriesRecommendations
import com.iregados.deckarr.api.tmdb.methods.getTrendingMovies
import com.iregados.deckarr.api.tmdb.methods.getTrendingSeries
import com.iregados.deckarr.core.util.extension.toRadarrMovie
import com.iregados.deckarr.core.util.extension.toSonarrSeries
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope

internal data class TmdbDiscoveryResult<T>(
    val recommended: List<T>?,
    val popular: List<T>?,
    val trending: List<T>?,
    val error: ApiResult.Error?,
)

internal suspend fun TmdbApi.fetchMovieDiscovery(
    libraryMovies: List<Movie>?,
): TmdbDiscoveryResult<Movie> = fetchDiscovery(
    libraryItems = libraryMovies,
    getTmdbId = { it.tmdbId },
    getAdded = { it.added },
    fetchPopular = { getPopularMovies() },
    fetchTrending = { getTrendingMovies() },
    fetchRecommendations = { getMovieRecommendations(it) },
    getTmdbItemId = { it.id },
    getVoteAverage = { it.voteAverage },
    toMedia = { it.toRadarrMovie() },
    withTrendingFanArt = { libraryMovie, tmdbMovie ->
        when {
            libraryMovie.images.any {
                it.coverType == CoverType.FanArt && it.remoteUrl.isNotBlank()
            } -> libraryMovie

            tmdbMovie.backdropUrl.isNotBlank() -> libraryMovie.copy(
                images = libraryMovie.images + RadarrImage(
                    coverType = CoverType.FanArt,
                    url = null,
                    remoteUrl = tmdbMovie.backdropUrl,
                )
            )

            else -> libraryMovie
        }
    },
)

internal suspend fun TmdbApi.fetchSeriesDiscovery(
    librarySeries: List<Series>?,
): TmdbDiscoveryResult<Series> = fetchDiscovery(
    libraryItems = librarySeries,
    getTmdbId = { it.tmdbId },
    getAdded = { it.added },
    fetchPopular = { getPopularSeries() },
    fetchTrending = { getTrendingSeries() },
    fetchRecommendations = { getSeriesRecommendations(it) },
    getTmdbItemId = { it.id },
    getVoteAverage = { it.voteAverage },
    toMedia = { it.toSonarrSeries() },
    withTrendingFanArt = { libraryItem, tmdbSeries ->
        when {
            libraryItem.images.any {
                it.coverType == CoverType.FanArt && it.remoteUrl.isNotBlank()
            } -> libraryItem

            tmdbSeries.backdropUrl.isNotBlank() -> libraryItem.copy(
                images = libraryItem.images + SonarrImage(
                    coverType = CoverType.FanArt,
                    url = null,
                    remoteUrl = tmdbSeries.backdropUrl,
                )
            )

            else -> libraryItem
        }
    },
)

private suspend fun <Media, TmdbItem> fetchDiscovery(
    libraryItems: List<Media>?,
    getTmdbId: (Media) -> Long,
    getAdded: (Media) -> String?,
    fetchPopular: suspend () -> ApiResult<TmdbPagedResponse<TmdbItem>>,
    fetchTrending: suspend () -> ApiResult<TmdbPagedResponse<TmdbItem>>,
    fetchRecommendations: suspend (Long) -> ApiResult<TmdbPagedResponse<TmdbItem>>,
    getTmdbItemId: (TmdbItem) -> Long,
    getVoteAverage: (TmdbItem) -> Double,
    toMedia: (TmdbItem) -> Media,
    withTrendingFanArt: (Media, TmdbItem) -> Media,
): TmdbDiscoveryResult<Media> = coroutineScope {
    val withTmdbId = libraryItems.orEmpty().filter { getTmdbId(it) != 0L }
    val libraryByTmdbId = withTmdbId.associateBy(getTmdbId)
    val seedIds = withTmdbId
        .sortedByDescending { getAdded(it) }
        .take(10)
        .map(getTmdbId)

    val popularDeferred = async { fetchPopular() }
    val trendingDeferred = async { fetchTrending() }
    val recommendationResults = seedIds
        .map { tmdbId -> async { fetchRecommendations(tmdbId) } }
        .awaitAll()

    val popularResult = popularDeferred.await()
    val trendingResult = trendingDeferred.await()
    val successfulRecommendations = recommendationResults.mapNotNull { it.getOrNull()?.results }

    val recommended = when {
        libraryItems == null -> null
        seedIds.isEmpty() -> emptyList()
        successfulRecommendations.isNotEmpty() -> successfulRecommendations
            .flatten()
            .filter { getTmdbItemId(it) !in libraryByTmdbId.keys }
            .groupBy(getTmdbItemId)
            .values
            .sortedWith(
                compareByDescending<List<TmdbItem>> { it.size }
                    .thenByDescending { getVoteAverage(it.first()) }
            )
            .take(20)
            .map { toMedia(it.first()) }

        else -> null
    }

    val popular = popularResult.getOrNull()?.results
        ?.distinctBy(getTmdbItemId)
        ?.map { libraryByTmdbId[getTmdbItemId(it)] ?: toMedia(it) }

    val trending = trendingResult.getOrNull()?.results
        ?.distinctBy(getTmdbItemId)
        ?.map { tmdbItem ->
            val libraryItem = libraryByTmdbId[getTmdbItemId(tmdbItem)]
            if (libraryItem == null) toMedia(tmdbItem) else withTrendingFanArt(libraryItem, tmdbItem)
        }

    val recommendationError = if (seedIds.isNotEmpty() && successfulRecommendations.isEmpty()) {
        recommendationResults.firstNotNullOfOrNull { it as? ApiResult.Error }
    } else {
        null
    }

    TmdbDiscoveryResult(
        recommended = recommended,
        popular = popular,
        trending = trending,
        error = (popularResult as? ApiResult.Error)
            ?: (trendingResult as? ApiResult.Error)
            ?: recommendationError,
    )
}
