# Feature slice recipe

Copy the shape that fits the slice, rename it, and delete what the slice does not use. Paths assume
`feature/<name>/src/{commonMain,androidMain}/kotlin/com/iregados/deckarr/feature/<name>/`; a nested
sub-feature adds one package (for example `feature/movies/movie_detail/`).

## State — commonMain

```kotlin
package com.iregados.deckarr.feature.<name>

import com.iregados.deckarr.api.<service>.dto.<Dto>

data class <Name>State(
    val isLoading: Boolean = true,
    val isPerformingAction: Boolean = false,
    val needsConfiguration: Boolean = false,
    val items: List<<Dto>>? = null,
    val selectedItemId: Long? = null,
)
```

Nullable data means "not loaded yet"; an empty list means "loaded and empty". Do not model both with
an empty list.

## Event — commonMain

```kotlin
package com.iregados.deckarr.feature.<name>

sealed class <Name>Event {
    data class Select(
        val itemId: Long,
    ) : <Name>Event()

    data class Remove(
        val itemId: Long,
        val deleteFiles: Boolean,
    ) : <Name>Event()
}
```

Use a `data object` for a parameterless intent (`data object Refresh : <Name>Event()`).

## ViewModel — commonMain

Imports: `androidx.lifecycle.ViewModel`, `androidx.lifecycle.viewModelScope`, `ApiResult`,
`Notification`, `emitError`, `kotlinx.coroutines.flow` members (`MutableSharedFlow`,
`SharingStarted`, `StateFlow`, `asSharedFlow`, `map`, `stateIn`) and `kotlinx.coroutines.launch`.

```kotlin
package com.iregados.deckarr.feature.<name>

class <Name>ViewModel(
    private val <name>Repository: <Name>Repository,
) : ViewModel() {
    private val _notificationFlow = MutableSharedFlow<Notification>(replay = 0)
    val notificationFlow = _notificationFlow.asSharedFlow()

    val uiState: StateFlow<<Name>State> = <name>Repository.dataState
        .map { data ->
            <Name>State(
                isLoading = data.isLoading,
                needsConfiguration = data.needsConfiguration,
                items = data.items,
            )
        }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            <Name>State(),
        )

    fun onEvent(event: <Name>Event) {
        when (event) {
            is <Name>Event.Select -> {
                _notificationFlow.emitError("Not implemented")
            }

            is <Name>Event.Remove -> viewModelScope.launch {
                when (val result = <name>Repository.remove(event.itemId, event.deleteFiles)) {
                    is ApiResult.Success -> <name>Repository.refresh()
                    is ApiResult.Error ->
                        _notificationFlow.emitError("Error while removing: ${result.message}")
                }
            }
        }
    }
}
```

Rules this encodes: dependencies arrive through the constructor, UI state is derived rather than
duplicated, and every `ApiResult.Error` reaches the user through `notificationFlow`.

## Screen — androidMain

Imports: the `androidx.compose.foundation`, `material3`, `runtime` and `ui` members used below,
plus `collectAsStateWithLifecycle`, `SmartSnackBar` and `koinViewModel`.

```kotlin
package com.iregados.deckarr.feature.<name>

@Composable
fun <Name>Screen(
    <name>ViewModel: <Name>ViewModel = koinViewModel(),
) {
    val uiState by <name>ViewModel.uiState.collectAsStateWithLifecycle()

    if (uiState.isLoading) {
        LinearProgressIndicator(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        )
        return
    }

    if (uiState.needsConfiguration) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Please set up your server",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error
            )
        }
        return
    }

    val items = uiState.items
    if (items == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Error while loading",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error
            )
        }
        return
    }

    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize()
        ) {
            items(
                items = items,
                key = { it.id }
            ) { item ->
                <Name>Item(
                    item = item,
                    onRemove = {
                        <name>ViewModel.onEvent(<Name>Event.Remove(item.id, deleteFiles = false))
                    }
                )
            }
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 48.dp)
        ) {
            SmartSnackBar(<name>ViewModel.notificationFlow)
        }
    }
}
```

Rules the skeleton encodes: every UI state (loading, needs-configuration, failed data) is an early
return, so the content is never wrapped in a nested `if`/`when`; `Modifier` is passed only where it is
actually applied, not threaded through every child for symmetry; `SmartSnackBar` is added once, at
the bottom of the screen root, instead of being repeated inside each branch; and dialog/selection
state is a single nullable object read with `?.let { ... }`, never a flag pair plus `!!` (see
`torrentToRemove` in `DownloadsScreen.kt`).

Screens that poll a live source observe the lifecycle instead of blocking composition:

```kotlin
val lifecycleOwner = LocalLifecycleOwner.current
DisposableEffect(lifecycleOwner) {
    val observer = LifecycleEventObserver { _, event ->
        when (event) {
            Lifecycle.Event.ON_START -> <name>ViewModel.startObserving()
            Lifecycle.Event.ON_STOP -> <name>ViewModel.stopObserving()
            else -> Unit
        }
    }
    lifecycleOwner.lifecycle.addObserver(observer)
    onDispose {
        lifecycleOwner.lifecycle.removeObserver(observer)
        <name>ViewModel.stopObserving()
    }
}
```

## Navigation key — commonMain

```kotlin
package com.iregados.deckarr.feature.<name>.navigation.keys

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data object <Name>Key : NavKey
```

With arguments, use `@Serializable data class <Name>Key(val itemId: Long) : NavKey` and read
`key.itemId` in the entry.

## Navigation entry — androidMain

```kotlin
package com.iregados.deckarr.feature.<name>.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.iregados.deckarr.feature.<name>.<Name>Screen
import com.iregados.deckarr.feature.<name>.navigation.keys.<Name>Key

fun EntryProviderScope<NavKey>.<name>Entry(
    metadata: Map<String, Any> = emptyMap(),
) {
    entry<<Name>Key>(metadata = metadata) {
        <Name>Screen()
    }
}
```

For a parameterized key: `entry<<Name>Key> { key -> <Name>Screen(itemId = key.itemId) }`.
Screens that navigate also take `popMainBackStack: () -> Unit` and/or
`navigateMainTo: (NavKey) -> Unit` from the entry, wired to the navigator in `MainNavigationRoot`
(see `movieDetailEntry.kt`). A top-level tab passes
`metadata = topLevelChrome(BottomNavTab.<TAB>)` (defined in
`feature/navigation/src/androidMain/.../home/HomeNavigationSceneDecorator.kt`) where it is
registered in `MainNavigationRoot`.

Arguments reach the ViewModel through Koin parameters, not through a nullable screen field:

```kotlin
<name>ViewModel: <Name>ViewModel = koinViewModel(
    parameters = { parametersOf(itemId) }
)
```

with `class <Name>ViewModel(..., private val itemId: Long) : ViewModel()`, registered as
`viewModelOf(::<Name>ViewModel)` like every other ViewModel.

## DI — commonMain

```kotlin
package com.iregados.deckarr.feature.<name>.di

import com.iregados.deckarr.feature.<name>.<Name>ViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val <name>Module = module {
    viewModelOf(::<Name>ViewModel)
}
```

Repositories follow the existing shape: interface in `com.iregados.deckarr.core.domain`, impl in
`com.iregados.deckarr.core.data.repository` taking an `ApiClientProvider<..., ...>` plus the
`AppScope` `CoroutineScope`, bound with `single<<Name>Repository> { <Name>RepositoryImpl(...) }` in
`core/di/repositoryModule.kt`.

## API method — :api:<service>

```kotlin
suspend fun <Service>Api.get<Name>s(): ApiResult<List<<Dto>>> {
    val response = apiGet<List<<Dto>>>("/api/v3/<endpoint>")

    return when (response) {
        is ApiResult.Success -> ApiResult.Success(response.data)
        is ApiResult.Error -> ApiResult.Error(response.message)
    }
}
```

One function per file under `methods/`, named after the function, returning `ApiResult`. DTOs are
`@Serializable data class`es in `dto/`; custom wire formats get a serializer in `serializers/`.
