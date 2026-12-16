package com.iregados.deckarr.feature.settings

data class ServiceConfigurationState<T>(
    val savedConfig: T,
    val testedConfig: T? = null,
    val isTesting: Boolean = false,
    val isSaved: Boolean = false,
) {
    fun isTestedFor(config: T): Boolean = !isTesting && testedConfig == config
}
