package com.iregados.deckarr.api.radarr

import com.iregados.deckarr.api.common.ApiResult
import com.iregados.deckarr.api.common.BaseApi
import com.iregados.deckarr.api.common.util.HttpClientFactory
import com.iregados.deckarr.api.radarr.dto.RadarrApiConfig
import com.iregados.deckarr.api.radarr.dto.RadarrImage
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.http.URLProtocol
import kotlinx.coroutines.CoroutineScope
import kotlinx.serialization.KSerializer
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import kotlinx.serialization.json.Json
import kotlinx.serialization.modules.SerializersModule

class RadarrApi(
    protocol: URLProtocol,
    host: String,
    apiKey: String,
    private val basePath: String,
    parentScope: CoroutineScope? = null,
) : BaseApi(
    logTag = "com.iregados.deckarr.api.radarr.RadarrApi",
    parentScope = parentScope,
) {
    val config = RadarrApiConfig(protocol, host, apiKey)

    override fun createClient(): HttpClient {
        return HttpClientFactory.create(
            json = Json {
                isLenient = true
                ignoreUnknownKeys = true
                explicitNulls = false
                serializersModule = SerializersModule {
                    contextual(
                        RadarrImage::class,
                        ImageUrlSerializer("${config.protocol.name}://${config.host.substringBefore("/")}$basePath")
                    )
                }
            }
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

    internal suspend inline fun <reified T> apiGet(
        path: String,
        crossinline block: HttpRequestBuilder.() -> Unit = {},
    ): ApiResult<T> = execute("apiGet", path) { httpClient ->
        httpClient.get("$basePath$path", block).body()
    }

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