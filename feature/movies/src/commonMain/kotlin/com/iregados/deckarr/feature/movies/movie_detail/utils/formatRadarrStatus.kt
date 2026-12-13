package com.iregados.deckarr.feature.movies.movie_detail.utils

fun formatRadarrStatus(raw: String?): String {
    val trimmed = raw?.trim().orEmpty()
    if (trimmed.isEmpty()) return "Unknown"

    return when (trimmed.lowercase()) {
        "incinemas" -> "In Cinemas"
        "released" -> "Released"
        "announced" -> "Announced"
        "predb" -> "PreDB"
        "tba" -> "TBA"
        "deleted" -> "Deleted"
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
