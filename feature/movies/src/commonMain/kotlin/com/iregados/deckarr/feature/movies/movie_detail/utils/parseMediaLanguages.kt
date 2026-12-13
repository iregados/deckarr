package com.iregados.deckarr.feature.movies.movie_detail.utils

fun parseMediaLanguages(raw: String?): List<String> {
    if (raw.isNullOrBlank()) return emptyList()

    return raw.split('/', ',', ';')
        .map { it.trim() }
        .filter { it.isNotEmpty() }
        .distinctBy { it.lowercase() }
        .map { token ->
            if (token.length <= 3) {
                token.uppercase()
            } else {
                token.lowercase().replaceFirstChar { char ->
                    if (char.isLowerCase()) char.titlecase() else char.toString()
                }
            }
        }
}
