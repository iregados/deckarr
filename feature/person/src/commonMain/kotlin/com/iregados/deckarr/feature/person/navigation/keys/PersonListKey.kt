package com.iregados.deckarr.feature.person.navigation.keys

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data class PersonListKey(
    val source: PersonListSource,
    val title: String,
) : NavKey
