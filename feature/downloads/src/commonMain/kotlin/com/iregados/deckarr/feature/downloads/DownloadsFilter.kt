package com.iregados.deckarr.feature.downloads

enum class DownloadsFilter(val label: String) {
    All("All"),
    Active("Active"),
    Downloading("Downloading"),
    Seeding("Seeding"),
    Stopped("Stopped"),
}
