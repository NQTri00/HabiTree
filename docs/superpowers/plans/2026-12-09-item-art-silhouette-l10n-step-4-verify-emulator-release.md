# Real Item Art, Silhouette Anchors & Web L10n — Step 4: Full Verification, Live Emulator Visual Checks & Single Newest Release

> **For agentic workers:** REQUIRED SUB-SKILL: `using-superpowers`, `verification-before-completion`. Follow `AGENTS.md` strictly (check RAM before heavy work, sequential builds, live emulator visual verification, delete superseded GitHub release so `REMAINING_COUNT=1`).

**Goal:** Verify all localization/design-token tests, Gradle checks/tests/APKs, inspect live emulator screenshots of Shop Seeds, Care, Accessories, Home/Tree Hero, and Collection/Species, then commit, push, and publish the single newest GitHub release (`REMAINING_COUNT=1`).

## Checklist

- [x] **4.1:** Check available RAM & run `tools/localization` tests (`18/18 OK`).
- [x] **4.2:** Run single-worker Gradle `ktlintFormat`, `ktlintCheck`, `verifyArchitecture`, `:app:lintDebug`, unit tests (`:core-domain:test`, `:core-data:test`, `:app:testDebugUnitTest`, `:shared:testAndroidHostTest`), `:app:assembleDebug`, `:app:assembleFullAccess`, and `apksigner` + `zipalign`.
- [x] **4.3:** Boot `Small_Phone` emulator, install `app-fullAccess.apk`, capture and visually inspect live screenshots of Home (no dark shadow), Shop Seeds (sapling over full-grown silhouette), Shop Care (all 7 real watercolor PNGs filling boxes generously), Shop Accessories (all 3 real watercolor PNGs), and Encyclopedia/Species (silhouette anchors), then cleanly stop the emulator (`EMULATOR_STOPPED=True`).
- [ ] **4.4:** Commit & push all changes + Step 1–4 plan files on `y-tuong/quangtri`, publish the new GitHub release with both verified APKs via `curl.exe --http1.1`, delete the superseded release `android-shop-decor-art-8c8b801` + tag, and confirm `REMAINING_COUNT=1`.
