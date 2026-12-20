package com.iregados.deckarr.feature.movies.di

import com.iregados.deckarr.feature.movies.movie_detail.MovieDetailViewModel
import com.iregados.deckarr.feature.movies.movies.MoviesViewModel
import com.iregados.deckarr.feature.movies.movies_list.MoviesListViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val moviesModule = module {
    viewModelOf(::MoviesViewModel)
    viewModelOf(::MovieDetailViewModel)
    viewModelOf(::MoviesListViewModel)
}