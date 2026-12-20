package com.iregados.deckarr.feature.subtitles

data class SubtitleItem(
    val key: String,
    val title: String,
    val score: Double,
    val language: String,
    val provider: String,
    val isHearingImpaired: Boolean,
    val isForced: Boolean,
    val uploader: String?,
    val matches: List<String>,
    val dontMatches: List<String>,
) {
    companion object {
        fun createKey(
            provider: String,
            language: String,
            subtitle: String,
            isHearingImpaired: Boolean,
            isForced: Boolean,
        ): String = "$provider|$language|$isHearingImpaired|$isForced|${subtitle.hashCode()}|${subtitle.length}"
    }
}
