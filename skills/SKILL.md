---
name: deckarr-feature
description: Implement a Deckarr feature slice - a new screen, tab, sub-feature, dialog action, or API-backed flow - across feature:*, core and api:* modules. Use when the task adds or changes Compose UI, XState/XEvent/XViewModel classes, a Koin module, Navigation 3 keys or entries, repositories, or a service API method in this Kotlin Multiplatform project.
---

# Deckarr feature slice

`AGENTS.md` is the contract, not a suggestion: 300-line file ceiling, stay in pattern, no new
dependencies, and no shell commands, web access, or generated-file reads without the user's
permission. Read `AGENTS.md` first, then follow this procedure.

## 0. Search before you write

Before building a slice, grep for the nearest already-built equivalent (`SearchRelease`,
`DetailViewModel`, `*ListResult`) and read it. If your slice is the second of a pair, extract the
shared part into `core.components` / `core.util.extension` first, then build on it. Never copy a
screen and rename it.

## 1. Decide how large the change is

| Request | Everything that must change |
| --- | --- |
| New screen inside an existing feature | State, Event, ViewModel, Screen, DI module, nav key, nav entry, `MainNavigationRoot` |
| Screen reached with arguments | The above plus `data class XKey(...)` and `koinViewModel(parameters = { parametersOf(id) })` |
| New tab | Above plus `BottomNavTab`, `topLevelChrome(...)` metadata, `feature:navigation` model |
| New data from a service | API method in `:api:<service>`, repository interface in `:core.domain`, impl in `:core.data.repository`, binding in `repositoryModule` |
| New feature module | All of the above plus `settings.gradle.kts`, `androidApp/build.gradle.kts`, `MainApplication` |

If the request only changes one screen's layout, touch only that screen and its components. Do not
create abstractions the request does not need.

## 2. Source-set map

This split is the detail agents get wrong. Inside `feature:*` modules:

| `commonMain` | `androidMain` |
| --- | --- |
| `XState`, `XEvent`, `XViewModel` | `XScreen`, `components/*` |
| `di/xModule.kt` | `navigation/xEntry.kt` |
| `navigation/keys/XKey.kt` | dialogs (`components/XDialog.kt`) |

`androidx.compose.*` UI code does not belong in `commonMain`; ViewModels do not belong in
`androidMain`. The same split holds in `:core` (`core/domain`, `core/data` in commonMain;
`core/components` in androidMain).

## 3. Build in this order

1. **State** — `XState.kt`: immutable `data class` with defaults; nullable data plus
   `isLoading` / `needsConfiguration` / `isAdding`-style flags. No Compose types, no repository
   references.
2. **Event** — `XEvent.kt`: `sealed class` with one nested `data class` per user intent, named as an
   imperative (`SetRemoveTorrent`, `AddMovie`).
3. **ViewModel** — `XViewModel.kt`: constructor-injected repository, `uiState: StateFlow<XState>`
   via `stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ...)`,
   `notificationFlow: SharedFlow<Notification>`, and one `fun onEvent(event)` with an exhaustive
   `when`.
4. **Screen** — `XScreen.kt`: `@Composable fun XScreen(xViewModel: XViewModel = koinViewModel())`,
   `collectAsStateWithLifecycle()`, early returns for loading / not-configured / failed-data,
   `SmartSnackBar(xViewModel.notificationFlow)` anchored at the bottom.
5. **Components** — one composable per file in `components/`; dialogs as `XDialog.kt` taking
   `showDialog`, callbacks and `onDismiss`.
6. **DI** — `viewModelOf(::XViewModel)` in the feature module.
7. **Navigation** — `@Serializable data object XKey : NavKey` (or a `data class` for arguments), an
   `EntryProviderScope<NavKey>.xEntry(...)` extension in androidMain, and one call inside
   `MainNavigationRoot`'s `entryProvider { ... }`.
8. **Data** — only when the data does not exist yet (see the table above).

Copy-ready skeletons: `feature-slice-recipe.md`. Read `exemplars.md` and open the closest existing
files before writing; mirroring a real file beats inventing structure.

## 4. Wiring a new module

`settings.gradle.kts`:

```kotlin
include(
    // ...
    ":feature:<name>",
)
```

`feature/<name>/build.gradle.kts`:

```kotlin
plugins {
    alias(libs.plugins.deckarr.compose.library)
}

kotlin {
    android {
        namespace = "com.iregados.deckarr.feature.<name>"
    }

    sourceSets {
        commonMain.dependencies {
            implementation(projects.core)
        }
    }
}
```

Then `implementation(projects.feature.<name>)` in `androidApp/build.gradle.kts` and the feature's
Koin module added to `startKoin { modules(...) }` in `MainApplication.kt`. An `:api:<name>` module
uses `alias(libs.plugins.deckarr.api.library)` and adds `implementation(projects.api.common)`.

## 5. Non-negotiables while editing

- One primary declaration per file, file name = declaration, package = folder path.
- Reuse `core.util.extension` helpers (`toFormatedSize`, `toEtaString`, `toHourAndMinute`, ...) and
  `core.components` (`CustomAsyncImage`, `DeckarrButton`, `SmartSnackBar`, `EmptyListPlaceholder`, `LoadingContent`, cards) instead of
  re-implementing them.
- Buttons must use `DeckarrButton` (`com.iregados.deckarr.core.components.DeckarrButton`) with
  `DeckarrButtonStyle` (`Primary`, `Tonal`, `Surface`, `Destructive`, `Text`) and its built-in
  `isLoading` parameter instead of raw Material 3 `Button`, `FilledTonalButton`, `ElevatedButton`,
  `OutlinedButton`, or `TextButton`. Never import or call raw Material 3 button composables in
  feature UI (standard `IconButton` for icon-only chrome like `TopAppBar` navigation actions is
  fine).
- Colors and typography only through `MaterialTheme.colorScheme` / `MaterialTheme.typography`; the UI
  must read correctly in light and dark.
- Text inputs must use the state-based Compose APIs (`BasicTextField`, `TextField`,
  `OutlinedTextField` with `TextFieldState` / `rememberTextFieldState`), never the deprecated
  `value`/`onValueChange` overloads; sync changes to a ViewModel with `LaunchedEffect` +
  `snapshotFlow` instead of bouncing text back into the state on every keystroke.
- Always type duration numbers with `.milliseconds` (from
  `kotlin.time.Duration.Companion.milliseconds`, or other `kotlin.time.Duration` units such as
  `.seconds` when appropriate) inside `delay(...)` and anywhere else a `Duration` is accepted
  (e.g., `debounce(...)`, `withTimeout(...)`, duration constants); never pass bare numeric literals
  like `delay(300)` or `delay(300L)`.
- Error path: repository returns `ApiResult`; a repository cache update or call site maps
  `ApiResult.Error` to `null`, and the ViewModel reports it with
  `_notificationFlow.emitError("Error while <action>: ${result.message}")`. Never swallow one.
- State ownership: never pass a ViewModel's `MutableStateFlow`, `MutableSharedFlow`, or other
  mutable state container to an external function or `utils/` helper to mutate; extract stateless
  data helpers or pure state-mapping functions instead and keep `_uiState` / `_notificationFlow`
  writes inside the ViewModel.
- Concurrency without `Mutex` (Rule 7): never use `Mutex` or JVM locks when coroutine primitives
  (`MutableStateFlow` CAS, single-flight `Deferred`, `Flow.collectLatest`, `Channel`, `Semaphore`)
  solve the problem; see `skills/coroutines-without-mutex/SKILL.md`.
- No `!!` on values that can be absent, no magic values, no speculative abstraction, no dead code.
- Touch only the files the slice needs; leave surrounding code alone even if it looks improvable.

## 6. Verify

`AGENTS.md` rule 5 applies: ask the user before running any command. Once approved, compile the
narrowest target covering the change, for example
`./gradlew --console=plain :androidApp:assembleDebug` (CI builds `androidApp:assembleRelease`).

- [ ] Every created or modified file is ≤ 300 lines (imports and blanks count).
- [ ] State, event, ViewModel, screen, DI registration, nav key and nav entry all exist and agree.
- [ ] `when` over events is exhaustive; imports resolve; no wildcard imports.
- [ ] Loading, empty, error and needs-configuration states are handled.
- [ ] Snackbar goes through `SmartSnackBar`; user strings are plain English `Text("...")`.
- [ ] All buttons use `DeckarrButton` with the appropriate `DeckarrButtonStyle` (no raw Material 3
  `Button`/`FilledTonalButton`/`ElevatedButton`/`OutlinedButton`/`TextButton`).
- [ ] No unrelated file changed and no dependency added.

Finish by reporting, file by file, what changed, which command you ran and its result, and anything
you could not verify. Do not claim runtime behavior you never observed.
