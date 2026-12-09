# Perf, Daily Coin Cap & Theme Scope — Step 2: Eliminate App-Wide Latency & Lock Contention

> **For agentic workers:** REQUIRED SUB-SKILL: `using-superpowers`, `systematic-debugging`, `writing-plans`, `executing-plans`, `verification-before-completion`. Follow `AGENTS.md` strictly.

**Goal:** Eliminate all 4 root causes of massive app-wide latency across every button click, screen switch, and mode switch — without re-introducing any empty-state flashes.

## Checklist

- [x] **2.1 (SQLite WAL + Non-Exclusive Transactions + No-Op Read Writes):**
  - `data/src/main/java/com/mamxanh/app/data/local/GardenDatabase.kt`: enable `setWriteAheadLoggingEnabled(true)` in `GardenSqliteHelper.onConfigure`, set `PRAGMA synchronous = NORMAL`, and use `beginTransactionNonExclusive()` in `AndroidGameSqlConnection.transaction`.
  - `shared/src/commonMain/kotlin/com/mamxanh/shared/data/sql/TreeLifecycleEngine.kt`: skip `put("tree_clock_high", high)` when `high <= storedHigh` so reads do not trigger disk writes + fsync when unchanged.
- [x] **2.2 (Stop 15-Way Full-App Refresh Storm on Every Click & Every 15s):**
  - `app/src/main/java/com/mamxanh/app/presentation/bio/BioNativeHost.kt`: raise periodic growth ticker from `15_000ms` to `60_000ms`, and `conflate()` + debounce `TaskReminders.schedule` (500ms) so rapid clicks don't queue redundant reminder DB scans.
  - Route-gate background ViewModel refreshes in `LiveCatalog.kt`, `LiveJournal.kt`, `LiveShop.kt`, `BioLiveGarden.kt`, `BioLiveStatistics.kt`, `BioLiveInventory.kt`, `BioLiveAchievements.kt`, `BioLiveRest.kt`, `BioLiveInsights.kt`: each binder loads ONCE on initial warm-up (`var warmed by remember { mutableStateOf(false) }`), and on subsequent `liveDataVersion` changes ONLY refreshes when its route is active (or immediately on entering that route if `lastLoadedRevision != refresh.revision`). Cached data stays visible during refresh → ZERO empty flash AND 10× fewer DB queries + root recompositions per click!
- [x] **2.3 (Eliminate 11 Simultaneous 60fps Garden Grid Canvases & Snappy Nav Transition):**
  - `garden/src/main/java/com/mamxanh/app/feature/garden/presentation/ui/garden/BioGardenScreen.kt`: set `animated = false` on Garden grid thumbnail cards (keeping full 60fps multi-component animation on Home Hero, Tree Detail Hero, and Species Detail).
  - `app/src/main/java/com/mamxanh/app/presentation/bio/BioRouteDisplay.kt`: tighten Nav3 transition duration from 220ms/160ms slide+fade to snappy 120ms/90ms fade so screen switches feel instantaneous.
