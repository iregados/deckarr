package com.iregados.deckarr.feature.releases.di

import com.iregados.deckarr.feature.releases.SearchReleaseViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val releasesModule = module {
    viewModelOf(::SearchReleaseViewModel)
}
