package com.iregados.deckarr.api.tmdb

import com.iregados.deckarr.api.common.ApiResult
import com.iregados.deckarr.api.common.BaseApi
import com.iregados.deckarr.api.common.util.HttpClientFactory
import com.iregados.deckarr.api.tmdb.dto.TmdbApiConfig
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.http.HttpHeaders
import io.ktor.http.URLProtocol
import kotlinx.coroutines.CoroutineScope

class TmdbApi(
    val config: TmdbApiConfig,
    parentScope: CoroutineScope? = null,
) : BaseApi(
    logTag = "com.iregados.deckarr.api.tmdb.TmdbApi",
    parentScope = parentScope,
) {
    override fun createClient(): HttpClient {
        return HttpClientFactory.create {
            defaultRequest {
                url {
                    protocol = URLProtocol.HTTPS
                    host = HOST
                }
                header(HttpHeaders.Accept, "application/json")
                if (config.accessToken.isNotBlank()) {
                    header(HttpHeaders.Authorization, "Bearer ${config.accessToken}")
                }
            }
        }
    }

    internal suspend inline fun <reified T> apiGet(
        path: String,
        crossinline block: HttpRequestBuilder.() -> Unit = {}
    ): ApiResult<T> = execute("apiGet", path) { httpClient ->
        httpClient.get("$BASE_PATH$path", block).body()
    }

    companion object {
        private const val HOST = "api.themoviedb.org"
        private const val BASE_PATH = "/3"
    }
}