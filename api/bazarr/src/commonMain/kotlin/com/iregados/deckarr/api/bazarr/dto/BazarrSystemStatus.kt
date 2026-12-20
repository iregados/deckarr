package com.iregados.deckarr.api.bazarr.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class BazarrSystemStatus(
    @SerialName("bazarr_version") val bazarrVersion: String? = null,
    @SerialName("sonarr_version") val sonarrVersion: String? = null,
    @SerialName("radarr_version") val radarrVersion: String? = null,
    @SerialName("operating_system") val operatingSystem: String? = null,
    @SerialName("python_version") val pythonVersion: String? = null,
    @SerialName("bazarr_directory") val bazarrDirectory: String? = null,
    @SerialName("bazarr_config_directory") val bazarrConfigDirectory: String? = null,
    @SerialName("start_time") val startTime: Double? = null,
    val timezone: String? = null,
)
