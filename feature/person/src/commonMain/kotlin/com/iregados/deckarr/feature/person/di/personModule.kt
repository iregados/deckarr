package com.iregados.deckarr.feature.person.di

import com.iregados.deckarr.feature.person.PersonDetailViewModel
import com.iregados.deckarr.feature.person.PersonListViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val personModule = module {
    viewModelOf(::PersonDetailViewModel)
    viewModelOf(::PersonListViewModel)
}
