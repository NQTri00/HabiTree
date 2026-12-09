# Shop & Decoration Item Artwork — Step 3: Build, Live Visual Inspection & GitHub Release

> **For agentic workers:** REQUIRED SUB-SKILL: `using-superpowers`, `verification-before-completion`. Follow `AGENTS.md` strictly.

**Goal:** Verify all 10 custom shop care & decoration artworks visually on Android (`Tiệm → Chăm sóc`, `Tiệm → Phụ kiện`, and Accessory Modal) with full Gradle + localization checks, commit & push on `y-tuong/quangtri`, and publish the single newest GitHub release (`REMAINING_COUNT=1`).

## Checklist

- [x] **3.1 (Localization & Full Single-Worker Gradle Suite):** Verified `FreeRAM_MB=7161/16065`, `tools/localization` `18/18 OK` (`1.219s`), single-worker Gradle `ktlintFormat`, `ktlintCheck`, `verifyArchitecture`, `:app:lintDebug`, `:core-domain:test`, `:core-data:test`, `:app:testDebugUnitTest`, `:shared:testAndroidHostTest`, `:app:assembleDebug`, `:app:assembleFullAccess` (`BUILD SUCCESSFUL in 1m 17s`), both APKs `apksigner v2=true exit=0` & `zipalign exit=0`.
- [x] **3.2 (Live `Small_Phone` Visual Verification):** Visually verified all 10 custom artworks on `Small_Phone` across `art2_shop_care_top.png` (4 watering cans), `art2_shop_care_bottom.png` (3 fertilizer pouches), `art3_shop_accessories.png` (ribbon bow, flower wreath, garden lantern), `art3_accessory_modal.png`, and `art3_care_modal.png`.
- [x] **3.3 (Git Commit, Push & Single GitHub Release):** Commit & push on `y-tuong/quangtri`, publish single newest GitHub release with both verified APKs, delete superseded `android-perf-coin-theme-bd90596` release & tag, confirm `REMAINING_COUNT=1`.
