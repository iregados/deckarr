package com.iregados.deckarr.feature.subtitles

import com.iregados.deckarr.api.bazarr.dto.BazarrSubtitle

internal fun BazarrSubtitle.toSubtitleItem(): SubtitleItem = SubtitleItem(
    key = SubtitleItem.createKey(
        provider = provider,
        language = language,
        subtitle = subtitle,
        isHearingImpaired = isHearingImpaired,
        isForced = isForced,
    ),
    title = releaseInfo?.firstOrNull { it.isNotBlank() }?.trim()
        ?: provider.trim().ifBlank { "Subtitle" },
    score = score,
    language = formatLanguage(language),
    provider = provider.trim().ifBlank { "Unknown" },
    isHearingImpaired = isHearingImpaired,
    isForced = isForced,
    uploader = uploader?.trim()?.takeIf { it.isNotEmpty() },
    matches = matches.orEmpty().map { it.trim() }.filter { it.isNotEmpty() },
    dontMatches = dontMatches.orEmpty().map { it.trim() }.filter { it.isNotEmpty() },
)

private fun formatLanguage(raw: String): String {
    val trimmed = raw.trim()
    return when {
        trimmed.isEmpty() -> "Unknown"
        trimmed.length <= 3 -> trimmed.uppercase()
        else -> trimmed.lowercase().replaceFirstChar { char ->
            if (char.isLowerCase()) char.titlecase() else char.toString()
        }
    }
}
