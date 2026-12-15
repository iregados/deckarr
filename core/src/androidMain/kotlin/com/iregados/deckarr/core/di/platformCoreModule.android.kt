package com.iregados.deckarr.core.di

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import com.iregados.deckarr.core.data.createDataStore
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.dsl.module

internal actual val platformCoreModule: Module = module {
    single<DataStore<Preferences>> { createDataStore(androidContext()) }
}
