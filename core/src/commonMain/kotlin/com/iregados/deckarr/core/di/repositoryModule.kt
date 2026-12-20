package com.iregados.deckarr.core.di

import com.iregados.deckarr.core.data.dao.DataStoreDao
import com.iregados.deckarr.core.data.repository.BazarrRepositoryImpl
import com.iregados.deckarr.core.data.repository.DownloadsRepositoryImpl
import com.iregados.deckarr.core.data.repository.PreferencesRepositoryImpl
import com.iregados.deckarr.core.data.repository.RadarrRepositoryImpl
import com.iregados.deckarr.core.data.repository.SonarrRepositoryImpl
import com.iregados.deckarr.core.data.repository.TmdbRepositoryImpl
import com.iregados.deckarr.core.data.repository.TorrentClientFactoryImpl
import com.iregados.deckarr.core.domain.BazarrRepository
import com.iregados.deckarr.core.domain.DownloadsRepository
import com.iregados.deckarr.core.domain.PreferencesRepository
import com.iregados.deckarr.core.domain.RadarrRepository
import com.iregados.deckarr.core.domain.SonarrRepository
import com.iregados.deckarr.core.domain.TmdbRepository
import com.iregados.deckarr.core.domain.TorrentClientFactory
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

val repositoryModule = module {
    includes(platformCoreModule)

    //LOCAL
    singleOf(::DataStoreDao)
    singleOf(::PreferencesRepositoryImpl) bind PreferencesRepository::class

    //REMOTE
    single<TorrentClientFactory> {
        TorrentClientFactoryImpl(get(KoinQualifiers.AppScope))
    }
    single<RadarrRepository> {
        RadarrRepositoryImpl(
            get(KoinQualifiers.RadarrApiProvider),
            get(KoinQualifiers.AppScope)
        )
    }
    single<SonarrRepository> {
        SonarrRepositoryImpl(
            get(KoinQualifiers.SonarrApiProvider),
            get(KoinQualifiers.AppScope)
        )
    }
    single<BazarrRepository> {
        BazarrRepositoryImpl(
            get(KoinQualifiers.BazarrApiProvider),
        )
    }
    single<TmdbRepository> {
        TmdbRepositoryImpl(
            get(),
            get(),
            get(),
            get(KoinQualifiers.AppScope)
        )
    }
    single<DownloadsRepository> {
        DownloadsRepositoryImpl(
            get(KoinQualifiers.TorrentClientProvider),
            get(KoinQualifiers.AppScope)
        )
    }
}