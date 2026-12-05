package com.iregados.deckarr.core.data.repository

import com.iregados.deckarr.api.common.ApiResult

internal data class TmdbDiscoveryResult<T>(
    val recommended: List<T>?,
    val popular: List<T>?,
    val trending: List<T>?,
    val error: ApiResult.Error?,
)
