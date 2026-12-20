package com.iregados.deckarr.feature.settings.util

import com.iregados.deckarr.core.domain.dto.BazarrSettings
import com.iregados.deckarr.core.domain.dto.DownloadsSettings
import com.iregados.deckarr.core.domain.dto.RadarrSettings
import com.iregados.deckarr.core.domain.dto.SonarrSettings

internal fun RadarrSettings.normalized(): RadarrSettings = copy(
    connectionAddress = connectionAddress.trim(),
    apiKey = apiKey.trim(),
)

internal fun SonarrSettings.normalized(): SonarrSettings = copy(
    connectionAddress = connectionAddress.trim(),
    apiKey = apiKey.trim(),
)

internal fun BazarrSettings.normalized(): BazarrSettings = copy(
    connectionAddress = connectionAddress.trim(),
    apiKey = apiKey.trim(),
)

internal fun DownloadsSettings.normalized(): DownloadsSettings = copy(
    connectionAddress = connectionAddress.trim(),
    username = username.trim(),
)
