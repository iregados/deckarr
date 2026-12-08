package com.iregados.deckarr.api.common.util

private const val UNKNOWN_ETA = -2
private const val INFINITY_ETA_THRESHOLD = 8_640_000

/**
 * Normalizes the ETA reported by either torrent engine so both render identically:
 * `null` when the value is unknown, `-1` when it is infinite or beyond any useful horizon,
 * otherwise the ETA in seconds.
 */
fun Int?.normalizeEta(): Int? {
    if (this == null) return null
    if (this == UNKNOWN_ETA) return null
    if (this < 0 || this >= INFINITY_ETA_THRESHOLD) return -1
    return this
}
