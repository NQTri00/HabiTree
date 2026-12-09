# Garden Plot Card Upper-Right Watered & Fertilized Icon Badges — Plan

> **For agentic workers:** REQUIRED SUB-SKILL: `using-superpowers`, `executing-plans`, `verification-before-completion`. Follow `AGENTS.md` strictly (web-first, visual inspection of rendered Garden screenshot, single newest GitHub release).

**Goal:** Replace the variable-height `"Watered"` / `"Needs water"` / `"Premium fertilizer is active"` text lines at the bottom of Garden plot cards with compact stacked icon badges in the upper-right corner of the plant artwork box (water badge on top when watered; fertilizer badge directly below when fertilized), keeping every Garden card the exact same height and cleanly aligned side-by-side.

## Checklist

- [x] **1.1:** Update `E:\Workspace\mamxanh-redesign\app.js` (`plotCard`) and `bio-theme.css`:
  - Wrap the plant `<img>` in `.plot-media` (`position: relative; height: 120px; ...`) with `.plot-badges` stacked at `top: 6px; right: 6px` (`water` icon badge when watered; `fertilizer` icon badge directly below when fertilized, both with localized `aria-label`/`title`).
  - Remove the bottom `<small>` watered & fertilizer text lines from `plotCard` so every card has identical height.
  - Run `package-html.py` and visually inspect `E:\tmp\web_garden_badges\garden.png` via headless Edge (including a plant with BOTH watered + fertilized to prove uniform card heights!).
- [x] **1.2:** Update Android `garden/.../GardenDisplayTree.kt` (add `val fertilized: Boolean = false`), `garden/.../GardenState.kt` (`fertilized = it.status.fertilizerLabel.isNotBlank()`), and `garden/.../BioGardenScreen.kt`:
  - Place a `Column(Modifier.align(Alignment.TopEnd).padding(AppDimensions.Dp6), verticalArrangement = Arrangement.spacedBy(AppDimensions.Dp4))` inside the plant artwork `Box` showing the `water` badge when `t.watered && !t.dead` and the `fertilizer` badge directly below when `t.fertilized && !t.dead`.
  - Remove the bottom `watered`/`thirsty` text line from `BioGardenScreen.kt` so all Garden cards have uniform height.
- [x] **1.3:** Run `tools/localization` tests (`18/18 OK`), single-worker Gradle `ktlintFormat`, `ktlintCheck`, `verifyArchitecture`, `:app:lintDebug`, unit tests (`:core-domain:test`, `:core-data:test`, `:app:testDebugUnitTest`, `:shared:testAndroidHostTest`), `:app:assembleDebug`, `:app:assembleFullAccess`, `apksigner`, and `zipalign`.
- [x] **1.4:** Commit & push all Step 1–3 + Garden badge changes on `y-tuong/quangtri`, stop idle Gradle daemon, publish the new GitHub release with both verified APKs via `curl.exe --http1.1`, delete superseded release `android-shop-basic-can-b3630d0` + tag, and confirm `REMAINING_COUNT=1`.
