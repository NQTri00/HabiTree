# Web & Android Parity Fixes — Step 3: Full Verification & Single Newest Release

> **For agentic workers:** REQUIRED SUB-SKILL: `using-superpowers`, `verification-before-completion`. Follow `AGENTS.md` strictly.

**Goal:** Run all localization tests, single-worker Gradle checks/unit tests (including `FullAccessTestSpeciesTest`), build & sign both APKs, commit & push, and publish the single newest GitHub release (`REMAINING_COUNT=1`).

## Checklist

- [x] **3.1:** Run `tools/localization` tests (`18/18 OK`) and single-worker Gradle `ktlintFormat`, `ktlintCheck`, `verifyArchitecture`, `:app:lintDebug`, `:core-domain:test`, `:core-data:test`, `:app:testDebugUnitTest`, `:shared:testAndroidHostTest`, `:app:assembleDebug`, `:app:assembleFullAccess`, `apksigner`, and `zipalign`.
- [ ] **3.2:** Commit & push all changes + Step 1–3 plan files on `y-tuong/quangtri`, stop idle Gradle daemon, publish the new GitHub release with both verified APKs via `curl.exe --http1.1`, delete superseded release `android-shop-basic-can-b3630d0` + tag, and confirm `REMAINING_COUNT=1`.
