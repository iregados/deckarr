package com.iregados.deckarr.core.di

import com.iregados.deckarr.api.bazarr.BazarrApi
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
import org.koin.dsl.module

fun apiModule(tmdbAccessToken: String) = module {
    single(KoinQualifiers.AppScope) { CoroutineScope(SupervisorJob() + Dispatchers.IO) }

    single(KoinQualifiers.RadarrApiProvider) {
        val preferencesRepository: PreferencesRepository = get()
        val appScope: CoroutineScope = get(KoinQualifiers.AppScope)
        ApiClientProvider(
            settingsFlow = preferencesRepository.getRadarrSettings(),
            scope = appScope,
        ) { settings ->
            val address = ConnectionAddress.parse(settings.connectionAddress)
            RadarrApi(
                protocol = address.protocol,
                host = address.host,
                apiKey = settings.apiKey,
                basePath = address.path,
                parentScope = appScope,
            )
        }
    }

    single(KoinQualifiers.SonarrApiProvider) {
        val preferencesRepository: PreferencesRepository = get()
        val appScope: CoroutineScope = get(KoinQualifiers.AppScope)
        ApiClientProvider(
            settingsFlow = preferencesRepository.getSonarrSettings(),
            scope = appScope,
        ) { settings ->
            val address = ConnectionAddress.parse(settings.connectionAddress)
            SonarrApi(
                protocol = address.protocol,
                host = address.host,
                apiKey = settings.apiKey,
                basePath = address.path,
                parentScope = appScope,
            )
        }
    }

    single(KoinQualifiers.BazarrApiProvider) {
        val preferencesRepository: PreferencesRepository = get()
        val appScope: CoroutineScope = get(KoinQualifiers.AppScope)
        ApiClientProvider(
            settingsFlow = preferencesRepository.getBazarrSettings(),
            scope = appScope,
        ) { settings ->
            val address = ConnectionAddress.parse(settings.connectionAddress)
            BazarrApi(
                protocol = address.protocol,
                host = address.host,
                apiKey = settings.apiKey,
                basePath = address.path,
                parentScope = appScope,
            )
        }
    }

    single {
        TmdbApi(
            config = TmdbApiConfig(
                accessToken = tmdbAccessToken
            ),
            parentScope = get(KoinQualifiers.AppScope),
        )
    }

    single(KoinQualifiers.TorrentClientProvider) {
        val preferencesRepository: PreferencesRepository = get()
        val torrentClientFactory: TorrentClientFactory = get()
        ApiClientProvider(
            settingsFlow = preferencesRepository.getDownloadsSettings(),
            scope = get(KoinQualifiers.AppScope),
            factory = torrentClientFactory::create,
        )
    }
}