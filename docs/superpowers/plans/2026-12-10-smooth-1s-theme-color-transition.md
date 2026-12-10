# Smooth 1-Second Plant Theme Color Crossfade — Plan

> **For agentic workers:** REQUIRED SUB-SKILL: `using-superpowers`, `writing-plans`, `executing-plans`, `verification-before-completion`. Follow `AGENTS.md` strictly (web-first, zero performance regression, single newest GitHub release).

**Goal:** Gradually crossfade the app's botanical color theme over `1000ms` (`1s`) whenever switching plants (Garden → Tree Detail, Previous/Next tree, Tree Detail → Garden/Home, or changing the pinned Home tree) with zero artificial navigation delay and zero frame-rate/recomposition degradation.

## Architecture & Performance Design
- **Web (`E:\Workspace\mamxanh-redesign\bio-theme.css`):** Pure CSS `transition` (`1s cubic-bezier(.22, 1, .36, 1)`) on `background-color, border-color, color` across the shell and themed surfaces, automatically disabled under `body.reduce-motion` and `prefers-reduced-motion: reduce`.
- **Android (`core-ui/.../BioPalette.kt` & `app/.../BioDesign.kt`):**
  1. Change `LocalBioPalette` from `staticCompositionLocalOf` to `compositionLocalOf` so only scopes reading `bp` update during the 1s crossfade (never invalidating the whole subtree).
  2. Precompute `control` color on `BioPalette` (eliminating per-read `ColorUtils.HSLToColor` allocations) and add a pure `lerpBioPalette(from, to, fraction)` helper (unit-tested!).
  3. Animate theme changes in `BioTheme(speciesId)` using a single `Animatable(1f)` (`tween(1000, easing = FastOutSlowInEasing)`), snapping immediately in `LocalInspectionMode` and keeping `MaterialTheme.colorScheme` + `BioTouchIndication` keyed to `target` (never thrashing per frame).

## Checklist

- [x] **1.1 (Web — `E:\Workspace\mamxanh-redesign\bio-theme.css`):** Add `1s cubic-bezier(.22, 1, .36, 1)` `background-color, border-color, color` transitions on `.phone`, `#topbar`, `#nav`, `#nav button`, `.hero`, `.card`, `.btn`, `.tag`, `.chip`, `.progress`, `.progress>span`, `.plot`, `.product`, `.link-card`, `.metric`, `.icon-tile`; run `package-html.py`.
- [x] **1.2 (Android — `BioPalette.kt` & `BioDesign.kt`):**
  - Switch `LocalBioPalette` to `compositionLocalOf`, precompute `control`, and add `lerpBioPalette(start, stop, fraction)`.
  - Drive the `1000ms` crossfade in `BioTheme(speciesId)` with a single `Animatable(1f)` (`FastOutSlowInEasing`), snapping in `LocalInspectionMode` and keeping `MaterialTheme` / `BioTouchIndication` keyed on `target`.
  - Add unit test `BioPaletteLerpTest.kt` verifying `t=0f`, `t=0.5f`, `t=1f` interpolation.
- [ ] **1.3 (Verification & Release):** Run `tools/localization` (`18/18 OK`), single-worker Gradle `ktlintFormat`, `ktlintCheck`, `verifyArchitecture`, `:core-domain:test`, `:core-data:test`, `:app:testDebugUnitTest`, `:shared:testAndroidHostTest`, `:app:lintDebug`, `:app:assembleDebug`, `:app:assembleFullAccess`, `apksigner`, `zipalign`, stop idle Gradle daemon, commit & push on `y-tuong/quangtri`, publish single newest GitHub release (`REMAINING_COUNT=1`).
