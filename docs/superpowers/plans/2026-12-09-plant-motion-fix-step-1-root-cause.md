# Plant Animation Fix — Step 1: Root Cause Investigation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: `using-superpowers`, `systematic-debugging` (Phases 1 & 2), `plant-growth-layers`. Follow `AGENTS.md` strictly. Do NOT propose or apply any code fixes until every investigation item below is verified with concrete evidence.

**Goal:** Identify the exact root cause(s) of why Android plants (including mature Cherry) sway as a whole PNG including the soil instead of keeping soil + trunk anchored while moving individual branch/leaf components like `E:\Workspace\plant-growth-layers\habitree-true-components-9stages.html`.

**Files to Inspect (Read-Only):**
- `core-ui/src/main/java/com/mamxanh/app/core/components/design/MattedGrowthPlantArtwork.kt` (lines 240–495: `MultiComponentAnimatedPlant`, `drawComponentLayer`, `drawFeatheredEllipse`, `coherentWindSignal`)
- `core-ui/src/main/java/com/mamxanh/app/core/components/design/PlantMotionSpec.kt` (all 8 species' `wholeBodyAmpDeg`, `soilY`, `components`)
- `core-ui/src/main/java/com/mamxanh/app/core/components/design/PlantGrowthMotion.kt` (check every caller)
- `tree/src/main/java/com/mamxanh/app/feature/tree/presentation/ui/detail/component/TreeHero.kt` & `TreeHeroPlantShadow.kt`
- `E:\Workspace\mamxanh-redesign\plant-motion.js` (check `wholeBody` soil anchoring on web!)
- `E:\Workspace\plant-growth-layers\habitree-true-components-9stages.html` (lines 40–130: golden-standard rendering loop & mask compositing)

## Checklist

- [x] **1.1:** Read lines 430–495 of `MattedGrowthPlantArtwork.kt` (`drawFeatheredEllipse` + `coherentWindSignal`) and trace Compose `DrawScope` vs `canvas.saveLayer` + `BlendMode.DstOut` / `BlendMode.DstIn` behavior on Android hardware canvas. *(SMOKING GUN: `drawCircle(..., radius = rx, blendMode = BlendMode.DstIn)` in Skia only modifies pixels inside `rx`; all pixels outside `rx` — including the entire soil mound and trunk — remained alpha=1.0 and rotated on every component layer!)*
- [x] **1.2:** Check `TreeHeroPlantShadow.kt` and all callers of `plantGrowthMotion` to verify whether any parent modifier or shadow layer is rotating the entire plant + soil. *(Verified: `TreeHeroPlantShadow` is static; `plantGrowthMotion` is only used on non-matted fallback SVGs in `BioContent.kt`.)*
- [x] **1.3:** Read `E:\Workspace\mamxanh-redesign\plant-motion.js` lines 160–245 and check whether web's `wholeRad` rotates the soil on early/middle stages. *(Confirmed: on early/middle stages `ph.amp > 0`, web rotated the whole `r.img` including soil instead of keeping soil below `soilY` static.)*
- [x] **1.4:** Read `E:\Workspace\plant-growth-layers\habitree-true-components-9stages.html` lines 40–125 to verify exact golden-standard soil anchoring, trunk anchoring, and component compositing. *(Confirmed: golden standard keeps soil+trunk 100% static and clips each moving component cleanly around its pivot.)*
- [x] **1.5:** Document the verified root cause(s) with exact file paths and line numbers before creating Step 2's plan.
