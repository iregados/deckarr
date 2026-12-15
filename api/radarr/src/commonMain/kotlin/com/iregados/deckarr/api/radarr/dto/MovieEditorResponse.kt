package com.iregados.deckarr.api.radarr.dto

import kotlinx.serialization.Serializable

@Serializable
internal data class MovieEditorResponse(
    val id: Long,
    val monitored: Boolean,
)
