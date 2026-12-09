# Deep Fix — Step 4: Plant #3 — Mandarin (`mandarin`, stages 1–9) Phase-by-Phase & Stage-by-Stage Audit

> **For agentic workers:** REQUIRED SUB-SKILL: `using-superpowers`, `systematic-debugging`, `writing-plans`, `executing-plans`, `plant-growth-layers`, `verification-before-completion`. Follow `AGENTS.md` strictly.

**Goal:** Audit **EVERY SINGLE STAGE (`s1..s9`)** of `mandarin` (Quýt nắng) at peak `+2.5x` and `-2.5x` wind + `staticBase` alone, fixing any chopped sprout/stem/trunk or detached static background part phase-by-phase.

**Files:**
- Modify: `E:\Workspace\mamxanh-redesign\plant-motion.js` (`mandarin` profile)
- Output: `E:\Workspace\plant-growth-layers\work\motion_audit\per_plant\mandarin_all9_stages_audit.png`

## Checklist

- [x] **4.1:** Render `mandarin_all9_stages_audit.png` (`staticBase` | `peak +2.5x` | `peak -2.5x` for all 9 stages `s1..s9`) and visually inspect EVERY stage via `read_file`.
- [x] **4.2:** Fix every early/mid/mature stage defect found (zero chopped sprout/stem/trunk at `2.5x` wind, zero static background ghosts, zero soil sway) in `plant-motion.js`. (Removed `early_leaves` chop on `s1..s3` with `comps: []` and `soilY = 0.77`; `s4..s9` trunks 100% unbroken with zero ghosts.)
- [x] **4.3:** Re-render `mandarin_all9_stages_audit.png` and visually inspect via `read_file` confirming all 9 stages `s1..s9` pass cleanly.
