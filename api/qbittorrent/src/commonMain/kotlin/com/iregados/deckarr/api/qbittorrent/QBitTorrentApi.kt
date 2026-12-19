package com.iregados.deckarr.api.qbittorrent

import com.iregados.deckarr.api.common.ApiError
import com.iregados.deckarr.api.common.ApiResult
import com.iregados.deckarr.api.common.BaseApi
import com.iregados.deckarr.api.common.interfaces.TorrentClientApi
import com.iregados.deckarr.api.common.util.HttpClientFactory
import com.iregados.deckarr.api.common.util.toApiError
import com.iregados.deckarr.api.qbittorrent.dto.QBitTorrentApiConfig
import com.iregados.deckarr.api.qbittorrent.methods.internalGetTorrentList
import com.iregados.deckarr.api.qbittorrent.methods.internalGetTorrentListRecentlyActive
import com.iregados.deckarr.api.qbittorrent.methods.internalPing
import com.iregados.deckarr.api.qbittorrent.methods.internalRemoveTorrent
import com.iregados.deckarr.api.qbittorrent.methods.internalResumeTorrent
import com.iregados.deckarr.api.qbittorrent.methods.internalStopTorrent
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.cookies.HttpCookies
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.request.forms.FormDataContent
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.Parameters
import io.ktor.http.URLProtocol
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.serialization.json.Json
import kotlin.concurrent.Volatile
import kotlin.coroutines.cancellation.CancellationException

class QBitTorrentApi(
    protocol: URLProtocol,
    host: String,
    username: String,
    password: String,
    private val basePath: String,
    parentScope: CoroutineScope? = null,
) : BaseApi(
    logTag = "com.iregados.deckarr.api.qbittorrent.QBitTorrentApi",
    parentScope = parentScope,
), TorrentClientApi {
    private val activeLogin = MutableStateFlow<Deferred<Boolean>?>(null)
    @Volatile
    internal var rid: Long = 0
    override val config = QBitTorrentApiConfig(
        protocol,
        host,
        username,
        password
    )

    override fun createClient(): HttpClient {
        return HttpClientFactory.create(
            json = Json {
                isLenient = true
                ignoreUnknownKeys = true
                explicitNulls = false
                encodeDefaults = true
            },
            expectSuccess = false
        ) {
            install(HttpCookies)

            defaultRequest {
                url {
                    this.protocol = config.protocol
                    this.host = config.host
                }
                header("Accept", "*/*")
                header("Referer", "${config.protocol.name}://${config.host}")
                header("Content-Type", "application/x-www-form-urlencoded;charset=UTF-8")
            }
        }
    }

    internal fun logWarning(message: String) = log.w(message)

    override suspend fun getTorrentList() = internalGetTorrentList()
    override suspend fun getTorrentListRecentlyActive() = internalGetTorrentListRecentlyActive()
    override suspend fun ping() = internalPing()
    override suspend fun stopTorrent(ids: List<String>) = internalStopTorrent(ids)
    override suspend fun resumeTorrent(ids: List<String>) = internalResumeTorrent(ids)
    override suspend fun removeTorrent(ids: List<String>, deleteLocalData: Boolean) =
        internalRemoveTorrent(ids, deleteLocalData)

    internal suspend inline fun <reified T> apiGet(
        path: String,
        parameters: Map<String, String> = emptyMap(),
    ): ApiResult<T> = executeWithAuth(path, "apiGet") { httpClient ->
        httpClient.get("$basePath$path") {
            parameters.forEach { (key, value) -> parameter(key, value) }
        }
    }

    internal suspend inline fun <reified Req, reified Res> apiPost(
        path: String,
        body: Req,
    ): ApiResult<Res> = executeWithAuth(path, "apiPost") { httpClient ->
        httpClient.post("$basePath$path") {
            if (body is Map<*, *>) {
                val parameters = Parameters.build {
                    body.forEach { (key, value) ->
                        if (key is String && value is String) {
                            append(key, value)
                        }
                    }
                }
                setBody(FormDataContent(parameters))
            } else {
                setBody(body)
            }
        }
    }

    private suspend inline fun <reified Res> executeWithAuth(
        path: String,
        label: String,
        crossinline send: suspend (HttpClient) -> HttpResponse,
    ): ApiResult<Res> = executeResult(label, path) { httpClient ->
        for (attempt in 0..1) {
            val response = send(httpClient)
            if (response.status.value == 403 && attempt == 0) {
                if (!login()) {
                    return@executeResult ApiResult.Error(ApiError.Unauthorized())
                }
                continue
            }
            if (response.status.value != 200) {
                return@executeResult ApiResult.Error(response.status.toApiError())
            }
            return@executeResult ApiResult.Success(response.body())
        }
        ApiResult.Error(ApiError.Unauthorized())
    }

    private suspend fun login(): Boolean {
        while (true) {
            activeLogin.value?.let { return it.await() }

            val candidate = apiScope.async(start = CoroutineStart.LAZY) {
                performLogin()
            }
            if (activeLogin.compareAndSet(null, candidate)) {
                candidate.invokeOnCompletion {
                    activeLogin.compareAndSet(candidate, null)
                }
                candidate.start()
                return candidate.await()
            } else {
                candidate.cancel()
            }
        }
    }

    private suspend fun performLogin(): Boolean {
        return try {
            val response = client.post("$basePath/api/v2/auth/login") {
                setBody(FormDataContent(Parameters.build {
                    append("username", config.username)
                    append("password", config.password)
                }))

                header("Origin", "${config.protocol.name}://${config.host}")
            }
            if (response.status.value !in listOf(200, 204)) return false
            response.bodyAsText().trim().equals("Ok.", ignoreCase = true)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            log.e("Login failed: ${e.message}")
            false
        }
    }
}