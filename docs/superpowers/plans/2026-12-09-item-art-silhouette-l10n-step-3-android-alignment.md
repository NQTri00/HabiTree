# Real Item Art, Silhouette Anchors & Web L10n — Step 3: Align Android (`thuc-tap-sinh`)

> **For agentic workers:** REQUIRED SUB-SKILL: `using-superpowers`, `executing-plans`, `verification-before-completion`. Follow `AGENTS.md` strictly.

**Goal:** Align the Android codebase (`E:\Workspace\thuc-tap-sinh`) with the updated web prototype (`E:\Workspace\mamxanh-redesign`) for all 3 requirements:
1. **Real Illustrated PNGs (NOT Canvas/SVG) + Generous Card Sizing:**
   - Replace Canvas drawing in `BioShopItemArtwork.kt` with cached `ImageBitmap` loading from `assets/shop_items/$id.png` (`LruCache<String, ImageBitmap>` + sync decode in `LocalInspectionMode` + `Dispatchers.IO` off-main decode at runtime).
   - Size `BioShopItemArtwork` generously to fill Shop Care, Inventory Tools, Accessories (`Modifier.fillMaxSize().padding(AppDimensions.Dp6)`), Accessory Dialog (`AppDimensions.Dp108`), and Purchase Body (`AppDimensions.Dp84` inside `AppDimensions.Dp90` tile).
2. **Silhouette Shadow Relocation:**
   - **Remove** `TreeHeroPlantShadow(...)` behind growing trees in `TreeHero.kt` (Home & Tree Detail).
   - **Shop Seeds (`BioProductCards.kt` & `BioPurchaseBody.kt`):** Render layered **Stage 1 sapling** in front of the **full-grown dark silhouette** (`BioPlant(..., stage = 0, tint = bp.deep.copy(alpha = AppOpacity.VALUE_20))`).
   - **Collection / Encyclopedia (`BioProductCards.kt`) & Species Detail (`SpeciesScreen.kt`):**
     - Undiscovered species cards & Species Detail hero display the **full-grown dark silhouette** (`tint = bp.deep.copy(alpha = AppOpacity.VALUE_25)`) instead of bare `Bi("leaf")`.
     - Unreached growth stages in `SpeciesScreen.kt` display that **exact stage's dark silhouette** (`stage = index + 1, stages = state.stages, tint = bp.deep.copy(alpha = AppOpacity.VALUE_25)`) with a subtle lock badge overlay instead of bare `Bi("lock")`.
3. **Design-Token & Lint Cleanliness:** Zero inline `Color(0x...)` or `.dp`/`.sp` literals outside `/design/`; reuse `AppDimensions`, `AppOpacity`, and `AppColors` tokens.

## Checklist

- [x] **3.1:** Rewrite `core-ui/.../design/BioShopItemArtwork.kt` to load and cache real matted 384×384 PNGs from `assets/shop_items/$id.png` via `LruCache<String, ImageBitmap>` + `Image(contentScale = ContentScale.Fit)`.
- [x] **3.2:** Update `core-ui/.../design/BioProductCards.kt`:
  - Care & Accessory cards fill the tile generously (`Modifier.fillMaxSize().padding(AppDimensions.Dp6)`).
  - Shop Seeds (`seed && !encyclopedia && !inventory`) render Stage 1 sapling over full-grown dark silhouette (`BioSeedPreviewArtwork`).
  - Undiscovered Encyclopedia (`seed && encyclopedia && !known`) renders full-grown dark silhouette instead of `Bi("leaf")`.
- [x] **3.3:** Remove `TreeHeroPlantShadow(...)` call from `tree/.../detail/component/TreeHero.kt` so growing trees on Home & Tree Detail have no dark full-grown shadow behind them.
- [x] **3.4:** Update `catalog/.../species/SpeciesScreen.kt` so `!state.discovered` hero shows the full-grown dark silhouette AND each unreached stage `index >= state.highest` shows that exact stage's dark silhouette behind a subtle lock badge.
- [x] **3.5:** Update `tree/.../accessory/BioAccessoryDialog.kt` (`AppDimensions.Dp108`) and `shop/.../shop/BioPurchaseBody.kt` (generous care PNG tile + `BioSeedPreviewArtwork` for seeds).
