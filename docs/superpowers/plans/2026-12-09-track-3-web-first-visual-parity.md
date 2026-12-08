# Track 3: Web-First UI/UX Update & Full Visual Parity Implementation Plan

> **For agentic workers:** Follow `AGENTS.md`, `ui-ux-pro-max`, `compose-preview`, and `verification-before-completion`. Update every `- [ ]` checkbox immediately after completing each step.

**Goal:** Synchronize `E:\Workspace\mamxanh-redesign` web prototype with the Track 2 multi-component coherent plant motion & 63-stage matted assets, render fresh browser screenshots and fresh Android Compose preview PNGs of the real composables, visually inspect and fix any layout/rendering parity gaps side-by-side (`Job 4` / `V02`), verify with full Gradle + emulator suites, and publish the final Track 3 GitHub APK release (deleting the superseded Track 2 release).

**Architecture:** Web-first source of truth in `E:\Workspace\mamxanh-redesign` (`plant-motion.js`, `bio.js`, `package-html.py` -> `mamxanh-redesign.html`), paired with Android Jetpack Compose previews rendered via `android preview render` against `:app@debug` / feature modules, keeping bundled font fallback (Consolas awaits licensed `.ttf` files per `docs/bio-parity/CONSOLAS.md`).

---

### Task 1: Web-First Plant Motion, Offline Packaging & Fresh Browser Screenshots

**Files:**
- Modify: `E:\Workspace\mamxanh-redesign\plant-motion.js`
- Modify: `E:\Workspace\mamxanh-redesign\bio.js`
- Modify: `E:\Workspace\mamxanh-redesign\package-html.py`
- Output: `E:\Workspace\mamxanh-redesign\mamxanh-redesign.html`, `E:\Workspace\mamxanh-redesign\evidence\track3-web\*.png`

- [x] **Step 1:** Upgrade `E:\Workspace\mamxanh-redesign\plant-motion.js` to the Track 2 coherent multi-component feathered-mask motion engine (early stages rigid soil-line sway with zero horizontal stretch + upper-leaf flex; mature stages anatomy-matched `0/4/5` components with coherent small phase lags `0.04..0.24s` and feathered radial-gradient masks — zero detached static tips).
- [x] **Step 2:** Update `E:\Workspace\mamxanh-redesign\bio.js` so `bioPlantSpecimen(t)` passes `data-stage` and `data-max-stage`, resolves `window.EMBEDDED_ASSETS[src] || src`, and renders distinct per-stage matted artwork on Species stage cards.
- [x] **Step 3:** Update `E:\Workspace\mamxanh-redesign\package-html.py` to embed `assets/plant_growth/*/*.png` recursively, run `python package-html.py`, and verify standalone HTML packaging succeeds. *(15,927,908 bytes; 76 embedded images.)*
- [x] **Step 4:** Render fresh Playwright/Chrome browser screenshots (`414×896` phone viewport) of Home, Tree Detail, Garden, Species, Encyclopedia, Shop, Tasks, Stats, Focus, Settings, and key popups into `E:\Workspace\mamxanh-redesign\evidence\track3-web\`, and visually inspect them with `read_file`. *(10/10 captured with zero overflow/JS errors; caught & fixed Garden/Shop/Encyclopedia using old SVGs instead of matted stage artwork.)*

---

### Task 2: Fresh Android Compose Previews & Side-by-Side Visual Parity (`Job 4` / `V02`)

**Files:**
- Inspect/Render: Real Android Bio `@Preview` composables across `:app`, `:home`, `:tree`, `:garden`, `:shop`, `:tasks`, `:stats`, `:settings`, `:core-ui`
- Output: `E:\Workspace\habitree-architecture-evidence\track3-compose-previews\*.png`

- [x] **Step 1:** List and select the real Android Bio `@Preview` FQNs covering Home, Tree Detail, Garden, Species, Encyclopedia, Shop, Tasks, Stats, Focus, Settings, and Popups. *(Selected 12 real `com.mamxanh.app.presentation.bio.previews.*` FQNs.)*
- [x] **Step 2:** Render fresh Android Compose preview PNGs sequentially via `D:\Program Files\AndroidCLI\android.cmd preview render` (with `E:` temp/cache paths, monitoring memory/disk). *(12/12 rendered cleanly in 1m 4s into `E:\Workspace\habitree-architecture-evidence\track3-compose-previews\`.)*
- [x] **Step 3:** Visually inspect every fresh Android Compose preview PNG directly side by side against the corresponding fresh `E:\Workspace\mamxanh-redesign\evidence\track3-web\` browser screenshot using `read_file`. *(All 12 previews inspected side-by-side; Home/Tree/Species/Encyclopedia/Shop/Tasks/Stats/Focus/Settings/SeedBuy aligned; caught 2 stage-artwork parity gaps in Garden plot cards and Tree Picker rows showing mature stage instead of `tree.stage`.)*
- [x] **Step 4:** Fix any visible layout, spacing, clipping, wrapping, or plant-rendering parity discrepancies found in Step 3 (updating web first if design-side, Android if parity-side), then re-render and visually re-verify every modified preview PNG. *(Fixed Garden plot cards and Home tree picker rows on both web and Android to render each tree's live `stage`; re-rendered and visually verified both PNGs.)*

---

### Task 3: Full Track 3 Verification, Docs Closure & Final GitHub APK Release

**Files:**
- Modify: `docs/android-migration-plan.md`
- Modify: `docs/android-architecture-migration.md`

- [x] **Step 1:** Run `tools/localization` 18/18 tests and consolidated single-worker Gradle verification (`ktlintFormat`, `ktlintCheck`, `verifyArchitecture`, `:app:lintDebug`, `:core-domain:test`, `:core-data:test`, `:app:testDebugUnitTest`, `:shared:testAndroidHostTest`, and all 5 APK assemblies). *(18/18 OK in 1.10s; Gradle BUILD SUCCESSFUL in 3m 2s, 1,497 tasks.)*
- [x] **Step 2:** Stop Gradle daemons, boot `Small_Phone -memory 2048` at `720×1600`, run 130 `:core-storage` SQLite tests + 47 `:app` verification tests + cold launches of Debug & Full Access APKs, and shut down the emulator cleanly. *(130/130 SQLite OK; 47/47 app cases OK; Debug & Full Access cold launches Status ok; emulator stopped.)*
- [x] **Step 3:** Update `docs/android-migration-plan.md` (check off `Job 4` / `V02` with fresh Track 3 visual & emulator evidence; keep `M05`/`M06` explicitly documented as externally blocked) and `docs/android-architecture-migration.md`.
- [x] **Step 4:** Commit, push on `y-tuong/quangtri`, publish the final Track 3 GitHub APK release with both verified APKs, and delete the superseded Track 2 GitHub release + tag.
