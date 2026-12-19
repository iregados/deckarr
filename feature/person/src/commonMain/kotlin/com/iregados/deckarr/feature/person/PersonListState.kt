package com.iregados.deckarr.feature.person

import com.iregados.deckarr.api.tmdb.dto.TmdbCastMember

data class PersonListState(
    val isLoading: Boolean = true,
    val people: List<TmdbCastMember>? = null,
    val error: String? = null,
)
