package com.iregados.deckarr.api.bazarr

import com.iregados.deckarr.api.bazarr.dto.BazarrApiConfig
import com.iregados.deckarr.api.common.ApiResult
import com.iregados.deckarr.api.common.BaseApi
import com.iregados.deckarr.api.common.util.HttpClientFactory
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.forms.FormDataContent
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.Parameters
import io.ktor.http.URLProtocol
import kotlinx.coroutines.CoroutineScope

class BazarrApi(
    protocol: URLProtocol,
    host: String,
    apiKey: String,
    private val basePath: String = "",
    parentScope: CoroutineScope? = null,
) : BaseApi(
    logTag = "com.iregados.deckarr.api.bazarr.BazarrApi",
    parentScope = parentScope,
) {
    val config = BazarrApiConfig(protocol, host, apiKey)

    override fun createClient(): HttpClient = HttpClientFactory.create(
        requestTimeoutMillis = 60_000,
        connectTimeoutMillis = 30_000,
        socketTimeoutMillis = 60_000,
    ) {
        defaultRequest {
            url {
                this.protocol = config.protocol
                this.host = config.host
            }
            header(HttpHeaders.Accept, ContentType.Application.Json.toString())
            header("X-API-KEY", config.apiKey)
        }
    }

    internal suspend inline fun <reified T> apiGet(
        path: String,
        crossinline block: HttpRequestBuilder.() -> Unit = {},
    ): ApiResult<T> = execute("apiGet", path) { httpClient ->
        httpClient.get("$basePath$path", block).body()
    }

    internal suspend fun apiPostForm(
        path: String,
        formParameters: Parameters,
        block: HttpRequestBuilder.() -> Unit = {},
    ): ApiResult<Boolean> = execute("apiPostForm", path) { httpClient ->
        httpClient.post("$basePath$path") {
            setBody(FormDataContent(formParameters))
            block()
        }
        true
    }
}
