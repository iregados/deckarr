package com.iregados.deckarr.api.common.util

import com.iregados.deckarr.api.common.ApiResult
import com.iregados.deckarr.api.common.interfaces.Torrent
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

private const val CONFIRM_ATTEMPTS = 20
private val CONFIRM_RETRY_DELAY = 250.milliseconds

suspend fun confirmTorrentState(
    fetchTorrents: suspend () -> ApiResult<List<Torrent>>,
    isConfirmed: (List<Torrent>) -> Boolean,
): ApiResult<List<Torrent>> {
    var lastError: ApiResult.Error? = null

    for (attempt in 0 until CONFIRM_ATTEMPTS) {
        if (attempt > 0) {
            delay(CONFIRM_RETRY_DELAY)
        }

        when (val result = fetchTorrents()) {
            is ApiResult.Error -> lastError = result
            is ApiResult.Success -> if (isConfirmed(result.data)) {
                return ApiResult.Success(result.data)
            }
        }
    }

    return lastError ?: ApiResult.Error("Torrent state change could not be confirmed")
}
