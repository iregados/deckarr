---
name: coroutines-without-mutex
description: >-
  Use whenever writing or reviewing concurrent Kotlin Coroutines code, shared mutable state,
  client/resource lifecycle management, deduplicated/single-flight async operations, or whenever
  considering Mutex, withLock, or JVM locks (synchronized, ReentrantLock).
---

# Coroutines Without Mutex

`AGENTS.md` Rule 7 applies: **never use `Mutex` (or JVM locks) when Kotlin Coroutine primitives solve the problem.**

## Why avoid `Mutex` by default

- **Serializes duplicate work instead of coalescing it:** N concurrent callers run the same login or fetch N times sequentially instead of sharing one `Deferred`.
- **Non-reentrant deadlock risk:** A helper called inside `withLock` that touches the same `Mutex` deadlocks immediately.
- **Cancellation friction:** Holding a lock across suspension points forces `NonCancellable` cleanup blocks and careful rollback logic.
- **Masks missing structure:** Almost every `Mutex` in app/API code is actually an atomic state transition, a single-flight request, a latest-wins flow, or a single-writer actor.

## Pattern chooser

| Concurrency need | Use this coroutine primitive | Deckarr exemplar |
| --- | --- | --- |
| Atomic state updates, ref-counting, swap-and-retire | `MutableStateFlow` + `update` / `updateAndGet` / `getAndUpdate` | `core/src/commonMain/.../ApiClientProvider.kt` |
| Deduplicate concurrent suspend calls (single-flight login/fetch) | `MutableStateFlow<Deferred<T>?>` + `compareAndSet` + `CoroutineStart.LAZY` | `api/qbittorrent/src/commonMain/.../QBitTorrentApi.kt` |
| Latest-wins async work (search, config change, refresh) | `Flow.collectLatest` / `flatMapLatest` | `core/src/commonMain/.../RadarrRepositoryImpl.kt` |
| Ordered multi-step state machine / command queue | Single-writer coroutine consuming `Channel<Command>` | — |
| Bounded parallelism (e.g., max N concurrent requests) | `Semaphore(n)` or `flatMapMerge(concurrency = n)` | `api/qbittorrent/src/commonMain/.../attachTrackers.kt` |

## Copy-ready patterns

### 1. Atomic state transition / ref-counting (`MutableStateFlow`)

Hold state in an immutable `data class` inside `MutableStateFlow` and transition with `updateAndGet` / `getAndUpdate` (no suspension, no `NonCancellable` needed):

```kotlin
private data class HandleState(val activeCalls: Int = 0, val retired: Boolean = false)

val updated = state.updateAndGet { current ->
    if (current.retired) current else current.copy(activeCalls = current.activeCalls + 1)
}
```

### 2. Single-flight deduplicated `suspend` call (`Deferred` + `CoroutineStart.LAZY`)

Run the shared work on an owned `SupervisorJob` scope so cancelling one waiter does not cancel the shared work for others, and clear the slot in `invokeOnCompletion`:

```kotlin
private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
private val inFlight = MutableStateFlow<Deferred<Boolean>?>(null)

private suspend fun runOnce(): Boolean {
    while (true) {
        inFlight.value?.let { return it.await() }
        val candidate = scope.async(start = CoroutineStart.LAZY) { performWork() }
        if (inFlight.compareAndSet(null, candidate)) {
            candidate.invokeOnCompletion { inFlight.compareAndSet(candidate, null) }
            candidate.start()
            return candidate.await()
        } else {
            candidate.cancel()
        }
    }
}
```

Always cancel `scope` in `close()` / `onCleared()`.

### 3. Single-writer coroutine (`Channel`)

When multiple callers must mutate complex state or perform multi-step I/O in strict FIFO order without sharing a `Deferred`, send commands to a `Channel` owned by one `launch` loop.

## Rare exception gate

Only consider `Mutex` if a genuine mutual-exclusion invariant spans multiple suspension points AND cannot be expressed with `MutableStateFlow`, single-flight `Deferred`, `Flow.collectLatest`, `Channel`, or `Semaphore`. Explicitly justify the exception before adding it.

## Verification checklist

- [ ] No `Mutex`, `withLock`, `synchronized`, or `ReentrantLock` in new or modified code.
- [ ] `CancellationException` is rethrown, never swallowed.
- [ ] Any owned `CoroutineScope` is cancelled in `close()` or `onCleared()`.
- [ ] File remains <= 300 lines.
