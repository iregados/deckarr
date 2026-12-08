package com.iregados.deckarr.feature.downloads.utils

import com.iregados.deckarr.api.common.dto.TorrentTracker
import com.iregados.deckarr.api.common.dto.TrackerStatus

fun List<TorrentTracker>?.mainTracker(): TorrentTracker? =
    this?.minWithOrNull(
        compareBy<TorrentTracker>(
            { it.status != TrackerStatus.WORKING },
            { it.isBackup == true },
            { it.tier ?: Int.MAX_VALUE },
        )
    )
