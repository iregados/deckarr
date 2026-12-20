package com.iregados.deckarr.api.bazarr.methods

import com.iregados.deckarr.api.bazarr.BazarrApi
import com.iregados.deckarr.api.bazarr.dto.BazarrResponse
import com.iregados.deckarr.api.bazarr.dto.BazarrSystemStatus
import com.iregados.deckarr.api.common.ApiResult
import com.iregados.deckarr.api.common.util.map

suspend fun BazarrApi.systemStatus(): ApiResult<BazarrSystemStatus> =
    apiGet<BazarrResponse<BazarrSystemStatus>>("/api/system/status")
        .map { it.data }
