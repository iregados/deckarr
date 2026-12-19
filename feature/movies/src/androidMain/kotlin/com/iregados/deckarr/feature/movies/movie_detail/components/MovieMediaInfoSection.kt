package com.iregados.deckarr.feature.movies.movie_detail.components

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.iregados.deckarr.api.radarr.dto.MediaInfo
import com.iregados.deckarr.core.components.MediaSpecPill
import com.iregados.deckarr.core.util.extension.round

private const val MAX_COLLAPSED_SUBTITLES = 6

@Composable
fun MovieMediaInfoSection(
    mediaInfo: MediaInfo,
    modifier: Modifier = Modifier,
) {
    val audioLanguages = remember(mediaInfo.audioLanguages) {
        parseMediaLanguages(mediaInfo.audioLanguages)
    }
    val subtitles = remember(mediaInfo.subtitles) {
        parseMediaLanguages(mediaInfo.subtitles)
    }
    var showAllSubtitles by remember(mediaInfo.subtitles) { mutableStateOf(false) }

    val dynamicRange = mediaInfo.videoDynamicRangeType
        .ifBlank { mediaInfo.videoDynamicRange }
        .ifBlank { "SDR" }

    val videoSpecs = buildList {
        add("Resolution" to mediaInfo.resolution.ifBlank { "Unknown" })
        add("Codec" to (mediaInfo.videoCodec?.takeIf { it.isNotBlank() } ?: "Unknown"))
        add("Dynamic Range" to dynamicRange)
        add("Video Bitrate" to (mediaInfo.videoBitrate.toFormattedBitrate() ?: "Unknown"))
        val cleanRuntime = mediaInfo.runTime.trim()
        if (cleanRuntime.isNotEmpty() && cleanRuntime != "00:00:00" && cleanRuntime != "0:00:00") {
            add("File Runtime" to cleanRuntime)
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceContainer,
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = "Video",
                    style = MaterialTheme.typography.labelLargeEmphasized,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                videoSpecs.chunked(2).forEach { rowSpecs ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        rowSpecs.forEach { [label, value] ->
                            SpecPairItem(
                                label = label,
                                value = value,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceContainer,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
                    .animateContentSize(MaterialTheme.motionScheme.defaultSpatialSpec()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = "Audio & Subtitles",
                    style = MaterialTheme.typography.labelLargeEmphasized,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    SpecPairItem(
                        label = "Audio Codec",
                        value = mediaInfo.audioCodec?.takeIf { it.isNotBlank() } ?: "Unknown",
                        modifier = Modifier.weight(1f),
                    )
                    SpecPairItem(
                        label = "Audio Bitrate",
                        value = mediaInfo.audioBitrate.toFormattedBitrate() ?: "Unknown",
                        modifier = Modifier.weight(1f),
                    )
                }

                if (audioLanguages.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Audio Languages",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            audioLanguages.forEach { language ->
                                MediaSpecPill(
                                    text = language,
                                    containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                                    contentColor = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                    }
                }

                if (subtitles.isNotEmpty()) {
                    val visibleSubtitles = if (showAllSubtitles) {
                        subtitles
                    } else {
                        subtitles.take(MAX_COLLAPSED_SUBTITLES)
                    }
                    val remainingCount = subtitles.size - visibleSubtitles.size

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Subtitles",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            visibleSubtitles.forEach { subtitle ->
                                MediaSpecPill(
                                    text = subtitle,
                                    containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                                    contentColor = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                            if (subtitles.size > MAX_COLLAPSED_SUBTITLES) {
                                MediaSpecPill(
                                    text = if (showAllSubtitles) "Show less" else "+$remainingCount more",
                                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                    onClick = { showAllSubtitles = !showAllSubtitles },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SpecPairItem(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

private fun Long.toFormattedBitrate(): String? {
    if (this <= 0L) return null
    return if (this >= 1_000_000L) {
        "${(this / 1_000_000f).round(1)} Mbps"
    } else {
        "${(this / 1_000f).round(0).toInt()} kbps"
    }
}

private fun parseMediaLanguages(raw: String?): List<String> {
    if (raw.isNullOrBlank()) return emptyList()

    return raw.split('/', ',', ';')
        .map { it.trim() }
        .filter { it.isNotEmpty() }
        .distinctBy { it.lowercase() }
        .map { token ->
            if (token.length <= 3) {
                token.uppercase()
            } else {
                token.lowercase().replaceFirstChar { char ->
                    if (char.isLowerCase()) char.titlecase() else char.toString()
                }
            }
        }
}
