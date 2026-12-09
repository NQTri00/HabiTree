# Blur & Soften Silhouette Shadows — Plan

> **For agentic workers:** REQUIRED SUB-SKILL: `using-superpowers`, `executing-plans`, `verification-before-completion`. Follow `AGENTS.md` strictly (web-first, visual inspection, single newest GitHub release).

**Goal:** Make all plant silhouette shadows (Shop Seeds full-grown backdrop, Collection/Encyclopedia undiscovered species, and Species Detail undiscovered hero & unreached stages) noticeably softer, blurred, and less recognizable/visible across both web (`E:\Workspace\mamxanh-redesign`) and Android (`E:\Workspace\thuc-tap-sinh`).

## Checklist

- [x] **1.1:** Update `E:\Workspace\mamxanh-redesign\bio-theme.css`:
  - `.seed-preview .seed-silhouette`: `filter: brightness(0) opacity(.11) blur(3.5px)`
  - `.silhouette-art`: `filter: brightness(0) opacity(.13) blur(4.5px) !important`
  - `.stage .stage-silhouette img`: `filter: brightness(0) opacity(.12) blur(3px)`
  - Run `package-html.py` and render + visually inspect `shop_seeds.png` via headless Edge.
- [x] **1.2:** Update Android silhouette composables in `core-ui/.../BioProductCards.kt` and `catalog/.../SpeciesScreen.kt`:
  - Shop Seeds (`BioSeedPreviewArtwork`): `tint = bp.deep.copy(alpha = AppOpacity.VALUE_12)` + `.blur(AppDimensions.Dp5, BlurredEdgeTreatment.Unbounded)`
  - Undiscovered Encyclopedia (`BioProductCard`): `tint = bp.deep.copy(alpha = AppOpacity.VALUE_14)` + `.blur(AppDimensions.Dp5, BlurredEdgeTreatment.Unbounded)`
  - Species Detail (`SpeciesScreen`):
    - Undiscovered hero: `tint = bp.deep.copy(alpha = AppOpacity.VALUE_14)` + `.blur(AppDimensions.Dp6, BlurredEdgeTreatment.Unbounded)`
    - Unreached stage tiles: `tint = bp.deep.copy(alpha = AppOpacity.VALUE_12)` + `.blur(AppDimensions.Dp4, BlurredEdgeTreatment.Unbounded)`
- [x] **1.3:** Run `tools/localization` tests (`18/18 OK`), single-worker Gradle `ktlintFormat`, `ktlintCheck`, `verifyArchitecture`, `:app:lintDebug`, unit tests (`:core-domain:test`, `:core-data:test`, `:app:testDebugUnitTest`, `:shared:testAndroidHostTest`), `:app:assembleDebug`, `:app:assembleFullAccess`, `apksigner`, and `zipalign`.
- [x] **1.4:** Commit & push on `y-tuong/quangtri`, stop idle Gradle daemon, publish the new GitHub release with both verified APKs via `curl.exe --http1.1`, delete superseded release `android-nav-scroll-slide-a398eb3` + tag, and confirm `REMAINING_COUNT=1`.
