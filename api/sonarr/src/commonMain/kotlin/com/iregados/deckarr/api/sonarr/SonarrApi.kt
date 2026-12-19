package com.iregados.deckarr.api.sonarr

import com.iregados.deckarr.api.common.ApiResult
import com.iregados.deckarr.api.common.BaseApi
import com.iregados.deckarr.api.common.util.HttpClientFactory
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
import kotlinx.coroutines.CoroutineScope

class SonarrApi(
    protocol: URLProtocol,
    host: String,
    apiKey: String,
    private val basePath: String,
    parentScope: CoroutineScope? = null,
) : BaseApi(
    logTag = "com.iregados.deckarr.api.sonarr.SonarrApi",
    parentScope = parentScope,
) {
    val config = SonarrApiConfig(protocol, host, apiKey)

    override fun createClient(): HttpClient {
        return HttpClientFactory.create(
            requestTimeoutMillis = 60_000,
            connectTimeoutMillis = 30_000,
            socketTimeoutMillis = 60_000
        ) {
            defaultRequest {
                url {
                    this.protocol = config.protocol
                    this.host = config.host
                }
                header("Accept", "application/json")
                header("X-Api-Key", config.apiKey)
            }
        }
    }

    internal suspend inline fun <reified T> apiGet(path: String): ApiResult<T> =
        execute("apiGet", path) { httpClient -> httpClient.get("$basePath$path").body() }

    internal suspend inline fun apiDelete(path: String): ApiResult<Boolean> =
        execute("apiDelete", path) { httpClient ->
            httpClient.delete("$basePath$path")
            true
        }

    internal suspend inline fun <reified Req, reified Res> apiPost(
        path: String,
        body: Req
    ): ApiResult<Res> = execute("apiPost", path) { httpClient ->
        httpClient.post("$basePath$path") {
            header("Content-Type", "application/json")
            setBody(body)
        }.body()
    }

    internal suspend inline fun <reified Req, reified Res> apiPut(
        path: String,
        body: Req
    ): ApiResult<Res> = execute("apiPut", path) { httpClient ->
        httpClient.put("$basePath$path") {
            header("Content-Type", "application/json")
            setBody(body)
        }.body()
    }
}