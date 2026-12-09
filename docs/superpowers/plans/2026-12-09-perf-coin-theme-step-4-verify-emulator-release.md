# Perf, Daily Coin Cap & Theme Scope — Step 4: Full Verification, Live Emulator Check & GitHub Release

> **For agentic workers:** REQUIRED SUB-SKILL: `using-superpowers`, `writing-plans`, `executing-plans`, `verification-before-completion`. Follow `AGENTS.md` strictly.

**Goal:** Verify all latency fixes, uncapped mature plant sales, and Tree Detail vs Home-pinned theme scoping end-to-end with fresh command outputs, live `Small_Phone` emulator screenshots, clean Git commit/push on `y-tuong/quangtri`, and a single newest GitHub release (`REMAINING_COUNT=1`).

## Checklist

- [x] **4.1 (RAM, Localization & Full Single-Worker Gradle Suite):** Verified `FreeRAM_MB=7231/16065`, `tools/localization` `18/18 OK` (`1.198s`), single-worker Gradle `ktlintFormat`, `ktlintCheck`, `verifyArchitecture`, `:app:lintDebug`, `:core-domain:test`, `:core-data:test`, `:app:testDebugUnitTest`, `:shared:testAndroidHostTest`, `:app:assembleDebug`, `:app:assembleFullAccess` (`BUILD SUCCESSFUL in 2m 35s`, 1400 tasks), both APKs `apksigner v2=true exit=0` & `zipalign exit=0`.
- [x] **4.2 (Live `Small_Phone` Emulator Verification):** Verified live screenshots `p_tree0.png` (`Sen đá ngọc` sage-green), `p_tree3.png` (`Lưỡi hổ xanh` olive-gold), `p_tree4.png` (`Xương rồng hoa` rose-pink), and `p_garden_after.png` (immediate revert to Home-pinned `Cỏ đồng tiền` green palette on `Vườn`), with zero empty flashes and snappy switching.
- [x] **4.3 (Git Commit, Push & Single GitHub Release):** Commit & push on `y-tuong/quangtri`, publish single newest GitHub release with both verified APKs, delete superseded `android-empty-flash-fix-9220676` release & tag, confirm `REMAINING_COUNT=1`.
