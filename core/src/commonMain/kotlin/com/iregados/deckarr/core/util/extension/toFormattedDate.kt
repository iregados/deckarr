package com.iregados.deckarr.core.util.extension

import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.number
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Instant

fun String?.toFormattedDate(): String {
    val raw = this?.takeIf { it.isNotBlank() } ?: return "Unknown"
    val date = runCatching {
        Instant.parse(raw)
            .toLocalDateTime(TimeZone.currentSystemDefault())
            .date
    }.getOrNull() ?: runCatching {
        LocalDate.parse(raw)
    }.getOrNull() ?: return "Unknown"

    if (date.year <= 1) return "Unknown"

    val day = date.day.toString().padStart(2, '0')
    val month = date.month.number.toString().padStart(2, '0')
    val year = date.year.toString().padStart(4, '0')
    return "$day/$month/$year"
}