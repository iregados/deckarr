package com.iregados.deckarr.core.util.extension

fun Long.toFormattedBitrate(): String? {
    if (this <= 0L) return null
    return if (this >= 1_000_000L) {
        "${(this / 1_000_000f).round(1)} Mbps"
    } else {
        "${(this / 1_000f).round(0).toInt()} kbps"
    }
}
