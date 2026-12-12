package com.iregados.deckarr.feature.library

enum class MovieLibraryFilter(override val label: String) : LibraryFilter {
    All("All"),
    Downloaded("Downloaded"),
    Missing("Missing"),
    Monitored("Monitored"),
    Unmonitored("Unmonitored"),
}
