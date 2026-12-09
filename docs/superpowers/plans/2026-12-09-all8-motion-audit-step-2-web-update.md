# All-8 Plant Motion Audit & Fix — Step 2: Web Motion Engine & All-8 Specs Update Plan

> **For agentic workers:** REQUIRED SUB-SKILL: `using-superpowers`, `writing-plans`, `executing-plans`, `plant-growth-layers`. Follow `AGENTS.md` strictly (web-first).

**Goal:** Update `E:\Workspace\mamxanh-redesign\plant-motion.js` with:
1. **Inner-cutout (`0.78×`) on `staticBase` vs full (`1.0×`) moving component** (matching `habitree-true-components-9stages.html` and `plant-growth-layers/SKILL.md` §3) so branches NEVER tear or split open even at `2.5x` wind.
2. **Exact trunk-safe & soil-safe coordinates** measured in Step 1 for all 8 species (`cherry`, `pine`, `mandarin`, `pilea`, `aloe`, `lavender`, `snake`, and `cactus`!).
3. **Cactus flower-only motion** on stages 5 (top pink bud) and 6 (left, center, right pink flowers) while keeping the cactus green body and soil 100% static.
4. **Strict soil-top cutoff (`feather = 0.018 * H`)** so tap-to-poke (`pokeSignal`) NEVER moves any soil mound pixels.
5. Repackage `E:\Workspace\mamxanh-redesign\mamxanh-redesign.html`.

**Files:**
- Modify: `E:\Workspace\mamxanh-redesign\plant-motion.js`
- Output: `E:\Workspace\mamxanh-redesign\mamxanh-redesign.html`

## Checklist

- [x] **2.1:** Update `PROFILES` in `E:\Workspace\mamxanh-redesign\plant-motion.js` with Step 1's trunk-safe, soil-safe coordinates for all 8 species (including `cactus` stages 5 & 6 flower-only components and `wholeBodyAmpDeg = 0` on mid/mature woody stages).
- [x] **2.2:** Update the renderer in `plant-motion.js` to use `INNER_SCALE = 0.78` for `destination-out` on `staticBase` (preventing trunk/branch seam splits at `2.5x` wind) and `feather = 0.018 * H` strictly above `soilY` (preventing soil movement on tap-to-poke).
- [x] **2.3:** Run `python package-html.py` in `E:\Workspace\mamxanh-redesign` and confirm clean standalone HTML output. *(16,181,509 bytes; 76 embedded images.)*
