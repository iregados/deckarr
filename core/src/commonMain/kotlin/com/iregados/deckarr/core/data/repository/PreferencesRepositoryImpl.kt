package com.iregados.deckarr.core.data.repository

import co.touchlab.kermit.Logger
import co.touchlab.kermit.NoTagFormatter
import co.touchlab.kermit.loggerConfigInit
import co.touchlab.kermit.platformLogWriter
import com.iregados.deckarr.core.data.dao.DataStoreDao
import com.iregados.deckarr.core.domain.PreferencesRepository
import com.iregados.deckarr.core.domain.dto.BazarrSettings
import com.iregados.deckarr.core.domain.dto.DownloadsSettings
import com.iregados.deckarr.core.domain.dto.RadarrSettings
import com.iregados.deckarr.core.domain.dto.SonarrSettings
import com.iregados.deckarr.core.domain.util.APP_THEME
import com.iregados.deckarr.core.domain.util.BAZARR_API_KEY
import com.iregados.deckarr.core.domain.util.BAZARR_CONNECTION_ADDRESS
import com.iregados.deckarr.core.domain.util.DOWNLOADS_CONNECTION_ADDRESS
import com.iregados.deckarr.core.domain.util.DOWNLOADS_PASSWORD
import com.iregados.deckarr.core.domain.util.DOWNLOADS_SELECTED_CLIENT
import com.iregados.deckarr.core.domain.util.DOWNLOADS_USERNAME
import com.iregados.deckarr.core.domain.util.RADARR_API_KEY
import com.iregados.deckarr.core.domain.util.RADARR_CONNECTION_ADDRESS
import com.iregados.deckarr.core.domain.util.RADARR_QUALITY_PROFILE_ID
import com.iregados.deckarr.core.domain.util.RADARR_ROOT_FOLDER_PATH
import com.iregados.deckarr.core.domain.util.SONARR_API_KEY
import com.iregados.deckarr.core.domain.util.SONARR_CONNECTION_ADDRESS
import com.iregados.deckarr.core.domain.util.SONARR_QUALITY_PROFILE_ID
import com.iregados.deckarr.core.domain.util.SONARR_ROOT_FOLDER_PATH
import com.iregados.deckarr.core.domain.util.TorrentClientOption
import com.iregados.deckarr.core.util.dto.ThemeOption
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json

class PreferencesRepositoryImpl(
    private val dataStoreDao: DataStoreDao
) : PreferencesRepository {
    private val log = Logger(
        config = loggerConfigInit(
            platformLogWriter(NoTagFormatter)
        ),
        tag = "com.iregados.deckarr.core.data.repository.PreferencesRepositoryImpl"
    )
    private val json = Json

    override suspend fun setRadarrSettings(
        connectionAddress: String,
        apiKey: String
    ) {
        dataStoreDao.saveStrings(
            mapOf(
                RADARR_CONNECTION_ADDRESS to connectionAddress,
                RADARR_API_KEY to apiKey,
            )
        )
    }

    override suspend fun setSonarrSettings(
        connectionAddress: String,
        apiKey: String
    ) {
        dataStoreDao.saveStrings(
            mapOf(
                SONARR_CONNECTION_ADDRESS to connectionAddress,
                SONARR_API_KEY to apiKey,
            )
        )
    }

    override suspend fun setBazarrSettings(
        connectionAddress: String,
        apiKey: String
    ) {
        dataStoreDao.saveStrings(
            mapOf(
                BAZARR_CONNECTION_ADDRESS to connectionAddress,
                BAZARR_API_KEY to apiKey,
            )
        )
    }

    override suspend fun setDownloadsSettings(
        selectedClient: TorrentClientOption,
        connectionAddress: String,
        username: String,
        password: String
    ) {
        dataStoreDao.saveStrings(
            mapOf(
                DOWNLOADS_SELECTED_CLIENT to json.encodeToString(selectedClient),
                DOWNLOADS_CONNECTION_ADDRESS to connectionAddress,
                DOWNLOADS_USERNAME to username,
                DOWNLOADS_PASSWORD to password,
            )
        )
    }

    override suspend fun clearRadarrSettings() {
        dataStoreDao.removeKeys(
            stringKeys = listOf(
                RADARR_CONNECTION_ADDRESS,
                RADARR_API_KEY,
                RADARR_ROOT_FOLDER_PATH,
            ),
            longKeys = listOf(RADARR_QUALITY_PROFILE_ID),
        )
    }

    override suspend fun clearSonarrSettings() {
        dataStoreDao.removeKeys(
            stringKeys = listOf(
                SONARR_CONNECTION_ADDRESS,
                SONARR_API_KEY,
                SONARR_ROOT_FOLDER_PATH,
            ),
            longKeys = listOf(SONARR_QUALITY_PROFILE_ID),
        )
    }

    override suspend fun clearBazarrSettings() {
        dataStoreDao.removeKeys(
            stringKeys = listOf(
                BAZARR_CONNECTION_ADDRESS,
                BAZARR_API_KEY,
            ),
        )
    }

    override suspend fun clearDownloadsSettings() {
        dataStoreDao.removeKeys(
            stringKeys = listOf(
                DOWNLOADS_SELECTED_CLIENT,
                DOWNLOADS_CONNECTION_ADDRESS,
                DOWNLOADS_USERNAME,
                DOWNLOADS_PASSWORD,
            ),
        )
    }

    override suspend fun setRadarrRootFolderPath(
        rootFolderPath: String
    ) {
        dataStoreDao.saveString(RADARR_ROOT_FOLDER_PATH, rootFolderPath)
    }

    override suspend fun setRadarrQualityProfileId(
        qualityProfileId: Long
    ) {
        dataStoreDao.saveLong(RADARR_QUALITY_PROFILE_ID, qualityProfileId)
    }

    override suspend fun setSonarrRootFolderPath(
        rootFolderPath: String
    ) {
        dataStoreDao.saveString(SONARR_ROOT_FOLDER_PATH, rootFolderPath)
    }

    override suspend fun setSonarrQualityProfileId(
        qualityProfileId: Long
    ) {
        dataStoreDao.saveLong(SONARR_QUALITY_PROFILE_ID, qualityProfileId)
    }

    override suspend fun setTheme(
        theme: String
    ) {
        dataStoreDao.saveString(APP_THEME, theme)
    }

    override fun getRadarrSettings(): Flow<RadarrSettings> {
        return dataStoreDao.getStrings(
            RADARR_CONNECTION_ADDRESS,
            RADARR_API_KEY,
        ).map { values ->
            RadarrSettings(
                connectionAddress = values[RADARR_CONNECTION_ADDRESS] ?: "",
                apiKey = values[RADARR_API_KEY] ?: "",
            )
        }.distinctUntilChanged()
    }

    override fun getSonarrSettings(): Flow<SonarrSettings> {
        return dataStoreDao.getStrings(
            SONARR_CONNECTION_ADDRESS,
            SONARR_API_KEY,
        ).map { values ->
            SonarrSettings(
                connectionAddress = values[SONARR_CONNECTION_ADDRESS] ?: "",
                apiKey = values[SONARR_API_KEY] ?: "",
            )
        }.distinctUntilChanged()
    }

    override fun getBazarrSettings(): Flow<BazarrSettings> {
        return dataStoreDao.getStrings(
            BAZARR_CONNECTION_ADDRESS,
            BAZARR_API_KEY,
        ).map { values ->
            BazarrSettings(
                connectionAddress = values[BAZARR_CONNECTION_ADDRESS] ?: "",
                apiKey = values[BAZARR_API_KEY] ?: "",
            )
        }.distinctUntilChanged()
    }

    override fun getDownloadsSettings(): Flow<DownloadsSettings> {
        return dataStoreDao.getStrings(
            DOWNLOADS_SELECTED_CLIENT,
            DOWNLOADS_CONNECTION_ADDRESS,
            DOWNLOADS_USERNAME,
            DOWNLOADS_PASSWORD,
        ).map { values ->
            DownloadsSettings(
                selectedClient = decodeTorrentClient(values[DOWNLOADS_SELECTED_CLIENT]),
                connectionAddress = values[DOWNLOADS_CONNECTION_ADDRESS] ?: "",
                username = values[DOWNLOADS_USERNAME] ?: "",
                password = values[DOWNLOADS_PASSWORD] ?: "",
            )
        }.distinctUntilChanged()
    }

    private fun decodeTorrentClient(raw: String?): TorrentClientOption {
        if (raw == null) return TorrentClientOption.Transmission
        return runCatching {
            json.decodeFromString<TorrentClientOption>(raw)
        }.getOrElse { e ->
            log.e(e) { "Failed to decode saved torrent client, falling back to Transmission" }
            TorrentClientOption.Transmission
        }
    }

    override fun getRadarrRootFolderPath(): Flow<String?> {
        return dataStoreDao.getString(RADARR_ROOT_FOLDER_PATH)
    }

    override fun getRadarrQualityProfileId(): Flow<Long?> {
        return dataStoreDao.getLong(RADARR_QUALITY_PROFILE_ID)
    }

    override fun getSonarrRootFolderPath(): Flow<String?> {
        return dataStoreDao.getString(SONARR_ROOT_FOLDER_PATH)
    }

    override fun getSonarrQualityProfileId(): Flow<Long?> {
        return dataStoreDao.getLong(SONARR_QUALITY_PROFILE_ID)
    }

    override fun getTheme(): Flow<String> {
        return dataStoreDao.getString(APP_THEME).map {
            it ?: ThemeOption.System
        }.distinctUntilChanged()
    }
}