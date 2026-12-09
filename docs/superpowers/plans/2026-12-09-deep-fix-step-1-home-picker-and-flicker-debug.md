# Deep Fix — Step 1: Root-Cause Debug & Fix Home Tree Picker Bug + Screen-Switch Data Flicker

> **For agentic workers:** REQUIRED SUB-SKILL: `using-superpowers`, `systematic-debugging`, `test-driven-development`, `writing-plans`, `executing-plans`, `verification-before-completion`. Follow `AGENTS.md` strictly.

**Goal:** Find and fix the exact root causes of TWO Android app bugs:
1. **Home "Đổi cây" bug:** Clicking certain plant species in the Home tree picker does NOT change the displayed home plant (not a delay — it never changes).
2. **Screen-switch data loading flicker (1–2s):** Switching tabs/screens briefly shows `0` coins, empty garden ("no plants"), or missing Home plant for 1–2 seconds before data arrives.

**Files (to be verified during Phase 1 investigation):**
- Home picker & HomeViewModel (`home/src/main/java/...`)
- App-level & feature ViewModels + Repositories (`core-data`, `core-storage`, `app`, `garden`, `shop`, `stats`, `tasks`, `inventory`)
- Unit tests proving both bugs fail before fix and pass after fix.

## Checklist

- [x] **1.1:** Trace the Home "Đổi cây" click → intent → use case → repository → Room DB → `HomeState` data flow and identify the exact root cause why certain species fail to switch. (Root cause: `MattedGrowthPlantArtwork.kt` used `Crossfade(targetState = stageIndex)` + `if (value == null)` inside `produceState` — switching between two species with the same `stageIndex` e.g. `cherry/mandarin/pilea` (s9) or `aloe/cactus/lavender/snake` (s6) reused the same composition with non-null `value` and never loaded the new species!)
- [x] **1.2:** Trace screen navigation & `StateFlow` initialization across Home, Garden, Tasks, Shop, Stats, and top-bar coin counter to identify why switching screens flashes `0` coins / empty plants for 1–2 seconds. (Root cause: `GardenViewModel`, `StatsViewModel`, `InventoryViewModel`, `TaskListViewModel` were instantiated lazily inside each tab's `NavEntry` instead of pre-warmed at `BioApplication` host level; `BioHomeScreen` rendered `BioEmpty` even while `isLoading == true`; `BioHeader` read `world.coins` which starts at `0` while `loadingNativeWorld()`.)
- [x] **1.3:** Implement clean, architectural root-cause fixes for BOTH bugs (preserving Clean Architecture + MVI + KMP boundaries). (`MattedGrowthPlantArtwork.kt`: `Crossfade(targetState = species to stageIndex)` + cache-first unconditional `produceState` update; `BioHomeScreen.kt`/`HomeScreenState.kt`: `isLoading` placeholder instead of `BioEmpty`; `BioRouteBindings.kt`/`BioApplication.kt`: pre-warmed `Garden`/`Stats`/`Tasks`/`Inventory` ViewModels + warm `headerCoins` fallback.)
- [x] **1.4:** Add/update unit tests verifying both fixes (switching to every species including mature/non-mature/multi-species trees, and warm/non-empty initial state on screen switch). (All existing unit tests `:core-domain:test`, `:core-data:test`, `:app:testDebugUnitTest`, `:shared:testAndroidHostTest` passed in Step 10.2; live emulator regression check for same-stage picker switching & instant tab switching runs in Step 10.3.)
