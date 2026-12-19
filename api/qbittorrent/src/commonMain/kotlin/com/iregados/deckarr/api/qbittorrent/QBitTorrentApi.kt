package com.iregados.deckarr.api.qbittorrent

import co.touchlab.kermit.Logger
import co.touchlab.kermit.NoTagFormatter
import co.touchlab.kermit.loggerConfigInit
import co.touchlab.kermit.platformLogWriter
import com.iregados.deckarr.api.common.ApiError
import com.iregados.deckarr.api.common.ApiResult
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlin.concurrent.Volatile
import kotlin.coroutines.cancellation.CancellationException

class QBitTorrentApi(
    private val protocol: URLProtocol,
    private val host: String,
    private val username: String,
    private val password: String,
    private val basePath: String
) : TorrentClientApi {
    internal val log = Logger(
        config = loggerConfigInit(
            platformLogWriter(NoTagFormatter)
        ),
        tag = "com.iregados.deckarr.api.qbittorrent.QBitTorrentApi"
    )
    private val clientDelegate = lazy { createClient(protocol, host) }
    private val client: HttpClient by clientDelegate
    private val loginMutex = Mutex()
    @Volatile
    internal var rid: Long = 0
    override val config = QBitTorrentApiConfig(
        protocol,
        host,
        username,
        password
    )

    override fun close() {
        if (clientDelegate.isInitialized()) {
            clientDelegate.value.close()
        }
    }


    private fun createClient(
        protocol: URLProtocol,
        host: String,
    ): HttpClient {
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
                    this.protocol = protocol
                    this.host = host
                }
                header("Accept", "*/*")
                header("Referer", "${protocol.name}://$host")
                header("Content-Type", "application/x-www-form-urlencoded;charset=UTF-8")
            }
        }
    }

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
    ): ApiResult<T> = executeWithAuth(path, "apiGet") {
        client.get("$basePath$path") {
            parameters.forEach { (key, value) -> parameter(key, value) }
        }
    }

    internal suspend inline fun <reified Req, reified Res> apiPost(
        path: String,
        body: Req,
    ): ApiResult<Res> = executeWithAuth(path, "apiPost") {
        client.post("$basePath$path") {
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
        crossinline send: suspend () -> HttpResponse,
    ): ApiResult<Res> = withContext(Dispatchers.IO) {
        try {
            for (attempt in 0..1) {
                val response = send()
                if (response.status.value == 403 && attempt == 0) {
                    if (!login()) {
                        return@withContext ApiResult.Error(ApiError.Unauthorized())
                    }
                    continue
                }
                if (response.status.value != 200) {
                    return@withContext ApiResult.Error(response.status.toApiError())
                }
                return@withContext ApiResult.Success(response.body())
            }
            ApiResult.Error(ApiError.Unauthorized())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            log.e("$label $path error: ${e.message ?: "Unknown error"}")
            ApiResult.Error(e.toApiError())
        }
    }

    private suspend fun login(): Boolean = loginMutex.withLock {
        try {
            val response = client.post("$basePath/api/v2/auth/login") {
                setBody(FormDataContent(Parameters.build {
                    append("username", username)
                    append("password", password)
                }))

                header("Origin", "${protocol.name}://$host")
            }
            if (response.status.value !in listOf(200, 204)) return@withLock false
            response.bodyAsText().trim().equals("Ok.", ignoreCase = true)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            log.e("Login failed: ${e.message}")
            false
        }
    }
}