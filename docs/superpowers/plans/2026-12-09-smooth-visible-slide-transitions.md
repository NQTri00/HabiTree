# Smooth, Clearly Visible Directional Slide Transitions (Fix Garden/Shop Pop-Up) — Plan

> **For agentic workers:** REQUIRED SUB-SKILL: `using-superpowers`, `systematic-debugging`, `executing-plans`, `verification-before-completion`. Follow `AGENTS.md` strictly.

**Root Cause:** `ROUTE_SLIDE_DURATION_MS = 190` with `ENTER_SLIDE_FRACTION = 0.28f` completed ~80% of its travel in the first ~90ms; heavier screens like Garden (12+ plot cards) and Shop (11+ seed cards with blurred silhouettes) spend ~100ms on first-frame composition/draw, leaving almost no visible slide.

**Goal:** Make directional left/right screen slides unmistakably smooth and visible across all screens (including Garden and Shop) on both web (`E:\Workspace\mamxanh-redesign`) and Android (`E:\Workspace\thuc-tap-sinh`).

## Checklist

- [x] **1.1:** Update `E:\Workspace\mamxanh-redesign\bio-theme.css` (`280ms`, `translateX(±72px) -> 0`, `opacity: .35 -> 1`, `cubic-bezier(.22, 1, .36, 1)`) and run `package-html.py`.
- [x] **1.2:** Update `E:\Workspace\thuc-tap-sinh\app\src\main\java\com\mamxanh\app\presentation\bio\BioRouteDisplay.kt`:
  - `ROUTE_SLIDE_DURATION_MS = 300`, `ROUTE_FADE_DURATION_MS = 220`, `ENTER_SLIDE_FRACTION = 0.90f`, `EXIT_SLIDE_FRACTION = 0.35f`, `ENTER_INITIAL_ALPHA = 0.25f`.
  - Use `transitionDirection` in `popTransitionSpec` as well so jumping from a detail screen to a bottom tab slides in the right tab direction.
- [x] **1.3:** Run `tools/localization` tests (`18/18 OK`), single-worker Gradle `ktlintFormat`, `ktlintCheck`, `verifyArchitecture`, `:app:lintDebug`, unit tests (`:core-domain:test`, `:core-data:test`, `:app:testDebugUnitTest`, `:shared:testAndroidHostTest`), `:app:assembleDebug`, `:app:assembleFullAccess`, `apksigner`, and `zipalign`.
- [ ] **1.4:** Commit & push on `y-tuong/quangtri`, stop idle Gradle daemon, publish the new GitHub release with both verified APKs via `curl.exe --http1.1`, delete superseded release `android-blur-silhouettes-d7abb8c` + tag, and confirm `REMAINING_COUNT=1`.
