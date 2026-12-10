# Shop Quantity Input Fix (Step 1) — Plan

> **For agentic workers:** REQUIRED SUB-SKILL: `using-superpowers`, `systematic-debugging`, `writing-plans`, `executing-plans`, `verification-before-completion`.

**Goal:** Fix the bug where deleting `"1"` in the Shop purchase quantity input immediately re-inserts `"1"`, causing typing `"5"` to become `"51"` on both Web (`E:\Workspace\mamxanh-redesign`) and Android (`E:\Workspace\thuc-tap-sinh`).

## Checklist

- [x] **1.1 (Web — `E:\Workspace\mamxanh-redesign\app.js`):** In the `[data-purchase]` `input` handler, allow an empty string `""` while the user is typing (do not re-render the sheet on `input` when empty, and update totals/button state cleanly without clobbering the input's text/caret). Clamp to `1..99` on `change`/`blur`.
- [x] **1.2 (Android — `shop/src/main/java/com/mamxanh/app/feature/shop/presentation/ui/shop/BioPurchaseBody.kt`):** Maintain a local `draft` string in `BioPurchaseQuantity` synced with external `quantity` changes (`−`/`+` buttons). Allow `draft = ""` while editing so deleting `"1"` leaves the field empty and typing `"5"` yields `"5"` (never `"51"`). Filter to digits (max 2 chars, `1..99`) and restore `quantity.toString()` on focus loss if empty.
- [x] **1.3 (Unit test):** Add a pure helper `parsePurchaseQuantityInput(raw: String)` and unit tests in `app/src/test/java/com/mamxanh/app/feature/shop/presentation/ui/shop/PurchaseQuantityInputTest.kt` proving `"" -> null` (stays empty), `"5" -> 5`, `"0" -> 1`, `"120" -> 99`, `"5a" -> 5`.
