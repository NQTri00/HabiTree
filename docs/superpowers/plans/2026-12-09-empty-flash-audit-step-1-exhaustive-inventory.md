# Exhaustive Empty-State / Loading-Flash Audit — Step 1: Complete App-Wide Inventory (NO Fixes Yet)

> **For agentic workers:** REQUIRED SUB-SKILL: `using-superpowers`, `systematic-debugging`, `writing-plans`, `executing-plans`, `verification-before-completion`. Follow `AGENTS.md` strictly.

**Goal:** Systematically inspect **EVERY SINGLE route, screen, sub-screen, modal, ViewModel, and `Live*`/`BioLive*` binder** in the entire Android app and catalog **EVERY SINGLE CASE** where:
1. Navigating to a screen or changing a route parameter (e.g. `tree/{id}` → next/prev tree, `species/{id}`, `task/{id}`, `insights/{id}`, `focus/{id}`, `task-new/{id}`, `shop/{tab}`) flashes an empty / "not found" / "left the garden" / `0` / blank state before data arrives.
2. Leaving a screen unloads/disposes its ViewModel or resets its state to empty (`initialState` with `emptyList()`, `null`, `0`), causing a 1–2s empty flash on re-entry.
3. Any screen renders its empty/not-found UI while `isLoading == true` / `loading == true` / `state == null` instead of holding previous data or a clean loading state.
4. Any modal (`tree-picker`, `seed-picker`, `plant`, `purchase`, `accessory`, `unlock`, `water-all`, `sell`, `remove`) flashes empty/0/unavailable before its data loads.

**STRICT RULE:** Do NOT edit any production Kotlin files in Step 1. Complete the 100% exhaustive inventory across ALL feature modules (`home`, `garden`, `tree`, `tasks`, `shop`, `inventory`, `catalog`, `stats`, `settings`, `app/presentation/bio`) FIRST.

## Checklist

- [x] **1.1:** Enumerate ALL routes in `BioDestination.kt` / `BioRouteBindings.kt` and ALL `Live*.kt` / `BioLive*.kt` binders in `app/src/main/java/com/mamxanh/app/presentation/bio/`.
- [x] **1.2:** Audit ALL `*ViewModel.kt` files across every feature module (`home`, `garden`, `tree`, `tasks`, `shop`, `inventory`, `catalog`, `stats`, `settings`) for initial empty state, argument-change reset, and lazy creation. (Audited all 62 files across all 9 feature modules.)
- [x] **1.3:** Audit ALL screen composables across every feature module for empty/not-found/zero-data rendering while `isLoading == true` or `item == null`.
- [x] **1.4:** Audit ALL modal bindings in `BioModal.kt` + `BioPlantingModalContent.kt` + `LivePlanting.kt` + `BioLiveAccessory.kt` + `BioTreeDisposition.kt` for empty/0 flash on open.
- [x] **1.5:** Document the complete categorized catalog of EVERY SINGLE defect found (with exact file paths & line numbers) inside this plan file before creating Step 2's fix plan.

## Complete Defect Catalog (All 11 Cases Across All 9 Modules)

1. **`tree` (`TreeViewModel.kt`, `TreeState.kt`, `BioLiveTreeContent.kt`, `BioTreeScreen.kt`):** Single `detail: TreeDetailRecord?` with no `detailsById` cache and no `detailLoading` flag; `BioLiveTreeContent.kt:29` filters `detail?.takeIf { it.id.toString() == id }` → `null` on open & every Next/Prev click; `BioTreeScreen.kt:23-39` immediately flashes `BioEmpty("Cây đã rời vườn")` while loading.
2. **`tree` (`AccessoryViewModel.kt`, `BioLiveAccessory.kt`, `BioAccessoryDialog.kt`):** `BioLiveAccessory.kt:57` wipes `snapshot` to empty `AccessoryState(sku = sku)` on SKU change; `BioAccessoryDialog.kt:58-74,90-99` ignores `state.loading` and flashes `"Gieo một cây trước khi đeo phụ kiện"` / `"Cần thêm X xu"`.
3. **`tasks` (`TaskListScreen.kt:76-107`):** Checks `if (list.isEmpty())` without `!state.loading`, flashing `BioEmpty("Chưa có việc")` on initial load.
4. **`tasks` (`InsightsViewModel.kt`, `InsightsState.kt`, `TaskInsightsScreen.kt:27-49`):** No `loading` flag and no `snapshotsById` cache; `TaskInsightsScreen` flashes `BioEmpty("Chưa có nhịp thói quen")` during load.
5. **`stats` (`JournalViewModel.kt`, `JournalState.kt`, `LiveJournal.kt`, `WeeklyReviewScreen.kt:24-35`, `TimelineScreen.kt:32-38`):** No `loading` flags; `LiveJournal` only loads when entering route; both screens flash `BioEmpty` on first open.
6. **`garden` (`PlantingViewModel.kt:38,67`, `BioPlantingBody.kt:43-49,67-72`, `BioGardenScreen.kt:216-221`, `GardenScreen.kt:140`):** `PlantingViewModel` wipes `eligible` & `stock` on `Close` and seed change; `BioSeedPickerBody`/`BioPlantBody` lack `loading` guard; `BioGardenScreen` & `GardenScreen` flash empty state while `isLoading == true`.
7. **`inventory` (`BioInventoryScreen.kt:29-46`):** Lacks `loading` param; flashes `BioEmpty("Túi đang trống")` while `InventoryViewModel` is loading.
8. **`catalog` (`CatalogViewModel.kt:28-49`, `LiveCatalog.kt:30-32`, `BioCatalogRouteContent.kt:101-128`):** Only loads when `active` (lazy on route entry) and stores `trees` for only 1 `treeSpeciesId` (no `treesBySpecies` map), flashing undiscovered/`0`/missing trees on open and species switch.
9. **`home` (`BioHomeScreen.kt:52-56`, `HomeScreen.kt:83-189,209-220,246-252`):** `BioHomeScreen` flashes `"Một việc nhỏ hôm nay"` when `nextTask == null` during `isLoading`; legacy `HomeScreen` ignores `state.isLoading`.
10. **`stats` (`StatsScreen.kt:39`, `BioLiveAchievements.kt`, `BioRouteBindings.kt`):** Legacy `StatsScreen` computes `firstUse` without `!state.isLoading`; `AchievementsViewModel` is created lazily inside route instead of pre-warmed.
11. **`shop` (`BioShopScreen.kt:72-84`):** Unguarded `BioEmpty("Túi đang trống")` without `loading` param.
