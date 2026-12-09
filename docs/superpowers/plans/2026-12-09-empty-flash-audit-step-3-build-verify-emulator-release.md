# Exhaustive Empty-State / Loading-Flash Audit — Step 3: Build, Full Verification, Live Emulator Audit & GitHub Release

> **For agentic workers:** REQUIRED SUB-SKILL: `using-superpowers`, `writing-plans`, `executing-plans`, `verification-before-completion`. Follow `AGENTS.md` strictly.

**Goal:** Verify all 11 empty-state / loading-flash fixes end-to-end with fresh command outputs, zero regressions, live emulator verification of Garden → Tree Detail → Next Tree (`>`) × 3 and all primary/secondary screens, clean git commit & push on `y-tuong/quangtri`, and a single newest GitHub release (`REMAINING_COUNT=1`).

## Checklist

- [x] **3.1 (Memory & Localization Check):** Check host free RAM and run `tools/localization` unit suite (`18/18 OK`). (Verified: `FreeRAM_MB=7034/16065`, `18/18 OK` in 1.211s.)
- [x] **3.2 (Single-Worker Gradle Build, Lint, Architecture & Unit Tests):** Run `ktlintFormat`, `ktlintCheck`, `verifyArchitecture`, `:app:lintDebug`, `:core-domain:test`, `:core-data:test`, `:app:testDebugUnitTest`, `:shared:testAndroidHostTest`, `:app:assembleDebug`, `:app:assembleFullAccess`, and verify both APKs with `apksigner verify` + `zipalign -c -P 16 4` + SHA-256 digests. (Verified: `BUILD SUCCESSFUL in 2m 33s`, 1400 tasks, both APKs `apksigner exit=0` v2=true & `zipalign exit=0`.)
- [x] **3.3 (Live `Small_Phone` Emulator Runtime Verification):** Boot `Small_Phone` (with redirected stdout/stderr), install `app-fullAccess.apk`, verify:
  - Cold launch on `Hôm nay` renders active tree & coins without empty flash.
  - Switch `Hôm nay` → `Vườn` → tap first tree → tap Next Tree (`>`) × 4 (`Sen đá ngọc` → `Trầu bà lá xẻ` → `Cây bàng búp` → `Lưỡi hổ xanh` → `Xương rồng hoa`), capturing screenshots 250ms after each tap to prove ZERO `"Cây đã rời vườn"` flash, instant tree data, and `ANR_OR_CRASH_COUNT=0`.
  - Switch across `Việc`, `Tiệm`, `Nhật ký` to prove warm pre-loaded data with zero false empty states.
  - Install & cold-launch `app-debug.apk` (`Status: ok`), then cleanly stop the emulator. (Verified via live screenshots `f_tree0.png`..`f_tree4.png`, `s_shop.png`, `s_stats.png`, `s_tasks.png`, and `ANR_OR_CRASH_COUNT=0`.)
- [x] **3.4 (Git Commit, Push & Single GitHub Release):** Commit all Step 1–3 plan files and all 11 fixes on `y-tuong/quangtri`, push to `origin`, publish new GitHub release with both verified APKs via `curl.exe --http1.1`, delete superseded `android-deep-fix-210612e` release & tag, and confirm `REMAINING_COUNT=1`.
