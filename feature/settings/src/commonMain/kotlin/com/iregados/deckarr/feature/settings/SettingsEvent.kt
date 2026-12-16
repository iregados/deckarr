package com.iregados.deckarr.feature.settings

import com.iregados.deckarr.core.domain.dto.DownloadsSettings
import com.iregados.deckarr.core.domain.dto.RadarrSettings
import com.iregados.deckarr.core.domain.dto.SonarrSettings

sealed class SettingsEvent {
    data class TestRadarrConnection(
        val settings: RadarrSettings,
    ) : SettingsEvent()

    data class SaveRadarrSettings(
        val settings: RadarrSettings,
    ) : SettingsEvent()

    data object ResetRadarrStatus : SettingsEvent()

    data object RemoveRadarrSettings : SettingsEvent()

    data class TestSonarrConnection(
        val settings: SonarrSettings,
    ) : SettingsEvent()

    data class SaveSonarrSettings(
        val settings: SonarrSettings,
    ) : SettingsEvent()

    data object ResetSonarrStatus : SettingsEvent()

    data object RemoveSonarrSettings : SettingsEvent()

    data class TestDownloadsConnection(
        val settings: DownloadsSettings,
    ) : SettingsEvent()

    data class SaveDownloadsSettings(
        val settings: DownloadsSettings,
    ) : SettingsEvent()

    data object ResetDownloadsStatus : SettingsEvent()

    data object RemoveDownloadsSettings : SettingsEvent()

    data class SetTheme(
        val theme: String,
    ) : SettingsEvent()
}
