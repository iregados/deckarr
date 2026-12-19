package com.iregados.deckarr.feature.person.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.iregados.deckarr.feature.person.PersonListScreen
import com.iregados.deckarr.feature.person.navigation.keys.PersonListKey

fun EntryProviderScope<NavKey>.personListEntry(
    popMainBackStack: () -> Unit,
    navigateMainTo: (NavKey) -> Unit,
) {
    entry<PersonListKey> { key ->
        PersonListScreen(
            source = key.source,
            title = key.title,
            popMainBackStack = popMainBackStack,
            navigateMainTo = navigateMainTo,
        )
    }
}
