package com.iregados.deckarr.core.util.dto

enum class ReleaseSortOption(
    override val label: String,
    override val defaultAscending: Boolean,
) : SortOption {
    APPROVED("Approved", defaultAscending = false),
    QUALITY("Quality", defaultAscending = false),
    SEEDERS("Seeders", defaultAscending = false),
    SIZE("Size", defaultAscending = false),
    AGE("Age", defaultAscending = true),
    INDEXER("Indexer", defaultAscending = true),
}
