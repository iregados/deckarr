package com.iregados.deckarr.feature.subtitles.di

import com.iregados.deckarr.feature.subtitles.SearchSubtitlesViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val subtitlesModule = module {
    viewModelOf(::SearchSubtitlesViewModel)
}
