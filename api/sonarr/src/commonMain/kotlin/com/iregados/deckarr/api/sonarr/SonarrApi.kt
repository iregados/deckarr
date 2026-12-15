package com.iregados.deckarr.api.sonarr

import co.touchlab.kermit.Logger
import co.touchlab.kermit.NoTagFormatter
import co.touchlab.kermit.loggerConfigInit
import co.touchlab.kermit.platformLogWriter
import com.iregados.deckarr.api.common.ApiResult
import com.iregados.deckarr.api.common.util.HttpClientFactory
import com.iregados.deckarr.api.common.util.toApiError
import com.iregados.deckarr.api.sonarr.dto.SonarrApiConfig
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.http.URLProtocol
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.coroutines.cancellation.CancellationException

class SonarrApi(
    protocol: URLProtocol,
    host: String,
    apiKey: String,
    private val basePath: String,
) : AutoCloseable {
    private val log = Logger(
        config = loggerConfigInit(
            platformLogWriter(NoTagFormatter)
        ),
        tag = "com.iregados.deckarr.api.common.SonarrApi"
    )
    val config = SonarrApiConfig(protocol, host, apiKey)
    private val clientDelegate = lazy { createClient(protocol, host, apiKey) }
    private val client: HttpClient by clientDelegate

    override fun close() {
        if (clientDelegate.isInitialized()) {
            clientDelegate.value.close()
        }
    }

    private fun createClient(
        protocol: URLProtocol,
        host: String,
        apiKey: String,
    ): HttpClient {
        return HttpClientFactory.create(
            requestTimeoutMillis = 60_000,
            connectTimeoutMillis = 30_000,
            socketTimeoutMillis = 60_000
        ) {
            defaultRequest {
                url {
                    this.protocol = protocol
                    this.host = host
                }
                header("Accept", "application/json")
                header("X-Api-Key", apiKey)
            }
        }
    }

    internal suspend inline fun <reified T> apiGet(path: String): ApiResult<T> =
        withContext(Dispatchers.IO) {
            try {
                val response = client.get("$basePath$path")
                ApiResult.Success(response.body())
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                log.e("apiGet error: ${e.message ?: "Unknown error"}")
                ApiResult.Error(e.toApiError())
            }
        }

    internal suspend inline fun apiDelete(path: String): ApiResult<Boolean> =
        withContext(Dispatchers.IO) {
            try {
                client.delete("$basePath$path")
                ApiResult.Success(true)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                log.e("apiDelete error: ${e.message ?: "Unknown error"}")
                ApiResult.Error(e.toApiError())
            }
        }

    internal suspend inline fun <reified Req, reified Res> apiPost(
        path: String,
        body: Req
    ): ApiResult<Res> = withContext(Dispatchers.IO) {
        try {
            val response = client.post("$basePath$path") {
                header("Content-Type", "application/json")
                setBody(body)
            }
            ApiResult.Success(response.body())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            log.e("apiPost error: ${e.message ?: "Unknown error"}")
            ApiResult.Error(e.toApiError())
        }
    }

    internal suspend inline fun <reified Req, reified Res> apiPut(
        path: String,
        body: Req
    ): ApiResult<Res> = withContext(Dispatchers.IO) {
        try {
            val response = client.put("$basePath$path") {
                header("Content-Type", "application/json")
                setBody(body)
            }
            ApiResult.Success(response.body())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            log.e("apiPut error: ${e.message ?: "Unknown error"}")
            ApiResult.Error(e.toApiError())
        }
    }
}