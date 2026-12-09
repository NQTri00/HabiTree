# All-8 Plant Motion Audit & Fix — Step 3: 2.5x Wind + Tap-to-Poke All-8 Web Stress Test Plan

> **For agentic workers:** REQUIRED SUB-SKILL: `using-superpowers`, `writing-plans`, `executing-plans`, `plant-growth-layers`, `verification-before-completion`. Follow `AGENTS.md` strictly.

**Goal:** Stress-test **ALL 8 MATTED SPECIES** (`cherry`, `pine`, `mandarin`, `pilea`, `aloe`, `lavender`, `snake`, `cactus` s5 & s6) + early `cherry s3` on the live `mamxanh-redesign.html` browser canvas at **2.5× wind AND simulated tap-to-poke**, generating an all-8 visual motion heatmap contact sheet (`all8_web_stress_heatmap.png`) and verifying:
1. `soil_moved == 0.00%` on EVERY species even under `2.5x` wind + tap-to-poke.
2. ZERO trunk splits / detached trunk chunks on `cherry`, `pine`, `mandarin` at `2.5x` wind.
3. `cactus` green body = 0% motion while `cactus s5` top bud and `cactus s6` 3 pink flowers move cleanly.

**Files:**
- Create: `E:\Workspace\mamxanh-redesign\verify-all8-web-stress.cjs`
- Output: `E:\Workspace\mamxanh-redesign\evidence\track3-web\all8_web_stress_heatmap.png`

## Checklist

- [x] **3.1:** Write `E:\Workspace\mamxanh-redesign\verify-all8-web-stress.cjs` to test all 8 species at `wind = 2.5x` + `canvas.click()` (tap-to-poke), capturing 5 frames per species.
- [x] **3.2:** Run the Playwright capture + Python heatmap contact-sheet builder (`all8_web_stress_heatmap.png`), printing `soil_moved%` and `canopy_moved%` for every species. (`soil_moved = 0.00%` on all 10 cases: `cherry s9`, `pine s12`, `mandarin s9`, `pilea s9`, `aloe s6`, `lavender s6`, `snake s6`, `cactus s6`, `cactus s5`, `cherry s3`.)
- [x] **3.3:** Visually inspect `all8_web_stress_heatmap.png` via `read_file` to verify zero trunk splits, zero soil sway on poke, and cactus flower-only motion across all 8 species. (Verified: all woody trunks 100% anchored with zero split, all 10 soils 0.00% static, `cactus s5` top bud & `cactus s6` 3 pink flowers moving while green body stays 100% static.)
