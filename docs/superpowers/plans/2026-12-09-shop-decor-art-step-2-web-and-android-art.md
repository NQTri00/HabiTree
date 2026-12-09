# Shop & Decoration Item Artwork — Step 2: Implement Balanced Duotone Botanical Art on Web First, Then Android

> **For agentic workers:** REQUIRED SUB-SKILL: `using-superpowers`, `ui-ux-pro-max`, `design`, `executing-plans`, `verification-before-completion`. Follow `AGENTS.md` strictly.

**Goal:** Design and wire custom, crisp, balanced (`soft-ui-evolution` layered duotone botanical vector) artwork for all 7 shop care items and all 3 tree decorations — FIRST in `E:\Workspace\mamxanh-redesign`, THEN in Android `core-ui` + `tree` + `app`.

## Checklist

- [x] **2.1 (Web Prototype First — `E:\Workspace\mamxanh-redesign`):** Add `bioItemArt(id)` SVG vector illustrations (`viewBox="0 0 64 64"`) in `E:\Workspace\mamxanh-redesign\bio.js` for all 7 care items (`can_basic`, `can_copper`, `can_silver`, `can_gold`, `fertilizer`, `fertilizer_rich`, `fertilizer_premium`) and all 3 tree decorations (`tree_ribbon`, `tree_flowers`, `tree_lantern`), wire into Shop/Inventory/Accessory cards, and run `package-html.py`.
- [x] **2.2 (Android Core Artwork — `core-ui`):** Create `core-ui/src/main/java/com/mamxanh/app/core/components/design/BioShopItemArtwork.kt` with matching `Canvas` layered botanical vector illustrations (soft ground shadow, 2-tone fill, rounded 1.8dp stroke, warm highlight, tier accent) for all 10 items + `@Preview` gallery showing all 10 items together.
- [x] **2.3 (Wire Across Android UI):**
  - `core-ui/.../BioProductCards.kt`: render `BioShopItemArtwork(id, Modifier.size(AppDimensions.Dp64))` inside `BioProductCard` (non-seed care items) and `BioAccessoryCard` (tree decorations).
  - `tree/.../detail/BioTreeScreen.kt`: render `BioShopItemArtwork(p.id, Modifier.size(AppDimensions.Dp24))` in the Care tab fertilizer rows.
  - `tree/.../accessory/BioAccessoryDialog.kt`: render `BioShopItemArtwork(id, Modifier.size(AppDimensions.Dp76))` in the accessory purchase/equip modal header.
