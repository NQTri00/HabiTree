# Deep Fix — Step 8: Plant #7 — Snake (`snake`, stages 1–6) Phase-by-Phase & Stage-by-Stage Audit

> **For agentic workers:** REQUIRED SUB-SKILL: `using-superpowers`, `systematic-debugging`, `writing-plans`, `executing-plans`, `plant-growth-layers`, `verification-before-completion`. Follow `AGENTS.md` strictly.

**Goal:** Audit **EVERY SINGLE STAGE (`s1..s6`)** of `snake` (Lưỡi hổ xanh) at peak `+2.5x` and `-2.5x` wind + `staticBase` alone, fixing any chopped sprout/blade or detached static background part phase-by-phase.

**Files:**
- Modify: `E:\Workspace\mamxanh-redesign\plant-motion.js` (`snake` profile)
- Output: `E:\Workspace\plant-growth-layers\work\motion_audit\per_plant\snake_all6_stages_audit.png`

## Checklist

- [x] **8.1:** Render `snake_all6_stages_audit.png` (`staticBase` | `peak +2.5x` | `peak -2.5x` for all 6 stages `s1..s6`) and visually inspect EVERY stage via `read_file`.
- [x] **8.2:** Fix every early/mid/mature stage defect found (zero chopped sprout/blade at `2.5x` wind, zero static background ghosts, zero soil sway) in `plant-motion.js`. (All 6 stages already clean: `s1..s2` unbroken `comps: []`, `s3..s6` anchored basal core with zero chopped blades and zero static ghosts.)
- [x] **8.3:** Re-render `snake_all6_stages_audit.png` and visually inspect via `read_file` confirming all 6 stages `s1..s6` pass cleanly.
