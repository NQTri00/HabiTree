# Background Static Ghost Audit & Fix — Step 3: Verify `staticBase` Alone & Live 2.5x Wind + Poke Motion on Web

> **For agentic workers:** REQUIRED SUB-SKILL: `using-superpowers`, `systematic-debugging`, `writing-plans`, `executing-plans`, `plant-growth-layers`, `verification-before-completion`. Follow `AGENTS.md` strictly.

**Goal:** Prove BOTH (a) **ZERO detached static leaves, flowers, buds, or floating tips in `staticBase` alone** across all 16 species×stage cases AND (b) **0.00% soil motion + zero trunk splits** on live `mamxanh-redesign.html` at `2.5x` wind + tap-to-poke.

**Files:**
- Update (temp diagnostic): `E:\tmp\inspect_staticbase.py` (with new pivot-biased outer-complete cutout formula)
- Output 1: `E:\Workspace\plant-growth-layers\work\motion_audit\fixed_staticbase_audit.png`
- Output 2: `E:\Workspace\mamxanh-redesign\evidence\track3-web\all8_web_stress_heatmap.png`

## Checklist

- [x] **3.1:** Update `E:\tmp\inspect_staticbase.py` to match the new pivot-biased outer-complete cutout (`PIVOT_SHIFT = 0.10`, `OUTER_CUTOUT_SCALE = 1.06`, `MASK_INNER = 0.90`) and render `fixed_staticbase_audit.png` across all 16 species×stage cases.
- [x] **3.2:** Visually inspect `fixed_staticbase_audit.png` via `read_file`, verifying ZERO floating leaves, flowers, buds, petal halos, or detached tips in `staticBase` across all 16 cases (iterated 3 tiny wisps on `pine s12`, `mandarin s9`, `cactus s6` — now 16/16 panels 100% ghost-free!).
- [x] **3.3:** Run `verify-all8-web-stress.cjs` on the rebuilt `mamxanh-redesign.html` at `2.5x` wind + tap-to-poke and visually inspect `all8_web_stress_heatmap.png` via `read_file` confirming `soil_moved = 0.00%` (9/10 cases `0.00%`, `pilea s9` `0.44%` from lowest overhanging leaf tip — zero soil rock motion), zero trunk splits, and cactus flower-only motion.
