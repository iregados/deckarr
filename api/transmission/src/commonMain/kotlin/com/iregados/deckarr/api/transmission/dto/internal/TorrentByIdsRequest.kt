package com.iregados.deckarr.api.transmission.dto.internal

import kotlinx.serialization.Serializable

@Serializable
internal data class TorrentByIdsRequest(
    val method: String = "torrent-get",
    val arguments: Arguments
) {
    @Serializable
    data class Arguments(
        val ids: List<Int>,
        val format: String = "table",
        val fields: List<String> = listOf(
            "id",
            "name",
            "addedDate",
            "status",
            "totalSize",
            "percentDone",
            "isFinished",
            "isStalled",
            "rateDownload",
            "rateUpload",
            "uploadedEver",
            "downloadedEver",
            "eta",
            "trackers",
            "trackerStats",
        )
    )
}
