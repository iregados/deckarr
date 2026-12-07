package com.iregados.deckarr.api.transmission.methods

import com.iregados.deckarr.api.common.ApiResult
import com.iregados.deckarr.api.common.interfaces.Torrent
import com.iregados.deckarr.api.transmission.TransmissionApi
import com.iregados.deckarr.api.transmission.dto.TransmissionActivityResponse
import com.iregados.deckarr.api.transmission.dto.internal.TorrentListRequest

suspend fun TransmissionApi.internalGetTorrentList(): ApiResult<List<Torrent>> = when (
    val response = rpcCall<TorrentListRequest, TransmissionActivityResponse>(TorrentListRequest())
) {
    is ApiResult.Success -> ApiResult.Success(response.data.torrents)
    is ApiResult.Error -> ApiResult.Error(response.message)
}
