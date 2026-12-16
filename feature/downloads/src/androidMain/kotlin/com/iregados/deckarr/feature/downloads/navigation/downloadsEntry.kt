package com.iregados.deckarr.feature.downloads.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.iregados.deckarr.feature.downloads.DownloadsScreen
import com.iregados.deckarr.feature.downloads.navigation.keys.DownloadsKey

fun EntryProviderScope<NavKey>.downloadsEntry(
    onSettingsClick: () -> Unit,
    metadata: Map<String, Any> = emptyMap(),
) {
    entry<DownloadsKey>(metadata = metadata) {
        DownloadsScreen(
            onSettingsClick = onSettingsClick,
        )
    }
}
