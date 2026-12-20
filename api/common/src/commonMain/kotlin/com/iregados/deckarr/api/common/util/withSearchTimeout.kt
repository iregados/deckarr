package com.iregados.deckarr.api.common.util

import io.ktor.client.plugins.HttpTimeoutConfig
import io.ktor.client.plugins.timeout
import io.ktor.client.request.HttpRequestBuilder

fun HttpRequestBuilder.withSearchTimeout(
    timeoutMillis: Long = HttpTimeoutConfig.INFINITE_TIMEOUT_MS,
) {
    timeout {
        requestTimeoutMillis = timeoutMillis
        socketTimeoutMillis = timeoutMillis
    }
}
