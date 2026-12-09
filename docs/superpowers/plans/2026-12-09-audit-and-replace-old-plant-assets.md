# Audit & Replace All Remaining Old Plant & Item Assets — Plan

> **For agentic workers:** REQUIRED SUB-SKILL: `using-superpowers`, `systematic-debugging`, `writing-plans`, `executing-plans`, `verification-before-completion`. Follow `AGENTS.md` strictly (web-first, visual verification, single newest GitHub release).

**Goal:** Eliminate every remaining usage of old plant/species/item artwork (`art()`, `species_*.svg`, `simple_*.png`, `cherry_growth_*.png`, `PaintedGardenPlant` legacy drawables, and mature-plant placeholders where seed sprout + blurred shadow belongs) across both web (`E:\Workspace\mamxanh-redesign`) and Android (`E:\Workspace\thuc-tap-sinh`).

## Audit Summary (All Found Call Sites)

### Web (`E:\Workspace\mamxanh-redesign`)
1. `bio.js:361` — `bioSeedPicker()` ("Plant a new sprout"): used `<img src="${art(s.id)}">` → replace with compact `seedPreviewMarkup(s)` (Stage 1 sprout + blurred full-grown silhouette).
2. `app.js:829` — `plant()` ("Plant a little sprout" form): used `<img src="${art(id)}" width="85" height="85">` → replace with `<div class="purchase-item-art seed-preview">...</div>` (Stage 1 sprout + blurred full-grown silhouette).
3. `bio.js:245` — `bioShop()` shopping context banner: used `<img src="${art(target.species)}">` → replace with `bioPlantGrowthArt(target)` (tree's actual growth stage).
4. `app.js:712` — `onboard()` step 4 summary: used `art(model.seed)` → replace with `bioPlantGrowthArt({species:model.seed, stage:species(model.seed)?.stages||6})`.
5. `app.js:176` — `tree()` Care tab Nutrition list: used old SVG `icon('fertilizer')` → replace with `bioItemArt(p.id)` illustrated PNG.
6. `app.js:16` — `art(id)` global fallback: route all `MATTED_GROWTH_SPECIES` to `bioPlantGrowthArt` so no `species_*.svg` / `simple_*.png` / `cherry_growth_11.png` can ever leak.

### Android (`E:\Workspace\thuc-tap-sinh`)
1. `core-ui/.../design/BioChoice.kt` — Add `seedPreview: Boolean = false`; when `true`, render `BioSeedPreviewArtwork(species, Modifier.size(AppDimensions.Dp50))` inside a subtle rounded surface instead of mature `BioPlant`.
2. `garden/.../BioPlantingBody.kt`:
   - `BioSeedPickerBody` ("Plant a new sprout"): pass `seedPreview = true` to `BioChoice`.
   - `BioPlantBody` ("Plant a little sprout" form): replace `BioPlant(id, Modifier.size(AppDimensions.Dp85))` with `BioSeedPreviewArtwork(id, Modifier.size(AppDimensions.Dp85))` inside a soft rounded container matching `BioPurchaseBody`.
3. `core-ui/.../components/PaintedGardenPlant.kt` — Route all species with `mattedStageCountFor(speciesId) > 0` to `MattedGrowthPlantArtwork` so every legacy caller (`GardenPlantingDialog`, `GardenIslandArtwork`, `InventoryScreen`, `ShopScreen`, `PurchaseConfirmation`, `OnboardingSettings`, `GardenPlantPortrait`) automatically renders the new matted growth artwork instead of `R.drawable.simple_*` / `SimpleSpeciesPlant`.

## Checklist

- [x] **1.1:** Update `E:\Workspace\mamxanh-redesign\app.js`, `bio.js`, and `bio-theme.css` for all 6 audited web call sites, run `package-html.py`, and visually inspect a headless Edge screenshot of the "Plant a new sprout" seed picker sheet (`bio-seed-picker`) and planting form.
- [x] **1.2:** Update `BioChoice.kt`, `BioPlantingBody.kt`, and `PaintedGardenPlant.kt` on Android so every seed picker, planting form, and legacy `PaintedGardenPlant` caller uses `BioSeedPreviewArtwork` / `MattedGrowthPlantArtwork`.
- [x] **1.3:** Run `tools/localization` tests (`18/18 OK`), single-worker Gradle `ktlintFormat`, `ktlintCheck`, `verifyArchitecture`, `:core-domain:test`, `:core-data:test`, `:app:testDebugUnitTest`, `:shared:testAndroidHostTest`, `:app:lintDebug`, `:app:assembleDebug`, `:app:assembleFullAccess`, `apksigner`, `zipalign`, and stop idle Gradle daemon.
- [x] **1.4:** Commit & push on `y-tuong/quangtri`, publish the new GitHub release with both verified APKs via `curl.exe --http1.1`, delete superseded release `android-effect-countdown-timers-ce70634` + tag, and confirm `REMAINING_COUNT=1`.
