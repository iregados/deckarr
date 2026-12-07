package com.iregados.deckarr.feature.downloads.utils

import com.iregados.deckarr.api.common.interfaces.Torrent
import com.iregados.deckarr.feature.downloads.DownloadsTab

fun List<Torrent>?.forTab(tab: DownloadsTab): List<Torrent>? = when (tab) {
    DownloadsTab.All -> this
    DownloadsTab.Active -> this?.filter { it.rateDownload != 0 || it.rateUpload != 0 }
    DownloadsTab.Downloading -> this?.filter { (it.percentDone ?: 0f) < 1f }
}
