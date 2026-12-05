package com.iregados.deckarr.core.util.extension

import kotlinx.datetime.LocalDate
import kotlinx.datetime.number

fun String?.toFormattedLocalDate(): String {
    val date = this?.takeIf { it.isNotBlank() }?.let { raw ->
        runCatching { LocalDate.parse(raw) }.getOrNull()
    } ?: return "Unknown"

    val day = date.day.toString().padStart(2, '0')
    val month = date.month.number.toString().padStart(2, '0')
    val year = date.year.toString().padStart(4, '0')
    return "$day/$month/$year"
}
