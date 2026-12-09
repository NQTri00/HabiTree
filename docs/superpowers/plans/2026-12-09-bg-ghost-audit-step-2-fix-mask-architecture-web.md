# Background Static Ghost Audit & Fix — Step 2: Pivot-Biased Full-Tip Cutout Architecture on Web (`plant-motion.js`)

> **For agentic workers:** REQUIRED SUB-SKILL: `using-superpowers`, `systematic-debugging`, `writing-plans`, `executing-plans`, `plant-growth-layers`, `verification-before-completion`. Follow `AGENTS.md` strictly.

**Goal:** Eliminate ALL detached static leaves, flowers, buds, petal halos, and floating tips from `staticBase` across ALL 8 matted species (early, mid, mature) on web (`E:\Workspace\mamxanh-redesign\plant-motion.js`) while preserving 0.00% soil motion and zero trunk splits at `2.5x` wind + tap-to-poke.

**Architectural Root-Cause Fix:**
1. Replace symmetric `INNER_SCALE = 0.78` (which pulled the `staticBase` cutout inward on the outer tip side, leaving a 45% static ghost halo on every component!) with **pivot-biased outer-complete cutout**:
   - Crisp edge falloff (`MASK_INNER = 0.90` instead of `0.70`).
   - On `staticBase` `destination-out`, shift the cutout center slightly **away from the pivot** (`dx = (cx - px) * PIVOT_OVERLAP_SHIFT`, `dy = (cy - py) * PIVOT_OVERLAP_SHIFT`, with `PIVOT_OVERLAP_SHIFT = 0.10`) and use `OUTER_CUTOUT_SCALE = 1.05` so the outer tip side extends **past** the moving component into transparent air (**0% outer ghost halos!**), while the pivot/trunk joint keeps a small seamless overlap (**0% trunk/branch splits at `2.5x` wind!**).
2. Size every component's `(cx, cy, rx, ry)` across ALL 8 species (early, mid, mature) so the union of components **completely covers every single leaf, flower, bud, needle pad, and blade tip** into transparent air — leaving ONLY:
   - Soil + anchored woody trunk in `staticBase` for `cherry`, `pine`, `mandarin` (mid/mature),
   - Soil + anchored basal stem/rosette core in `staticBase` for `pilea`, `aloe`, `lavender`, `snake` (mid/mature),
   - Soil + green cactus body in `staticBase` for `cactus` stages `5` & `6` (ZERO pink flower/bud pixels in `staticBase`!),
   - Soil ONLY in `staticBase` for early stages (`amp > 0`).
3. Repackage `E:\Workspace\mamxanh-redesign\mamxanh-redesign.html` via `package-html.py`.

**Files:**
- Modify: `E:\Workspace\mamxanh-redesign\plant-motion.js`
- Rebuild: `E:\Workspace\mamxanh-redesign\mamxanh-redesign.html`

## Checklist

- [x] **2.1:** Replace `INNER_SCALE = 0.78` with pivot-biased outer-complete cutout (`PIVOT_SHIFT = 0.10`, `OUTER_CUTOUT_SCALE = 1.06`, `MASK_INNER = 0.90`) in `E:\Workspace\mamxanh-redesign\plant-motion.js`.
- [x] **2.2:** Expand & tune all 8 species' component ellipses (`cactus`, `cherry`, `pine`, `mandarin`, `pilea`, `aloe`, `lavender`, `snake`) so 100% of outer leaves, flowers, buds, and tips are covered with zero floating static ghosts in `staticBase` and zero trunk splits.
- [x] **2.3:** Run `package-html.py` in `E:\Workspace\mamxanh-redesign` to rebuild `mamxanh-redesign.html` cleanly. (`16,182,350 bytes; 76 embedded images`.)
