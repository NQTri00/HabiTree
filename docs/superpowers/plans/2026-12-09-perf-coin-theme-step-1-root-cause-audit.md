# Perf, Daily Coin Cap & Theme Scope — Step 1: Deep Root-Cause Investigation (NO Fixes Yet)

> **For agentic workers:** REQUIRED SUB-SKILL: `using-superpowers`, `systematic-debugging`, `writing-plans`, `verification-before-completion`. Follow `AGENTS.md` strictly.

**Goal:** Complete Phase 1–2 of `systematic-debugging` across all three user requirements BEFORE editing any production code:
1. Identify EVERY root cause of the **massive app-wide delay** on every button click, screen change, and mode change.
2. Audit EVERY doc and code path mentioning **daily coin cap (`DAILY_CAP` / `50` / limit)** to verify it applies ONLY to daily tasks and NEVER to selling plants, real-money purchases, or future ads.
3. Trace **theme color resolution** across `tree/{id}` (must rotate with viewed plant) vs all other screens (must match the plant pinned on Home).

## Checklist

- [x] **1.1 (Latency — Root Composable & Navigation / Recomposition Storm Audit):** Verified 13+ ViewModels collected unconditionally at `BioApplication`/`BioRouteBindings` root; every `storage.changes` event (every click) and 15s ticker triggers `nativeWorld(storage)` + 15 concurrent DB refreshes + 20–26 root recompositions.
- [x] **1.2 (Latency — Rendering & Animation / `BioPlant` / `GameStorage` Lock Audit):** Verified `GardenSqliteHelper` lacks WAL mode (`enableWriteAheadLogging`), `AndroidGameSqlConnection.transaction` takes exclusive write locks on every read, `TreeLifecycleEngine.load()` writes `tree_clock_high` on every read, and `BioGardenScreen` runs `animated = true` 60fps multi-layer canvases on all 11 garden cards simultaneously.
- [x] **1.3 (Daily Coin Cap — Exhaustive Docs & Code Audit):** Cataloged all code (`PhaseOneEngine.kt`, `TreeLifecycleEngine.kt`, `BioDispositionBody.kt`, `TreeInteractionScreen.kt`, `BioModalMessages.kt`, `PhaseTwoLifecycleTest.kt`) and docs (`economy-and-growth-balancing.md`, `phase-1`, `phase-2`, `phase-5`, `testing.md`, `current-mics-implementation.md`) currently applying `DAILY_CAP=50` to mature tree sales.
- [x] **1.4 (Theme Color Scope Audit):** Verified `BioApplication.kt:61-66` and `mamxanh-redesign/bio.js:24-40` globally use Home-pinned `selectedTreeSpecies` on every route including `tree/{id}`.
- [x] **1.5 (Document Findings):** All root causes and exact file:line targets verified and recorded.
