package com.iregados.deckarr.api.transmission.serializers

import com.iregados.deckarr.api.common.dto.TorrentStatus
import com.iregados.deckarr.api.common.dto.TorrentTracker
import com.iregados.deckarr.api.common.dto.TrackerStatus
import com.iregados.deckarr.api.transmission.dto.TransmissionActivityResponse
import com.iregados.deckarr.api.transmission.dto.TransmissionTorrent
import com.iregados.deckarr.api.transmission.dto.toTorrent
import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerializationException
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.descriptors.buildClassSerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonDecoder
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.floatOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.longOrNull

internal object TransmissionTorrentActivityResponseSerializer :
    KSerializer<TransmissionActivityResponse> {
    override val descriptor: SerialDescriptor =
        buildClassSerialDescriptor("TorrentActivityResponse") {
            element("torrents", ListSerializer(TransmissionTorrent.serializer()).descriptor)
            element("removed", ListSerializer(Int.serializer()).descriptor)
        }

    override fun deserialize(decoder: Decoder): TransmissionActivityResponse {
        val jsonDecoder = decoder as? JsonDecoder
            ?: throw IllegalStateException("This serializer can only be used with Json format")
        val root = jsonDecoder.decodeJsonElement().jsonObject

        val torrentsArray = root["arguments"]
            ?.jsonObject?.get("torrents")
            ?.jsonArray ?: emptyList()

        val torrents = if (torrentsArray.size > 1) {
            val fieldNames = torrentsArray[0].jsonArray.map { it.jsonPrimitive.content }

            torrentsArray.drop(1).map { torrentEntry ->
                val values = torrentEntry.jsonArray
                val torrentMap = fieldNames.zip(values) { name, value -> name to value }.toMap()
                TransmissionTorrent(
                    id = torrentMap["id"]?.jsonPrimitive?.contentOrNull
                        ?: throw SerializationException("Missing torrent id"),
                    name = torrentMap["name"]?.jsonPrimitive?.contentOrNull,
                    addedDate = torrentMap["addedDate"]?.jsonPrimitive?.longOrNull,
                    status = (torrentMap["status"]?.jsonPrimitive?.intOrNull ?: -1).toTorrentStatus(),
                    totalSize = torrentMap["totalSize"]?.jsonPrimitive?.longOrNull ?: 0L,
                    percentDone = torrentMap["percentDone"]?.jsonPrimitive?.floatOrNull ?: 0f,
                    isFinished = torrentMap["isFinished"]?.jsonPrimitive?.booleanOrNull,
                    isStalled = torrentMap["isStalled"]?.jsonPrimitive?.booleanOrNull,
                    rateDownload = torrentMap["rateDownload"]?.jsonPrimitive?.intOrNull,
                    rateUpload = torrentMap["rateUpload"]?.jsonPrimitive?.intOrNull,
                    uploadedEver = torrentMap["uploadedEver"]?.jsonPrimitive?.longOrNull,
                    downloadedEver = torrentMap["downloadedEver"]?.jsonPrimitive?.longOrNull,
                    eta = torrentMap["eta"]?.jsonPrimitive?.intOrNull,
                    trackers = parseTrackers(
                        trackers = torrentMap["trackers"],
                        trackerStats = torrentMap["trackerStats"],
                    ),
                ).toTorrent()
            }
        } else {
            emptyList()
        }

        val removedArray = root["arguments"]
            ?.jsonObject?.get("removed")
            ?.jsonArray ?: emptyList()

        val removedIds = if (removedArray.isNotEmpty()) {
            removedArray.map {
                it.jsonPrimitive.content
            }
        } else {
            emptyList()
        }

        return TransmissionActivityResponse(
            torrents = torrents,
            removed = removedIds
        )
    }

    override fun serialize(encoder: Encoder, value: TransmissionActivityResponse) {
        throw UnsupportedOperationException("Serialization not supported")
    }

    private fun parseTrackers(
        trackers: JsonElement?,
        trackerStats: JsonElement?,
    ): List<TorrentTracker> {
        val trackerEntries = trackers.asJsonObjects()
        val trackerStatEntries = trackerStats.asJsonObjects()

        if (trackerStatEntries.isEmpty()) {
            return trackerEntries.map { tracker ->
                TorrentTracker(
                    announce = tracker["announce"]?.jsonPrimitive?.contentOrNull,
                    host = tracker["sitename"]?.jsonPrimitive?.contentOrNull,
                    tier = tracker["tier"]?.jsonPrimitive?.intOrNull,
                    isBackup = null,
                    status = TrackerStatus.UNKNOWN,
                    seeders = null,
                    leechers = null,
                    lastAnnounceResult = null,
                )
            }
        }

        val trackersByAnnounce = trackerEntries.associateBy {
            it["announce"]?.jsonPrimitive?.contentOrNull
        }

        return trackerStatEntries.map { trackerStat ->
            val announce = trackerStat["announce"]?.jsonPrimitive?.contentOrNull
            val tracker = trackersByAnnounce[announce]
            val succeeded = trackerStat["lastAnnounceSucceeded"]?.jsonPrimitive?.booleanOrNull

            TorrentTracker(
                announce = announce,
                host = trackerStat["host"]?.jsonPrimitive?.contentOrNull,
                tier = trackerStat["tier"]?.jsonPrimitive?.intOrNull
                    ?: tracker?.get("tier")?.jsonPrimitive?.intOrNull,
                isBackup = trackerStat["isBackup"]?.jsonPrimitive?.booleanOrNull,
                status = when (succeeded) {
                    true -> TrackerStatus.WORKING
                    false -> TrackerStatus.NOT_WORKING
                    null -> TrackerStatus.UNKNOWN
                },
                seeders = trackerStat["seederCount"]?.jsonPrimitive?.intOrNull
                    ?.takeIf { it >= 0 },
                leechers = trackerStat["leecherCount"]?.jsonPrimitive?.intOrNull
                    ?.takeIf { it >= 0 },
                lastAnnounceResult = trackerStat["lastAnnounceResult"]
                    ?.jsonPrimitive?.contentOrNull,
            )
        }
    }

    private fun JsonElement?.asJsonObjects(): List<JsonObject> =
        (this as? JsonArray)?.mapNotNull { it as? JsonObject } ?: emptyList()

    private fun Int.toTorrentStatus(): TorrentStatus = when (this) {
        0 -> TorrentStatus.STOPPED
        1 -> TorrentStatus.QUEUED_TO_VERIFY_LOCAL_DATA
        2 -> TorrentStatus.VERIFYING_LOCAL_DATA
        3 -> TorrentStatus.QUEUED_TO_DOWNLOAD
        4 -> TorrentStatus.DOWNLOADING
        5 -> TorrentStatus.QUEUED_TO_SEED
        6 -> TorrentStatus.SEEDING
        else -> TorrentStatus.UNKNOWN
    }
}