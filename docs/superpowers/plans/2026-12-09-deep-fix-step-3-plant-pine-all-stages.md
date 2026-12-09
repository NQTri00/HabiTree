# Deep Fix — Step 3: Plant #2 — Pine (`pine`, stages 1–12) Phase-by-Phase & Stage-by-Stage Audit

> **For agentic workers:** REQUIRED SUB-SKILL: `using-superpowers`, `systematic-debugging`, `writing-plans`, `executing-plans`, `plant-growth-layers`, `verification-before-completion`. Follow `AGENTS.md` strictly.

**Goal:** Audit **EVERY SINGLE STAGE (`s1..s12`)** of `pine` (Thông xanh biếc) at peak `+2.5x` and `-2.5x` wind + `staticBase` alone, fixing any chopped sprout/stem/trunk or detached static background part phase-by-phase.

**Files:**
- Modify: `E:\Workspace\mamxanh-redesign\plant-motion.js` (`pine` profile)
- Output: `E:\Workspace\plant-growth-layers\work\motion_audit\per_plant\pine_all12_stages_audit.png`

## Checklist

- [x] **3.1:** Render `pine_all12_stages_audit.png` (`staticBase` | `peak +2.5x` | `peak -2.5x` for all 12 stages `s1..s12`) and visually inspect EVERY stage via `read_file`.
- [x] **3.2:** Fix every early/mid/mature stage defect found (zero chopped sprout/stem/trunk at `2.5x` wind, zero static background ghosts, zero soil sway) in `plant-motion.js`. (Removed `early_needles` chop on `s1..s4` with `comps: []` and `soilY = 0.76`; added dedicated `max: 6` phase for `s5..s6` so all 12 stages have unbroken trunks and zero static needle ghosts.)
- [x] **3.3:** Re-render `pine_all12_stages_audit.png` and visually inspect via `read_file` confirming all 12 stages `s1..s12` pass cleanly.
