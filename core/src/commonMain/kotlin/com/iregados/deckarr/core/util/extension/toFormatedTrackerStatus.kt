package com.iregados.deckarr.core.util.extension

import com.iregados.deckarr.api.common.dto.TrackerStatus

fun TrackerStatus.toFormatedTrackerStatus(): String = when (this) {
    TrackerStatus.WORKING -> "Working"
    TrackerStatus.NOT_WORKING -> "Not working"
    TrackerStatus.UNKNOWN -> "Unknown"
}
