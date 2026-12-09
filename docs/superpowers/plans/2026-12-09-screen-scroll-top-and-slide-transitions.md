# Screen Scroll-to-Top & Directional Left/Right Slide Transitions — Plan

> **For agentic workers:** REQUIRED SUB-SKILL: `using-superpowers`, `executing-plans`, `verification-before-completion`. Follow `AGENTS.md` strictly (web-first, verification before completion, single newest GitHub release).

**Goal:** Ensure every screen change starts from the top (`scroll = 0`) and uses directional horizontal slide transitions (left/right based on primary tab index or forward push vs. back pop) on both the web prototype (`E:\Workspace\mamxanh-redesign`) and Android (`E:\Workspace\thuc-tap-sinh`).

## Checklist

- [x] **1.1:** Update `E:\Workspace\mamxanh-redesign\bio-theme.css` and `E:\Workspace\mamxanh-redesign\bio.js`:
  - Add `@keyframes bioSlideFromRight` and `@keyframes bioSlideFromLeft` (respecting `prefers-reduced-motion` and `.reduce-motion`).
  - Compute directional slide (`right` for higher tab index or forward push; `left` for lower tab index or back/`popstate`) in `bioNavigate()` and `popstate`.
  - Always reset `$('#content').scrollTop = 0` on every screen change (including `popstate` back navigation).
  - Run `package-html.py` and verify standalone HTML builds cleanly.
- [x] **1.2:** Update `E:\Workspace\thuc-tap-sinh\app\src\main\java\com\mamxanh\app\presentation\bio\BioRouteDisplay.kt`:
  - Compute directional slide (`+1` right-to-left for moving right across bottom tabs `home(0) -> tasks(1) -> garden(2) -> shop(3) -> stats(4)` or pushing deeper; `-1` left-to-right for moving left across bottom tabs or popping back).
  - Apply `slideInHorizontally + fadeIn` togetherWith `slideOutHorizontally + fadeOut` in `transitionSpec`, `popTransitionSpec`, and `predictivePopTransitionSpec` (respecting `reducedMotion`).
  - Reset each screen's `ScrollState` to `0` (`scrollState.scrollTo(0)`) via `LaunchedEffect(isCurrent, navEpoch)` whenever a screen becomes active so every screen begins from the top.
- [x] **1.3:** Run `tools/localization` tests (`18/18 OK`), single-worker Gradle `ktlintFormat`, `ktlintCheck`, `verifyArchitecture`, `:app:lintDebug`, unit tests (`:core-domain:test`, `:core-data:test`, `:app:testDebugUnitTest`, `:shared:testAndroidHostTest`), `:app:assembleDebug`, `:app:assembleFullAccess`, `apksigner`, and `zipalign`.
- [ ] **1.4:** Commit & push on `y-tuong/quangtri`, publish the new GitHub release with both verified APKs via `curl.exe --http1.1`, delete the superseded release `android-home-hero-size-fc20e6e` + tag, and confirm `REMAINING_COUNT=1`.
