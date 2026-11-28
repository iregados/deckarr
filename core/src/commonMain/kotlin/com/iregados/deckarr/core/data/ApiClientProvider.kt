package com.iregados.deckarr.core.data

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.getAndUpdate
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

class ApiClientProvider<S, T : AutoCloseable>(
    settingsFlow: Flow<S>,
    scope: CoroutineScope,
    private val factory: (S) -> T,
) {
    private val _clientFlow = MutableStateFlow<T?>(null)
    val clientFlow: StateFlow<T?> = _clientFlow.asStateFlow()

    init {
        settingsFlow
            .distinctUntilChanged()
            .onEach { settings ->
                val newClient = factory(settings)
                val previousClient = _clientFlow.getAndUpdate { newClient }
                previousClient?.close()
            }
            .launchIn(scope)
    }

    suspend fun current(): T = clientFlow.filterNotNull().first()

    fun createTransient(settings: S): T = factory(settings)
}