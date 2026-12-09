# Background Static Ghost Audit & Fix — Step 4: Sync Pivot-Biased Outer-Complete Cutout to Android & Build

> **For agentic workers:** REQUIRED SUB-SKILL: `using-superpowers`, `writing-plans`, `executing-plans`, `plant-growth-layers`, `verification-before-completion`. Follow `AGENTS.md` strictly.

**Goal:** Synchronize the Step 3-verified pivot-biased outer-complete cutout (`PIVOT_SHIFT = 0.10f`, `OUTER_CUTOUT_SCALE = 1.06f`, `MASK_INNER_STOP = 0.90f`) and all 8 expanded ghost-free `PROFILES` from `E:\Workspace\mamxanh-redesign\plant-motion.js` into Android (`PlantMotionSpec.kt` + `MattedGrowthPlantArtwork.kt`), run full localization + single-worker Gradle verification + APK builds, and record SHA-256 digests.

**Files:**
- Modify: `core-ui/src/main/java/com/mamxanh/app/core/components/design/PlantMotionSpec.kt`
- Modify: `core-ui/src/main/java/com/mamxanh/app/core/components/design/MattedGrowthPlantArtwork.kt`

## Checklist

- [x] **4.1:** Update `PlantMotionSpec.kt` with all 8 expanded ghost-free species profiles identically matching Step 3-verified `E:\Workspace\mamxanh-redesign\plant-motion.js` (including 5-pad mature Cherry, expanded Pine/Mandarin/Pilea/Aloe/Lavender/Snake/Cactus ellipses).
- [x] **4.2:** Update `MattedGrowthPlantArtwork.kt` replacing `INNER_CUTOUT_SCALE = 0.78f` / `MASK_INNER_STOP = 0.70f` with `PIVOT_OVERLAP_SHIFT = 0.10f`, `OUTER_CUTOUT_SCALE = 1.06f`, `MASK_INNER_STOP = 0.90f`, and `pivotBiasedCutoutPaint(comp, dstOut)` on `staticBase` and `movingStem` so ZERO outer leaf/flower/bud ghosts remain in `staticBase` while trunk joints overlap seamlessly.
- [x] **4.3:** Run `tools/localization` (`18/18 OK`) and consolidated single-worker Gradle verification (`ktlintFormat`, `ktlintCheck`, `verifyArchitecture`, `:app:lintDebug`, `:core-domain:test`, `:core-data:test`, `:app:testDebugUnitTest`, `:shared:testAndroidHostTest`, `:app:assembleDebug`, `:app:assembleFullAccess`) and compute SHA-256 digests. (`BUILD SUCCESSFUL in 3m`; `app-debug.apk` SHA256 `492C796724796FE041A806C9A656B5DECE5CD88258DB5B4711E849828A22D5C1`, `app-fullAccess.apk` SHA256 `F2AF871895B3117EFEB396C0339E590451FC7A7B44A2C8CF3F04DB9091035D39`.)
