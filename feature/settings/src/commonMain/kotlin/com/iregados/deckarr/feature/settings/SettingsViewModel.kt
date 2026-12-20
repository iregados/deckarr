package com.iregados.deckarr.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.iregados.deckarr.api.common.ApiResult
import com.iregados.deckarr.core.domain.BazarrRepository
import com.iregados.deckarr.core.domain.DownloadsRepository
import com.iregados.deckarr.core.domain.PreferencesRepository
import com.iregados.deckarr.core.domain.RadarrRepository
import com.iregados.deckarr.core.domain.SonarrRepository
import com.iregados.deckarr.core.domain.dto.BazarrSettings
import com.iregados.deckarr.core.domain.dto.DownloadsSettings
import com.iregados.deckarr.core.domain.dto.RadarrSettings
import com.iregados.deckarr.core.domain.dto.SonarrSettings
import com.iregados.deckarr.core.util.dto.Notification
import com.iregados.deckarr.core.util.extension.emitError
import com.iregados.deckarr.feature.settings.util.normalized
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private typealias ConfigUpdater<T> = (
    SettingsState,
    (ServiceConfigurationState<T>) -> ServiceConfigurationState<T>,
) -> SettingsState

class SettingsViewModel(
    private val radarrRepository: RadarrRepository,
    private val sonarrRepository: SonarrRepository,
    private val bazarrRepository: BazarrRepository,
    private val downloadsRepository: DownloadsRepository,
    private val preferencesRepository: PreferencesRepository,
) : ViewModel() {
    private data class SavedSettings(
        val radarr: RadarrSettings,
        val sonarr: SonarrSettings,
        val bazarr: BazarrSettings,
        val downloads: DownloadsSettings,
        val theme: String,
    )

    private val _uiState = MutableStateFlow(SettingsState())
    private val savedSettingsFlow = combine(
        preferencesRepository.getRadarrSettings(),
        preferencesRepository.getSonarrSettings(),
        preferencesRepository.getBazarrSettings(),
        preferencesRepository.getDownloadsSettings(),
        preferencesRepository.getTheme(),
        ::SavedSettings,
    )

    val uiState = combine(_uiState, savedSettingsFlow) { currentState, saved ->
        currentState.copy(
            radarr = currentState.radarr.copy(savedConfig = saved.radarr),
            sonarr = currentState.sonarr.copy(savedConfig = saved.sonarr),
            bazarr = currentState.bazarr.copy(savedConfig = saved.bazarr),
            downloads = currentState.downloads.copy(savedConfig = saved.downloads),
            currentTheme = saved.theme,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = _uiState.value,
    )

    private val _notificationFlow = MutableSharedFlow<Notification>(replay = 0, extraBufferCapacity = 1)
    val notificationFlow = _notificationFlow.asSharedFlow()

    private enum class ServiceType { Radarr, Sonarr, Bazarr, Downloads }

    private class ServiceSpec<T>(
        val type: ServiceType,
        val name: String,
        val getState: (SettingsState) -> ServiceConfigurationState<T>,
        val updateState: ConfigUpdater<T>,
        val test: suspend (T) -> ApiResult<Boolean>,
        val persist: suspend (T) -> Unit,
        val clear: suspend () -> Unit,
    )

    private val radarrSpec = ServiceSpec(
        type = ServiceType.Radarr,
        name = "Radarr",
        getState = SettingsState::radarr,
        updateState = SettingsState::withRadarr,
        test = { radarrRepository.testConnection(it.connectionAddress, it.apiKey) },
        persist = { preferencesRepository.setRadarrSettings(it.connectionAddress, it.apiKey) },
        clear = preferencesRepository::clearRadarrSettings,
    )

    private val sonarrSpec = ServiceSpec(
        type = ServiceType.Sonarr,
        name = "Sonarr",
        getState = SettingsState::sonarr,
        updateState = SettingsState::withSonarr,
        test = { sonarrRepository.testConnection(it.connectionAddress, it.apiKey) },
        persist = { preferencesRepository.setSonarrSettings(it.connectionAddress, it.apiKey) },
        clear = preferencesRepository::clearSonarrSettings,
    )

    private val bazarrSpec = ServiceSpec(
        type = ServiceType.Bazarr,
        name = "Bazarr",
        getState = SettingsState::bazarr,
        updateState = SettingsState::withBazarr,
        test = { bazarrRepository.testConnection(it.connectionAddress, it.apiKey) },
        persist = { preferencesRepository.setBazarrSettings(it.connectionAddress, it.apiKey) },
        clear = preferencesRepository::clearBazarrSettings,
    )

    private val downloadsSpec = ServiceSpec(
        type = ServiceType.Downloads,
        name = "Torrent Client",
        getState = SettingsState::downloads,
        updateState = SettingsState::withDownloads,
        test = {
            downloadsRepository.testConnection(
                selectedClient = it.selectedClient,
                connectionAddress = it.connectionAddress,
                username = it.username,
                password = it.password,
            )
        },
        persist = {
            preferencesRepository.setDownloadsSettings(
                selectedClient = it.selectedClient,
                connectionAddress = it.connectionAddress,
                username = it.username,
                password = it.password,
            )
        },
        clear = preferencesRepository::clearDownloadsSettings,
    )

    private val testJobs = mutableMapOf<ServiceType, Job>()
    private val persistJobs = mutableMapOf<ServiceType, Job>()

    fun onEvent(event: SettingsEvent) {
        when (event) {
            is SettingsEvent.TestRadarrConnection -> testService(radarrSpec, event.settings.normalized())
            is SettingsEvent.SaveRadarrSettings -> saveService(radarrSpec, event.settings.normalized())
            SettingsEvent.ResetRadarrStatus -> resetService(radarrSpec)
            SettingsEvent.RemoveRadarrSettings -> removeService(radarrSpec)

            is SettingsEvent.TestSonarrConnection -> testService(sonarrSpec, event.settings.normalized())
            is SettingsEvent.SaveSonarrSettings -> saveService(sonarrSpec, event.settings.normalized())
            SettingsEvent.ResetSonarrStatus -> resetService(sonarrSpec)
            SettingsEvent.RemoveSonarrSettings -> removeService(sonarrSpec)

            is SettingsEvent.TestBazarrConnection -> testService(bazarrSpec, event.settings.normalized())
            is SettingsEvent.SaveBazarrSettings -> saveService(bazarrSpec, event.settings.normalized())
            SettingsEvent.ResetBazarrStatus -> resetService(bazarrSpec)
            SettingsEvent.RemoveBazarrSettings -> removeService(bazarrSpec)

            is SettingsEvent.TestDownloadsConnection -> testService(downloadsSpec, event.settings.normalized())
            is SettingsEvent.SaveDownloadsSettings -> saveService(downloadsSpec, event.settings.normalized())
            SettingsEvent.ResetDownloadsStatus -> resetService(downloadsSpec)
            SettingsEvent.RemoveDownloadsSettings -> removeService(downloadsSpec)

            is SettingsEvent.SetTheme -> {
                viewModelScope.launch { preferencesRepository.setTheme(event.theme) }
            }
        }
    }

    private fun <T> testService(
        spec: ServiceSpec<T>,
        config: T,
    ) {
        testJobs.remove(spec.type)?.cancel()
        val job = viewModelScope.launch(start = CoroutineStart.LAZY) {
            _uiState.update { state ->
                spec.updateState(state) {
                    it.copy(
                        isTesting = true,
                        testedConfig = null,
                        isSaved = false,
                    )
                }
            }

            val response = spec.test(config)
            if (response is ApiResult.Error) {
                _notificationFlow.emitError("Error while connecting to ${spec.name}: ${response.message}")
            }

            if (testJobs[spec.type] == coroutineContext[Job]) {
                _uiState.update { state ->
                    spec.updateState(state) {
                        it.copy(
                            isTesting = false,
                            testedConfig = if (response is ApiResult.Success) config else null,
                        )
                    }
                }
            }
        }
        testJobs[spec.type] = job
        job.start()
    }

    private fun <T> saveService(
        spec: ServiceSpec<T>,
        config: T,
    ) {
        val current = spec.getState(_uiState.value)
        if (current.isSaved || persistJobs[spec.type]?.isActive == true) return

        val tested = current.testedConfig
        if (!current.isTestedFor(config) || tested == null) {
            _uiState.update { state ->
                spec.updateState(state) { it.copy(testedConfig = null) }
            }
            viewModelScope.launch {
                _notificationFlow.emitError("Test connection before saving")
            }
            return
        }

        persistJobs[spec.type] = viewModelScope.launch {
            spec.persist(tested)
            _uiState.update { state ->
                spec.updateState(state) {
                    it.copy(
                        testedConfig = null,
                        isSaved = true,
                    )
                }
            }
        }
    }

    private fun <T> removeService(spec: ServiceSpec<T>) {
        val current = spec.getState(_uiState.value)
        if (current.isSaved || persistJobs[spec.type]?.isActive == true) return

        testJobs.remove(spec.type)?.cancel()
        persistJobs[spec.type] = viewModelScope.launch {
            spec.clear()
            _uiState.update { state ->
                spec.updateState(state) {
                    it.copy(
                        isTesting = false,
                        testedConfig = null,
                        isSaved = true,
                    )
                }
            }
        }
    }

    private fun <T> resetService(spec: ServiceSpec<T>) {
        testJobs.remove(spec.type)?.cancel()
        _uiState.update { state ->
            spec.updateState(state) {
                it.copy(
                    isTesting = false,
                    testedConfig = null,
                    isSaved = false,
                )
            }
        }
    }
}
