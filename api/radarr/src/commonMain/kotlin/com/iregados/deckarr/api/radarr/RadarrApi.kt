package com.iregados.deckarr.api.radarr

import co.touchlab.kermit.Logger
import co.touchlab.kermit.NoTagFormatter
import co.touchlab.kermit.loggerConfigInit
import co.touchlab.kermit.platformLogWriter
import com.iregados.deckarr.api.common.ApiResult
import com.iregados.deckarr.api.common.util.HttpClientFactory
import com.iregados.deckarr.api.common.util.toApiError
import com.iregados.deckarr.api.radarr.dto.RadarrApiConfig
import com.iregados.deckarr.api.radarr.dto.RadarrImage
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
import kotlinx.serialization.KSerializer
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import kotlinx.serialization.json.Json
import kotlinx.serialization.modules.SerializersModule
import kotlin.coroutines.cancellation.CancellationException

class RadarrApi(
    protocol: URLProtocol,
    host: String,
    apiKey: String,
    private val basePath: String,
) : AutoCloseable {
    private val log = Logger(
        config = loggerConfigInit(
            platformLogWriter(NoTagFormatter)
        ),
        tag = "com.iregados.deckarr.api.radarr.RadarrApi"
    )
    val config = RadarrApiConfig(protocol, host, apiKey)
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
            json = Json {
                isLenient = true
                ignoreUnknownKeys = true
                explicitNulls = false
                serializersModule = SerializersModule {
                    contextual(
                        RadarrImage::class,
                        ImageUrlSerializer("${protocol.name}://${host.substringBefore("/")}$basePath")
                    )
                }
            }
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
        execute("apiGet", path) { client.get("$basePath$path").body() }

    internal suspend inline fun apiDelete(path: String): ApiResult<Boolean> =
        execute("apiDelete", path) {
            client.delete("$basePath$path")
            true
        }

    internal suspend inline fun <reified Req, reified Res> apiPost(
        path: String,
        body: Req
    ): ApiResult<Res> = execute("apiPost", path) {
        client.post("$basePath$path") {
            header("Content-Type", "application/json")
            setBody(body)
        }.body()
    }

    internal suspend inline fun <reified Req, reified Res> apiPut(
        path: String,
        body: Req
    ): ApiResult<Res> = execute("apiPut", path) {
        client.put("$basePath$path") {
            header("Content-Type", "application/json")
            setBody(body)
        }.body()
    }

    private suspend inline fun <T> execute(
        label: String,
        path: String,
        crossinline block: suspend () -> T,
    ): ApiResult<T> = withContext(Dispatchers.IO) {
        try {
            ApiResult.Success(block())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            log.e("$label $path error: ${e.message ?: "Unknown error"}")
            ApiResult.Error(e.toApiError())
        }
    }

    private class ImageUrlSerializer(
        private val base: String
    ) : KSerializer<RadarrImage> {
        private val delegate = RadarrImage.serializer()
        override val descriptor: SerialDescriptor = delegate.descriptor

        override fun deserialize(decoder: Decoder): RadarrImage {
            val image = delegate.deserialize(decoder)
            return image.copy(url = image.url?.let { "$base$it" })
        }

        override fun serialize(encoder: Encoder, value: RadarrImage) =
            delegate.serialize(encoder, value)
    }
}