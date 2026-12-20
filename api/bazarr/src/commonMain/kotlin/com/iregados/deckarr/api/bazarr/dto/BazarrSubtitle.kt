package com.iregados.deckarr.api.bazarr.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class BazarrSubtitle(
    val score: Double = 0.0,
    @SerialName("orig_score") val origScore: Double? = null,
    @SerialName("score_without_hash") val scoreWithoutHash: Double? = null,
    val forced: String? = null,
    val language: String = "",
    @SerialName("hearing_impaired") val hearingImpaired: String? = null,
    val provider: String = "",
    val subtitle: String = "",
    val url: String? = null,
    @SerialName("original_format") val originalFormat: Boolean? = null,
    val matches: List<String>? = null,
    @SerialName("dont_matches") val dontMatches: List<String>? = null,
    @SerialName("release_info") val releaseInfo: List<String>? = null,
    val uploader: String? = null,
    @SerialName("audio_exclude") val audioExclude: String? = null,
) {
    val isHearingImpaired: Boolean
        get() = hearingImpaired.equals("true", ignoreCase = true)

    val isForced: Boolean
        get() = forced.equals("true", ignoreCase = true)
}
