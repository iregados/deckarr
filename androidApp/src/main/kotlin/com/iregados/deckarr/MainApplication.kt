package com.iregados.deckarr

import android.app.Application
import com.iregados.deckarr.core.di.apiModule
import com.iregados.deckarr.core.di.repositoryModule
import com.iregados.deckarr.feature.downloads.di.downloadsModule
import com.iregados.deckarr.feature.library.di.libraryModule
import com.iregados.deckarr.feature.movies.di.moviesModule
import com.iregados.deckarr.feature.navigation.di.navigationModule
import com.iregados.deckarr.feature.person.di.personModule
import com.iregados.deckarr.feature.releases.di.releasesModule
import com.iregados.deckarr.feature.search.di.searchModule
import com.iregados.deckarr.feature.series.di.seriesModule
import com.iregados.deckarr.feature.settings.di.settingsModule
import com.iregados.deckarr.feature.subtitles.di.subtitlesModule
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin
import org.koin.core.logger.Level

class MainApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            // Log Koin into Android logger
            androidLogger(if (BuildConfig.DEBUG) Level.INFO else Level.ERROR)
            // Reference Android context
            androidContext(this@MainApplication)
            // Load modules
            modules(
                apiModule(tmdbAccessToken = BuildConfig.TMDB_ACCESS_TOKEN),
                repositoryModule,
                downloadsModule,
                libraryModule,
                moviesModule,
                navigationModule,
                personModule,
                releasesModule,
                searchModule,
                seriesModule,
                settingsModule,
                subtitlesModule
            )
        }
    }
}