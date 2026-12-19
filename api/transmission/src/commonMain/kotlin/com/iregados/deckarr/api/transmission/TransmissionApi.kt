package com.iregados.deckarr.api.transmission

import com.iregados.deckarr.api.common.ApiError
import com.iregados.deckarr.api.common.ApiResult
import com.iregados.deckarr.api.common.BaseApi
import com.iregados.deckarr.api.common.interfaces.TorrentClientApi
import com.iregados.deckarr.api.common.util.HttpClientFactory
import com.iregados.deckarr.api.common.util.toApiError
import com.iregados.deckarr.api.transmission.dto.TransmissionApiConfig
import com.iregados.deckarr.api.transmission.methods.internalGetTorrentList
import com.iregados.deckarr.api.transmission.methods.internalGetTorrentListRecentlyActive
import com.iregados.deckarr.api.transmission.methods.internalPing
import com.iregados.deckarr.api.transmission.methods.internalRemoveTorrent
import com.iregados.deckarr.api.transmission.methods.internalResumeTorrent
import com.iregados.deckarr.api.transmission.methods.internalStopTorrent
import io.ktor.client.HttpClient
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.URLProtocol
import io.ktor.http.isSuccess
import kotlinx.coroutines.CoroutineScope
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.decodeFromJsonElement
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlin.concurrent.Volatile
import kotlin.io.encoding.Base64
import kotlin.io.encoding.ExperimentalEncodingApi

class TransmissionApi(
    protocol: URLProtocol,
    host: String,
    username: String,
    password: String,
    private val basePath: String,
    parentScope: CoroutineScope? = null,
) : BaseApi(
    logTag = "com.iregados.deckarr.api.transmission.TransmissionApi",
    parentScope = parentScope,
), TorrentClientApi {
    private val json = Json {
        isLenient = true
        ignoreUnknownKeys = true
        explicitNulls = false
        encodeDefaults = true
    }

    @Volatile
    private var sessionId: String? = null
    override val config = TransmissionApiConfig(
        protocol,
        host,
        username,
        password
    )

    @OptIn(ExperimentalEncodingApi::class)
    override fun createClient(): HttpClient {
        return HttpClientFactory.create(
            json = json,
            expectSuccess = false
        ) {
            defaultRequest {
                url {
                    this.protocol = config.protocol
                    this.host = config.host
                }
                header("Accept", "application/json")
                header("Content-Type", "application/json")
                if (config.username.isNotEmpty() && config.password.isNotEmpty()) {
                    header(
                        "Authorization",
                        "Basic " + Base64.encode("${config.username}:${config.password}".encodeToByteArray())
                    )
                }
            }
        }
    }

    private inline fun <reified Res> decodeRpcResponse(text: String): ApiResult<Res> {
        val element = json.parseToJsonElement(text)
        val result = element.jsonObject["result"]?.jsonPrimitive?.content
        return if (result != null && result != "success") {
            ApiResult.Error(ApiError.Unknown(result))
        } else {
            ApiResult.Success(json.decodeFromJsonElement<Res>(element))
        }
    }

    override suspend fun getTorrentList() = internalGetTorrentList()
    override suspend fun getTorrentListRecentlyActive() = internalGetTorrentListRecentlyActive()
    override suspend fun ping() = internalPing()
    override suspend fun stopTorrent(ids: List<String>) = internalStopTorrent(ids)
    override suspend fun resumeTorrent(ids: List<String>) = internalResumeTorrent(ids)
    override suspend fun removeTorrent(ids: List<String>, deleteLocalData: Boolean) =
        internalRemoveTorrent(ids, deleteLocalData)

    internal suspend inline fun <reified Req, reified Res> rpcCall(
        body: Req
    ): ApiResult<Res> = executeResult("rpcCall", "$basePath/rpc") { httpClient ->
        val response = httpClient.post("$basePath/rpc") {
            sessionId?.let { header("x-transmission-session-id", it) }
            setBody(body)
        }
        if (response.status.value == 409) {
            val newSessionId = response.headers["x-transmission-session-id"]
            if (newSessionId != null) {
                sessionId = newSessionId
                val retryResponse = httpClient.post("$basePath/rpc") {
                    header("x-transmission-session-id", newSessionId)
                    setBody(body)
                }
                if (!retryResponse.status.isSuccess()) {
                    return@executeResult ApiResult.Error(retryResponse.status.toApiError())
                }
                return@executeResult decodeRpcResponse<Res>(retryResponse.bodyAsText())
            }
        }
        if (!response.status.isSuccess()) {
            return@executeResult ApiResult.Error(response.status.toApiError())
        }
        decodeRpcResponse<Res>(response.bodyAsText())
    }
}