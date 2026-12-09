# Home Plant Hero Size Increase — Plan

> **For agentic workers:** REQUIRED SUB-SKILL: `using-superpowers`, `executing-plans`, `verification-before-completion`. Follow `AGENTS.md` strictly (web-first, visual inspection of both web & Android screenshots, single newest GitHub release).

**Goal:** Make the plant on the Home screen noticeably larger and more prominent as the hero centerpiece in both the web prototype (`E:\Workspace\mamxanh-redesign`) and Android (`E:\Workspace\thuc-tap-sinh`).

## Checklist

- [x] **1.1:** Update `E:\Workspace\mamxanh-redesign\bio-theme.css` so Home hero specimen height increases from `170px` → `272px` (and short viewport `500px..700px` from `140px` → `210px`), run `package-html.py`, and visually inspect the fresh web Home screenshot.
- [x] **1.2:** Update `E:\Workspace\thuc-tap-sinh\core-ui\src\main\java\com\mamxanh\app\core\components\design\AppDimensions.kt`:
  - `HomeHeroArtworkHeight`: `224.dp` → `276.dp`
  - `HomeShortHeroArtworkHeight`: `140.dp` → `210.dp`
- [x] **1.3:** Run `tools/localization` tests (`18/18 OK`), single-worker Gradle `ktlintFormat`, `ktlintCheck`, `verifyArchitecture`, `:app:lintDebug`, unit tests, `:app:assembleDebug`, `:app:assembleFullAccess`, `apksigner`, and `zipalign`.
- [x] **1.4:** Install `app-fullAccess.apk` on `Small_Phone`, capture and visually inspect the live Android Home screenshot (confirming the plant is noticeably larger and fits cleanly), and stop the emulator (`EMULATOR_STOPPED=True`).
- [x] **1.5:** Commit & push on `y-tuong/quangtri`, publish the new GitHub release with both verified APKs via `curl.exe --http1.1`, delete the superseded release `android-real-item-art-af5eeec` + tag, and confirm `REMAINING_COUNT=1`.
