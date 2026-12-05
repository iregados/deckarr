package com.iregados.deckarr.core.domain.dto

data class MediaPerson(
    val id: Long,
    val name: String,
    val role: String? = null,
    val department: String? = null,
    val profileUrl: String = "",
    val creditId: String? = null,
    val popularity: Double = 0.0,
)
