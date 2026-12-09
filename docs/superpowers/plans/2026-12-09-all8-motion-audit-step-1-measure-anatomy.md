# All-8 Plant Motion Audit & Fix — Step 1: Pixel-Exact Anatomy Measurement Plan

> **For agentic workers:** REQUIRED SUB-SKILL: `using-superpowers`, `systematic-debugging`, `plant-growth-layers`, `writing-plans`. Follow `AGENTS.md` strictly.

**Goal:** Measure the exact normalized `384×384` pixel coordinates of the soil mound top, woody trunk bounds, individual moving branch/leaf clusters, and Cactus stages `4..6` pink flowers across all 8 matted species (`cherry`, `pine`, `mandarin`, `pilea`, `aloe`, `cactus`, `lavender`, `snake`), and render an 8-species visual grid overlay (`0.0–1.0` coordinate grid) so every mask & pivot is placed with 100% anatomical accuracy.

**Files to Inspect (Read-Only):**
- `E:\Workspace\mamxanh-redesign\assets\plant_growth\<species>\stage_*.png` (all 8 species, early + mid + mature)
- Output: `E:\Workspace\plant-growth-layers\work\motion_audit\all8_anatomy_grid.png`

## Checklist

- [x] **1.1:** Write and run a Python script (`E:\tmp\inspect_all8_anatomy.py`) that renders an 8-species mature + cactus-flower visual grid sheet (`all8_anatomy_grid.png`) with `0.1`-spaced normalized `(x, y)` grid lines and horizontal reference lines at `y = 0.75, 0.80, 0.85, 0.90`.
- [x] **1.2:** Visually inspect `all8_anatomy_grid.png` via `read_file` to record exact trunk-safe, soil-safe component coordinates and pivots for all 8 species. *(Measured exact trunk exclusion bounds on cherry/pine/mandarin, exact cactus flower coords on stage 5 & stage 6, and exact blade/stalk bounds on pilea/aloe/lavender/snake.)*
- [x] **1.3:** Record the exact verified `soilY` (strictly above the highest rock/soil pixel so tap-to-poke NEVER moves any soil!) for every species before writing Step 2's plan. *(Verified `soilY`: aloe `0.71`, pilea/pine `0.75`, lavender/mandarin `0.76`, cherry/snake `0.77`, cactus `0.75`.)*
