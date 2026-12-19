package com.iregados.deckarr.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.iregados.deckarr.api.common.ApiResult
import com.iregados.deckarr.core.domain.DownloadsRepository
import com.iregados.deckarr.core.domain.PreferencesRepository
import com.iregados.deckarr.core.domain.RadarrRepository
import com.iregados.deckarr.core.domain.SonarrRepository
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
    private val downloadsRepository: DownloadsRepository,
    private val preferencesRepository: PreferencesRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(SettingsState())
    val uiState = combine(
        _uiState,
        preferencesRepository.getRadarrSettings(),
        preferencesRepository.getSonarrSettings(),
        preferencesRepository.getDownloadsSettings(),
        preferencesRepository.getTheme(),
    ) { currentState, radarrSettings, sonarrSettings, downloadsSettings, theme ->
        currentState.copy(
            radarr = currentState.radarr.copy(savedConfig = radarrSettings),
            sonarr = currentState.sonarr.copy(savedConfig = sonarrSettings),
            downloads = currentState.downloads.copy(savedConfig = downloadsSettings),
            currentTheme = theme,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = _uiState.value,
    )

    private val _notificationFlow = MutableSharedFlow<Notification>(replay = 0, extraBufferCapacity = 1)
    val notificationFlow = _notificationFlow.asSharedFlow()

    private enum class ServiceType { Radarr, Sonarr, Downloads }

    private val testJobs = mutableMapOf<ServiceType, Job>()
    private val persistJobs = mutableMapOf<ServiceType, Job>()

    fun onEvent(event: SettingsEvent) {
        when (event) {
            is SettingsEvent.TestRadarrConnection -> testService(
                service = ServiceType.Radarr,
                config = event.settings.normalized(),
                serviceName = "Radarr",
                updateState = SettingsState::withRadarr,
                test = { radarrRepository.testConnection(it.connectionAddress, it.apiKey) },
            )

            is SettingsEvent.SaveRadarrSettings -> saveService(
                service = ServiceType.Radarr,
                config = event.settings.normalized(),
                getState = SettingsState::radarr,
                updateState = SettingsState::withRadarr,
                persist = { preferencesRepository.setRadarrSettings(it.connectionAddress, it.apiKey) },
            )

            SettingsEvent.ResetRadarrStatus -> resetService(ServiceType.Radarr, SettingsState::withRadarr)

            SettingsEvent.RemoveRadarrSettings -> removeService(
                ServiceType.Radarr,
                SettingsState::radarr,
                SettingsState::withRadarr,
                preferencesRepository::clearRadarrSettings,
            )

            is SettingsEvent.TestSonarrConnection -> testService(
                service = ServiceType.Sonarr,
                config = event.settings.normalized(),
                serviceName = "Sonarr",
                updateState = SettingsState::withSonarr,
                test = { sonarrRepository.testConnection(it.connectionAddress, it.apiKey) },
            )

            is SettingsEvent.SaveSonarrSettings -> saveService(
                service = ServiceType.Sonarr,
                config = event.settings.normalized(),
                getState = SettingsState::sonarr,
                updateState = SettingsState::withSonarr,
                persist = { preferencesRepository.setSonarrSettings(it.connectionAddress, it.apiKey) },
            )

            SettingsEvent.ResetSonarrStatus -> resetService(ServiceType.Sonarr, SettingsState::withSonarr)

            SettingsEvent.RemoveSonarrSettings -> removeService(
                ServiceType.Sonarr,
                SettingsState::sonarr,
                SettingsState::withSonarr,
                preferencesRepository::clearSonarrSettings,
            )

            is SettingsEvent.TestDownloadsConnection -> testService(
                service = ServiceType.Downloads,
                config = event.settings.normalized(),
                serviceName = "Torrent Client",
                updateState = SettingsState::withDownloads,
                test = {
                    downloadsRepository.testConnection(
                        selectedClient = it.selectedClient,
                        connectionAddress = it.connectionAddress,
                        username = it.username,
                        password = it.password,
                    )
                },
            )

            is SettingsEvent.SaveDownloadsSettings -> saveService(
                service = ServiceType.Downloads,
                config = event.settings.normalized(),
                getState = SettingsState::downloads,
                updateState = SettingsState::withDownloads,
                persist = {
                    preferencesRepository.setDownloadsSettings(
                        selectedClient = it.selectedClient,
                        connectionAddress = it.connectionAddress,
                        username = it.username,
                        password = it.password,
                    )
                },
            )

            SettingsEvent.ResetDownloadsStatus -> resetService(ServiceType.Downloads, SettingsState::withDownloads)

            SettingsEvent.RemoveDownloadsSettings -> removeService(
                ServiceType.Downloads,
                SettingsState::downloads,
                SettingsState::withDownloads,
                preferencesRepository::clearDownloadsSettings,
            )

            is SettingsEvent.SetTheme -> {
                viewModelScope.launch { preferencesRepository.setTheme(event.theme) }
            }
        }
    }

    private fun <T> testService(
        service: ServiceType,
        config: T,
        serviceName: String,
        updateState: ConfigUpdater<T>,
        test: suspend (T) -> ApiResult<Boolean>,
    ) {
        testJobs.remove(service)?.cancel()
        val job = viewModelScope.launch(start = CoroutineStart.LAZY) {
            _uiState.update { state ->
                updateState(state) {
                    it.copy(
                        isTesting = true,
                        testedConfig = null,
                        isSaved = false,
                    )
                }
            }

            val response = test(config)
            if (response is ApiResult.Error) {
                _notificationFlow.emitError("Error while connecting to $serviceName: ${response.message}")
            }

            if (testJobs[service] == coroutineContext[Job]) {
                _uiState.update { state ->
                    updateState(state) {
                        it.copy(
                            isTesting = false,
                            testedConfig = if (response is ApiResult.Success) config else null,
                        )
                    }
                }
            }
        }
        testJobs[service] = job
        job.start()
    }

    private fun <T> saveService(
        service: ServiceType,
        config: T,
        getState: (SettingsState) -> ServiceConfigurationState<T>,
        updateState: ConfigUpdater<T>,
        persist: suspend (T) -> Unit,
    ) {
        val current = getState(_uiState.value)
        if (current.isSaved || persistJobs[service]?.isActive == true) return

        val tested = current.testedConfig
        if (!current.isTestedFor(config) || tested == null) {
            _uiState.update { state ->
                updateState(state) { it.copy(testedConfig = null) }
            }
            viewModelScope.launch {
                _notificationFlow.emitError("Test connection before saving")
            }
            return
        }

        persistJobs[service] = viewModelScope.launch {
            persist(tested)
            _uiState.update { state ->
                updateState(state) {
                    it.copy(
                        testedConfig = null,
                        isSaved = true,
                    )
                }
            }
        }
    }

    private fun <T> removeService(
        service: ServiceType,
        getState: (SettingsState) -> ServiceConfigurationState<T>,
        updateState: ConfigUpdater<T>,
        clear: suspend () -> Unit,
    ) {
        val current = getState(_uiState.value)
        if (current.isSaved || persistJobs[service]?.isActive == true) return

        testJobs.remove(service)?.cancel()
        persistJobs[service] = viewModelScope.launch {
            clear()
            _uiState.update { state ->
                updateState(state) {
                    it.copy(
                        isTesting = false,
                        testedConfig = null,
                        isSaved = true,
                    )
                }
            }
        }
    }

    private fun <T> resetService(
        service: ServiceType,
        updateState: ConfigUpdater<T>,
    ) {
        testJobs.remove(service)?.cancel()
        _uiState.update { state ->
            updateState(state) {
                it.copy(
                    isTesting = false,
                    testedConfig = null,
                    isSaved = false,
                )
            }
        }
    }
}
