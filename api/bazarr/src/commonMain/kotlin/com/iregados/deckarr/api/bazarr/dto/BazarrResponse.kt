package com.iregados.deckarr.api.bazarr.dto

import kotlinx.serialization.Serializable

@Serializable
data class BazarrResponse<T>(
    val data: T,
)
