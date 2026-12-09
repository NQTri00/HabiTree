# Uniform Plant Box Sizing & Card-to-Plant Proportions Plan

> **For agentic workers:** REQUIRED SUB-SKILL: `using-superpowers`, `writing-plans`, `ui-ux-pro-max`, `ui-styling`, `executing-plans`, `compose-preview`, `verification-before-completion`. Follow **web-first (`E:\Workspace\mamxanh-redesign`), Android-later (`E:\Workspace\thuc-tap-sinh`)**, updating every `- [ ]` checkbox immediately after completing each step.

**Goal:** Ensure every plant species shares a single uniform square `384×384` bounding frame and soil baseline (`93%` y-baseline, `86%` mature safe-box fill, zero stray alpha dust), and tune card-to-plant proportions across Hero, Garden Plot, Shop, Encyclopedia, and Species Stage cards web-first, then sync Android and verify visually side-by-side.

**Architecture:** Normalize all 63 matted PNG stages in `E:\Workspace\mamxanh-redesign\assets\plant_growth\`, reduce redundant canvas motion padding (`PAD=20 -> 8`) in `plant-motion.js`, enlarge specimen/card artwork boxes in `bio-theme.css` (`Hero 208 -> 236px`, `Specimen 220 -> 244px`, `Plot/Product 105/112 -> 120px` with `6px` breathing inset, `Species Stage 52 -> 68px`), verify via fresh Playwright screenshots, then mirror exact PNGs and `dp` proportions in Android (`core-ui`, `tree`, `garden`, `app`) and verify via `android preview render`, Gradle, emulator, and final GitHub APK release.

## Global Constraints
- Web-first source of truth: update `E:\Workspace\mamxanh-redesign`, run `package-html.py`, and visually inspect Playwright PNGs BEFORE touching Android.
- All 8 matted species share identical `384×384` canvas, `7%` breathing margin, and `93%` soil baseline; species-level scaling preserves smooth growth from stage 1 to stage N.
- Never commit APK binaries to Git; delete superseded GitHub release when publishing the new APK release.

---

### Task 1: Uniform `384×384` Plant Box Normalization (Web-First)

**Files:**
- Modify: `E:\Workspace\mamxanh-redesign\assets\plant_growth\<species>\stage_1..N.png` (63 PNGs)

- [x] **Step 1:** Measure raw PNG canvas dimensions, visible bounding boxes, stray alpha pixels, and baseline drift across all 8 matted species (`355×354` to `363×362`; stray edge dust in `aloe`/`lavender`; `0–9%` bottom baseline drift).
- [x] **Step 2:** Normalize all 63 PNGs in `E:\Workspace\mamxanh-redesign\assets\plant_growth\` onto uniform `384×384` canvases with stray-dust removal, species-level mature `86%` safe-frame scaling, and uniform `93%` (`~6.8%` bottom margin) soil baseline.

---

### Task 2: Web-First Card-to-Plant Proportions & Visual Verification (`ui-ux-pro-max` + `ui-styling`)

**Files:**
- Modify: `E:\Workspace\mamxanh-redesign\plant-motion.js` (`PAD = 8` instead of `20` to avoid double-padding inside Hero canvas)
- Modify: `E:\Workspace\mamxanh-redesign\bio-theme.css` (Hero `.bio-specimen` `244px` / `.hero-art` `236px`; `.plot>img` `120px` + `6px` padding; `.product>img` `120px` + `6px` padding; `.stage img` `68px` + `4px` padding)
- Output: `E:\Workspace\mamxanh-redesign\mamxanh-redesign.html`, `E:\Workspace\mamxanh-redesign\evidence\track3-web\*.png`

- [x] **Step 1:** Update `E:\Workspace\mamxanh-redesign\plant-motion.js` (`PAD = 8`) and `E:\Workspace\mamxanh-redesign\bio-theme.css` for balanced card-to-plant proportions across Hero, Garden, Shop, Encyclopedia, and Species Stage cards.
- [x] **Step 2:** Run `python package-html.py` in `E:\Workspace\mamxanh-redesign` and verify clean standalone HTML packaging with all 76 embedded images. *(16,173,581 bytes; 76 embedded images.)*
- [x] **Step 3:** Run `node capture-track3-web.cjs` to render fresh `414×896` Playwright screenshots and visually inspect `home.png`, `tree.png`, `garden.png`, `shop.png`, `encyclopedia.png`, and `species-cherry.png` using `read_file`. *(10/10 captured with 0 errors/overflow; verified uniform baselines, balanced hero framing, and legible stage tiles.)*

---

### Task 3: Sync Normalized Assets & Card-to-Plant Proportions to Android

**Files:**
- Modify: `core-ui/src/main/assets/plant_growth/<species>/stage_1..N.png` (sync all 63 normalized `384×384` PNGs)
- Modify: `core-ui/src/main/java/com/mamxanh/app/core/components/design/AppDimensions.kt` (add/verify semantic dimension tokens if needed)
- Modify: `app/src/main/java/com/mamxanh/app/presentation/bio/BioHeroRouteContent.kt` / `tree/.../TreeHero.kt` (Hero specimen `244.dp`, artwork `236.dp`)
- Modify: `garden/src/main/java/com/mamxanh/app/feature/garden/presentation/ui/garden/BioGardenScreen.kt` (Plot artwork `120.dp` + `6.dp` padding)
- Modify: `garden/src/main/java/com/mamxanh/app/feature/garden/presentation/ui/livinggarden/SpeciesScreen.kt` & `EncyclopediaScreen.kt` / `BioProductCard` (`120.dp` + `6.dp` padding, stage tile `68.dp` + `4.dp` padding)

- [x] **Step 1:** Sync all 63 normalized `384×384` PNGs from `E:\Workspace\mamxanh-redesign\assets\plant_growth\` into `core-ui/src/main/assets/plant_growth/`. *(63 PNGs synced.)*
- [x] **Step 2:** Update Android Hero, Garden Plot, Shop/Encyclopedia Product, and Species Stage artwork box heights and inner padding to match `bio-theme.css` using semantic `AppDimensions` tokens (no inline `.dp` literals).

---

### Task 4: Side-by-Side Compose Preview Verification, Full Gate & Final Release

- [x] **Step 1:** Render fresh Android Compose previews (`BioHomePreview`, `BioTreePreview`, `BioGardenPreview`, `BioSpeciesPreview`, `BioEncyclopediaPreview`, `BioShopPreview`) via `android.exe preview render` and visually inspect EVERY PNG side-by-side against `E:\Workspace\mamxanh-redesign\evidence\track3-web\*.png`. *(All 6 rendered and visually verified side-by-side: uniform baselines, balanced hero presence, legible stage tiles.)*
- [x] **Step 2:** Run `tools/localization` 18/18 tests and consolidated single-worker Gradle verification (`ktlintFormat`, `ktlintCheck`, `verifyArchitecture`, `:app:lintDebug`, unit/shared tests, all 5 APK assemblies). *(18/18 OK in 1.19s; Gradle BUILD SUCCESSFUL in 3m 47s, 1,400 tasks.)*
- [x] **Step 3:** Run emulator smoke verification (Debug & Full Access cold launches + SHA-256 digests) and verify zero regressions. *(Debug Status ok, Full Access Status ok; emulator cleanly stopped.)*
- [x] **Step 4:** Commit, push on `y-tuong/quangtri`, publish the updated GitHub APK release with both verified APKs, and delete the superseded `android-track3-parity-4e5cc17` release + tag.
