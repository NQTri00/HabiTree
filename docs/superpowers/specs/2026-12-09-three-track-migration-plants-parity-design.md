# HabiTree 3-Track Execution Design (Migration, Plant Growth & Motion, Web-First Visual Parity)

**Date:** 2026-12-09  
**Branch:** `y-tuong/quangtri`  
**Scope:** Android + KMP (`E:/Workspace/thuc-tap-sinh`), Plant Pipeline (`E:/Workspace/plant-growth-layers`), Web Design Source of Truth (`E:/Workspace/mamxanh-redesign`). iOS is out of scope.

## Intent & Goals

Execute three sequential, fully verified tracks without skipping a single `.md` document in the repository or workspace:

1. **Track 1 — Complete Android Architecture Migration (No UI Check)**
   - Read every `.md` document under `.agent/` and `docs/` (and any other repo `.md` files).
   - Audit every file, module, package, Gradle wiring, DI binding, navigation entry, localization file, and networking/storage boundary against the documented rules.
   - Migrate any remaining non-compliant files/modules using the Superpowers workflow.
   - Keep externally blocked items (`M05` remote repo/Maven publication credentials, `M06` real backend endpoint/TLS pins) explicitly documented as blocked where external inputs are unavailable, while completing everything actionable locally.
   - Skip UI visual parity checks in Track 1.
   - Exit gate: full Gradle verification (`ktlintCheck`, `verifyArchitecture`, `lintDebug`, unit tests, all APK assemblies) + full local Android 15 emulator instrumentation suite (all 47 app + 130 SQLite tests) + commit, push, and GitHub APK release.

2. **Track 2 — Plant Growth Artwork & Motion System**
   - Read every `.md` document specifying tree species, growth stage counts, and tree context — do **not** hardcode 4 stages; obey the exact stage count and context documented for each species.
   - Wire in remaining species (including `work/plant_7` from `E:/Workspace/plant-growth-layers`) and roll out matted transparent artwork across all plant surfaces (Home, Garden, Tree Detail, Shop, Encyclopedia).
   - Implement lightweight matted PNGs + native Compose physics (per-species sway/breathing/pendulum/static, breeze/gusts, tap-to-poke spring, smooth crossfade/scale stage transitions, `Reduced Motion` aware) and preserve `LocalInspectionMode` preview support.
   - Exit gate: verify plant renders + full Gradle verification + full local Android 15 emulator instrumentation suite + commit, push, and GitHub APK release.

3. **Track 3 — Web-First UI/UX Update & Full Visual Parity (`Job 4` / `V02`)**
   - Update `E:/Workspace/mamxanh-redesign` first with Track 2's matted plant artwork and any open UI audit fixes, run `package-html.py`, and visually inspect browser screenshots.
   - Sync Android Compose screens/popups to `mamxanh-redesign` and close full `Job 4` / `V02` side-by-side visual parity (`android preview render` PNGs vs. browser screenshots). Keep bundled font fallback (noting Consolas awaits licensed `.ttf` files per `docs/bio-parity/CONSOLAS.md`).
   - Exit gate: verified side-by-side visual parity + full Gradle verification + full local Android 15 emulator instrumentation suite + commit, push, and final GitHub APK release.

## Approaches Considered

- **Chosen (Sequential 3-Track with Full Verification & Release per Track):** Keeps architecture migration, plant artwork/motion, and web-first visual parity cleanly separated, reviewable, and backed by full Gradle + Android 15 emulator evidence and a GitHub APK release at each milestone.
- **Rejected (Single Monolithic Pass):** Mixes architectural moves with plant assets and UI parity changes, making regressions harder to isolate and violating the staged release checkpoints.
- **Rejected (Multi-frame Optical-Flow Sprite Sequences or WebView on Android for Track 2):** Bloats APK size or breaks Compose Preview fidelity compared to lightweight matted PNGs + native Compose physics.

## Constraints

- Keep all task files, build caches, and temporary artifacts on `E:` or permitted `D:` paths (never `C:`).
- Monitor RAM and `E:` disk latency; run Gradle builds, emulator tests, and Compose preview batches sequentially.
- Keep APK binaries out of Git history; attach verified APKs to GitHub releases.
