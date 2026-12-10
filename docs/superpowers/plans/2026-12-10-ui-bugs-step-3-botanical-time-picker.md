# Botanical Styled Time Picker Dialog (Step 3) — Plan

> **For agentic workers:** REQUIRED SUB-SKILL: `using-superpowers`, `systematic-debugging`, `writing-plans`, `executing-plans`, `verification-before-completion`.

**Goal:** Replace the default pointy Android framework `android.app.TimePickerDialog` in `BioTimeField` with a custom organic HabiTree-themed Compose dialog matching the app's soft botanical palette, rounded `bioShape` corners, and `BioButton` controls.

## Checklist

- [x] **3.1 (Android — `core-ui/src/main/java/com/mamxanh/app/core/components/design/BioDateInputs.kt`):**
  - Replace `android.app.TimePickerDialog` in `BioTimeField` with a custom `@OptIn(ExperimentalMaterial3Api::class)` Compose `Dialog` (`BioTimePickerDialog`) using `rememberTimePickerState(initialHour = hour, initialMinute = minute, is24Hour = true)` and Material3 `TimePicker` styled with `TimePickerDefaults.colors(...)` mapped directly to `bp.bg`, `bp.surface`, `bp.soft`, `bp.accent`, `bp.deep`, `bp.ink`, `bp.muted`, and `bp.line`.
  - Wrap inside a soft `bioShape(AppRadii.VALUE_26)` container with `bp.bg` background, white hairline border, `Bt(title)` header, and bottom action row (`BioTextAction` for Clear + `BioButton` secondary Cancel + `BioButton` primary Confirm using existing `R.string.copy_xoa_57435a`, `R.string.copy_huy_74fcd3`, `R.string.copy_xac_nhan_1503b0`).
- [ ] **3.2 (Verification & Release):** Run `tools/localization` (`18/18 OK`), single-worker Gradle (`ktlintFormat`, `ktlintCheck`, `verifyArchitecture`, unit tests including `PurchaseQuantityInputTest`, `:app:lintDebug`, `:app:assembleDebug`, `:app:assembleFullAccess`), `apksigner`, `zipalign`, stop idle Gradle daemon, commit & push on `y-tuong/quangtri`, publish the single newest GitHub release (`REMAINING_COUNT=1`).
