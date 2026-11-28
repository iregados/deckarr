package com.iregados.deckarr.core.domain

import com.iregados.deckarr.api.common.ApiResult
import com.iregados.deckarr.api.sonarr.dto.Episode
import com.iregados.deckarr.api.sonarr.dto.Series
import com.iregados.deckarr.api.sonarr.dto.SonarrApiConfig
import com.iregados.deckarr.api.sonarr.dto.SonarrQualityProfile
import com.iregados.deckarr.api.sonarr.dto.SonarrRelease
import com.iregados.deckarr.api.sonarr.dto.SonarrRootFolder
import com.iregados.deckarr.core.domain.dto.SonarrLibraryState
import com.iregados.deckarr.core.util.dto.Notification
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow

interface SonarrRepository {
    val libraryState: StateFlow<SonarrLibraryState>
    val notificationFlow: SharedFlow<Notification>

    fun getConfigFlow(): Flow<SonarrApiConfig>

    suspend fun refresh(): ApiResult<Boolean>

    suspend fun testConnection(
        connectionAddress: String,
        apiKey: String
    ): ApiResult<Boolean>

    suspend fun getSeries(): ApiResult<List<Series>>

    suspend fun addSeries(
        series: Series,
        qualityProfileId: Long,
        rootFolderPath: String,
        shouldMonitor: Boolean
    ): ApiResult<Series>

    suspend fun removeSeriesById(
        seriesId: Long,
        deleteFiles: Boolean,
        addImportExclusion: Boolean
    ): ApiResult<Boolean>

    suspend fun getSeriesDetail(
        tvdbId: Long,
        tmdbId: Long = 0L,
        title: String = "",
    ): ApiResult<Series>

    suspend fun getSimilarSeries(tmdbId: Long): ApiResult<List<Series>>

    suspend fun getEpisodesBySonarrId(seriesId: Long): ApiResult<List<Episode>>

    suspend fun getReleases(episodeId: Long): ApiResult<List<SonarrRelease>>

    suspend fun getReleases(
        seriesId: Long,
        seasonNumber: Long
    ): ApiResult<List<SonarrRelease>>

    suspend fun addRelease(sonarrRelease: SonarrRelease): ApiResult<SonarrRelease>

    suspend fun getQualityProfiles(): ApiResult<List<SonarrQualityProfile>>

    suspend fun getRootFolders(): ApiResult<List<SonarrRootFolder>>

    suspend fun lookupSeries(query: String): ApiResult<List<Series>>
}