package com.iregados.deckarr.core.util.extension

fun Long.toCompactCount(): String {
    return when {
        this >= 1_000_000L -> "${(this / 1_000_000f).round(1)}M"
        this >= 1_000L -> "${(this / 1_000f).round(1)}K"
        else -> toString()
    }
}
