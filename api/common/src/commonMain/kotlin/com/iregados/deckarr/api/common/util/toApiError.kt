package com.iregados.deckarr.api.common.util

import com.iregados.deckarr.api.common.ApiError
import io.ktor.client.plugins.ResponseException
import io.ktor.http.HttpStatusCode
import kotlinx.serialization.SerializationException
import kotlin.coroutines.cancellation.CancellationException

fun Throwable.toApiError(): ApiError = when (this) {
    is CancellationException -> throw this
    is ResponseException -> response.status.toApiError()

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