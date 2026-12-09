# Web Prototype English Popups, Toasts & Language Gate Fixes — Plan

> **For agentic workers:** REQUIRED SUB-SKILL: `using-superpowers`, `systematic-debugging`, `executing-plans`, `verification-before-completion`. Follow `AGENTS.md` strictly.

**Goal:** Eliminate every remaining Vietnamese popup, modal button, toast notification, error banner, and route-gated language fallback in `E:\Workspace\mamxanh-redesign` when language is set to English (`en`).

## Checklist

- [x] **1.1:** Remove partial route allowlists in `showSheet()`, `shopLanguage()`, `homeLanguage()`, and `treeLanguage()` so all modals/sheets/popups always honor `settingsLanguage()` regardless of which route opened them.
- [x] **1.2:** Localize all remaining hardcoded Vietnamese strings in popups, dialogs, toasts, and banners in `app.js` and `bio.js`:
  - `showSheet` / `confirmDialog` default button label (`Confirm` / `Xác nhận`), `notify` close aria-label, `treeAccessory` label/title.
  - `sell` / `remove-tree` popup (`localizedTreeName`, uncapped full sale price).
  - `complete`, `water`, `fertilize`, `retry`, `refresh`, `memory-related`, `confirm-unlock`, `confirm-water-all`, `plant-form`, `bio-pin`, `bio-accessory-use`, `bio-buy-plant`, `bio-buy-equip`.
  - Add `'Oải hương dịu'` to `defaultSeededTreeNames.lavender` so `bioFresh()` lavender translates to `Purple lavender`.
  - Move English loading/error banner localization in `bio.js` `render()` outside `if (route === 'shop')` so it applies to all routes.
- [x] **1.3:** Run `package-html.py`, verify with an automated Node/Edge check in `en` mode that popups (Tree Picker, Seed Purchase, Care Purchase, Accessory Sheet, Water All, Sell/Remove Tree) contain ZERO Vietnamese text, and commit the plan file.
