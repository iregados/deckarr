package com.iregados.deckarr.core.data.repository

import com.iregados.deckarr.api.common.ApiResult
import com.iregados.deckarr.api.common.dto.CoverType
import com.iregados.deckarr.api.radarr.dto.Movie
import com.iregados.deckarr.api.radarr.dto.RadarrImage
import com.iregados.deckarr.api.tmdb.TmdbApi
import com.iregados.deckarr.api.tmdb.methods.getMovieRecommendations
import com.iregados.deckarr.api.tmdb.methods.getPopularMovies
import com.iregados.deckarr.api.tmdb.methods.getTrendingMovies
import com.iregados.deckarr.core.util.extension.mergeMovieRecommendations
import com.iregados.deckarr.core.util.extension.toRadarrMovie
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope

internal suspend fun TmdbApi.fetchMovieDiscovery(
    libraryMovies: List<Movie>?,
): TmdbDiscoveryResult<Movie> = coroutineScope {
    val libraryByTmdbId = libraryMovies
        .orEmpty()
        .filter { it.tmdbId != 0L }
        .associateBy { it.tmdbId }

    val seedIds = libraryMovies
        .orEmpty()
        .filter { it.tmdbId != 0L }
        .sortedByDescending { it.added }
        .take(10)
        .map { it.tmdbId }

    val popularDeferred = async { getPopularMovies() }
    val trendingDeferred = async { getTrendingMovies() }
    val recommendationDeferreds = seedIds
        .map { tmdbId -> async { getMovieRecommendations(tmdbId) } }

    val popularResult = popularDeferred.await()
    val trendingResult = trendingDeferred.await()
    val recommendationResults = recommendationDeferreds.awaitAll()

    val successfulRecommendations = recommendationResults
        .mapNotNull { it.getOrNull()?.results }

    val recommendedMovies = when {
        libraryMovies == null -> null
        seedIds.isEmpty() -> emptyList()
        successfulRecommendations.isNotEmpty() ->
            successfulRecommendations.mergeMovieRecommendations(libraryByTmdbId.keys)

        else -> null
    }

    val popularMovies = popularResult.getOrNull()?.results
        ?.distinctBy { it.id }
        ?.map { tmdbMovie -> libraryByTmdbId[tmdbMovie.id] ?: tmdbMovie.toRadarrMovie() }
    val trendingMovies = trendingResult.getOrNull()?.results
        ?.distinctBy { it.id }
        ?.map { tmdbMovie ->
            val libraryMovie = libraryByTmdbId[tmdbMovie.id]
            when {
                libraryMovie == null -> tmdbMovie.toRadarrMovie()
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
        recommended = recommendedMovies,
        popular = popularMovies,
        trending = trendingMovies,
        error = error,
    )
}
