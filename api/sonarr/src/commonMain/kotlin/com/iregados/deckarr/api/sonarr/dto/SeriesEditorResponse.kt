package com.iregados.deckarr.api.sonarr.dto

import kotlinx.serialization.Serializable

@Serializable
internal data class SeriesEditorResponse(
    val id: Long,
    val monitored: Boolean,
)
