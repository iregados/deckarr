package com.iregados.deckarr.core.data.repository

import com.iregados.deckarr.api.common.ApiResult
import com.iregados.deckarr.api.common.util.map
import com.iregados.deckarr.api.radarr.RadarrApi
import com.iregados.deckarr.api.radarr.dto.AddOptions
import com.iregados.deckarr.api.radarr.dto.Movie
import com.iregados.deckarr.api.radarr.dto.RadarrRelease
import com.iregados.deckarr.api.radarr.methods.addMovie
import com.iregados.deckarr.api.radarr.methods.addRelease
import com.iregados.deckarr.api.radarr.methods.findMovieByTmdbId
import com.iregados.deckarr.api.radarr.methods.getAddedMovieByTmdbId
import com.iregados.deckarr.api.radarr.methods.getMovies
import com.iregados.deckarr.api.radarr.methods.getQualityProfiles
import com.iregados.deckarr.api.radarr.methods.getReleasesByRadarrId
import com.iregados.deckarr.api.radarr.methods.getRootFolders
import com.iregados.deckarr.api.radarr.methods.lookupMovies
import com.iregados.deckarr.api.radarr.methods.removeMovieById
import com.iregados.deckarr.api.radarr.methods.setMovieMonitored
import com.iregados.deckarr.api.radarr.methods.systemStatus
import com.iregados.deckarr.core.data.ApiClientProvider
import com.iregados.deckarr.core.domain.RadarrRepository
import com.iregados.deckarr.core.domain.dto.RadarrLibraryState
import com.iregados.deckarr.core.domain.dto.RadarrSettings
import com.iregados.deckarr.core.util.dto.Notification
import com.iregados.deckarr.core.util.extension.emitError
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class RadarrRepositoryImpl(
    private val radarrApiProvider: ApiClientProvider<RadarrSettings, RadarrApi>,
    private val scope: CoroutineScope
) : RadarrRepository {
    private val _libraryState = MutableStateFlow(RadarrLibraryState())
    override val libraryState = _libraryState.asStateFlow()

    private val _notificationFlow = MutableSharedFlow<Notification>(
        replay = 0,
        extraBufferCapacity = 4
    )
    override val notificationFlow = _notificationFlow.asSharedFlow()

    init {
        scope.launch {
            radarrApiProvider.clientFlow.filterNotNull().collectLatest { api ->
                val apiConfig = api.config
                if (apiConfig.host.isEmpty() || apiConfig.apiKey.isEmpty()) {
                    _libraryState.update {
                        RadarrLibraryState(
                            isLoading = false,
                            isConfigLoaded = true,
                            needsConfiguration = true,
                        )
                    }
                } else {
                    _libraryState.update {
                        it.copy(
                            isLoading = true,
                            isConfigLoaded = true,
                            needsConfiguration = false,
                        )
                    }
                    refresh()
                }
            }
        }
    }

    override suspend fun refresh(): ApiResult<Boolean> = withContext(Dispatchers.IO) {
        if (_libraryState.value.needsConfiguration) {
            return@withContext ApiResult.Success(false)
        }

        _libraryState.update { it.copy(isLoading = true, error = null) }

        val moviesResult = getMovies()

        _libraryState.update { state ->
            state.copy(
                movies = moviesResult.getOrNull() ?: state.movies,
                isLoading = false,
                error = (moviesResult as? ApiResult.Error)?.message
            )
        }

        val moviesError = moviesResult as? ApiResult.Error
        if (moviesError != null && _libraryState.value.movies != null) {
            _notificationFlow.emitError("Error loading movies: ${moviesError.message}")
        }

        when (moviesResult) {
            is ApiResult.Success -> ApiResult.Success(true)
            is ApiResult.Error -> moviesResult
        }
    }

    override suspend fun systemStatus(
        connectionAddress: String,
        apiKey: String
    ): ApiResult<Boolean> = withContext(Dispatchers.IO) {
        radarrApiProvider
            .createTransient(RadarrSettings(connectionAddress, apiKey))
            .use { tempApi -> tempApi.systemStatus().map { true } }
    }

    override suspend fun getMovies(): ApiResult<List<Movie>> = withContext(Dispatchers.IO) {
        radarrApiProvider.withClient { api ->
            api.getMovies()
                .map { movies -> movies.sortedByDescending { it.added } }
        }
    }

    override suspend fun getMovieDetail(tmdbId: Long): ApiResult<Movie> =
        radarrApiProvider.withClient { api ->
            val added = api.getAddedMovieByTmdbId(tmdbId)
            if (added is ApiResult.Success) {
                added
            } else {
                api.findMovieByTmdbId(tmdbId)
            }
        }

    override suspend fun removeMovieById(
        movieId: Long,
        deleteFiles: Boolean,
        addImportExclusion: Boolean
    ): ApiResult<Boolean> {
        val result = radarrApiProvider.withClient { api ->
            api.removeMovieById(
                movieId,
                deleteFiles,
                addImportExclusion
            )
        }
        if (result is ApiResult.Success && result.data) {
            _libraryState.update { state ->
                state.copy(
                    movies = state.movies?.filter { it.id != movieId }
                )
            }
        }
        return result
    }

    override suspend fun addMovie(
        movie: Movie,
        qualityProfileId: Long,
        rootFolderPath: String,
        shouldMonitor: Boolean
    ): ApiResult<Movie> {
        val result = radarrApiProvider.withClient { api ->
            api.addMovie(
                movie.copy(
                    qualityProfileId = qualityProfileId,
                    rootFolderPath = rootFolderPath,
                    addOptions = AddOptions(
                        monitor = if (shouldMonitor) "movieOnly" else "none",
                        searchForMovie = false
                    ),
                    monitored = shouldMonitor,
                    minimumAvailability = "released"
                ),
            )
        }
        if (result is ApiResult.Success) {
            _libraryState.update { state ->
                val updatedMovies = ((state.movies ?: emptyList())
                    .filterNot { it.tmdbId == result.data.tmdbId || it.id == result.data.id } + result.data)
                    .sortedByDescending { it.added }
                state.copy(movies = updatedMovies)
            }
        }
        return result
    }

    override suspend fun getQualityProfiles() =
        radarrApiProvider.withClient { it.getQualityProfiles() }

    override suspend fun getRootFolders() =
        radarrApiProvider.withClient { it.getRootFolders() }

    override suspend fun getReleases(movieId: Long) =
        radarrApiProvider.withClient { it.getReleasesByRadarrId(movieId) }

    override suspend fun addRelease(
        radarrRelease: RadarrRelease
    ) = radarrApiProvider.withClient { it.addRelease(radarrRelease) }

    override suspend fun lookupMovies(query: String) =
        radarrApiProvider.withClient { it.lookupMovies(query) }

    override suspend fun setMovieMonitored(
        movieId: Long,
        monitored: Boolean,
    ): ApiResult<Boolean> {
        val result = radarrApiProvider.withClient { api ->
            api.setMovieMonitored(movieId, monitored)
        }
        if (result is ApiResult.Success) {
            _libraryState.update { state ->
                state.copy(
                    movies = state.movies?.map { movie ->
                        if (movie.id == movieId) movie.copy(monitored = result.data) else movie
                    }
                )
            }
        }
        return result
    }
}