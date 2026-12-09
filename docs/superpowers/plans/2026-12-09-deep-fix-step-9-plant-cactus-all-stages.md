# Deep Fix — Step 9: Plant #8 — Cactus (`cactus`, stages 1–6) Phase-by-Phase & Stage-by-Stage Audit

> **For agentic workers:** REQUIRED SUB-SKILL: `using-superpowers`, `systematic-debugging`, `writing-plans`, `executing-plans`, `plant-growth-layers`, `verification-before-completion`. Follow `AGENTS.md` strictly.

**Goal:** Audit **EVERY SINGLE STAGE (`s1..s6`)** of `cactus` (Xương rồng hoa) at peak `+2.5x` and `-2.5x` wind + `staticBase` alone, confirming stages `1..4` are 100% static, stage `5` moves ONLY its top pink bud (green body static), and stage `6` moves ONLY its 3 pink flowers (green body static, zero petal halos).

**Files:**
- Modify: `E:\Workspace\mamxanh-redesign\plant-motion.js` (`cactus` profile if any stage needs tuning)
- Output: `E:\Workspace\plant-growth-layers\work\motion_audit\per_plant\cactus_all6_stages_audit.png`

## Checklist

- [x] **9.1:** Render `cactus_all6_stages_audit.png` (`staticBase` | `peak +2.5x` | `peak -2.5x` for all 6 stages `s1..s6`) and visually inspect EVERY stage via `read_file`.
- [x] **9.2:** Fix any defect found in `plant-motion.js` (if any) and re-render `cactus_all6_stages_audit.png`. (All 6 stages already clean: `s1..s4` 100% static; `s5` top bud only; `s6` 3 flowers only, zero petal halos.)
- [x] **9.3:** Visually confirm all 6 stages `s1..s6` pass cleanly via `read_file`.
