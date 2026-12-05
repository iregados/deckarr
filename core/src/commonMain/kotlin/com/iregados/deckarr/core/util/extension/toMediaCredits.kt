package com.iregados.deckarr.core.util.extension

import com.iregados.deckarr.api.tmdb.dto.TmdbCreditsResponse
import com.iregados.deckarr.core.domain.dto.MediaCredits
import com.iregados.deckarr.core.domain.dto.MediaPerson

fun TmdbCreditsResponse.toMediaCredits(): MediaCredits = MediaCredits(
    mediaId = id,
    cast = cast
        .sortedBy { it.order }
        .map { member ->
            MediaPerson(
                id = member.id,
                name = member.name,
                role = member.character?.takeIf { it.isNotBlank() },
                department = member.knownForDepartment?.takeIf { it.isNotBlank() },
                profileUrl = member.profileUrl,
                creditId = member.creditId?.takeIf { it.isNotBlank() },
                popularity = member.popularity,
            )
        },
    crew = crew
        .sortedByDescending { it.popularity }
        .map { member ->
            MediaPerson(
                id = member.id,
                name = member.name,
                role = member.job?.takeIf { it.isNotBlank() },
                department = (member.department ?: member.knownForDepartment)
                    ?.takeIf { it.isNotBlank() },
                profileUrl = member.profileUrl,
                creditId = member.creditId?.takeIf { it.isNotBlank() },
                popularity = member.popularity,
            )
        },
)
