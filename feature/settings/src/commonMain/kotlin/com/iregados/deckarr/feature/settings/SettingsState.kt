package com.iregados.deckarr.feature.settings

import com.iregados.deckarr.core.domain.dto.BazarrSettings
import com.iregados.deckarr.core.domain.dto.DownloadsSettings
import com.iregados.deckarr.core.domain.dto.RadarrSettings
import com.iregados.deckarr.core.domain.dto.SonarrSettings
import com.iregados.deckarr.core.domain.util.TorrentClientOption
import com.iregados.deckarr.core.util.dto.ThemeOption

data class SettingsState(
    val currentTheme: String = ThemeOption.System,
    val radarr: ServiceConfigurationState<RadarrSettings> = ServiceConfigurationState(
        savedConfig = RadarrSettings(connectionAddress = "", apiKey = ""),
    ),
    val sonarr: ServiceConfigurationState<SonarrSettings> = ServiceConfigurationState(
        savedConfig = SonarrSettings(connectionAddress = "", apiKey = ""),
    ),
    val bazarr: ServiceConfigurationState<BazarrSettings> = ServiceConfigurationState(
        savedConfig = BazarrSettings(connectionAddress = "", apiKey = ""),
    ),
    val downloads: ServiceConfigurationState<DownloadsSettings> = ServiceConfigurationState(
        savedConfig = DownloadsSettings(
            selectedClient = TorrentClientOption.Transmission,
            connectionAddress = "",
            username = "",
            password = "",
        ),
    ),
) {
    internal fun withRadarr(
        transform: (ServiceConfigurationState<RadarrSettings>) -> ServiceConfigurationState<RadarrSettings>,
    ): SettingsState = copy(radarr = transform(radarr))

    internal fun withSonarr(
        transform: (ServiceConfigurationState<SonarrSettings>) -> ServiceConfigurationState<SonarrSettings>,
    ): SettingsState = copy(sonarr = transform(sonarr))

    internal fun withBazarr(
        transform: (ServiceConfigurationState<BazarrSettings>) -> ServiceConfigurationState<BazarrSettings>,
    ): SettingsState = copy(bazarr = transform(bazarr))

    internal fun withDownloads(
        transform: (ServiceConfigurationState<DownloadsSettings>) -> ServiceConfigurationState<DownloadsSettings>,
    ): SettingsState = copy(downloads = transform(downloads))
}
