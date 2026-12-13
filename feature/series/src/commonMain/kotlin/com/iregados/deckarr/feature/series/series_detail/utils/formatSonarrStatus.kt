package com.iregados.deckarr.feature.series.series_detail.utils

fun formatSonarrStatus(raw: String?): String {
    val trimmed = raw?.trim().orEmpty()
    if (trimmed.isEmpty()) return "Unknown"

    return when (trimmed.lowercase()) {
        "continuing" -> "Continuing"
        "ended" -> "Ended"
        "upcoming" -> "Upcoming"
        "deleted" -> "Deleted"
        "standard" -> "Standard"
        "daily" -> "Daily"
        "anime" -> "Anime"
        else -> {
            val spaced = trimmed
                .replace('_', ' ')
                .replace(Regex("([a-z])([A-Z])"), "$1 $2")
                .trim()
            spaced.replaceFirstChar { char ->
                if (char.isLowerCase()) char.titlecase() else char.toString()
            }
        }
    }
}
