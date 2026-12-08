# Track 1: Complete Android Architecture Migration Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Eliminate every remaining actionable `.agent/` architecture and coding-convention violation across Android feature and core modules (no UI visual parity checks in Track 1), harden `verifyArchitecture`, pass full Gradle + Android 15 emulator verification (47 app + 130 SQLite tests), and publish the verified Track 1 GitHub APK release.

**Architecture:** Colocate all 10 standalone `*Preview*.kt` / `*Previews.kt` files in feature modules (`home`, `tasks`, `garden`, `tree`, `stats`) and `core-ui` into their owning Composable files per `.agent/android/coding-conventions.md` §5, while preserving the `app/.../bio/previews/*` parity gallery harness intact for Track 3. Extend `verifyArchitecture` in root `build.gradle.kts` to enforce same-file previews, split MVI contracts, and internal `NavKey`s.

**Tech Stack:** Kotlin, Jetpack Compose, Koin, Navigation 3, Gradle KTS, Android 15 AVD / `adb` instrumentation, GitHub CLI (`gh`).

**Spec:** `docs/superpowers/specs/2026-12-09-three-track-migration-plants-parity-design.md`

## Global Constraints

- Obey all 10 guides under `.agent/` and all 65 non-skill `.md` documents in the repository.
- Keep all build caches, temporary files, and verification outputs on `E:` or permitted `D:` paths (never `C:`).
- Defer Gradle builds and emulator runs until all Track 1 source edits are integrated, then run verification sequentially while monitoring RAM and `E:` disk latency.
- Do not run UI visual parity checks in Track 1 (deferred to Track 3).
- Keep `M05` (remote repo/Maven credentials) and `M06` (production endpoint/TLS pins) explicitly documented as externally blocked.

## Review Focus

- Colocated `@Preview` functions must remain `private` and compile cleanly without creating duplicate symbol names or breaking `ktlintCheck`.
- Actual UI implementation line count (excluding package, imports, and `@Preview` functions/sample data) in every modified file must remain ≤ 300 lines per `.agent/android/coding-conventions.md` §1.
- `app/.../bio/previews/*` parity harness files must remain untouched so Track 3's 432+ visual parity manifests remain valid.
- Existing `MattedGrowthPlantArtwork.kt` working-tree `LocalInspectionMode` fix must remain clean and pass ktlint/compile.
- Both regular Debug APK and Full Access APK must be assembled, verified, and attached to the Track 1 GitHub release (never committed to Git).

---

### Task 1: Colocate Feature & Core-UI Standalone Preview Files

**Files:**
- Modify & Delete:
  - `home/src/main/java/com/mamxanh/app/feature/home/presentation/ui/home/HomeComponentPreviews.kt` → colocate into `HomeScreen.kt` / `HomeTaskAndLinks.kt` / `BioHomeScreen.kt`
  - `home/src/main/java/com/mamxanh/app/feature/home/presentation/ui/home/HomeDocumentPreview.kt` → colocate into `HomeScreen.kt`
  - `tasks/src/main/java/com/mamxanh/app/feature/tasks/presentation/ui/engagement/EngagementDocumentPreviews.kt` → colocate into owning `Engagement*.kt` files
  - `tasks/src/main/java/com/mamxanh/app/feature/tasks/presentation/ui/engagement/EngagementPreviews.kt` → colocate into owning `Engagement*.kt` files
  - `tasks/src/main/java/com/mamxanh/app/feature/tasks/presentation/ui/list/TasksDocumentPreviews.kt` → colocate into `TasksScreen.kt` / `TaskListComponents.kt`
  - `garden/src/main/java/com/mamxanh/app/feature/garden/presentation/ui/livinggarden/LivingGardenPreviews.kt` → colocate into `LivingGardenScreens.kt` / `LivingGardenCollectionScreens.kt`
  - `tree/src/main/java/com/mamxanh/app/feature/tree/presentation/ui/detail/component/TreeDetailDocumentPreviews.kt` → colocate into `TreeHero.kt` / `TreeDetailSections.kt` / `TreeDetailTabs.kt`
  - `stats/src/main/java/com/mamxanh/app/feature/stats/presentation/ui/stats/StatsEmptyPreview.kt` → colocate into `StatsScreen.kt`
  - `core-ui/src/main/java/com/mamxanh/app/core/components/components/DesignAssetPreviews.kt` → colocate into `GardenArtwork.kt` / `GardenSceneArtwork.kt`
  - `core-ui/src/main/java/com/mamxanh/app/core/components/components/PaintedGardenPlantPreviews.kt` → colocate into `PaintedGardenPlant.kt`

- [x] **Step 1:** Read each of the 10 standalone preview files and move each `@Preview` function + its preview-only helper to the bottom of its owning Composable file (per `.agent/android/coding-conventions.md` §5 & §8).
- [x] **Step 2:** Delete the 10 now-empty standalone `*Preview*.kt` / `*Previews.kt` files.

### Task 2: Harden `verifyArchitecture` Gate in `build.gradle.kts`

**Files:**
- Modify: `build.gradle.kts` (`verifyArchitecture` task)

- [x] **Step 1:** Add checks inside `verifyArchitecture` enforcing:
  - No standalone `*Preview.kt` or `*Previews.kt` files inside feature `src/main` or `core-ui/src/main`.
  - No combined MVI contract files (no single file declaring more than one of `UiState`, `UiAction`, `UiEvent`) in feature `src/main`.
  - No public `NavKey` declarations in feature `src/main` (all must be `internal`).

### Task 3: Full Non-UI Gradle Verification + Android 15 Emulator Suite

- [x] **Step 1:** Run localization test suite: `python -m unittest discover -s tools/localization -p 'test_*.py'` *(PASSED: 18/18 OK in 0.93s with `PYTHONPATH=E:\Workspace\temp\habitree-localization-deps`, after converting colocated preview literals to semantic tokens and `AppText` keys)*.
- [x] **Step 2:** Check available RAM and `E:` disk status before heavy Gradle work (`FreeRAM_GB=5.69 / 15.69`, `5.97 GB` after Gradle daemon stop).
- [x] **Step 3:** Run single-worker consolidated Gradle verification:
  `./gradlew --max-workers=1 ktlintFormat ktlintCheck verifyArchitecture :app:lintDebug :core-domain:test :core-data:test :app:testDebugUnitTest :shared:testAndroidHostTest :app:assembleDebug :app:assembleFullAccess :app:assembleVerification :app:assembleVerificationAndroidTest :core-storage:assembleDebugAndroidTest` *(PASSED: `BUILD SUCCESSFUL` in 4m 19s, 1,497 actionable tasks)*.
- [x] **Step 4:** Boot Android emulator (sequentially after Gradle finishes), install & run all 47 app instrumentation tests (`:app` verification runner) and all 130 SQLite tests (`:core-storage` runner), and verify cold launches of both Debug and Full Access APKs *(PASSED: 130/130 SQLite OK, 47/47 app cases OK after fixing `BioRouteDisplay.kt` `derivedStateOf` back-stack bug and `AppModule.kt` Koin use-case bindings for `CloudStorageViewModel`; `com.mamxanh.app` launched `Status: ok` in 3.5s, `com.mamxanh.app.fullaccess` launched `Status: ok` in 2.9s)*.

### Task 4: Update Migration Docs, Commit, Push & Publish Track 1 GitHub Release

**Files:**
- Modify: `docs/android-architecture-migration.md`, `docs/android-migration-plan.md`

- [x] **Step 1:** Record Track 1 verification evidence, APK SHA-256 digests, emulator pass counts, and remaining external blockers (`M05`, `M06`) / Track 3 parity scope (`Job 4` / `V02`).
- [x] **Step 2:** Commit and push clean Track 1 checkpoint on `y-tuong/quangtri` (no APK binaries in Git).
- [x] **Step 3:** Publish Track 1 GitHub release with both verified Debug and Full Access APKs and verify uploaded asset digests *(PUBLISHED: [android-track1-migration-bbe1e81](https://github.com/NQTri00/HabiTree/releases/tag/android-track1-migration-bbe1e81), both `HabiTree-debug-bbe1e81.apk` and `HabiTree-fullAccess-bbe1e81.apk` uploaded)*.
