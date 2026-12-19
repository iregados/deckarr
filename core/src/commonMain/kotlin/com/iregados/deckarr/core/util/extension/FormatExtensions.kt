package com.iregados.deckarr.core.util.extension

import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZoneContext
import kotlinx.datetime.number
import kotlinx.datetime.toLocalDateTime
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.time.Instant

fun Float.round(decimals: Int): Float {
    try {
        val factor = 10.0f.pow(decimals)
        return (this * factor).roundToInt() / factor
    } catch (_: Exception) {
        return Float.NaN
    }
}

fun Long?.toFormatedSize(): String {
    if (this == null) return "Unknown"
    if (this == 0L) return "None"
    val kb = this / 1024f
    val mb = kb / 1024f
    val gb = mb / 1024f
    val tb = gb / 1024f

    return when {
        tb >= 1.0 -> "${tb.round(2)} TB"
        gb >= 1.0 -> "${gb.round(if (gb > 100) 1 else 2)} GB"
        mb >= 1.0 -> "${mb.round(2)} MB"
        else -> "${kb.round(2)} KB"
    }
}

fun Int?.toFormatedSpeed(): String {
    val bytesPerSec = this ?: return "0 KB/s"
    val kb = bytesPerSec / 1024.0
    val mb = kb / 1024.0
    val gb = mb / 1024.0

    return when {
        gb >= 1.0 -> "${(gb * 100).roundToInt() / 100.0} GB/s"
        mb >= 1.0 -> "${(mb * 100).roundToInt() / 100.0} MB/s"
        else -> "${(kb * 10).roundToInt() / 10.0} KB/s"
    }
}

fun Double.toFormattedAge(): String {
    val totalMinutes = toLong().coerceAtLeast(0L)
    return when {
        totalMinutes < 60L -> "${totalMinutes}m"
        totalMinutes < 24L * 60L -> "${totalMinutes / 60L}h"
        else -> "${totalMinutes / (24L * 60L)}d"
    }
}

fun String?.toFormattedDate(): String {
    val raw = this?.takeIf { it.isNotBlank() } ?: return "Unknown"
    val date = runCatching {
        Instant.parse(raw)
            .toLocalDateTime(TimeZoneContext.System.currentTimeZone())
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

fun Long.toHourAndMinute(): String {
    val hours = this / 60
    val minutes = this % 60
    if (hours == 0L) return "${minutes}m"
    if (minutes == 0L) return "${hours}h 00m"
    if (minutes <= 9L) return "${hours}h 0${minutes}m"
    return "${hours}h ${minutes}m"
}

fun Long.toCompactCount(): String = when {
    this >= 1_000_000L -> "${(this / 1_000_000f).round(1)}M"
    this >= 1_000L -> "${(this / 1_000f).round(1)}K"
    else -> toString()
}
