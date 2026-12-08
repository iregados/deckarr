package com.iregados.deckarr.api.transmission.methods

import com.iregados.deckarr.api.common.ApiResult
import com.iregados.deckarr.api.common.dto.TorrentInitialDataImpl
import com.iregados.deckarr.api.common.interfaces.TorrentInitialData
import com.iregados.deckarr.api.transmission.TransmissionApi
import com.iregados.deckarr.api.transmission.dto.internal.SessionStatsRequest
import com.iregados.deckarr.api.transmission.dto.internal.SessionStatsResponse
import com.iregados.deckarr.api.transmission.dto.toTorrentSessionStats

suspend fun TransmissionApi.internalGetTorrentListAndStats(): ApiResult<TorrentInitialData> {
    val torrentList = when (val listResult = internalGetTorrentList()) {
        is ApiResult.Success -> listResult.data
        is ApiResult.Error -> return listResult
    }

    val statsResponse =
        rpcCall<SessionStatsRequest, SessionStatsResponse>(SessionStatsRequest())
    val stats = when (statsResponse) {
        is ApiResult.Success -> statsResponse.data.arguments.toTorrentSessionStats()
        is ApiResult.Error -> {
            log.w("Failed to load session stats: ${statsResponse.message}")
            null
        }
    }

    return ApiResult.Success(
        TorrentInitialDataImpl(
            torrentList = torrentList,
            torrentSessionStats = stats
        )
    )
}
