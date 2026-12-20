---
name: deckarr-api
description: >-
  Use whenever creating a new :api:<service> module, adding or editing an *Api class, configuring
  HttpClient, handling auth/sessions/retries, wiring APIs into :core (apiModule, ApiClientProvider,
  TorrentClientFactoryImpl), or adding API methods and DTOs.
---

# Deckarr API Layer

`AGENTS.md` is the contract (<= 300 lines, stay in pattern, no `Mutex` per Rule 7).

## 1. Module boundaries & file layout

- Every `:api:<service>` module uses `alias(libs.plugins.deckarr.api.library)` and depends only on
  `projects.api.common` — keep it app-agnostic (no `:core` or Compose imports).
- Standard layout under `api/<service>/src/commonMain/kotlin/com/iregados/deckarr/api/<service>/`:
  - `<Service>Api.kt` — primary API class extending `BaseApi`
  - `dto/<Service>ApiConfig.kt` + `@Serializable` DTOs
  - `methods/*.kt` — one `internal suspend fun <Service>Api.<method>(...)` per file
  - `serializers/*.kt` — custom `KSerializer`s if needed

## 2. `BaseApi` contract & lifecycle

Every `*Api` class MUST extend `BaseApi(logTag, parentScope)` in `:api:common`:

- **Do not duplicate** Kermit `Logger`, lazy `HttpClient`, `apiScope`, `close()`, or
  `withContext(Dispatchers.IO)` / `CancellationException` error handling.
- **Accept `parentScope: CoroutineScope? = null`** in the `*Api` constructor so `:api:*` stays
  standalone, and **always pass `KoinQualifiers.AppScope`** from `:core` (`apiModule.kt` or
  `TorrentClientFactoryImpl.kt`).
- **Never launch directly on `AppScope`** inside an `*Api` class — `AppScope` lives for the whole
  process, whereas `ApiClientProvider` swaps/closes instances on settings changes and
  `testConnection()` creates transient instances with `.use { ... }`. Use `BaseApi`'s lazy child
  `apiScope` (`SupervisorJob(parentScope?.coroutineContext?.get(Job)) + Dispatchers.IO`), which
  cancels automatically on `close()` and when `AppScope` is cancelled.
- Stateless APIs (e.g., `RadarrApi`, `SonarrApi`, `BazarrApi`, `TmdbApi`, `TransmissionApi`) never
  access `apiScope`, so zero `CoroutineScope`/`SupervisorJob` is allocated.

## 3. Request execution, auth & concurrency

- Wrap HTTP calls with `execute(label, path) { httpClient -> ... }` or
  `executeResult(label, path) { httpClient -> ... }`. Both switch to `Dispatchers.IO`, rethrow
  `CancellationException`, log errors, and map exceptions via `toApiError()`.
- Configure `HttpClient` in `override fun createClient(): HttpClient` via `HttpClientFactory.create`.
- **Auth patterns:**
  - *Static headers* (`RadarrApi`, `SonarrApi`, `BazarrApi`, `TmdbApi`): set in `defaultRequest`
    with `expectSuccess = true`. `BazarrApi` sends `X-API-KEY` (unlike `X-Api-Key` on
    Radarr/Sonarr), uses `withSearchTimeout()` (infinite request/socket timeout, 10s connect timeout) for subtitle provider searches, and posts
    subtitle downloads via `apiPostForm`.
  - *CSRF header retry on `409`* (`TransmissionApi`): store `@Volatile private var sessionId: String? = null`
    and retry inside `executeResult`.
  - *Cookie login retry on `403`* (`QBitTorrentApi`): install `HttpCookies`, `expectSuccess = false`,
    and deduplicate concurrent logins with single-flight `Deferred` on `apiScope` (never `Mutex` —
    see `skills/coroutines-without-mutex/SKILL.md`).
- **Bounded fan-out** (`attachTrackers.kt`): use `coroutineScope { ... }` + `Semaphore(n)` + `async`/`awaitAll`.
- **`:core` callers** use `ApiClientProvider.withClient { ... }` for live calls and
  `createTransient(...).use { ... }` for connection tests.

## 4. Copy-ready `<Service>Api` skeleton

```kotlin
class ExampleApi(
    protocol: URLProtocol,
    host: String,
    apiKey: String,
    private val basePath: String,
    parentScope: CoroutineScope? = null,
) : BaseApi(
    logTag = "com.iregados.deckarr.api.example.ExampleApi",
    parentScope = parentScope,
) {
    val config = ExampleApiConfig(protocol, host, apiKey)

    override fun createClient(): HttpClient = HttpClientFactory.create {
        defaultRequest {
            url {
                this.protocol = config.protocol
                this.host = config.host
            }
            header("Accept", "application/json")
            header("X-Api-Key", config.apiKey)
        }
    }

    internal suspend inline fun <reified T> apiGet(path: String): ApiResult<T> =
        execute("apiGet", path) { httpClient -> httpClient.get("$basePath$path").body() }
}
```

## 5. Checklist

- [ ] Extends `BaseApi(logTag, parentScope)` and implements `createClient()`.
- [ ] Constructor accepts `parentScope: CoroutineScope? = null` and `:core` passes `AppScope`.
- [ ] Exposes `val config` (or `override val config` for `TorrentClientApi`).
- [ ] Uses `execute` / `executeResult` (no duplicate `withContext(Dispatchers.IO)` or `try/catch`).
- [ ] No `Mutex` or JVM locks; file <= 300 lines.
