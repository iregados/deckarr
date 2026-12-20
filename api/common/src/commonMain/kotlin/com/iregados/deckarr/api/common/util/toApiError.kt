package com.iregados.deckarr.api.common.util

import com.iregados.deckarr.api.common.ApiError
import io.ktor.client.network.sockets.ConnectTimeoutException
import io.ktor.client.network.sockets.SocketTimeoutException
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.plugins.ResponseException
import io.ktor.http.HttpStatusCode
import kotlinx.serialization.SerializationException
import kotlin.coroutines.cancellation.CancellationException

fun Throwable.toApiError(): ApiError = when (this) {
    is CancellationException -> throw this
    is ResponseException -> response.status.toApiError()
    is HttpRequestTimeoutException, is SocketTimeoutException ->
        ApiError.Network("Request timed out")

    is ConnectTimeoutException ->
        ApiError.Network("Connection timed out")

    is SerializationException ->
        ApiError.Serialization(message ?: "Invalid response")

    else ->
        ApiError.Network(message ?: "Unknown error")
}

fun HttpStatusCode.toApiError(): ApiError = when (this) {
    HttpStatusCode.Unauthorized, HttpStatusCode.Forbidden ->
        ApiError.Unauthorized(description)

    HttpStatusCode.NotFound ->
        ApiError.NotFound(description)

    else ->
        ApiError.Server(value, description)
}