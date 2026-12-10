# Garden Slot Card Alignment & Dashed Box Fix (Step 2) — Plan

> **For agentic workers:** REQUIRED SUB-SKILL: `using-superpowers`, `systematic-debugging`, `writing-plans`, `executing-plans`, `verification-before-completion`.

**Goal:** Align the artwork box and text horizontally across adjacent planted and unplanted Garden slot cards, and prevent the `"02"` plot number from overlapping the dashed border box in unplanted slots on both Web (`E:\Workspace\mamxanh-redesign`) and Android (`E:\Workspace\thuc-tap-sinh`).

## Checklist

- [x] **2.1 (Web — `E:\Workspace\mamxanh-redesign\bio-theme.css`):** Ensure `.plot` uses consistent flex column layout with `.plot-number` above the `120px` `.plot-media` / `.plot-art` box, identical top/bottom spacing between planted and unplanted cards, and zero overlap with `.plot-art`'s dashed border. Run `package-html.py` and visually inspect `#garden` in headless Edge.
- [x] **2.2 (Android — `garden/src/main/java/com/mamxanh/app/feature/garden/presentation/ui/garden/BioGardenScreen.kt`):**
  - Remove `if (t == null) { Spacer(Modifier.weight(1f)) }` and the bottom `Spacer(Modifier.weight(1f))` that shifted unplanted slots vertically out of alignment.
  - Place the plot number (`01`, `02`, ...) in normal column flow ABOVE the artwork box (with `AppDimensions.Dp6` gap, matching web; transparent placeholder height on locked "Add plot" card so even the locked card aligns cleanly!) so it NEVER sits on top of the dashed box line.
  - Use the exact same artwork box height (`GardenTokens.PlotArtworkHeight = AppDimensions.Dp120`) and the exact same title top gap (`GardenTokens.PlotNameTopGap = AppDimensions.Dp10`) for BOTH planted and unplanted slots so boxes and titles align horizontally across adjacent cards.
