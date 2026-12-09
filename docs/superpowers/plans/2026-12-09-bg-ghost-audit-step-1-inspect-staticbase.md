# Background Static Ghost Audit & Fix — Step 1: Directly Inspect `staticBase` Across All 8 Species

> **For agentic workers:** REQUIRED SUB-SKILL: `using-superpowers`, `systematic-debugging`, `writing-plans`, `executing-plans`, `plant-growth-layers`, `verification-before-completion`. Follow `AGENTS.md` strictly.

**Goal:** Directly render and visually inspect the **background `staticBase` layer ALONE** (what stays frozen behind the moving components!) for ALL 8 matted species across early, mid, and mature stages using the current `plant-motion.js` parameters, proving exactly where detached static leaves, flowers, buds, and trunk pieces are being left behind in `staticBase`.

**Files:**
- Create (temp diagnostic): `E:\tmp\inspect_staticbase.py`
- Output: `E:\Workspace\plant-growth-layers\work\motion_audit\current_staticbase_audit.png`

## Checklist

- [x] **1.1:** Write `E:\tmp\inspect_staticbase.py` replicating the exact current `slicePlantLayers` (`INNER_CUTOUT_SCALE = 0.78`, `MASK_INNER_STOP = 0.70`, `SOIL_FEATHER = 0.018`) and rendering `staticBase` ALONE on a high-contrast checkerboard background for 16 cases (all 8 mature + key early/mid stages: `cherry s3/s6/s9`, `pine s4/s8/s12`, `mandarin s3/s6/s9`, `pilea s3/s9`, `aloe s6`, `lavender s6`, `snake s6`, `cactus s5/s6`).
- [x] **1.2:** Run `E:\tmp\inspect_staticbase.py` to generate `E:\Workspace\plant-growth-layers\work\motion_audit\current_staticbase_audit.png`.
- [x] **1.3:** Visually inspect `current_staticbase_audit.png` via `read_file` and catalog every detached static leaf, flower, bud, and trunk ghost remaining in `staticBase`. (Root cause confirmed: uniform `INNER_CUTOUT_SCALE = 0.78` with soft `0.70` radial falloff left a 45% un-erased static ghost ring around every component + undersized ellipses missed outer leaf/flower/bud tips across all 8 mid/mature species.)
