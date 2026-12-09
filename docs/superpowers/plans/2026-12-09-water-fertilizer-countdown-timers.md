# Live Countdown Timers for Water & Fertilizer Effects — Plan

> **For agentic workers:** REQUIRED SUB-SKILL: `using-superpowers`, `executing-plans`, `verification-before-completion`. Follow `AGENTS.md` strictly (web-first, visual verification, single newest GitHub release).

**Goal:** Add live 1-second `HH:MM:SS` countdown timers showing remaining duration until Water and Fertilizer effects wear off on both web (`E:\Workspace\mamxanh-redesign`) and Android (`E:\Workspace\thuc-tap-sinh`).

## Checklist

- [x] **1.1:** Update `E:\Workspace\mamxanh-redesign\app.js` and `bio.js`:
  - Track `wateredUntil` and `fertilizerEndsAt` epoch ms on watered/fertilized trees, add `formatCountdown(ms)` (`HH:MM:SS`), render live `.bio-countdown[data-until]` elements in `bioHero()` and `tree()` Care tab, and tick them every 1s without full DOM re-renders (re-rendering only when an effect expires).
  - Run `package-html.py` and visually inspect a rendered Home/Tree Detail web screenshot showing live countdown timers.
- [x] **1.2:** Expose `wateredUntil`, `fertilizerEndsAt`, and `activeFertilizerLabel` through `TreeDetailRecord`, `HomeTreeCare`, `TreeHeroState`, and `TreeScreenState` on Android.
- [x] **1.3:** Add `rememberEffectCountdownText(untilMillis)` (`HH:MM:SS`, 1s `LaunchedEffect` ticker that stops at 0) and display live countdowns for both Water and Fertilizer in `TreeHero.kt` (Home & Tree Detail) and `BioTreeScreen.kt` (Tree Detail → Care tab).
- [x] **1.4:** Run `tools/localization` tests (`18/18 OK`), single-worker Gradle `ktlintFormat`, `ktlintCheck`, `verifyArchitecture`, `:app:lintDebug`, unit tests, `:app:assembleDebug`, `:app:assembleFullAccess`, `apksigner`, and `zipalign`.
- [ ] **1.5:** Commit & push on `y-tuong/quangtri`, stop idle Gradle daemon, publish the new GitHub release with both verified APKs via `curl.exe --http1.1`, delete superseded release `android-garden-badges-test-species-472ee2e` + tag, and confirm `REMAINING_COUNT=1`.
