package com.iregados.deckarr.feature.person.navigation.keys

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data class PersonDetailKey(
    val personId: Long,
) : NavKey
