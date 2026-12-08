package com.iregados.deckarr.api.common.dto

import kotlinx.serialization.Serializable

@Serializable
enum class TrackerStatus {
    WORKING,
    NOT_WORKING,
    UNKNOWN
}
