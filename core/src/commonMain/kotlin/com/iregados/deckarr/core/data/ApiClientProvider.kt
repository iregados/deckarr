package com.iregados.deckarr.core.data

import co.touchlab.kermit.Logger
import co.touchlab.kermit.NoTagFormatter
import co.touchlab.kermit.loggerConfigInit
import co.touchlab.kermit.platformLogWriter
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlin.coroutines.cancellation.CancellationException

class ApiClientProvider<S, T : AutoCloseable>(
    settingsFlow: Flow<S>,
    scope: CoroutineScope,
    private val factory: (S) -> T,
) {
    private class ClientHandle<T : AutoCloseable>(
        val client: T,
    ) {
        var activeCalls: Int = 0
        var retired: Boolean = false
    }

    private val log = Logger(
        config = loggerConfigInit(
            platformLogWriter(NoTagFormatter),
        ),
        tag = "com.iregados.deckarr.core.data.ApiClientProvider"
    )
    private val mutex = Mutex()
    private val _handleFlow = MutableStateFlow<ClientHandle<T>?>(null)
    private val _clientFlow = MutableStateFlow<T?>(null)
    val clientFlow: StateFlow<T?> = _clientFlow.asStateFlow()

    init {
        settingsFlow
            .distinctUntilChanged()
            .onEach { settings ->
                val newClient = try {
                    factory(settings)
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    log.e(e) { "Failed to create API client for updated settings" }
                    return@onEach
                }
                swapClient(newClient)
            }
            .catch { e ->
                log.e(e) { "Settings flow failed in ApiClientProvider" }
            }
            .launchIn(scope)
    }

    suspend fun <R> withClient(block: suspend (T) -> R): R {
        val handle = acquireHandle()
        return try {
            block(handle.client)
        } finally {
            withContext(NonCancellable) {
                releaseHandle(handle)
            }
        }
    }

    fun createTransient(settings: S): T = factory(settings)

    private suspend fun swapClient(newClient: T) {
        val newHandle = ClientHandle(newClient)
        var installed = false
        val toClose = try {
            mutex.withLock {
                val previous = _handleFlow.value
                _handleFlow.value = newHandle
                _clientFlow.value = newClient
                installed = true
                if (previous != null) {
                    previous.retired = true
                    if (previous.activeCalls == 0) previous.client else null
                } else {
                    null
                }
            }
        } catch (e: CancellationException) {
            if (!installed) {
                closeQuietly(newClient)
            }
            throw e
        }
        closeQuietly(toClose)
    }

    private suspend fun acquireHandle(): ClientHandle<T> {
        while (true) {
            val candidate = _handleFlow.filterNotNull().first()
            val acquired = mutex.withLock {
                if (!candidate.retired) {
                    candidate.activeCalls++
                    true
                } else {
                    false
                }
            }
            if (acquired) return candidate
        }
    }

    private suspend fun releaseHandle(handle: ClientHandle<T>) {
        val toClose = mutex.withLock {
            handle.activeCalls--
            if (handle.retired && (handle.activeCalls == 0)) handle.client else null
        }
        closeQuietly(toClose)
    }

    private fun closeQuietly(client: T?) {
        if (client == null) return
        runCatching { client.close() }
            .onFailure { e ->
                log.e(e) { "Failed to close previous API client" }
            }
    }
}