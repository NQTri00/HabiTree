# Remove Basic Can from Shop & Align Spout Direction — Plan

> **For agentic workers:** REQUIRED SUB-SKILL: `using-superpowers`, `executing-plans`, `verification-before-completion`. Follow `AGENTS.md` strictly.

**Goal:**
1. Horizontally flip `can_basic.png` so its spout faces LEFT, matching `can_copper`, `can_silver`, and `can_gold`.
2. Exclude `can_basic` from Shop Care (`Tiệm → Chăm sóc`) on both web (`E:\Workspace\mamxanh-redesign`) and Android (`E:\Workspace\thuc-tap-sinh`), while keeping it in Inventory (`Túi đồ → Dụng cụ`) so players can always equip it back.

## Checklist

- [x] **1.1:** Flip `can_basic.png` horizontally (`FLIP_LEFT_RIGHT`) in both `E:\Workspace\mamxanh-redesign\assets\shop_items\can_basic.png` and `E:\Workspace\thuc-tap-sinh\core-ui\src\main\assets\shop_items\can_basic.png`, and visually inspect the flipped image.
- [x] **1.2:** Filter out `can_basic` in web Shop Care (`bio.js` `bioShop()` and `app.js` `shop()`), run `package-html.py`, and render + visually inspect `shop_care.png` via headless Edge.
- [x] **1.3:** Filter out `can_basic` in Android Shop Care (`LiveShopContent.kt`, `ShopScreen.kt`, `BioShopInventoryContent.kt` `previewShopRouteContent`) while keeping it in Inventory.
- [x] **1.4:** Run `tools/localization` tests (`18/18 OK`), single-worker Gradle `ktlintFormat`, `ktlintCheck`, `verifyArchitecture`, `:app:lintDebug`, unit tests (`:core-domain:test`, `:core-data:test`, `:app:testDebugUnitTest`, `:shared:testAndroidHostTest`), `:app:assembleDebug`, `:app:assembleFullAccess`, `apksigner`, and `zipalign`.
- [x] **1.5:** Commit & push on `y-tuong/quangtri`, stop idle Gradle daemon, publish the new GitHub release with both verified APKs via `curl.exe --http1.1`, delete superseded release `android-smooth-slide-nav-7ae57ed` + tag, and confirm `REMAINING_COUNT=1`.
