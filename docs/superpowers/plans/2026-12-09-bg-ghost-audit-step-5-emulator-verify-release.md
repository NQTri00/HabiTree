# Background Static Ghost Audit & Fix — Step 5: Real Android Emulator Verification & GitHub Release

> **For agentic workers:** REQUIRED SUB-SKILL: `using-superpowers`, `writing-plans`, `executing-plans`, `plant-growth-layers`, `verification-before-completion`. Follow `AGENTS.md` strictly.

**Goal:** Verify the ghost-free Android APKs (`app-fullAccess.apk` & `app-debug.apk`) on the real Android emulator (`Small_Phone`, `720×1600`, `animator_duration_scale = 1.0`), visually inspect the Cherry (`2.5x` wind + tap-to-poke) and Cactus (`stage 6` + `2.5x` wind + tap-to-poke) multi-frame heatmaps confirming ZERO static background ghosts, ZERO trunk splits, and 0.00% soil sway, then commit, push, publish a fresh GitHub release, and delete the superseded release (`REMAINING_COUNT=1`).

**Files:**
- Output: `E:\Workspace\habitree-architecture-evidence\android-emulator-cherry-25x-ghostfree-heatmap.png`
- Output: `E:\Workspace\habitree-architecture-evidence\android-emulator-cactus-s6-ghostfree-heatmap.png`

## Checklist

- [x] **5.1:** Boot `Small_Phone -memory 2048` sequentially (after checking RAM), install `app-fullAccess.apk`, launch `com.mamxanh.app.fullaccess`, capture 6 live frames for Cherry (`Đào hồng xuân`) and Cactus (`Xương rồng hoa`) at `2.5x` wind + tap-to-poke, install & cold-launch `app-debug.apk` (`Status: ok`), and shut down the emulator cleanly (`EMULATOR_STOPPED=True`). (`app-debug.apk` `Status: ok`, `EMULATOR_STOPPED=True`.)
- [x] **5.2:** Visually inspect `android-emulator-cherry-25x-ghostfree-heatmap.png` and `android-emulator-cactus-s6-ghostfree-heatmap.png` via `read_file` confirming ZERO static background ghosts, ZERO trunk splits, and `soil_moved = 0.00%`. (Cherry: `soil_moved=0.00%`, `above_soil_moved=23.61%`, zero trunk split, zero background ghosts; Cactus: `soil_moved=0.00%`, `above_soil_moved=6.76%`, green body static, all 3 pink flowers moving with zero petal halos.)
- [x] **5.3:** Commit & push all verified changes + Step 1–5 plan files on `y-tuong/quangtri`, publish the new GitHub release with both APKs via `curl.exe --http1.1`, delete the superseded release & tag (`android-all8-motion-2ce0f64`), and verify `REMAINING_COUNT=1`. (Commit `422dd48` pushed; release `android-ghostfree-motion-422dd48` `ID=474717690` with both APKs uploaded; deleted `android-all8-motion-2ce0f64`; `REMAINING_COUNT=1`.)
