package com.iregados.deckarr.feature.library

enum class SeriesLibraryFilter(override val label: String) : LibraryFilter {
    All("All"),
    Continuing("Continuing"),
    Ended("Ended"),
    Monitored("Monitored"),
    Unmonitored("Unmonitored"),
    MissingEpisodes("Missing episodes"),
}
