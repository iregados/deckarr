package com.iregados.deckarr.api.tmdb.dto

import kotlinx.serialization.Serializable

@Serializable
data class TmdbGenre(
    val id: Long,
    val name: String,
)
