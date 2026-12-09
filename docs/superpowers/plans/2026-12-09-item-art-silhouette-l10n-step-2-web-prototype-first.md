# Real Item Art, Silhouette Anchors & Web L10n — Step 2: Update Web Prototype (`mamxanh-redesign`) First

> **For agentic workers:** REQUIRED SUB-SKILL: `using-superpowers`, `ui-ux-pro-max`, `executing-plans`, `verification-before-completion`. Follow `AGENTS.md` strictly.

**Goal:** Update `E:\Workspace\mamxanh-redesign` FIRST (per web-first UI workflow) with:
1. Real illustrated 384×384 transparent PNGs (`assets/shop_items/<id>.png`) sized generously inside Shop/Inventory/Accessory/Modal boxes (replacing SVG icons).
2. Proper silhouette shadow behavior:
   - Remove dark full-grown shadow behind growing trees on Home/Tree Detail (if any).
   - Encyclopedia / Collection (`Bách thảo` & Species Detail): undiscovered species AND unreached growth stages display a dark silhouette anchor of the actual plant/stage!
   - Shop Seeds (`Tiệm → Hạt giống`): seed cards display the **Stage 1 sapling** in front of the **dark silhouette shadow of the full-grown plant**!
3. English localization fixes on web:
   - Template tasks & seeded default tasks localize cleanly to English when language is `en` (while user-created custom tasks keep the exact text the user entered!).
   - Plant names in Garden and Home localize to English species names when language is `en` (while custom user nicknames are preserved!).
4. Repackage standalone HTML via `package-html.py` (ensuring `assets/shop_items/*.png` are embedded into `window.EMBEDDED_ASSETS`).

## Checklist

- [x] **2.1:** Inspect `package-html.py`, `app.js` (seed/product cards, encyclopedia, species, tasks/templates, plant names), and `bio.css` / `styles.css` (`.product-icon`, `.accessory-preview`, silhouette styles).
- [x] **2.2:** Update `bio.js` + `app.js` + CSS so `bioItemArt(id)` renders `<img class="item-art" src="...">` from `assets/shop_items/<id>.png` filling the card generously (no SVG!).
- [x] **2.3:** Update Shop Seeds (`sapling` + full-grown dark silhouette behind) and Collection / Encyclopedia / Species (dark silhouette anchor for undiscovered plants and unreached stages) in `app.js` / `bio.js` / CSS.
- [x] **2.4:** Fix English localization in `app.js` / `bio.js` for template tasks, seeded default tasks (leaving user-created custom tasks unchanged), and default plant names in Home & Garden.
- [x] **2.5:** Run `package-html.py` and verify all 10 `assets/shop_items/*.png` are embedded cleanly.
