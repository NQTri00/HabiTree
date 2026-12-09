# Exhaustive Empty-State / Loading-Flash Audit — Step 2: Fix ALL 11 Cases Across All 9 Modules

> **For agentic workers:** REQUIRED SUB-SKILL: `using-superpowers`, `systematic-debugging`, `writing-plans`, `executing-plans`, `verification-before-completion`. Follow `AGENTS.md` strictly.

**Goal:** Fix **EVERY SINGLE ONE of the 11 cases** cataloged in Step 1 so that navigating between any screen, cycling Next/Prev trees, opening any species/task/insights/journal/achievements screen, or opening any modal NEVER flashes a false empty/not-found/`0` state while data loads.

## Checklist

- [x] **2.1 (`tree` detail — Case 1):** Add `detailsById: Map<Long, TreeDetailRecord>` + `loadingDetailId: Long?` to `TreeState` & `TreeViewModel` (pre-caching all garden trees on `Load` so Next/Prev is 0ms instant!), update `BioLiveTreeContent` + `TreeNavigation` + `BioTreeScreen` so `"Cây đã rời vườn"` NEVER flashes while loading.
- [x] **2.2 (`tree` accessory modal — Case 2):** Preserve `state.snapshot` in `BioLiveAccessory.kt` on SKU switch and guard empty-trees / insufficient-coins text in `BioAccessoryDialog.kt` with `!state.loading`.
- [x] **2.3 (`tasks` list & insights — Cases 3 & 4):** Guard `BioEmpty` in `TaskListScreen.kt` with `!state.loading`; add `loading: Boolean = true` + `snapshotsById` cache in `InsightsState`/`InsightsViewModel` and guard `BioEmpty` in `TaskInsightsScreen.kt` with `!loading`.
- [x] **2.4 (`stats` journal, weekly review, timeline, achievements, legacy stats — Cases 5 & 10):** Add `loadingWeeklyReview`/`loadingTimeline` to `JournalState`/`JournalViewModel`, pre-warm both in `LiveJournal.kt`, guard `BioEmpty` in `WeeklyReviewScreen.kt` & `TimelineScreen.kt`; pre-warm `AchievementsViewModel` in `BioRouteBindings.kt`; guard `firstUse` in `StatsScreen.kt`.
- [x] **2.5 (`garden` planting modal & garden screens — Case 6):** Preserve `eligible` & `stock` across `Open`/`Close` in `PlantingViewModel.kt`, add `loading` guard to `BioSeedPickerBody`/`BioPlantBody` (`BioPlantingBody.kt`), add `isLoading` to `GardenDisplayState` & guard `BioEmpty` in `BioGardenScreen.kt` and `GardenScreen.kt`.
- [x] **2.6 (`inventory`, `catalog`, `home`, `shop` — Cases 7, 8, 9, 11):** Add `loading` guard to `BioInventoryScreen.kt` and `BioShopScreen.kt`; pre-warm `CatalogViewModel` + add `treesBySpecies` map cache in `CatalogState`/`CatalogViewModel`/`LiveCatalog.kt`/`BioCatalogRouteContent.kt`; guard `nextTask` fallback in `BioHomeScreen.kt` and loading empty states in `HomeScreen.kt`.
