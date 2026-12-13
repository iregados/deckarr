package com.iregados.deckarr.feature.movies.movie_detail.utils

fun formatResolutionBadge(resolution: String?): String? {
    val trimmed = resolution?.trim().orEmpty()
    if (trimmed.isEmpty()) return null

    val parts = trimmed.lowercase().split('x')
    if (parts.size == 2) {
        val width = parts[0].trim().toIntOrNull()
        val height = parts[1].trim().toIntOrNull()
        if (width != null && height != null) {
            return when {
                width >= 3800 || height >= 2100 -> "4K"
                width >= 2500 || height >= 1400 -> "1440p"
                width >= 1900 || height >= 1000 -> "1080p"
                width >= 1200 || height >= 700 -> "720p"
                width >= 700 || height >= 480 -> "480p"
                else -> trimmed
            }
        }
    }

    return trimmed
}
