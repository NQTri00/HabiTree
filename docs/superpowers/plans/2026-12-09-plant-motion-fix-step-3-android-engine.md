# Plant Animation Fix — Step 3: Android Pre-Sliced Multi-Component Motion Engine Plan

> **For agentic workers:** REQUIRED SUB-SKILL: `using-superpowers`, `writing-plans`, `executing-plans`, `plant-growth-layers`. Follow `AGENTS.md` strictly.

**Goal:** Replace the buggy Skia `drawCircle(..., BlendMode.DstIn)` per-frame masking in `MattedGrowthPlantArtwork.kt` with a hardware-safe, zero-`saveLayer` offscreen `android.graphics.Bitmap` layer slicer (`SRC_IN` onto fresh transparent alpha masks + `DST_OUT` full-rect soil/canopy cutouts) so soil and anchored trunk are mathematically guaranteed 0-pixel static while each branch/leaf cluster sways independently at 60 fps.

**Files:**
- Modify: `core-ui/src/main/java/com/mamxanh/app/core/components/design/MattedGrowthPlantArtwork.kt`

## Checklist

- [x] **3.1:** Add `PreparedPlantLayers` (`staticBase: ImageBitmap`, `movingStem: ImageBitmap?`, `components: List<PreparedComponentLayer>`) built off the main thread (`Dispatchers.Default`) and cached per `(species, stageIndex)` so each stage is sliced once into crisp transparent `ARGB_8888` bitmaps.
- [x] **3.2:** Implement `slicePlantLayers(source: Bitmap, phase: PlantPhaseMotion): PreparedPlantLayers`:
  - `staticBase`: when `phase.wholeBodyAmpDeg > 0f`, keep ONLY soil below `soilY` (`DST_OUT` linear gradient above `soilY`); when `wholeBodyAmpDeg == 0f`, keep static soil + trunk with each component's feathered ellipse punched out (`DST_OUT`).
  - `movingStem` (when `wholeBodyAmpDeg > 0f`): source with soil below `soilY` punched out (`DST_OUT`) and each sub-component punched out (`DST_OUT`).
  - Each `PreparedComponentLayer`: draw feathered radial-gradient ellipse into a fresh transparent `ARGB_8888` mask bitmap, erase below `soilY` (`DST_OUT`), then composite `source` onto the mask with `PorterDuff.Mode.SRC_IN` so ZERO pixels outside the ellipse or below `soilY` can ever survive.
- [x] **3.3:** Update `MultiComponentAnimatedPlant` to draw `staticBase` with zero transform, `movingStem` with `rotate(bodyAngle, bodyPivot)`, and each `PreparedComponentLayer` with `rotate(compAngle, compPivot)` — zero per-frame `saveLayer` or `BlendMode` calls.
- [x] **3.4:** Run `tools/localization` 18/18 tests and `:core-ui:compileDebugKotlin` / `ktlintFormat` to verify clean compilation and zero lint/token regressions before Step 4's real emulator motion heatmap verification. *(18/18 OK in 0.995s; full 1,400-task Gradle build + Debug & Full Access APKs BUILD SUCCESSFUL in 3m 4s.)*
