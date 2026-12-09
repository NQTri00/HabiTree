# Perf, Daily Coin Cap & Theme Scope — Step 3: Daily Coin Cap (Tasks Only) & Plant Detail Theme Scoping

> **For agentic workers:** REQUIRED SUB-SKILL: `using-superpowers`, `writing-plans`, `executing-plans`, `verification-before-completion`. Follow `AGENTS.md` strictly.

**Goal:**
1. Enforce in **both code and all documentation** that the 50 coins/day cap (`Balance.DAILY_CAP`) applies **ONLY to daily tasks** (never to selling mature plants, real-money purchases, or future ads).
2. Make the color theme rotate dynamically with the currently viewed plant **ONLY on the plant detail screen (`tree/{id}`)**, while **every other screen** strictly aligns with the plant pinned on Home (both in `mamxanh-redesign` web prototype and Android).

## Checklist

- [x] **3.1 (Shared Engine & UI — Uncap Plant Sales & Exclude Non-Task Income from Daily Cap):**
  - `shared/src/commonMain/kotlin/com/mamxanh/shared/data/sql/PhaseOneEngine.kt`: restrict `earned(date)` to daily-task/habit income (`type NOT IN ('MIGRATION', 'TREE_SALE', 'IAP', 'AD_REWARD')`), and add `creditUncapped(key, type, ref, amount)` so selling plants (and future IAP/ads) always grants full coins without touching or being clamped by `DAILY_CAP`.
  - `shared/src/commonMain/kotlin/com/mamxanh/shared/data/sql/TreeLifecycleEngine.kt`: update `saleQuote(id)` to always return `granted = nominal` (full sale price, uncapped) and `dispose(id, sell=true)` to call `creditUncapped("sale:$id", "TREE_SALE", id.toString(), nominal)` and grant full `nominal` coins.
  - `tree/src/main/java/com/mamxanh/app/feature/tree/presentation/ui/detail/BioDispositionBody.kt`, `TreeInteractionScreen.kt`, `app/src/main/java/com/mamxanh/app/presentation/bio/BioModalMessages.kt`: remove the 50/day cap forfeiture clamping & warning on plant sales.
  - Update `data/src/androidTest/java/com/mamxanh/app/data/PhaseTwoLifecycleTest.kt` (and any shared tests) to assert that mature tree sales are uncapped and do not consume the daily task coin cap.
- [x] **3.2 (Documentation — Update All Docs on Daily Coin Cap Scope):**
  - Update `docs/economy-and-growth-balancing.md`, `docs/phase-1-detailed-concept.md`, `docs/phase-2-living-trees-detailed-concept.md`, `docs/phase-5-kmp-release-detailed-concept.md`, `docs/testing.md`, and `docs/current-mics-implementation.md` so every doc explicitly states the 50 coins/day cap applies **only to daily tasks**, while selling plants, real-money purchases, and future ads are **uncapped**.
- [x] **3.3 (Theme Color Scope — Web Prototype `mamxanh-redesign` First + Android `BioApplication.kt`):**
  - Update `E:\Workspace\mamxanh-redesign\bio.js` + `E:\Workspace\mamxanh-redesign\BIO-FLOWS.md` and run `package-html.py` so `tree` detail route applies the currently viewed tree's palette while all other routes strictly use the Home-pinned plant's palette.
  - Update `app/src/main/java/com/mamxanh/app/presentation/bio/BioApplication.kt`: when `ui.route == "tree"`, use the viewed tree's `speciesId` (from `liveTree.state.detailsById[ui.param.toLongOrNull()]` or `liveTree.state.detail`, falling back to Home-pinned species); on ALL other routes, strictly use the Home-pinned plant's `selectedTreeSpecies`.
