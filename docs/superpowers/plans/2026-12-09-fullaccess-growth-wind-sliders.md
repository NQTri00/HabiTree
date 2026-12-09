# Full Access Growth Progression & Wind Review Sliders Plan

> **For agentic workers:** REQUIRED SUB-SKILL: `using-superpowers`, `brainstorming`, `writing-plans`, `executing-plans`, `plant-growth-layers`, `ui-ux-pro-max`, `ui-styling`, `compose-preview`, `verification-before-completion`. Follow **web-first (`E:\Workspace\mamxanh-redesign`), Android `fullAccess`-only later (`E:\Workspace\thuc-tap-sinh`)**, updating every `- [ ]` checkbox immediately after verifying each step.

**Goal:** Add golden-standard interactive **Growth Progression** (`1..N` slider + Play/Pause) and **Wind Strength** (`0.0x..2.5x` slider + Reset) review controls to `mamxanh-redesign` first, then mirror them in Android **strictly gated to the `fullAccess` build (`BuildConfig.FULL_ACCESS_REVIEW_CONTROLS`)** so `debug`/`verification`/`release` remain untouched.

**Architecture:**
- **Web-first (`E:\Workspace\mamxanh-redesign`):** Add a compact `.bio-review-panel` inside `.bio-hero` (`bio.js`, `bio-theme.css`) wired directly to `plant-motion.js` (`window.BIO_WIND_SCALE`, stage live swap + `bioMountPlantCanvases()` re-mount) so scrubbing Growth or Wind updates the live canvas smoothly at 60 fps.
- **Android `fullAccess`-only (`E:\Workspace\thuc-tap-sinh`):** Add `buildConfigField("boolean", "FULL_ACCESS_REVIEW_CONTROLS", ...)` (`false` in `defaultConfig`, `true` ONLY in `fullAccess`). Add `windScale: Float = 1.0f` to `MattedGrowthPlantArtwork` and `plantGrowthMotion`, and a `FullAccessPlantReviewPanel` composable in `app` rendered inside `TreeHero` ONLY when `BuildConfig.FULL_ACCESS_REVIEW_CONTROLS == true` (plus a dedicated `@Preview` to visually verify it side-by-side against web!).

## Global Constraints
- Follow `AGENTS.md` at every step; read `AGENTS.md` at the start of every turn.
- Web-first: update `E:\Workspace\mamxanh-redesign`, run `package-html.py`, and visually inspect Playwright PNGs BEFORE editing Android.
- Android `debug`, `verification`, and `release` builds MUST NOT show the review sliders (`FULL_ACCESS_REVIEW_CONTROLS = false`); ONLY `fullAccess` shows them.
- Zero inline `.dp`/`.sp`/`Color(...)` literals or inline Vietnamese strings in Android screen code (use `AppDimensions`/`AppTypography`/existing `AppText` or localized `strings.xml` keys via `tools/localization` tests).
- Delete superseded GitHub release (`android-track3-parity-f97775c`) and tag once the new verified release is uploaded.

---

### Task 1: Web-First Growth & Wind Review Panel (`E:\Workspace\mamxanh-redesign`)

**Files:**
- Modify: `E:\Workspace\mamxanh-redesign\plant-motion.js` (support live `window.BIO_WIND_SCALE` multiplier `0.0..2.5` + `bioUpdatePlantStage(cv, stage)` without page reload)
- Modify: `E:\Workspace\mamxanh-redesign\bio.js` (render `.bio-review-panel` in `bioHero()` with Growth slider `1..N`, Play/Pause button, Wind slider `0.0x..2.5x`, Reset button)
- Modify: `E:\Workspace\mamxanh-redesign\bio-theme.css` (style `.bio-review-panel` cleanly using existing Bio design tokens)
- Output: `E:\Workspace\mamxanh-redesign\mamxanh-redesign.html`, `E:\Workspace\mamxanh-redesign\evidence\track3-web\home.png`, `tree.png`

- [x] **Step 1:** Update `plant-motion.js` to read live `window.BIO_WIND_SCALE` (`0.0..2.5`, default `1.3`) on every animation frame and expose `window.bioSetCanvasStage(canvas, species, stage, maxStage, srcUrl)` for smooth live stage scrubbing.
- [x] **Step 2:** Update `bio.js` and `bio-theme.css` to render the compact golden-standard Growth & Wind review panel inside `.bio-hero` (Home & Tree Detail), with `1..N` Growth slider, Play/Pause auto-growth toggle, `0.0x..2.5x` Wind slider, and Reset button.
- [x] **Step 3:** Run `python package-html.py` and `node capture-track3-web.cjs`, and visually inspect fresh `home.png` and `tree.png` via `read_file`. *(16,178,930 bytes, 76 images; 10/10 Playwright captures OK with 0 errors/overflow; visually verified frosted Growth & Wind panel on Home & Tree Detail.)*

---

### Task 2: Android `fullAccess`-Only Growth & Wind Review Panel (`E:\Workspace\thuc-tap-sinh`)

**Files:**
- Modify: `app/build.gradle.kts` (`FULL_ACCESS_REVIEW_CONTROLS = false` in `defaultConfig`, `true` in `fullAccess`)
- Modify: `core-ui/src/main/java/com/mamxanh/app/core/components/design/MattedGrowthPlantArtwork.kt` (add `windScale: Float = 1.0f` parameter and multiply wind amplitude by `windScale`)
- Modify: `core-ui/src/main/java/com/mamxanh/app/core/components/design/BioContent.kt` (pass `windScale: Float = 1.0f` through `BioPlant`)
- Modify: `tree/src/main/java/com/mamxanh/app/feature/tree/presentation/ui/detail/component/TreeHero.kt` (accept optional `windScale: Float = 1.0f`, `stageOverride: Int? = null`, and `reviewFooter: (@Composable () -> Unit)? = null` slot)
- Create: `app/src/main/java/com/mamxanh/app/presentation/bio/FullAccessPlantReviewPanel.kt` (compact golden-standard Growth `1..N` slider + Play/Pause + Wind `0.0x..2.5x` slider + Reset, using `AppDimensions`/`AppTypography`/Bio tokens + colocated `@Preview`)
- Modify: `app/src/main/java/com/mamxanh/app/presentation/bio/BioHeroRouteContent.kt` (wire `FullAccessPlantReviewPanel` strictly when `BuildConfig.FULL_ACCESS_REVIEW_CONTROLS` is `true`)

- [x] **Step 1:** Add `FULL_ACCESS_REVIEW_CONTROLS` `BuildConfig` field in `app/build.gradle.kts` (`false` default, `true` in `fullAccess`).
- [x] **Step 2:** Add `windScale: Float = 1.0f` support to `MattedGrowthPlantArtwork.kt`, `BioContent.kt`, and `TreeHero.kt` (plus `stageOverride: Int? = null` and `reviewFooter` slot on `TreeHero`).
- [x] **Step 3:** Create `FullAccessPlantReviewPanel.kt` (with colocated `@Preview`) and wire it into `BioHeroRouteContent.kt` strictly behind `BuildConfig.FULL_ACCESS_REVIEW_CONTROLS`. *(Implemented cleanly as `FullAccessPlantReviewPanel` + `TreeHeroFullAccessReviewPreview` in `TreeHero.kt`, gated via `LocalPlantReviewEnabled provides (BuildConfig.FULL_ACCESS_REVIEW_CONTROLS && !inspection)` at root `BioApplication.kt`.)*

---

### Task 3: Visual Verification, Full Gate & GitHub APK Release

- [x] **Step 1:** Render fresh Android Compose preview of `FullAccessPlantReviewPanelPreview` and `BioHomePreview` (verifying `debug` `BioHomePreview` has NO review sliders while `FullAccessPlantReviewPanelPreview` matches `mamxanh-redesign`'s review panel side-by-side) via `android.exe preview render`, and visually inspect both PNGs with `read_file`. *(Visually verified `BioHeroFullAccessReviewPreview_0.png` and `BioHomePreview_0.png`.)*
- [x] **Step 2:** Run `tools/localization` 18/18 tests and consolidated single-worker Gradle verification (`ktlintFormat`, `ktlintCheck`, `verifyArchitecture`, `:app:lintDebug`, unit/shared tests, `:app:assembleDebug`, `:app:assembleFullAccess`). *(18/18 OK in 1.21s; Gradle BUILD SUCCESSFUL in 3m 6s, 1,400 tasks.)*
- [x] **Step 3:** Boot emulator (`Small_Phone -memory 2048`), cold-launch both Debug and Full Access APKs (`Status: ok`), and stop emulator cleanly. *(Debug Status ok, Full Access Status ok; emulator stopped.)*
- [x] **Step 4:** Commit, push on `y-tuong/quangtri`, publish the new GitHub APK release with both verified APKs, and delete the superseded `android-track3-parity-f97775c` release + tag so only the newest release remains.
