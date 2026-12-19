package com.iregados.deckarr.api.common

import co.touchlab.kermit.Logger
import co.touchlab.kermit.NoTagFormatter
import co.touchlab.kermit.loggerConfigInit
import co.touchlab.kermit.platformLogWriter
import com.iregados.deckarr.api.common.util.toApiError
import io.ktor.client.HttpClient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.withContext
import kotlin.concurrent.Volatile
import kotlin.coroutines.cancellation.CancellationException

abstract class BaseApi(
    logTag: String,
    parentScope: CoroutineScope? = null,
) : AutoCloseable {
    protected val log = Logger(
        config = loggerConfigInit(
            platformLogWriter(NoTagFormatter),
        ),
        tag = logTag,
    )

    @Volatile
    private var isClosed = false

    private val clientDelegate = lazy {
        createClient().also {
            if (isClosed) it.close()
        }
    }
    protected val client: HttpClient by clientDelegate

    private val apiScopeDelegate = lazy {
        CoroutineScope(
            SupervisorJob(parentScope?.coroutineContext?.get(Job)) + Dispatchers.IO,
        ).also {
            if (isClosed) it.cancel()
        }
    }
    protected val apiScope: CoroutineScope by apiScopeDelegate

    protected abstract fun createClient(): HttpClient

    override fun close() {
        isClosed = true
        if (apiScopeDelegate.isInitialized()) {
            apiScopeDelegate.value.cancel()
        }
        if (clientDelegate.isInitialized()) {
            clientDelegate.value.close()
        }
    }

    protected suspend fun <T> execute(
        label: String,
        path: String? = null,
        block: suspend (HttpClient) -> T,
    ): ApiResult<T> = executeResult(label, path) { httpClient ->
        ApiResult.Success(block(httpClient))
    }

    protected suspend fun <T> executeResult(
        label: String,
        path: String? = null,
        block: suspend (HttpClient) -> ApiResult<T>,
    ): ApiResult<T> = withContext(Dispatchers.IO) {
        try {
            block(client)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val target = if (path != null) "$label $path" else label
            log.e("$target error: ${e.message ?: "Unknown error"}")
            ApiResult.Error(e.toApiError())
        }
    }
}
