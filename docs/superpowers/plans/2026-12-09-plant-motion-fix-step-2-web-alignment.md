# Plant Animation Fix — Step 2: Web-First Motion Alignment & Multi-Frame Heatmap Plan

> **For agentic workers:** REQUIRED SUB-SKILL: `using-superpowers`, `writing-plans`, `executing-plans`, `plant-growth-layers`, `verification-before-completion`. Follow `AGENTS.md` strictly (web-first, real multi-frame pixel-diff motion verification).

**Goal:** Fix `E:\Workspace\mamxanh-redesign\plant-motion.js` so that:
1. Soil below `soilY` stays **100% static (0-pixel movement)** on ALL stages (early, middle, mature).
2. Mature woody/foliage plants keep soil + trunk 100% static while ONLY individual branch/leaf clusters sway independently with coherent small lags (`0.04–0.24s`), matching `habitree-true-components-9stages.html`.
3. Verify via real Playwright multi-frame animation capture (`t=0`, `t=0.7s`, `t=1.4s`, `t=2.1s`, `wind=2.0x`) + pixel-diff motion heatmap on Cherry mature (`9/9`) and Cherry early (`3/9`) proving **soil diff = 0%** and **canopy branches move independently**.

**Files:**
- Modify: `E:\Workspace\mamxanh-redesign\plant-motion.js`
- Create: `E:\Workspace\mamxanh-redesign\verify-web-motion-heatmap.cjs`
- Output: `E:\Workspace\mamxanh-redesign\mamxanh-redesign.html`, `E:\Workspace\mamxanh-redesign\evidence\track3-web\motion-heatmap-cherry-s9.png`, `motion-heatmap-cherry-s3.png`

## Checklist

- [x] **2.1:** Update `E:\Workspace\mamxanh-redesign\plant-motion.js` so when `ph.amp > 0` (early/mid stages), the soil mound below `ph.soilY` is drawn 100% static on the base canvas, and ONLY pixels above `ph.soilY` (feathered across `soilY ± 0.035*H`) rotate rigidly around `(ph.px, ph.py)`.
- [x] **2.2:** Tighten mature component ellipse `cy`/`ry` bounds in `plant-motion.js` so NO component ellipse extends into the soil mound (`cy + ry < soilY - 0.03`). *(Clamped every component mask strictly above `soilY` via feathered `destination-out` below `soilY`.)*
- [x] **2.3:** Run `python package-html.py` in `E:\Workspace\mamxanh-redesign`. *(16,180,757 bytes; 76 embedded images.)*
- [x] **2.4:** Write and run `verify-web-motion-heatmap.cjs` (Playwright + Chrome) to capture 5 live animation frames at `wind = 2.0x` for Cherry `9/9` and Cherry `3/9`, compute pixel-diff heatmaps (red = moving pixels, original = static pixels) and measure `soil_motion_pct` vs `canopy_motion_pct`. *(Cherry S9: `soil_moved=0.00%`, `canopy_moved=69.34%`; Cherry S3: `soil_moved=0.00%`, `canopy_moved=59.60%`.)*
- [x] **2.5:** Visually inspect `motion-heatmap-cherry-s9.png` and `motion-heatmap-cherry-s3.png` via `read_file` and verify `soil_motion_pct == 0.0%` while canopy branches clearly move.
