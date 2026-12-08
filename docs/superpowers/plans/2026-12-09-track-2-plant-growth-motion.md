# Track 2: Plant Growth Artwork & Multi-Component Coherent Motion (1 Plant at a Time)

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:executing-plans + plant-growth-layers to audit and fix **1 plant at a time** against all 3 physics/motion failure modes. Check off every step immediately as it completes.

**Goal:** Deliver tier-exact matted transparent PNGs (**Common = 6**, **Rare = 9**, **Legendary = 12**) AND true **multi-component coherent wind motion** (in both Android `:core-ui` and `E:/Workspace/plant-growth-layers` configs) that eliminates all three AI plant-animation defects on every single species:
1. **No early-stage horizontal stretch:** early stages rotate rigidly around the soil-line base pivot (whole stem/trunk moves together, upper leaves flex slightly more, zero horizontal shear/stretch).
2. **Zero detached static tips:** every moving component's feathered mask generously encloses 100% of every leaf/bud/flower tip across early, middle, and mature stages (verified programmatically + visually).
3. **Coherent multi-branch/leaf separation:** middle and mature stages separate into multiple distinct branch/foliage/spike/blade layers that move separately in the **same coherent wind direction** (small `lag` offsets `0.05..0.24s`, NEVER opposite!), while soil/roots/main trunk stay anchored.

**Spec:** `docs/superpowers/specs/2026-12-09-three-track-migration-plants-parity-design.md`

---

### Foundation (Shared `:core-ui` Multi-Component Renderer & Stage Assets)

- [x] **Step 1:** Export all 63 visually verified, pocket-cleaned matted PNG stages (`pine=12`, `cherry/mandarin/pilea=9`, `aloe/cactus/lavender/snake=6`) to `core-ui/src/main/assets/plant_growth/`.
- [x] **Step 2:** Implement `core-ui/.../design/PlantMotionSpec.kt` defining per-species, per-phase (`early` / `middle` / `mature`) anchored `soilY`, `trunkBasePivot`, and multi-component feathered ellipse layers with coherent wind lags (zero horizontal stretch, zero opposite phases).
- [x] **Step 3:** Upgrade `core-ui/.../design/MattedGrowthPlantArtwork.kt` to render true multi-component masked Compose Canvas layers (anchored static base with `BlendMode.DstOut` + independently rotating/breathing feathered layers with `BlendMode.DstIn`, shared coherent wind signal + gusts + tap-to-poke spring + `Reduced Motion` & `LocalInspectionMode` guards).

---

### Per-Plant 3-Error Visual Motion Audit (1 Plant at a Time)

For each plant: render a visual motion-verification sheet (Early, Middle, Mature stages at `t=0` and `t=peak_wind`, with component mask overlays and detached-tip pixel counts), inspect the PNGs visually, fix any mask/pivot/phase flaw, and update its `E:/Workspace/plant-growth-layers` v2 config + `PlantMotionSpec.kt` before advancing to the next plant.

- [x] **Plant 1 of 8 — `cherry` (Rare, 9 stages, Woody):** Audit Early (stages 1–3: whole stem hinge + leaves slightly more), Middle (stages 4–6: 2–3 budding branch clusters), Mature (stages 7–9: left pad, upper crown, right pad, coherent lags, anchored trunk/soil, 0 detached tips) *(VERIFIED in `cherry_motion_audit.png` after tuning `soilY=0.83..0.85` and outer blossom ellipses)*.
- [x] **Plant 2 of 8 — `pine` (Legendary, 12 stages, Woody):** Audit Early (stages 1–4), Middle (stages 5–8), Mature (stages 9–12: 4 layered emerald needle pads, anchored gnarled trunk/soil, 0 detached tips) *(VERIFIED in `pine_motion_audit.png` after tuning `soilY=0.81..0.85` and outer needle-pad ellipses)*.
- [x] **Plant 3 of 8 — `mandarin` (Rare, 9 stages, Woody + Fruit):** Audit Early (stages 1–3), Middle (stages 4–6), Mature (stages 7–9: 3 leafy/fruiting canopy clusters, anchored trunk/soil, 0 detached tips) *(VERIFIED in `mandarin_motion_audit.png` after tuning `soilY=0.82..0.85` and outer fruiting ellipses)*.
- [x] **Plant 4 of 8 — `pilea` (Rare, 9 stages, Broadleaf):** Audit Early (stages 1–3), Middle (stages 4–6), Mature (stages 7–9: left, center-upper, right coin-leaf clusters with gentle coherent bob, 0 detached tips) *(VERIFIED in `pilea_motion_audit.png`: 0 detached tips, coherent 3-cluster coin-leaf sway)*.
- [x] **Plant 5 of 8 — `aloe` (Common, 6 stages, Succulent):** Audit Early (stages 1–2), Middle (stages 3–4), Mature (stages 5–6: subtle coherent rosette breathing + slight outer-blade flex, zero stretch, 0 detached tips) *(VERIFIED in `aloe_motion_audit.png`: 100% blade-tip coverage, 0 detached tips, rock-steady soil)*.
- [x] **Plant 6 of 8 — `cactus` (Common, 6 stages, Static):** Audit all 6 stages — strictly `STATIC` (0 moving components, 0 stretch, 0 detached tips) *(VERIFIED in `cactus_motion_audit.png`: 100% static)*.
- [x] **Plant 7 of 8 — `lavender` (Common, 6 stages, Grass/Herb):** Audit Early (stages 1–2), Middle (stages 3–4), Mature (stages 5–6: left, center, right purple flower-spike groups with coherent wind wave, anchored soil, 0 detached tips) *(VERIFIED in `lavender_motion_audit.png` after expanding `mat_center` and tuning `soilY=0.81..0.83`)*.
- [x] **Plant 8 of 8 — `snake` (Common, 6 stages, Succulent Upright Blades):** Audit Early (stages 1–2), Middle (stages 3–4), Mature (stages 5–6: left, center, right upright sword-blade groups with subtle coherent breathing/sway, 0 detached tips) *(VERIFIED in `snake_motion_audit.png` after adding `mid_center` for 100% blade-tip coverage)*.
- [x] **Fallback Species (`succulent`, `monstera`, `ficus`):** Verified `BioFallbackPlant` + per-species `plantGrowthMotion` physics.

---

### Final Track 2 Verification & GitHub Release

- [x] **Step 1:** Run localization & design-token tests (`18/18 OK`) *(PASSED: 18/18 OK in 0.91s)*.
- [x] **Step 2:** Run single-worker consolidated Gradle verification (`ktlintFormat`, `ktlintCheck`, `verifyArchitecture`, `:app:lintDebug`, unit tests, 5 APK assemblies) *(PASSED: `BUILD SUCCESSFUL` in 2m 39s, 1,497 actionable tasks; also generated all 8 per-species demos + `habitree-full-growth-demo.html` in `E:/Workspace/plant-growth-layers/output/` and synced 63 cleaned stages to `E:/Workspace/mamxanh-redesign`)*.
- [x] **Step 3:** Stop Gradle daemons, boot `Small_Phone -memory 2048`, run all 130 `:core-storage` SQLite tests + all 47 `:app` verification cases (`720×1600`, isolated `pm clear`) + cold launches of Debug & Full Access APKs *(PASSED in one clean pass: 130/130 SQLite OK in 19.94s, 47/47 app cases OK with 0 failures, `com.mamxanh.app` launched `Status: ok` in 3.41s, `com.mamxanh.app.fullaccess` launched `Status: ok` in 3.31s)*.
- [x] **Step 4:** Commit, push on `y-tuong/quangtri`, and publish the Track 2 GitHub release with both verified APKs. *(Published `android-track2-plants-3a82201` with both APKs; superseded Track 1 release deleted.)*
