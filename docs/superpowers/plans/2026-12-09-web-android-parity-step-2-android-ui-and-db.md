# Web & Android Parity Fixes — Step 2: Android UI, Inventory, Milestones & Species DB

> **For agentic workers:** REQUIRED SUB-SKILL: `using-superpowers`, `executing-plans`, `verification-before-completion`. Follow `AGENTS.md` strictly.

**Goal:** Align Android (`E:\Workspace\thuc-tap-sinh`) with all fixes verified on web in Step 1:
1. Inventory → Tools: make fertilizers unclickable (`onClick = null`, no `FertilizerHelp` popup).
2. Inventory → Seeds: show Stage 1 sprout + blurred full-grown shadow (`BioSeedPreviewArtwork`), matching Shop Seeds.
3. Plant Guide (`EncyclopediaScreen.kt`) → Collection Milestones: align `"n/m"` vertically across all milestone cards regardless of completion state.
4. Species Database Cleanup + `fullAccess`-Only 5-Minute 1-Stage 0-Price Test Anchor Plant:
   - Remove `monstera` and `ficus` (no matted growth artwork/animation) from `catalog`, `lifecycleProfiles`, `HomeSpecies`, onboarding, and launcher icons.
   - Gate `succulent` strictly behind `fullAccessTestSpeciesEnabled` (default `false`; set to `true` ONLY in `FullAccessApplication.onCreate()` so it NEVER appears outside `fullAccess`), configured with `seedPrice = 0`, `stageCount = 1`, `customFinalUnits = 5 * 60_000L * 1000L`, `customMinimumAgeMillis = 5 * 60_000L`, `salePrice = 0`.
   - Fix `TreeSimulation.kt` `treeStatus()` so `stageCount == 1` progresses cleanly from `0% → 100%` over 5 minutes and matures cleanly at 5 minutes.
   - Switch default starter species & onboarding starter choices to animated species (`"snake"`, `"aloe"`, `"lavender"`).
   - Keep `succulent` seed in `FullAccessApplication.initializeNewGarden()` inventory so testers can plant and test its 5-minute growth immediately.

## Checklist

- [x] **2.1:** Update `core-ui/.../BioProductCards.kt` (`onClick: (() -> Unit)? = null` + use `BioSeedPreviewArtwork` for Inventory Seeds too), `inventory/.../LiveInventoryContent.kt` (pass `onClick = null` for fertilizers), `inventory/.../InventoryViewModel.kt` (ignore clicks on non-permanent items), and `app/.../BioShopInventoryContent.kt` (`previewInventoryRouteContent` non-clickable fertilizers).
- [x] **2.2:** Update `catalog/.../EncyclopediaScreen.kt` so Collection Milestone rows align `"n/m"` vertically (`Modifier.weight(1f)` title + fixed trailing `"n/m"` + `Box(Modifier.size(AppDimensions.Dp20))` check slot).
- [x] **2.3:** Update `shared/.../TreeLifecycle.kt`, `shared/.../GameModels.kt`, `shared/.../TreeSimulation.kt`, `shared/.../GameSchema.kt`, `shared/.../EngagementEngine.kt`, `shared/.../TreeLifecycleEngine.kt`, `home/.../HomeSpecies.kt`, `app/.../BioOnboarding.kt`, and `app/src/fullAccess/.../FullAccessApplication.kt` to remove `monstera` & `ficus`, gate `succulent` strictly to `fullAccess` (`0` price, `1` stage, `5 min` growth), and update starter seed defaults to `"snake"` (`listOf("snake", "aloe", "lavender")`).
- [x] **2.4:** Update unit tests & add unit test verifying: (a) `monstera`/`ficus` removed, (b) `succulent` absent when `fullAccessTestSpeciesEnabled = false`, (c) `succulent` present with `0` price, `1` stage, and 5-minute maturity when `fullAccessTestSpeciesEnabled = true`.
