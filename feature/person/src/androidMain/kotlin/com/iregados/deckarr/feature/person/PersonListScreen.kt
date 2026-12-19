package com.iregados.deckarr.feature.person

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavKey
import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.outlined.Person
import com.iregados.deckarr.core.components.CastCard
import com.iregados.deckarr.core.components.MediaGridListScreen
import com.iregados.deckarr.feature.person.navigation.keys.PersonDetailKey
import com.iregados.deckarr.feature.person.navigation.keys.PersonListSource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun PersonListScreen(
    source: PersonListSource,
    title: String,
    popMainBackStack: () -> Unit,
    navigateMainTo: (NavKey) -> Unit,
    personListViewModel: PersonListViewModel = koinViewModel(
        parameters = { parametersOf(source) }
    ),
) {
    val uiState by personListViewModel.uiState.collectAsStateWithLifecycle()

    MediaGridListScreen(
        title = title,
        items = uiState.people,
        isLoading = uiState.isLoading,
        loadingMessage = "Loading cast...",
        errorMessage = uiState.error ?: "Error while loading cast",
        emptyMessage = "No cast available",
        emptyIcon = MaterialSymbols.Outlined.Person,
        notificationFlow = personListViewModel.notificationFlow,
        key = { it.id },
        onBack = popMainBackStack,
    ) { person ->
        CastCard(
            modifier = Modifier
                .height(120.dp)
                .fillMaxWidth(),
            castMember = person,
            onClick = { navigateMainTo(PersonDetailKey(person.id)) },
        )
    }
}
