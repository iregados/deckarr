package com.iregados.deckarr.core.data

import co.touchlab.kermit.Logger
import co.touchlab.kermit.NoTagFormatter
import co.touchlab.kermit.loggerConfigInit
import co.touchlab.kermit.platformLogWriter
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.getAndUpdate
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.updateAndGet
import kotlin.coroutines.cancellation.CancellationException

class ApiClientProvider<S, T : AutoCloseable>(
    settingsFlow: Flow<S>,
    scope: CoroutineScope,
    private val factory: (S) -> T,
) {
    private data class HandleState(
        val activeCalls: Int = 0,
        val retired: Boolean = false,
    )

    private class ClientHandle<T : AutoCloseable>(
        val client: T,
    ) {
        val state = MutableStateFlow(HandleState())
    }

    private val log = Logger(
        config = loggerConfigInit(
            platformLogWriter(NoTagFormatter),
        ),
        tag = "com.iregados.deckarr.core.data.ApiClientProvider"
    )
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
            releaseHandle(handle)
        }
    }

    fun createTransient(settings: S): T = factory(settings)

    private fun swapClient(newClient: T) {
        val newHandle = ClientHandle(newClient)
        val previous = _handleFlow.getAndUpdate { newHandle }
        _clientFlow.value = newClient
        if (previous != null) {
            val previousState = previous.state.updateAndGet { it.copy(retired = true) }
            if (previousState.activeCalls == 0) {
                closeQuietly(previous.client)
            }
        }
    }

    private suspend fun acquireHandle(): ClientHandle<T> {
        while (true) {
            val candidate = _handleFlow.filterNotNull().first()
            val updated = candidate.state.updateAndGet { current ->
                if (current.retired) current else current.copy(activeCalls = current.activeCalls + 1)
            }
            if (!updated.retired) return candidate
        }
    }

    private fun releaseHandle(handle: ClientHandle<T>) {
        val updated = handle.state.updateAndGet { current ->
            current.copy(activeCalls = current.activeCalls - 1)
        }
        if (updated.retired && updated.activeCalls == 0) {
            closeQuietly(handle.client)
        }
    }

    private fun closeQuietly(client: T?) {
        if (client == null) return
        runCatching { client.close() }
            .onFailure { e ->
                log.e(e) { "Failed to close previous API client" }
            }
    }
}