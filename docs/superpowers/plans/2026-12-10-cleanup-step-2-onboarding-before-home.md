# Fix Home Screen Flashing Before Onboarding (Step 2) — Plan

> **For agentic workers:** REQUIRED SUB-SKILL: `using-superpowers`, `systematic-debugging`, `writing-plans`, `executing-plans`, `verification-before-completion`.

**Goal:** Eliminate the startup race where `BioNativeHost` initializes `BioController()` on `"home"` and only switches to `"onboard"` after async `refresh()`, causing the Home screen to appear before Onboarding on fresh installs / after clearing data.

## Checklist

- [x] **2.1 (`BioLiveSnapshot.kt`):** Update `loadingNativeWorld(onboarded: Boolean = true)` to accept the initial `onboarded` flag and pass it to `BioWorld(..., liveOnboarded = onboarded)`.
- [x] **2.2 (`BioNativeHost.kt`):** Read `val initiallyOnboarded = remember(storage) { storage.gameStatus().onboarded }` synchronously before constructing `BioController(initialRoute = resolveInitialRoute(initiallyOnboarded))` and `loadingNativeWorld(onboarded = initiallyOnboarded)`, so frame 0 renders `"onboard"` directly when not yet onboarded.
- [x] **2.3 (Unit test):** Add `app/src/test/java/com/mamxanh/app/presentation/bio/BioStartupRouteTest.kt` verifying `resolveInitialRoute(onboarded = false) == "onboard"` and `resolveInitialRoute(onboarded = true) == "home"`.
- [ ] **2.4 (Verification & Release):** Run `tools/localization` (`18/18 OK`), single-worker Gradle `ktlintFormat`, `ktlintCheck`, `verifyArchitecture`, `:core-domain:test`, `:core-data:test`, `:app:testDebugUnitTest`, `:shared:testAndroidHostTest`, `:app:lintDebug`, `:app:assembleDebug`, `:app:assembleFullAccess`, `apksigner`, `zipalign`, stop idle Gradle daemon, commit & push on `y-tuong/quangtri`, publish single newest GitHub release (`REMAINING_COUNT=1`).
