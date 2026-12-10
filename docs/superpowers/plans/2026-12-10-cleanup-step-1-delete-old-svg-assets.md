# Delete All Old SVG Assets (Step 1) — Plan

> **For agentic workers:** REQUIRED SUB-SKILL: `using-superpowers`, `systematic-debugging`, `writing-plans`, `executing-plans`, `verification-before-completion`.

**Goal:** Delete all 7 legacy `species_*.svg` files from `E:\Workspace\mamxanh-redesign\assets\`, remove `.svg` references from `app.js` and `package-html.py`, and verify zero `.svg` asset files remain across both `E:\Workspace\mamxanh-redesign\assets` and `E:\Workspace\thuc-tap-sinh`.

## Checklist

- [x] **1.1:** Delete all 7 old SVG files in `E:\Workspace\mamxanh-redesign\assets\`: `species_aloe.svg`, `species_cactus.svg`, `species_ficus.svg`, `species_lavender.svg`, `species_monstera.svg`, `species_pilea.svg`, `species_snake.svg`.
- [x] **1.2:** Update `E:\Workspace\mamxanh-redesign\app.js` (`art()` fallback no longer references `assets/species_${id}.svg`) and `E:\Workspace\mamxanh-redesign\package-html.py` (embed `.png` assets only, removing `.svg`).
- [x] **1.3:** Run `package-html.py` and verify: (1) `assets/` has `0` `.svg` files, (2) `mamxanh-redesign.html` has `0` embedded `.svg` entries (`79` PNG images instead of `86`).
