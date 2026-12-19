package com.iregados.deckarr.api.transmission.dto.internal

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

private val TORRENT_FIELDS = listOf(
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

@Serializable
internal data class SessionGetRequest(
    val method: String = "session-get"
)

@Serializable
internal data class SessionGetResponse(
    val arguments: Arguments,
    val result: String,
) {
    @Serializable
    data class Arguments(
        @SerialName("alt-speed-enabled") val altSpeedEnabled: Boolean,
        @SerialName("session-id") val sessionId: String
    )
}

@Serializable
internal data class TorrentByIdsRequest(
    val method: String = "torrent-get",
    val arguments: Arguments
) {
    @Serializable
    data class Arguments(
        val ids: List<Int>,
        val format: String = "table",
        val fields: List<String> = TORRENT_FIELDS,
    )
}

@Serializable
internal data class TorrentListRecentlyActiveRequest(
    val method: String = "torrent-get",
    val arguments: Arguments = Arguments()
) {
    @Serializable
    data class Arguments(
        val format: String = "table",
        val ids: String = "recently-active",
        val fields: List<String> = TORRENT_FIELDS,
    )
}

@Serializable
internal data class TorrentListRequest(
    val method: String = "torrent-get",
    val arguments: Arguments = Arguments()
) {
    @Serializable
    data class Arguments(
        val format: String = "table",
        val fields: List<String> = TORRENT_FIELDS,
    )
}

@Serializable
internal data class TorrentRemoveRequest(
    val method: String = "torrent-remove",
    val arguments: Arguments
) {
    @Serializable
    data class Arguments(
        val ids: List<Int>,
        @SerialName("delete-local-data") val deleteLocalData: Boolean
    )
}

@Serializable
internal data class TorrentStartRequest(
    val method: String = "torrent-start",
    val arguments: Arguments
) {
    @Serializable
    data class Arguments(
        val ids: List<Int>
    )
}

@Serializable
internal data class TorrentStopRequest(
    val method: String = "torrent-stop",
    val arguments: Arguments
) {
    @Serializable
    data class Arguments(
        val ids: List<Int>
    )
}
