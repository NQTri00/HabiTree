# All-8 Plant Motion Audit & Fix — Step 4: Sync Verified All-8 Motion Specs & Overlap Cutout to Android

> **For agentic workers:** REQUIRED SUB-SKILL: `using-superpowers`, `writing-plans`, `executing-plans`, `plant-growth-layers`, `verification-before-completion`. Follow `AGENTS.md` strictly.

**Goal:** Synchronize the Step 3-verified web motion engine (`E:\Workspace\mamxanh-redesign\plant-motion.js`) identically into Android (`PlantMotionSpec.kt` and `MattedGrowthPlantArtwork.kt`) so all 8 matted plant species on Android match the web prototype with:
1. Trunk-safe component masks + `INNER_CUTOUT_SCALE = 0.78f` on `staticBase` / `movingStem` `DST_OUT` cutouts (keeping `1.0f` on `SRC_IN` component layers) so woody trunks (`cherry`, `pine`, `mandarin`) NEVER split or detach even at `2.5x` wind.
2. `CACTUS_MOTION` enabled in `speciesMotionProfileFor("cactus")` with stages `1..4` static (`components = emptyList(), wholeBodyAmpDeg = 0f`), stage `5` moving top pink bud (`s5_top_bud`), and stage `6` moving all 3 open pink flowers (`s6_left_flower`, `s6_crown_flower`, `s6_right_flower`) while the green cactus body and soil stay 100% static.
3. Tightened `soilY` (`0.71..0.77`, strictly above the highest soil rock), `SOIL_FEATHER_FRACTION = 0.018f`, `wholeBodyAmpDeg = 0f` on mid/mature stages, and capped poke weight (`poke * 0.45f` on early body / `poke * 0.75f` on components) so tap-to-poke NEVER moves any soil pixel.
4. Full localization check + single-worker Gradle verification (`ktlintFormat`, `ktlintCheck`, `verifyArchitecture`, `:app:lintDebug`, unit tests, `:app:assembleDebug`, `:app:assembleFullAccess`) and SHA-256 digests.

**Files:**
- Modify: `core-ui/src/main/java/com/mamxanh/app/core/components/design/PlantMotionSpec.kt`
- Modify: `core-ui/src/main/java/com/mamxanh/app/core/components/design/MattedGrowthPlantArtwork.kt`

## Checklist

- [x] **4.1:** Update `core-ui/src/main/java/com/mamxanh/app/core/components/design/PlantMotionSpec.kt`:
  - Add `CACTUS_MOTION` (`stages 1..4` static, `stage 5` `s5_top_bud`, `stage 6` `s6_left_flower`, `s6_crown_flower`, `s6_right_flower`) and wire `"cactus" -> CACTUS_MOTION` in `speciesMotionProfileFor`.
  - Sync all 8 species (`cactus`, `cherry`, `pine`, `mandarin`, `pilea`, `aloe`, `lavender`, `snake`) `breezePeriodSec`, `gustPeriodSec`, `gustAmpFactor`, `pokeImpulseDeg`, `soilY`, `wholeBodyAmpDeg`, and trunk-safe `PlantMotionComponent` coordinates identically to Step 3-verified `E:\Workspace\mamxanh-redesign\plant-motion.js`.
- [x] **4.2:** Update `core-ui/src/main/java/com/mamxanh/app/core/components/design/MattedGrowthPlantArtwork.kt`:
  - Add `INNER_CUTOUT_SCALE = 0.78f` and tighten `SOIL_FEATHER_FRACTION = 0.018f`.
  - Add `scale: Float = 1.0f` parameter to `ellipsePaint(comp, mode, scale)` in `slicePlantLayers`, applying `INNER_CUTOUT_SCALE` to `DST_OUT` cutouts on `staticBase` and `movingStem` while keeping `1.0f` on `SRC_IN` component bitmaps (preventing branch/trunk tearing at `2.5x` wind).
  - Match web poke weights (`bodyAngle`: `poke * 0.45f`; `compAngle`: `poke * 0.75f`) and short-circuit `slicePlantLayers` cleanly when `phase.wholeBodyAmpDeg == 0f && phase.components.isEmpty()` (e.g., `cactus` stages `1..4` stay 100% static).
- [x] **4.3:** Run `tools/localization` check (`18/18 OK`) and consolidated single-worker Gradle verification (`ktlintFormat`, `ktlintCheck`, `verifyArchitecture`, `:app:lintDebug`, `:core-domain:test`, `:core-data:test`, `:app:testDebugUnitTest`, `:shared:testAndroidHostTest`, `:app:assembleDebug`, `:app:assembleFullAccess`) and compute SHA-256 digests of both APKs. (`BUILD SUCCESSFUL in 3m`, `app-debug.apk` SHA256 `6BCF06E6AD1A09C117EC3BF9550763597EEC5863E8B5A57D5FA086CAA61024EE`, `app-fullAccess.apk` SHA256 `D71C2E8C0D69B30B6CF845BAF97737697311DB7AA17E4662DB169C7FB867DD74`.)
