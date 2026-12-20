package com.iregados.deckarr.feature.releases

data class ReleaseItem(
    val key: String,
    val title: String,
    val approved: Boolean,
    val size: Long,
    val indexer: String,
    val ageMinutes: Double,
    val qualityName: String,
    val resolution: Long,
    val qualityWeight: Long,
    val seeders: Long,
    val leechers: Long,
    val rejections: List<String> = emptyList(),
) {
    companion object {
        fun createKey(
            indexerId: Long,
            guid: String,
            infoUrl: String,
            title: String,
            size: Long,
        ): String = if (guid.isNotBlank() || infoUrl.isNotBlank()) {
            "$indexerId|$guid|$infoUrl"
        } else {
            "$indexerId|$title|$size"
        }
    }
}
