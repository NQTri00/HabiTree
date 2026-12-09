# Deep Fix — Step 2: Plant #1 — Cherry (`cherry`, stages 1–9) Phase-by-Phase & Stage-by-Stage Audit

> **For agentic workers:** REQUIRED SUB-SKILL: `using-superpowers`, `systematic-debugging`, `writing-plans`, `executing-plans`, `plant-growth-layers`, `verification-before-completion`. Follow `AGENTS.md` strictly.

**Goal:** Audit **EVERY SINGLE STAGE (`s1..s9`)** of `cherry` (Đào hồng xuân) at peak `+2.5x` and `-2.5x` wind + `staticBase` alone, fixing any chopped sprout/stem/trunk or detached static background part phase-by-phase (`early`, `mid`, `mature`).

**Files:**
- Modify: `E:\Workspace\mamxanh-redesign\plant-motion.js` (`cherry` profile)
- Output: `E:\Workspace\plant-growth-layers\work\motion_audit\per_plant\cherry_all9_stages_audit.png`

## Checklist

- [x] **2.1:** Render `cherry_all9_stages_audit.png` (`staticBase` | `peak +2.5x` | `peak -2.5x` for all 9 stages `s1..s9`) and visually inspect EVERY stage via `read_file`.
- [x] **2.2:** Fix every early/mid/mature stage defect found (zero chopped sprout/stem/trunk at `2.5x` wind, zero static background ghosts, zero soil sway) in `plant-motion.js`. (Removed `early_crown` chop on `s1..s3` with `comps: []` and `soilY = 0.78`; tightened `mid_crown` and `mat_upper_left`/`mat_crown` so `s4..s9` trunks stay 100% unbroken.)
- [x] **2.3:** Re-render `cherry_all9_stages_audit.png` and visually inspect via `read_file` confirming all 9 stages `s1..s9` pass cleanly.
