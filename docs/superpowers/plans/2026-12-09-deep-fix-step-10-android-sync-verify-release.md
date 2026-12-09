# Deep Fix — Step 10: Sync All 63 Verified Stages to Android, Full Build, Emulator Verify & GitHub Release

> **For agentic workers:** REQUIRED SUB-SKILL: `using-superpowers`, `writing-plans`, `executing-plans`, `plant-growth-layers`, `verification-before-completion`. Follow `AGENTS.md` strictly.

**Goal:** Repackage `mamxanh-redesign.html`, sync all 8 all-stage-verified species profiles (`cherry`, `pine`, `mandarin`, `pilea`, `aloe`, `lavender`, `snake`, `cactus`) into Android (`PlantMotionSpec.kt`), run full localization + Gradle checks + APK builds, verify on real Android emulator (including Home "Đổi cây" switching between same-stage species + zero screen-switch flicker + `app-debug.apk` cold launch), commit, push, publish new GitHub release, and delete superseded release (`REMAINING_COUNT=1`).

**Files:**
- Rebuild: `E:\Workspace\mamxanh-redesign\mamxanh-redesign.html`
- Modify: `core-ui/src/main/java/com/mamxanh/app/core/components/design/PlantMotionSpec.kt`

## Checklist

- [x] **10.1:** Repackage `E:\Workspace\mamxanh-redesign\mamxanh-redesign.html` and sync updated `cherry`, `pine`, `mandarin`, `pilea`, `lavender` phase definitions into `PlantMotionSpec.kt`. (`16,182,113 bytes; 76 embedded images`.)
- [x] **10.2:** Run `tools/localization` (`18/18 OK`) + single-worker Gradle verification (`ktlintFormat`, `ktlintCheck`, `verifyArchitecture`, `:app:lintDebug`, `:core-domain:test`, `:core-data:test`, `:app:testDebugUnitTest`, `:shared:testAndroidHostTest`, `:app:assembleDebug`, `:app:assembleFullAccess`) and compute SHA-256 digests. (`BUILD SUCCESSFUL in 3m 7s`; `app-debug.apk` SHA256 `48C3A23BCE187DF257F351D8070037AD98F12266DB6FC6F78EBB10836CBBE08B`, `app-fullAccess.apk` SHA256 `BD5F02BA3C514200B330BEAD8780564EF27257458B25EEB46B12AB4D3AE45A77`.)
- [x] **10.3:** Verify on real Android emulator (`Small_Phone`): (a) Home "Đổi cây" switching between same-stage species (`Đào hồng xuân` s9 → `Quýt nắng` s9 → `Cỏ đồng tiền` s9) updates the rendered plant immediately, (b) switching tabs (`Hôm nay` ↔ `Vườn` ↔ `Việc` ↔ `Nhật ký`) shows warm data immediately with zero `0`-coin / empty-garden flash, (c) `app-debug.apk` cold-launch `Status: ok`, and `EMULATOR_STOPPED=True`. (`SAME_STAGE_ARTWORK_DIFF: cherry_vs_mandarin=36.62, mandarin_vs_pilea=34.03`, `ALL_EMULATOR_CHECKS_PASSED`, `app-debug.apk Status: ok`, `EMULATOR_STOPPED=True`.)
- [x] **10.4:** Commit & push all changes + Step 1–10 plan files on `y-tuong/quangtri`, publish the new GitHub release with both verified APKs via `curl.exe --http1.1`, delete the superseded release & tag (`android-ghostfree-motion-422dd48`), and verify `REMAINING_COUNT=1`. (Commit `210612e` pushed; release `android-deep-fix-210612e` `ID=474798136` with both APKs uploaded; deleted `android-ghostfree-motion-422dd48`; `REMAINING_COUNT=1`.)
