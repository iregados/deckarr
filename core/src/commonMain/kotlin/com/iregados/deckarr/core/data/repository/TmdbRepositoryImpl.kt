package com.iregados.deckarr.core.data.repository

import com.iregados.deckarr.api.common.ApiResult
import com.iregados.deckarr.api.common.util.map
import com.iregados.deckarr.api.radarr.dto.Movie
import com.iregados.deckarr.api.sonarr.dto.Series
import com.iregados.deckarr.api.tmdb.TmdbApi
import com.iregados.deckarr.api.tmdb.dto.TmdbCastMember
import com.iregados.deckarr.api.tmdb.dto.TmdbMovie
import com.iregados.deckarr.api.tmdb.dto.TmdbPerson
import com.iregados.deckarr.api.tmdb.dto.TmdbSeries
import com.iregados.deckarr.api.tmdb.methods.getMovieCredits
import com.iregados.deckarr.api.tmdb.methods.getMovieRecommendations
import com.iregados.deckarr.api.tmdb.methods.getPersonDetail
import com.iregados.deckarr.api.tmdb.methods.getPersonMovieCredits
import com.iregados.deckarr.api.tmdb.methods.getPersonSeriesCredits
import com.iregados.deckarr.api.tmdb.methods.getSeriesCredits
import com.iregados.deckarr.api.tmdb.methods.getSeriesRecommendations
import com.iregados.deckarr.core.domain.RadarrRepository
import com.iregados.deckarr.core.domain.SonarrRepository
import com.iregados.deckarr.core.domain.TmdbRepository
import com.iregados.deckarr.core.domain.dto.TmdbMovieDiscoveryState
import com.iregados.deckarr.core.domain.dto.TmdbSeriesDiscoveryState
import com.iregados.deckarr.core.util.dto.Notification
import com.iregados.deckarr.core.util.extension.emitError
import com.iregados.deckarr.core.util.extension.toRadarrMovie
import com.iregados.deckarr.core.util.extension.toSonarrSeries
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class TmdbRepositoryImpl(
    private val tmdbApi: TmdbApi,
    private val radarrRepository: RadarrRepository,
    private val sonarrRepository: SonarrRepository,
    private val scope: CoroutineScope,
) : TmdbRepository {
    private val _movieDiscoveryState = MutableStateFlow(TmdbMovieDiscoveryState())
    override val movieDiscoveryState = _movieDiscoveryState.asStateFlow()

    private val _seriesDiscoveryState = MutableStateFlow(TmdbSeriesDiscoveryState())
    override val seriesDiscoveryState = _seriesDiscoveryState.asStateFlow()

    private val _notificationFlow = MutableSharedFlow<Notification>(
        replay = 0,
        extraBufferCapacity = 4
    )
    override val notificationFlow = _notificationFlow.asSharedFlow()

    init {
        observeDiscovery(
            libraryFlow = radarrRepository.libraryState,
            isConfigLoaded = { it.isConfigLoaded },
            needsConfiguration = { it.needsConfiguration },
            isLoading = { it.isLoading },
            onReset = { _movieDiscoveryState.value = TmdbMovieDiscoveryState() },
            onLoading = { _movieDiscoveryState.update { it.copy(isLoading = true) } },
            onRefresh = { refreshMovieDiscovery() },
        )
        observeDiscovery(
            libraryFlow = sonarrRepository.libraryState,
            isConfigLoaded = { it.isConfigLoaded },
            needsConfiguration = { it.needsConfiguration },
            isLoading = { it.isLoading },
            onReset = { _seriesDiscoveryState.value = TmdbSeriesDiscoveryState() },
            onLoading = { _seriesDiscoveryState.update { it.copy(isLoading = true) } },
            onRefresh = { refreshSeriesDiscovery() },
        )
    }

    private fun <S> observeDiscovery(
        libraryFlow: StateFlow<S>,
        isConfigLoaded: (S) -> Boolean,
        needsConfiguration: (S) -> Boolean,
        isLoading: (S) -> Boolean,
        onReset: () -> Unit,
        onLoading: () -> Unit,
        onRefresh: suspend () -> Unit,
    ) {
        scope.launch {
            var hasLoadedForCurrentSession = false
            var discoveryJob: Job? = null
            libraryFlow.collect { state ->
                if (!isConfigLoaded(state)) return@collect
                if (needsConfiguration(state)) {
                    discoveryJob?.cancel()
                    hasLoadedForCurrentSession = false
                    onReset()
                } else if (!hasLoadedForCurrentSession) {
                    if (isLoading(state)) {
                        onLoading()
                    } else {
                        hasLoadedForCurrentSession = true
                        discoveryJob?.cancel()
                        discoveryJob = scope.launch {
                            onRefresh()
                        }
                    }
                }
            }
        }
    }

    override suspend fun refreshMovieDiscovery(): ApiResult<Boolean> =
        withContext(Dispatchers.IO) {
            if (radarrRepository.libraryState.value.needsConfiguration) {
                return@withContext ApiResult.Success(false)
            }

            _movieDiscoveryState.update { it.copy(isLoading = true) }

            val result = try {
                tmdbApi.fetchMovieDiscovery(radarrRepository.libraryState.value.movies)
            } catch (e: CancellationException) {
                _movieDiscoveryState.update { it.copy(isLoading = false) }
                throw e
            }

            _movieDiscoveryState.update { state ->
                state.copy(
                    recommendedMovies = result.recommended ?: state.recommendedMovies,
                    popularMovies = result.popular ?: state.popularMovies,
                    trendingMovies = result.trending ?: state.trendingMovies,
                    isLoading = false,
                )
            }

            if (result.error != null) {
                _notificationFlow.emitError(
                    "Error loading TMDB movie data: ${result.error.message}"
                )
            }

            result.error ?: ApiResult.Success(true)
        }

    override suspend fun refreshSeriesDiscovery(): ApiResult<Boolean> =
        withContext(Dispatchers.IO) {
            if (sonarrRepository.libraryState.value.needsConfiguration) {
                return@withContext ApiResult.Success(false)
            }

            _seriesDiscoveryState.update { it.copy(isLoading = true) }

            val result = try {
                tmdbApi.fetchSeriesDiscovery(sonarrRepository.libraryState.value.series)
            } catch (e: CancellationException) {
                _seriesDiscoveryState.update { it.copy(isLoading = false) }
                throw e
            }

            _seriesDiscoveryState.update { state ->
                state.copy(
                    recommendedSeries = result.recommended ?: state.recommendedSeries,
                    popularSeries = result.popular ?: state.popularSeries,
                    trendingSeries = result.trending ?: state.trendingSeries,
                    isLoading = false,
                )
            }

            if (result.error != null) {
                _notificationFlow.emitError(
                    "Error loading TMDB series data: ${result.error.message}"
                )
            }

            result.error ?: ApiResult.Success(true)
        }

    override suspend fun getPersonDetail(personId: Long): ApiResult<TmdbPerson> =
        tmdbApi.getPersonDetail(personId)

    override suspend fun getPersonMovies(personId: Long): ApiResult<List<Movie>> =
        withContext(Dispatchers.IO) {
            val libraryByTmdbId = radarrRepository.libraryState.value.movies
                .orEmpty()
                .associateBy { it.tmdbId }
            tmdbApi.getPersonMovieCredits(personId).map { response ->
                response.cast
                    .sortedWith(
                        compareByDescending<TmdbMovie> { it.popularity }
                            .thenByDescending { it.voteCount }
                    )
                    .distinctBy { it.id }
                    .map { tmdbMovie ->
                        libraryByTmdbId[tmdbMovie.id] ?: tmdbMovie.toRadarrMovie()
                    }
            }
        }

    override suspend fun getPersonSeries(personId: Long): ApiResult<List<Series>> =
        withContext(Dispatchers.IO) {
            val libraryByTmdbId = sonarrRepository.libraryState.value.series
                .orEmpty()
                .filter { it.tmdbId != 0L }
                .associateBy { it.tmdbId }
            tmdbApi.getPersonSeriesCredits(personId).map { response ->
                response.cast
                    .sortedWith(
                        compareByDescending<TmdbSeries> { it.popularity }
                            .thenByDescending { it.voteCount }
                    )
                    .distinctBy { it.id }
                    .map { tmdbSeries ->
                        libraryByTmdbId[tmdbSeries.id] ?: tmdbSeries.toSonarrSeries()
                    }
                    .distinctBy { series ->
                        series.tvdbId.takeIf { it != 0L } ?: -series.tmdbId
                    }
            }
        }

    override suspend fun getMovieCast(tmdbId: Long): ApiResult<List<TmdbCastMember>> =
        withContext(Dispatchers.IO) {
            tmdbApi.getMovieCredits(tmdbId).map { response ->
                response.cast
                    .sortedBy { it.order }
                    .distinctBy { it.id }
            }
        }

    override suspend fun getSeriesCast(tmdbId: Long): ApiResult<List<TmdbCastMember>> =
        withContext(Dispatchers.IO) {
            tmdbApi.getSeriesCredits(tmdbId).map { response ->
                response.cast
                    .sortedBy { it.order }
                    .distinctBy { it.id }
            }
        }

    override suspend fun getSimilarMovies(tmdbId: Long): ApiResult<List<Movie>> =
        withContext(Dispatchers.IO) {
            val libraryByTmdbId = radarrRepository.libraryState.value.movies
                .orEmpty()
                .associateBy { it.tmdbId }
            tmdbApi.getMovieRecommendations(tmdbId).map { response ->
                response.results.map { tmdbMovie ->
                    libraryByTmdbId[tmdbMovie.id] ?: tmdbMovie.toRadarrMovie()
                }
            }
        }

    override suspend fun getSimilarSeries(tmdbId: Long): ApiResult<List<Series>> =
        withContext(Dispatchers.IO) {
            val libraryByTmdbId = sonarrRepository.libraryState.value.series
                .orEmpty()
                .filter { it.tmdbId != 0L }
                .associateBy { it.tmdbId }
            tmdbApi.getSeriesRecommendations(tmdbId).map { response ->
                response.results.map { tmdbSeries ->
                    libraryByTmdbId[tmdbSeries.id] ?: tmdbSeries.toSonarrSeries()
                }
            }
        }
}
