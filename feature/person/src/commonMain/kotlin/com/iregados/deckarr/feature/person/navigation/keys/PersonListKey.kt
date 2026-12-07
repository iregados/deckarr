package com.iregados.deckarr.feature.person.navigation.keys

import androidx.navigation3.runtime.NavKey
import com.iregados.deckarr.api.tmdb.dto.TmdbCastMember
import kotlinx.serialization.Serializable

@Serializable
data class PersonListKey(
    val people: List<TmdbCastMember>,
    val title: String
) : NavKey
