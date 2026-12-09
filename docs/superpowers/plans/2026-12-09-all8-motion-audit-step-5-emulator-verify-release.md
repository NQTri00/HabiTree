# All-8 Plant Motion Audit & Fix — Step 5: Real Android Emulator 2.5x Wind + Tap-to-Poke Verification & GitHub Release

> **For agentic workers:** REQUIRED SUB-SKILL: `using-superpowers`, `writing-plans`, `executing-plans`, `plant-growth-layers`, `verification-before-completion`. Follow `AGENTS.md` strictly.

**Goal:** Verify the newly built `app-fullAccess.apk` and `app-debug.apk` on the real Android emulator (`Small_Phone`, `720×1600`, `animator_duration_scale = 1.0`) with real multi-frame pixel-diff motion heatmaps proving:
1. `cherry` (`Đào hồng xuân`) at **2.5x wind + tap-to-poke** has **zero trunk split/detachment** and **0.00% soil sway**.
2. `cactus` (`Xương rồng hoa`) at mature stage 6 has **0.00% soil & green cactus body motion** while its **pink flowers move**.
3. `app-debug.apk` cold-launches cleanly (`Status: ok`) and emulator shuts down cleanly (`EMULATOR_STOPPED=true`).
4. Commit & push all changes (including Step 1–5 plan files) on `y-tuong/quangtri`, publish a fresh GitHub release with both verified APKs via `curl.exe --http1.1`, delete the superseded release (`android-motion-verified-cc1e7fd`) + its tag, and confirm `REMAINING_COUNT=1`.

**Files:**
- Output: `E:\Workspace\habitree-architecture-evidence\android-emulator-cherry-25x-heatmap.png`
- Output: `E:\Workspace\habitree-architecture-evidence\android-emulator-cactus-s6-heatmap.png`

## Checklist

- [x] **5.1:** Boot `Small_Phone -memory 2048` sequentially (after verifying free RAM and no stray emulators), wait for `sys.boot_completed=1`, set `animator_duration_scale=1.0`, and install `app-fullAccess.apk`. (`FREE_RAM_MB=7164`, `BOOT_COMPLETED=1`, `Success`.)
- [x] **5.2:** Launch `app-fullAccess.apk`, switch to `Đào hồng xuân` (Cherry), scrub Wind slider to `2.5x` and tap the plant (tap-to-poke), capture 6 live frames (`adb exec-out screencap -p`), generate `android-emulator-cherry-25x-heatmap.png`, and visually inspect it via `read_file` confirming zero trunk split and zero soil sway. (`soil_moved=0.00%`, `above_soil_moved=15.43%`, `max_diff=194.0`; visually verified: entire curved trunk 100% static with zero split/detachment, all 4 blossom pads moving, soil 0.00% static.)
- [x] **5.3:** Switch to `Xương rồng hoa` (Cactus) on the same live emulator, ensure mature stage 6 with Wind `2.5x`, capture 6 live frames, generate `android-emulator-cactus-s6-heatmap.png`, and visually inspect it via `read_file` confirming green body + soil static while pink flowers move. (`soil_moved=0.00%`, `above_soil_moved=3.45%`, `max_diff=104.0`; visually verified: green cactus body + soil 100% static, all 3 pink flowers moving cleanly.)
- [x] **5.4:** Install and cold-launch `app-debug.apk` (`Status: ok`), then shut down the emulator cleanly (`EMULATOR_STOPPED=true`). (`Status: ok`, `TotalTime: 2380`, `EMULATOR_STOPPED=True`.)
- [x] **5.5:** Commit and push all verified changes + Step 1–5 plan files on `y-tuong/quangtri`, publish the new GitHub release with both APKs via `curl.exe --http1.1`, delete the superseded release & tag (`android-motion-verified-cc1e7fd`), and verify `REMAINING_COUNT=1`. (Commit `2ce0f64` pushed; release `android-all8-motion-2ce0f64` `ID=474645992` with both APKs uploaded; deleted `android-motion-verified-cc1e7fd`; `REMAINING_COUNT=1`.)
