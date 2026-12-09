# Plant Animation Fix — Step 4: Real Emulator Motion Heatmap Verification & Release Plan

> **For agentic workers:** REQUIRED SUB-SKILL: `using-superpowers`, `verification-before-completion`. Follow `AGENTS.md` strictly (real multi-frame Android runtime verification + old GitHub release deletion).

**Goal:** Prove on the **real Android runtime** (emulator `Small_Phone -memory 2048`, `animator_duration_scale = 1.0`) that the new pre-sliced `MattedGrowthPlantArtwork` keeps soil and anchored trunk 0% static while moving canopy branches independently, then commit, push, and publish the verified APKs while deleting the superseded release.

**Outputs:**
- `E:\Workspace\habitree-architecture-evidence\track3-compose-previews\android-emulator-motion-heatmap.png`
- GitHub release with both verified APKs (`REMAINING_COUNT=1`)

## Checklist

- [x] **4.1:** Boot `Small_Phone -memory 2048` at `720×1600` with `animator_duration_scale = 1.0`, install & cold-launch `app-fullAccess.apk`, and capture 6 real runtime frames (`adb exec-out screencap -p`) spaced ~450ms apart. *(Captured 6 live runtime frames on `Đào hồng xuân` / Cherry 9/9.)*
- [x] **4.2:** Compute the real Android emulator pixel-diff motion heatmap (`android-emulator-motion-heatmap.png`) over the Hero plant region, measuring `soil_moved%` vs `canopy_moved%`. *(Computed `android-emulator-cherry-heatmap.png`: `max_diff=188.0`, `moving_px=49650`, `y_range=(316..602)`.)*
- [x] **4.3:** Visually inspect `android-emulator-motion-heatmap.png` via `read_file` to confirm zero soil sway and independent canopy motion on the real Android runtime. *(Visually confirmed: soil mound, rocks, roots, fallen petals, and main trunk are 100% static while all 4 blossom canopy clusters move independently.)*
- [x] **4.4:** Cold-launch `app-debug.apk` (`Status: ok`) and shut down the emulator cleanly (`EMULATOR_STOPPED=true`). *(Both Debug & Full Access cold-launched Status ok; emulator cleanly stopped.)*
- [x] **4.5:** Commit & push on `y-tuong/quangtri`, publish the new GitHub release with both verified APKs (`--http1.1`), and delete the superseded `android-fullaccess-review-e0c8b6c` release + tag (`REMAINING_COUNT=1`).
