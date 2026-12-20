# AGENTS.md

Rules for AI coding agents working on this repository (**Deckarr**).
Read this file before doing anything. If a user request conflicts with these rules, point out the
conflict and agree on an exception **before** writing code.

---

## Agent skills

Reading the required skills in `skills/` is **mandatory** before starting any task. Read this file
first (all skills assume `AGENTS.md` has already been read), then read every skill that applies:

- **`skills/SKILL.md` (`deckarr-feature`) — mandatory when adding or changing features, UI, or API
  code:** Step-by-step workflow for implementing a Deckarr feature slice (screens, tabs,
  sub-features, dialogs, State/Event/ViewModel, Koin DI, Navigation 3 keys/entries, repositories,
  and service API methods), including the `commonMain`/`androidMain` split, UI/Kotlin rules, and
  verification checklist. Pair it with its two reference files:
    - `skills/exemplars.md` — Lookup table of existing reference files to mirror for each pattern,
      plus counter-examples not to copy.
    - `skills/feature-slice-recipe.md` — Copy-ready Kotlin skeletons for State, Event, ViewModel,
      Screen, NavKey, NavEntry, Koin module, and API method.
- **`skills/coroutines-without-mutex/SKILL.md` (`coroutines-without-mutex`) — mandatory when
  writing concurrent coroutine code, shared state, resource lifecycles, or deduplicated async work:**
  Guides replacing `Mutex` / locks with idiomatic coroutine primitives (`MutableStateFlow` CAS,
  single-flight `Deferred`, `Flow.collectLatest`, `Channel`, `Semaphore`).
- **`skills/deckarr-api/SKILL.md` (`deckarr-api`) — mandatory when creating or modifying `:api:*`
  modules, `*Api` classes, API auth/lifecycle, or `:core` API wiring:** Documents `BaseApi`,
  `parentScope`/`AppScope` lifecycle, `execute`/`executeResult`, auth/retry patterns, and
  `ApiClientProvider` integration.

## Project overview

Deckarr is a Compose Multiplatform app (Android + desktop JVM) for managing media servers and
torrent clients: Radarr (movies), Sonarr (series), Bazarr (subtitles), qBittorrent and Transmission.

Stack: Kotlin, Compose Material 3, Navigation 3 (`NavKey`), Koin DI, Ktor client, Kotlinx
Serialization, Coil 3, Jetpack DataStore.

Multi-module Gradle layout (shared convention plugins in `build-logic/`):

- `:androidApp` — Android entry point (`MainActivity`, `MainApplication`)
- `:core` (`com.iregados.deckarr.core`) — `theme`, `data` (DataStore DAO, repository
  implementations), `domain` (repository interfaces, DTOs, util), `components` (shared composables),
  `di` (`apiModule`, `repositoryModule`), `util` (extensions, `Notification`)
- `:feature:*` (`com.iregados.deckarr.feature.<name>`) — `:feature:movies`,
  `:feature:series`, `:feature:subtitles`, `:feature:search`, `:feature:downloads`,
  `:feature:settings`, `:feature:navigation`; sub-features nest deeper
  (e.g. `feature.movies.movie_detail`)
- `:api:*` (`com.iregados.deckarr.api.<name>`) — standalone API layer, app-agnostic:
    - `:api:common` — shared interfaces (`TorrentClientApi`, `TorrentClientConfig`, ...),
      `ApiResult`, `ApiError`, common DTOs, `HttpClientFactory`
    - `:api:radarr`, `:api:sonarr`, `:api:bazarr`, `:api:qbittorrent`, `:api:transmission`

---

## Rule 1 — Never write a file larger than 300 lines

- 300 lines is a hard ceiling: imports, blank lines and comments all count.
- Estimate the size **before** writing. If a file would exceed 300 lines, split it cleanly.
- How to split, in order of preference:
    - Extract composables into the feature's `components/` package (one per file).
    - Move data classes / DTOs into their own files.
    - Move helpers into util/extension files (the project uses one-function-per-file utilities like
      `toEtaString.kt`, `hasDatePassed.kt`).
- Never squeeze under the limit by deleting blank lines, comments or error handling — restructure
  instead.

## Rule 2 — Stay in pattern (code AND UI)

Match the existing codebase. Do not introduce new libraries, architectures, naming styles or UI
idioms. When unsure how something is done, ask or study the closest existing example and mirror it.

## Rule 3 — Work like a pro developer

- **Understand before editing:** inspect relevant files, usages, and callers across modules to
  understand the full impact before making changes.
- **Solve root causes, not symptoms:** avoid hacks, Band-Aids, workarounds, dead code, and magic
  values.
- **Make focused changes:** touch only the files and code needed for the task; avoid unnecessary
  rewrites of untouched code.
- **Handle edge cases:** account for nulls, loading/empty/error states, cancellation, lifecycle
  events, and light/dark themes. Never swallow exceptions silently.
- **Verify your work:** check imports, types, and affected call sites, and run relevant builds or
  tests to make sure nothing breaks.

## Rule 4 — Always follow best practices (and keep it simple)

- Always choose the simplest, cleanest implementation that solves the current requirement. Do not
  over-engineer, introduce speculative abstractions, or build for hypothetical future problems
  (YAGNI).
- Simplicity never means cutting corners — follow idiomatic Kotlin, Compose Multiplatform,
  Material 3, Coroutines, and Android best practices:
    - **Architecture & state:** unidirectional data flow, immutable UI state, single source of
      truth, clear separation of concerns, and proper state ownership/hoisting.
    - **Compose:** stable parameters, stable `LazyColumn` keys, side effects only in proper effect
      handlers, and no heavy work or manual dependency creation during composition.
    - **Concurrency & lifecycle:** structured concurrency, lifecycle-aware flow collection,
      preserving `CancellationException`, and releasing `AutoCloseable`/I/O resources cleanly.
    - **Null safety & error handling:** use Kotlin's type system properly, avoid `!!`, and surface
      errors cleanly through `ApiResult` and `emitError(...)`.

## Rule 5 — Do not read generated files, search the web, or run commands without permission

- **Never read generated files:** do not read, search, or inspect build outputs or generated
  directories/files (e.g., `build/`, `.gradle/`, `.idea/`, generated Compose/KSP/Gradle sources,
  compiled artifacts) unless the user explicitly asks you to.
- **Never search the web without permission:** do not perform web searches, fetch external URLs, or
  look up online resources without first asking the user and receiving explicit approval.
- **Never run commands without permission:** do not execute shell, terminal, CLI, or Gradle
  commands (including builds, tests, or scripts) without first asking the user and receiving
  explicit approval.

## Rule 6 — Never pass mutable state to external functions to mutate

- **Single state owner:** never pass a ViewModel's `MutableStateFlow`, `MutableSharedFlow`, or
  other private mutable state container to an external function or helper (especially in `utils/`)
  so that function can mutate state or emit notifications. Only the owning ViewModel updates
  `_uiState` and emits to `_notificationFlow`.
- **How to split a large ViewModel instead:** extract stateless data/repository orchestration
  helpers that return results (e.g., `loadEpisodesWhenReady`) or pure state-mapping functions
  `(State, Result) -> State`, and apply the state update inside the ViewModel.
- **Allowed narrow exceptions:** one-line receiver helpers that wrap a single call on the flow
  itself (`emitError`, `emitSuccess`) and same-file Compose state-holder constructors (like
  `NavigationState` created by `rememberNavigationState`).

## Rule 7 — Never use Mutex when coroutines solve the problem

- Do not use `kotlinx.coroutines.sync.Mutex` (or JVM locks such as `synchronized` or
  `ReentrantLock`) when Kotlin Coroutine primitives solve the requirement (`MutableStateFlow`
  atomic `update`/`updateAndGet`/`getAndUpdate`, single-flight `Deferred`, `Flow.collectLatest`,
  single-writer `Channel`, or `Semaphore` for bounded concurrency).
- Read `skills/coroutines-without-mutex/SKILL.md` before introducing any synchronization.
- `Mutex` is permitted only as an explicitly justified last resort when none of the coroutine
  patterns can express the invariant.

### Code patterns

- **One primary declaration per file**, file name matches the declaration (`DownloadsScreen.kt`
  contains `@Composable fun DownloadsScreen`).
- **Feature structure** — Screen + ViewModel + State + Event + components:
    - `XScreen.kt` — screen composable
    - `XViewModel.kt` — exposes `uiState: StateFlow<XState>` and `onEvent(event: XEvent)`; errors
      are surfaced through `notificationFlow: SharedFlow<Notification>` via `emitError(...)`
    - `XState.kt` — immutable UI state data class
    - `XEvent.kt` — sealed class of user intents
    - `components/` — screen-local composables; dialogs are named `XDialog.kt`
- **Navigation** — `@Serializable data object XKey : NavKey` per screen, keys in `navigation/keys/`
  packages; per-feature entry composables in `feature.<name>.navigation` (`downloadsEntry.kt`, ...);
  shared bottom-nav model in `feature.navigation.shell`.
- **Repositories** return `ApiResult<T>` (`Success` / `Error`); call sites map errors to `null` —
  follow this convention.
- **API layer** (`com.iregados.deckarr.api`) — one `XApi` class per service extending
  `BaseApi` (with `parentScope: CoroutineScope? = null` wired to `AppScope` from `:core`) plus
  its `XApiConfig`; shared torrent behavior behind `common/interfaces/`; internal request builders
  as `internalXxx.kt` functions under `methods/`; DTOs are `@Serializable data class`es; custom
  parsing via serializers in `serializers/`.
- **DI** — Koin modules per feature (`moviesModule.kt`, `downloadsModule.kt`, `navigationModule.kt`,
  ...) plus `apiModule.kt` and `repositoryModule.kt` in `core.di`. Register ViewModels,
  repositories and API clients in modules; never construct dependencies manually inside composables.
- **Persistence** — DataStore only via `DataStoreDao` / `PreferencesRepository`; keys defined in
  `core.domain.util.SettingsKeys.kt`.
- **Formatting helpers** — top-level extension functions, one per file, named after the function
  (`toFormatedSize.kt`, `toHourAndMinute.kt`). Reuse them; don't re-implement formatting inline.

### UI patterns

- **Material 3 only.** Colors and typography always through `MaterialTheme.colorScheme` /
  `MaterialTheme.typography` — never hard-code hex colors in composables. Custom semantic colors
  exist as theme tokens (`successGreenLight/Dark`, `warningYellowLight/Dark`) defined in
  `core.theme`.
- **Reusable composables** live in `core.components` (`CustomAsyncImage`, `DeckarrButton`,
  `LoadingContent`, `SmartSnackBar`); feature-specific ones in the feature's `components/`.
- **Buttons** — always use `DeckarrButton` (with `DeckarrButtonStyle`: `Primary`, `Tonal`,
  `Surface`, `Destructive`, `Text`, and built-in `isLoading` support) instead of raw Material 3
  `Button`, `FilledTonalButton`, `ElevatedButton`, `OutlinedButton`, or `TextButton`. Do not
  introduce raw Material 3 button composables in feature UI (icon-only chrome like `TopAppBar`
  `IconButton` is fine).
- **Images** — use `CustomAsyncImage` (built-in loading spinner and broken-image fallback), not raw
  `AsyncImage`.
- **Dropdown selectors** — `Box` + clickable surface + `DropdownMenu`/`DropdownMenuItem` (see
  `AddMovieDialog.kt`).
- **Dialogs** — `AlertDialog` with explicit confirm/dismiss `DeckarrButton`s (e.g., `Primary` or
  `Destructive` for confirm, `Text` for dismiss).
- **Error display** — `SmartSnackBar(viewModel.notificationFlow)`; don't invent new toast/snackbar
  mechanisms.
- **Loading** — use `LoadingContent` (centered `ContainedLoadingIndicator` with optional caption)
  for
  screen/section loading states, `DeckarrButton(isLoading = true)` for button loading,
  `LoadingIndicator` for compact inline/image loading, and
  `PullToRefreshDefaults.LoadingIndicator` for pull-to-refresh.
- **Lists** — `LazyColumn` with stable `key`; a single `expandedItemId`-style state controls row
  expansion (see `DownloadsPager.kt`).
- **Tabs + pager** — `PrimaryTabRow` + `HorizontalPager` synced through state events (see
  `DownloadsPager.kt`).
- **Theming** — everything must work in both light and dark; theme selection via `ThemeOption` /
  `ThemeSelectionComponent`.

---

## Style guardrails

- Kotlin official coding style, 4-space indentation, as in existing files.
- Do not refactor, reformat or "fix" anything outside the task scope — even code that looks wrong.
  Note observations for the user and let them decide.
- User-facing strings are plain hard-coded `Text("...")` strings in English — follow suit; do not
  introduce a strings-resource system.
- Keep the existing import style; no wildcard imports.
- No explanatory comments for obvious code; the project uses comments sparingly.
- New dependencies in `build.gradle.kts` require explicit user approval before being added.

---

## Definition of done

Before finishing a task, verify:

- [ ] Every created or modified file is ≤ 300 lines.
- [ ] File names match their primary declarations; packages match folder paths.
- [ ] Naming, State/Event/ViewModel, DI and UI conventions match the patterns above.
- [ ] Changes follow Kotlin, Compose, Coroutines, and Android best practices (no hacks, proper
  edge-case and error handling).
- [ ] Only theme colors/typography are used; the UI works in light and dark.
- [ ] All buttons use `DeckarrButton` with the appropriate `DeckarrButtonStyle` (no raw Material 3
  `Button`, `FilledTonalButton`, `ElevatedButton`, `OutlinedButton`, or `TextButton`).
- [ ] No unrelated files were touched; no new dependencies were added silently.
- [ ] No new duplicated file pair (grep the feature name in the other feature module before
  writing).
- [ ] Every State field is either set from a repository result or read by a screen.
- [ ] The nav key (and its serializer) used by a list screen carries ids/filters, not a whole DTO
  collection.
- [ ] No ViewModel passes `_uiState`, `_notificationFlow`, or other mutable state containers to
  external helpers to mutate.
- [ ] No unnecessary `Mutex` or JVM locks — concurrent state and async coordination use idiomatic
  coroutine primitives (Rule 7).
- [ ] Changes compile and pass relevant checks/tests with no unintended side effects.
