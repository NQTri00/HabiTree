# Android architecture migration

The [migration checklist](android-migration-plan.md) records the active Android implementation and verification requirements in the [.agent guide](../.agent/README.md).

## Track 3 web-first visual parity & plant growth closure (2026-12-09)

Completed Track 2 (63 tier-exact matted plant growth PNG stages across Common 6 / Rare 9 / Legendary 12 + anatomy-matched `0/4/5` multi-component coherent motion engine in `:core-ui`, web demos, and `mamxanh-redesign`) and Track 3 (web-first UI sync & side-by-side visual parity):

- **Web prototype (`E:/Workspace/mamxanh-redesign`):** Upgraded `plant-motion.js`, `bio.js`, `app.js`, and `package-html.py` to embed all 63 matted growth stages (`15,928,161` bytes, 76 embedded images) and render live per-stage artwork across Home, Tree, Garden, Species, Encyclopedia, Shop, and Tree Picker. Captured 10 fresh Playwright phone screenshots (`0` overflow/JS errors).
- **Android Compose previews (`Job 4` / `V02`):** Rendered 12 fresh real Bio `@Preview` PNGs via `android preview render` into `E:/Workspace/habitree-architecture-evidence/track3-compose-previews/`, inspected side-by-side against web screenshots, fixed Garden plot cards (`GardenDisplayTree`/`GardenState`/`BioGardenScreen`/`BioGardenTreeRoutes`) and Home tree picker rows (`BioChoice`/`BioTreePickerBody`/`BioPlantingModalContent`) to render each living tree's actual `stage`, and re-rendered/visually verified both updated PNGs. Bundled font fallback is retained (Consolas awaits licensed `.ttf` files per `docs/bio-parity/CONSOLAS.md`).
- **Localization & design-token tests:** `18/18 OK` (1.10s).
- **Consolidated Gradle verification:** `BUILD SUCCESSFUL` in `3m 2s` (1,497 tasks: `ktlintFormat`, `ktlintCheck`, `verifyArchitecture`, `:app:lintDebug`, `:core-domain:test`, `:core-data:test`, `:app:testDebugUnitTest`, `:shared:testAndroidHostTest`, and all 5 APK assemblies).
- **Emulator instrumentation (`Small_Phone -memory 2048`, `720×1600`):** `130/130` `:core-storage` SQLite tests passed; `47/47` `:app` verification tests passed (`23` non-UI + `24/24` isolated `NavigationRestorationTest`); cold launches `Status: ok` for both `app-debug.apk` (`0039cc8900ae9e196faac5a86859c1a4bda8e7ce21694f67b593325a22f727bd`, `2037 ms`) and `app-fullAccess.apk` (`a60904c1453fecb7e5cf8438918dc22fab0fc27fdee79fab535791e18acb5bfb`, `2042 ms`).
- **Remaining externally blocked items:** `M05` (remote split-repo/Maven publication credentials) and `M06` (production backend endpoint/auth/TLS pins).

## Track 1 architecture compliance checkpoint (2026-12-09)

Colocated all 10 standalone `*Preview*.kt` / `*Previews.kt` files across `home`, `tasks`, `garden`, `tree`, `stats`, and `core-ui` into their owning Composable files per `.agent/android/coding-conventions.md` §5, replaced colocated preview literals with semantic tokens and `AppText` keys, and hardened `verifyArchitecture` in `build.gradle.kts` to enforce same-file previews, split MVI contracts, and `internal` `NavKey` declarations. Fixed two live regressions caught by emulator instrumentation: `BioRouteDisplay.kt` (`derivedStateOf` so `NavDisplay` observes `SnapshotStateList` route mutations) and `AppModule.kt` (Koin `factory` bindings for the 6 core domain use cases consumed by `CloudStorageViewModel`).

- **Localization & design-token tests:** 18/18 passed (`OK` in 0.93s).
- **Consolidated Gradle verification:** `BUILD SUCCESSFUL` (1,497 tasks: `ktlintFormat`, `ktlintCheck`, `verifyArchitecture`, `:app:lintDebug`, `:core-domain:test`, `:core-data:test`, `:app:testDebugUnitTest`, `:shared:testAndroidHostTest`, and all 5 APK assemblies).
- **Emulator instrumentation:** 130/130 `:core-storage` SQLite tests passed; 47/47 `:app` verification tests passed (23 non-UI + 24 isolated `NavigationRestorationTest` cases at `720×1600`); both `app-debug.apk` (`1109dd0ce24a862c7d6da56e798b62c0249c93055b7e437929d02e56d7978fc2`) and `app-fullAccess.apk` (`63224a2a771a20fdafe66eeb1c496ec4e184d7f7899c5d9f4a23bd50cfce4476`) cold-launched `Status: ok`.
- **Remaining open items:** `M05` (remote split-repo/Maven publication credentials) and `M06` (production endpoint/auth/TLS pins) remain externally blocked; `Job 4` / `V02` visual parity is scheduled for Track 3.

## Latest published checkpoint

Revision `cba218c` is the sole published Android checkpoint. Formatting, architecture verification, lint, 32 host tests, 47 Android app cases, and 130 SQLite cases passed. Both APKs launched twice. The release contains 785 Compose images, 432 browser comparisons, and a hierarchy of all 1,725 tracked paths across 46 owners. GitHub verified all eight assets. [Latest release and APKs](https://github.com/NQTri00/HabiTree/releases/latest)

The independent local build of the earlier 19 source exports was verified at `755c435`. All 19 refreshed exports from `36f2e24` have had their dependency pins audited. Their new binaries require publication and consumer verification.

The current route and popup ownership is recorded in the [live MVI inventory](android-live-mvi-inventory.md). The [migration checklist](android-migration-plan.md) tracks the remaining work on feature ownership, visual parity, independent publication and production verification.

## Full Access APK

The `:app:assembleFullAccess` task builds the separate `com.mamxanh.app.fullaccess` package. A new local garden starts with 1,000,000 coins and one mature tree of each catalog species. The regular APK and its saved garden use their existing package and database. Publish both artifacts together so the download names identify the editions.

## Shop domain checkpoint

At `f47e3e2`, Android Shop owns a JVM domain contract and maps existing purchase transactions at the data boundary. Inventory owns its data binding. Focus owns its persisted session commands. A clean app export also resolved the independently built `core-domain` and `core-utils` artifacts from their pinned local Maven coordinates and passed its app unit tests.

The release includes the matching APK, 432 Compose preview PNGs, per-image checksums, and a hierarchy of all 1,448 tracked paths. The preview inventory covers 22 routes and 23 popups. The source report also identifies Kotlin symbol occurrences, generated-resource inputs, and linked tests. [Shop domain release](https://github.com/NQTri00/HabiTree/releases/tag/android-shop-domain-f47e3e2c).

## Earlier checkpoints

The initial checkpoint applied the guide to the Android module graph, localization source, and navigation host.

Home, tasks, garden, shop, tree, stats and inventory each have domain, data and presentation Gradle projects. The Android shell includes the feature ViewModel bindings through Koin. Inventory's domain is a pure JVM project. Its offline adapter handles stock reads, watering-can equip and seed planting through existing storage operations. Other Android feature domain projects still expose types from the Android variant of the shared module. The shared KMP module continues to provide game rules and models.

The running Compose app uses Navigation 3's `NavDisplay` and a stack of serializable destination keys. The same stack serves normal opens, Back, tab changes and notification intents. The shared `HabiTreeNavigator` owns stack operations. The controller retains the existing saved-state representation and dirty-form handling. Home, Tasks, Garden, Shop, Inventory, Tree and Statistics declare their typed destination keys and register their factory bindings through Koin. The shell still composes the entries and owns external routing and the saved back stack. The Statistics, Home, Tasks, Garden, Shop, Inventory and Tree presentation modules render their live screens from immutable display state and typed callbacks. Home uses content slots for its tree, next task and reward cards, and the Tasks module owns the task row shared with Home. The shell adapts its existing snapshot and dispatches cross-feature links. The shared Bio controls, touch indication, typography and date formatting live in `:core-ui`.

All nine Android ViewModels derive from the shared MVI base in `:core-presentation`. It owns the read-only state stream, typed action dispatch and buffered one-time events. The app still runs its screen controller and storage adapter in the shell, while task and engagement ViewModels handle the session timers.

The canonical copy now lives in `localization/strings/` as common and feature YAML. The [Android output mapping](../localization/android-outputs.json) preserves existing Android resource names, and the generator emits the same strings and Kotlin key order. See the [localization workflow](localization/README.md) for regeneration.

For the first architecture checkpoint (`911533d`), `verifyArchitecture`, `:app:assembleDebug`, all 11 shared host tests and all 15 localization and resource checks passed. All 19 fresh Compose captures match the preceding verified Android checkpoint byte for byte. On Android 15, the installed APK matched the signed artifact's SHA-256. Launch, opening More, switching to Garden, Back and routing a tree notification intent passed. The release archive includes all 19 Compose captures and four emulator screenshots.

The [full target architecture](../.agent/android/architecture.md) extends beyond this checkpoint. Independent feature repositories, the full core module inventory, feature-owned entry content, full screen-level MVI wiring and legacy preview placement still need migration. The Android and iOS Ktor engines and shared transport live in the cross-platform `:core-network` library. The existing backend remains optional and has no production endpoint or certificate material configured. The retired reference shell and its previews are available in the debug source set.

Android persistence and its instrumentation tests are exposed as `:core-storage` from the existing `data/` directory. The seven migrated feature screens have colocated Compose previews. Achievements, Timeline and Weekly Review render in Statistics. Rest scheduling and task insights render in Tasks. These screens use the shared text and date fields while preserving the existing note, scheduling and protection actions.

The Garden feature owns the encyclopedia and species screens. Tasks owns the task detail, form, focus, and template screens. Their typed presentation callbacks preserve the existing route and action IDs.

The Settings feature owns language and reminder preferences, the backup screen, and the destination keys for both. The app still supplies system permission and file actions.

Home owns the onboarding screen and its destination key. The shell still coordinates first launch and hands the user's selections to the existing onboarding action.
