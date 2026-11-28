package com.iregados.deckarr.core.di

import com.iregados.deckarr.api.common.util.ConnectionAddress
import com.iregados.deckarr.api.radarr.RadarrApi
import com.iregados.deckarr.api.sonarr.SonarrApi
import com.iregados.deckarr.api.tmdb.TmdbApi
import com.iregados.deckarr.api.tmdb.dto.TmdbApiConfig
import com.iregados.deckarr.core.data.ApiClientProvider
import com.iregados.deckarr.core.domain.PreferencesRepository
import com.iregados.deckarr.core.domain.TorrentClientFactory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import org.koin.core.qualifier.named
import org.koin.dsl.module

val apiModule = module {
    single(named("AppScope")) { CoroutineScope(SupervisorJob() + Dispatchers.IO) }

    single(named("RadarrApiProvider")) {
        val preferencesRepository: PreferencesRepository = get()
        ApiClientProvider(
            settingsFlow = preferencesRepository.getRadarrSettings(),
            scope = get(named("AppScope")),
        ) { settings ->
            val address = ConnectionAddress.parse(settings.connectionAddress)
            RadarrApi(
                protocol = address.protocol,
                host = address.host,
                apiKey = settings.apiKey,
                basePath = address.path,
            )
        }
    }

    single(named("SonarrApiProvider")) {
        val preferencesRepository: PreferencesRepository = get()
        ApiClientProvider(
            settingsFlow = preferencesRepository.getSonarrSettings(),
            scope = get(named("AppScope")),
        ) { settings ->
            val address = ConnectionAddress.parse(settings.connectionAddress)
            SonarrApi(
                protocol = address.protocol,
                host = address.host,
                apiKey = settings.apiKey,
                basePath = address.path,
            )
        }
    }

    single {
        TmdbApi(
            config = TmdbApiConfig(
                accessToken = getProperty("tmdb.accessToken", "")
            )
        )
    }

    single(named("TorrentClientProvider")) {
        val preferencesRepository: PreferencesRepository = get()
        val torrentClientFactory: TorrentClientFactory = get()
        ApiClientProvider(
            settingsFlow = preferencesRepository.getDownloadsSettings(),
            scope = get(named("AppScope")),
            factory = torrentClientFactory::create,
        )
    }
}