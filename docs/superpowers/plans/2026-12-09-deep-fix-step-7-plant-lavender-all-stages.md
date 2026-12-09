# Deep Fix — Step 7: Plant #6 — Lavender (`lavender`, stages 1–6) Phase-by-Phase & Stage-by-Stage Audit

> **For agentic workers:** REQUIRED SUB-SKILL: `using-superpowers`, `systematic-debugging`, `writing-plans`, `executing-plans`, `plant-growth-layers`, `verification-before-completion`. Follow `AGENTS.md` strictly.

**Goal:** Audit **EVERY SINGLE STAGE (`s1..s6`)** of `lavender` (Oải hương tím) at peak `+2.5x` and `-2.5x` wind + `staticBase` alone, fixing any chopped sprout/stem/flower spike or detached static background part phase-by-phase.

**Files:**
- Modify: `E:\Workspace\mamxanh-redesign\plant-motion.js` (`lavender` profile)
- Output: `E:\Workspace\plant-growth-layers\work\motion_audit\per_plant\lavender_all6_stages_audit.png`

## Checklist

- [x] **7.1:** Render `lavender_all6_stages_audit.png` (`staticBase` | `peak +2.5x` | `peak -2.5x` for all 6 stages `s1..s6`) and visually inspect EVERY stage via `read_file`.
- [x] **7.2:** Fix every early/mid/mature stage defect found (zero chopped sprout/stem/spike at `2.5x` wind, zero static background ghosts, zero soil sway) in `plant-motion.js`. (Removed `early_tuft` chop on `s1..s2` with `comps: []`; `s3..s6` clean with zero chopped spikes and zero static ghosts.)
- [x] **7.3:** Re-render `lavender_all6_stages_audit.png` and visually inspect via `read_file` confirming all 6 stages `s1..s6` pass cleanly.
