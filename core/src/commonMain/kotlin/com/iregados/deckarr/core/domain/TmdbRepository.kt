package com.iregados.deckarr.core.domain

import com.iregados.deckarr.api.common.ApiResult
import com.iregados.deckarr.api.radarr.dto.Movie
import com.iregados.deckarr.api.sonarr.dto.Series
import com.iregados.deckarr.api.tmdb.dto.TmdbCastMember
import com.iregados.deckarr.api.tmdb.dto.TmdbPerson
import com.iregados.deckarr.core.domain.dto.TmdbMovieDiscoveryState
import com.iregados.deckarr.core.domain.dto.TmdbSeriesDiscoveryState
import com.iregados.deckarr.core.util.dto.Notification
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow

interface TmdbRepository {
    val movieDiscoveryState: StateFlow<TmdbMovieDiscoveryState>
    val seriesDiscoveryState: StateFlow<TmdbSeriesDiscoveryState>
    val notificationFlow: SharedFlow<Notification>

    suspend fun refreshMovieDiscovery(): ApiResult<Boolean>

    suspend fun refreshSeriesDiscovery(): ApiResult<Boolean>

    suspend fun getPersonDetail(personId: Long): ApiResult<TmdbPerson>

    suspend fun getPersonMovies(personId: Long): ApiResult<List<Movie>>

    suspend fun getPersonSeries(personId: Long): ApiResult<List<Series>>

    suspend fun getMovieCast(tmdbId: Long): ApiResult<List<TmdbCastMember>>

    suspend fun getSeriesCast(tmdbId: Long): ApiResult<List<TmdbCastMember>>

    suspend fun getSimilarMovies(tmdbId: Long): ApiResult<List<Movie>>

    suspend fun getSimilarSeries(tmdbId: Long): ApiResult<List<Series>>

    suspend fun searchMovies(query: String): ApiResult<List<Movie>>

    suspend fun searchSeries(query: String): ApiResult<List<Series>>

    suspend fun getMovieDetail(tmdbId: Long): ApiResult<Movie>

    suspend fun getSeriesDetail(tmdbId: Long): ApiResult<Series>
}
