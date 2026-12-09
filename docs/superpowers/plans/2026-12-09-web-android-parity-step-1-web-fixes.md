# Web & Android Parity Fixes — Step 1: Web Prototype (`mamxanh-redesign`)

> **For agentic workers:** REQUIRED SUB-SKILL: `using-superpowers`, `executing-plans`, `verification-before-completion`. Follow `AGENTS.md` strictly (web-first workflow).

**Goal:** Fix all reported web prototype UI & data issues in `E:\Workspace\mamxanh-redesign` and verify visually via headless Edge before aligning Android.

## Checklist

- [x] **1.1:** Fix Garden screen concatenated `"WateredPremium fertilizer is active"` / `"Đã tướiPhân cao cấp đang có tác dụng"` by setting `.plot > small { display: block; }` in `bio-theme.css`.
- [x] **1.2:** Make fertilizers in Inventory → Tools unclickable in `bio.js` (`bioInventory`) and `app.js` (`inventory`) by rendering them as non-interactive `<div class="product product-static">` (no `data-act`, no click popup).
- [x] **1.3:** Use `seedPreviewMarkup(item)` (Stage 1 sprout + blurred full-grown shadow) for Inventory → Seeds in `bio.js` (`bioInventory`) and `app.js` (`inventory`).
- [x] **1.4:** Fix Plant Guide (`Bách thảo`) → Collection Milestones `"n/m"` vertical alignment in `app.js` (`encyclopedia`) and `bio-theme.css` (title takes flex space, `"n/m"` sits in a fixed-width right-aligned column, check icon in a fixed trailing slot).
- [x] **1.5:** Remove `monstera` and `ficus` (no growth artwork/animation) from `catalog.js` and `app.js` (`fresh()`), configure `succulent` as the 0-price 1-stage 5-minute test anchor plant, and update onboarding starter seeds to `['snake', 'aloe', 'lavender']`.
- [x] **1.6:** Run `package-html.py` and visually inspect headless Edge screenshots of Garden, Inventory (Seeds & Tools), and Encyclopedia (Collection Milestones).
