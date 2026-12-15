package com.iregados.deckarr.api.sonarr.dto

import kotlinx.serialization.Serializable

@Serializable
internal data class SeriesEditorRequest(
    val seriesIds: List<Long>,
    val monitored: Boolean,
)
