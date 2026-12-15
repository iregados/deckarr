package com.iregados.deckarr.api.radarr.dto

import kotlinx.serialization.Serializable

@Serializable
internal data class MovieEditorRequest(
    val movieIds: List<Long>,
    val monitored: Boolean,
)
