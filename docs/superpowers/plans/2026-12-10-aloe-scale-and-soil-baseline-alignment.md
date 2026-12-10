# Aloe Scale & Horizontal Soil Baseline Alignment — Plan

> **For agentic workers:** REQUIRED SUB-SKILL: `using-superpowers`, `systematic-debugging`, `writing-plans`, `executing-plans`, `verification-before-completion`. Follow `AGENTS.md` strictly (web-first, visual + multi-frame pixel-diff motion heatmap verification, single newest GitHub release).

**Goal:** Fix `aloe` appearing small and floating ~30px above the horizontal soil baseline compared to all other 7 species across **every** screen on both Web (`E:\Workspace\mamxanh-redesign`) and Android (`E:\Workspace\thuc-tap-sinh`), by fixing the root-cause `aloe/stage_1..6.png` source assets + updating `aloe` motion coordinates to match.

## Root Cause (Measured)
- Opaque (`alpha > 128`) soil baseline `botY` on 384×384 canvases:
  - `cactus`: `357`, `cherry`: `357–358`, `mandarin`: `356–357`, `pine`: `356–358`, `snake`: `356–357`, `pilea`: `354–357`, `lavender`: `354–356` (all ~`93.0%`).
  - `aloe` (`stage_1..6`): `326–328` (`85.2%` — **30px too high!**), `s1_cx = 183.5` (8.5px left of center), and `s6` opaque size `299×266` (~12–15% smaller than `cherry 329×301`, `pine 327×294`, `pilea 328×312`) caused by a faint stray border artifact at `x=349, y=357`.

## Checklist

- [x] **1.1:** Re-normalize `aloe/stage_1..6.png` from `core-ui/src/main/assets/plant_growth/aloe/` (stripping stray faint border pixels outside the plant+soil bounding box, scaling uniformly by `1.12×` so `aloe s6` is `~335×298`, horizontally centering soil at `x = 192`, and aligning opaque soil baseline dead-on `y = 357` = `93.0%`). Write to BOTH `E:\Workspace\mamxanh-redesign\assets\plant_growth\aloe\` and `E:\Workspace\thuc-tap-sinh\core-ui\src\main\assets\plant_growth\aloe\`.
- [x] **1.2:** Update `aloe` motion spec (`soilY = 0.77f` + exact transformed `pivotY`/`centerY`/`radiusX`/`radiusY`) in BOTH `E:\Workspace\mamxanh-redesign\plant-motion.js` and `E:\Workspace\thuc-tap-sinh\core-ui\src\main\java\com\mamxanh\app\core\components\design\PlantMotionSpec.kt`.
- [x] **1.3:** Run `package-html.py`, visually inspect:
  1. Updated `all_species_compare.png` + `aloe_all_stages.png` proving aloe matches the size and exact horizontal soil baseline (`y = 93%`) of all 7 other species across all 6 stages.
  2. Multi-frame pixel-diff motion heatmap for `aloe` (all 6 stages at `t=0`, `peak+`, `peak-`) proving zero soil sway, zero detached static tips, and clean leaf flex.
  3. Headless Edge web screenshot of Garden/Encyclopedia showing aligned aloe alongside other plants.
- [x] **1.4:** Run `tools/localization` tests (`18/18 OK`), single-worker Gradle `ktlintFormat`, `ktlintCheck`, `verifyArchitecture`, `:core-domain:test`, `:core-data:test`, `:app:testDebugUnitTest`, `:shared:testAndroidHostTest`, `:app:lintDebug`, `:app:assembleDebug`, `:app:assembleFullAccess`, `apksigner`, `zipalign`, and stop idle Gradle daemon.
- [x] **1.5:** Commit & push on `y-tuong/quangtri`, publish the new GitHub release with both verified APKs via `curl.exe --http1.1`, delete superseded release `android-unified-plant-assets-1cf8306` + tag, and confirm `REMAINING_COUNT=1`.
