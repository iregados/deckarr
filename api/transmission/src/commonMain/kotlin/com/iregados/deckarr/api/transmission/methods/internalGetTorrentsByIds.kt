package com.iregados.deckarr.api.transmission.methods

import com.iregados.deckarr.api.common.ApiResult
import com.iregados.deckarr.api.common.interfaces.Torrent
import com.iregados.deckarr.api.transmission.TransmissionApi
import com.iregados.deckarr.api.transmission.dto.TransmissionActivityResponse
import com.iregados.deckarr.api.transmission.dto.internal.TorrentByIdsRequest

internal suspend fun TransmissionApi.internalGetTorrentsByIds(
    ids: List<Int>
): ApiResult<List<Torrent>> = when (
    val response = rpcCall<TorrentByIdsRequest, TransmissionActivityResponse>(
        TorrentByIdsRequest(
            arguments = TorrentByIdsRequest.Arguments(ids = ids)
        )
    )
) {
    is ApiResult.Success -> ApiResult.Success(response.data.torrents)
    is ApiResult.Error -> response
}
