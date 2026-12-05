package com.iregados.deckarr.core.domain.dto

data class MediaCredits(
    val mediaId: Long,
    val cast: List<MediaPerson> = emptyList(),
    val crew: List<MediaPerson> = emptyList(),
)
