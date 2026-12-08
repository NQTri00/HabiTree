# HabiTree (Mầm Xanh) — Grand Master Plan

This document synthesizes the entire `E:\Workspace` ecosystem and defines the end-to-end plan to take **HabiTree** from its completed MVI + KMP architecture migration to a complete, smooth, lightweight, cloud-capable production app.

## 1. Workspace Inventory (`E:\Workspace`)

| Directory | Role |
| --- | --- |
| `E:\Workspace\thuc-tap-sinh` | Main Android + KMP repository (`NQTri00/HabiTree`). 9 feature modules (`home`, `tasks`, `garden`, `shop`, `inventory`, `tree`, `stats`, `catalog`, `settings`), 8 core modules, `shared`, `app`. Navigation 3, Koin DI, offline-first SQLite, canonical YAML localization (EN/VI). |
| `E:\Workspace\mamxanh-redesign` | Approved web prototype (`index.html`, `bio-theme.css`, `app.js`, `bio.js`, `catalog.js`, `assets/`). **Single source of truth for UI layout, spacing, typography, and visual states.** |
| `E:\Workspace\plant-growth-layers` | Interactive plant growth animation assets (11 species GIFs, `Mandarin_Bonsai_Interactive_Growth.html`, `plants.zip`). |
| `E:\Workspace\scripts` | Asset processing pipeline (`extract_frames.py`, `matte_frames.py`, `build_page.py`, `suggest_components.py`). |
| `E:\Workspace\habitree-architecture-evidence` | Verified architecture, Compose preview, and browser-comparison evidence. |

## 2. Architectural Principles (`.agent/`)

Every new capability must strictly follow:
- **Clean Architecture + MVI**: Pure platform-independent `:domain` models, repository interfaces, and focused use cases; `:data` adapters and mappers; `:presentation` `BaseViewModel<State, Event, Action>` with `@Immutable` state.
- **KMP-first core**: Shared contracts and pure Kotlin logic live in `:core-domain`, `:core-data`, `:core-network`, and `:shared`. Platform SDKs (Credential Manager, WorkManager, Firebase, Play Asset Delivery) sit behind thin data-layer ports.
- **Offline-first**: Local SQLite is always the single source of truth; the app must launch and play smoothly with zero network connectivity.
- **Feature isolation**: Zero feature-to-feature Gradle edges, enforced by `verifyArchitecture`.

## 3. Execution Phases

### Phase A — Compose Smoothness & Screen Transitions
- **Navigation 3 transitions**: Add smooth, natural push/pop/predictive-back animations to `NavDisplay` in `:app` (subtle slide + fade for push/pop, crossfade for root tab switches).
- **Recomposition & stability**: Ensure key UI state models and shared components use `@Immutable` / `@Stable` contracts and avoid unnecessary allocations during recomposition.
- **Later polish**: Baseline Profiles, off-main-thread image decoding tuning, and web-exact UI pixel parity against `E:\Workspace\mamxanh-redesign` (including Consolas font integration).

### Phase B — On-Demand Asset & Resource Delivery (`:core-domain`, `:core-data`)
- **Problem**: Bundling all 11 species × growth stages × animations directly in the APK produces a ~250 MB install.
- **Architecture**:
  - Domain contracts in `:core-domain`: `AssetPack`, `AssetPackId`, `AssetPackState` (`Bundled`, `NotDownloaded`, `Downloading`, `Downloaded`, `Failed`), `AssetManifest`, `AssetDeliveryRepository`, and use cases (`ObserveAssetPacksUseCase`, `DownloadAssetPackUseCase`, `EvictAssetPackUseCase`, `GetAssetCacheUsageUseCase`).
  - Data implementation in `:core-data`: `LocalAssetDeliveryRepository` with pluggable `AssetDownloader` port (Ktor / Firebase Storage / Play Asset Delivery), SHA-256 integrity verification, bundled starter-pack awareness, and local cache eviction.
- **Later integration**: Wire Firebase Storage / CDN URLs and Settings storage-management UI; move non-starter species assets out of base APK into remote packs.

### Phase C — Authentication & Offline-First Cloud Sync (`:core-domain`, `:core-data`)
- **Authentication**:
  - Domain contracts in `:core-domain`: `AuthUser`, `AuthSession` (`Guest`, `Authenticated`), `AuthProvider` (`GOOGLE`), `AuthRepository`, `ObserveAuthSessionUseCase`, `SignInWithGoogleUseCase`, `SignOutUseCase`.
  - Data implementation in `:core-data`: `OfflineFirstAuthRepository` with pluggable `GoogleAuthPort` (Android Credential Manager), starting in `Guest` mode and preserving local SQLite data on upgrade to an authenticated account.
- **Cloud Sync**:
  - Domain contracts in `:core-domain`: `SyncState` (`Idle`, `Syncing`, `Synced`, `Error`), `SyncConflictStrategy`, `CloudSyncRepository`, `ObserveSyncStateUseCase`, `TriggerCloudSyncUseCase`.
  - Data implementation in `:core-data`: `OfflineFirstCloudSyncRepository` with pluggable `RemoteSyncTransport` port (Firestore / Supabase / Ktor REST), tracking local storage revisions and degrading gracefully when offline.

### Phase D — Remote Config, Push Notifications & Production Hardening (Requires External Credentials)
- **Remote Config (`:core-config`)**: Feature flags, botanical events, and dynamic catalog updates (no seasonal art/themes per `economy-and-growth-balancing.md`).
- **Push Notifications**: FCM alongside existing local reminders, deep-linked via Navigation 3 typed keys.
- **Production Networking (`M06`)**: Production API base URL, auth token interceptor, and certificate pin rotation.
- **Independent Repository Publication (`M05`)**: Publish the 19 split modules to authorized GitHub/Maven destinations.
- **Interactive Plant Growth Layers**: Integrate matte/layered growth animations from `E:\Workspace\plant-growth-layers` as downloadable on-demand asset packs.

## 4. Verification Standard
Every executed phase must pass:
1. `ktlintCheck`
2. `verifyArchitecture`
3. Unit test suites (`:core-domain:test`, `:core-data:test`, `:app:testDebugUnitTest`, `:shared:testAndroidHostTest`)
4. `:app:lintDebug`, `:app:assembleDebug`, `:app:assembleFullAccess`
5. Complete tracked-file hierarchy verification (`generate_android_hierarchy.py --verify-index`)
6. Verified GitHub release checkpoint with matching SHA-256 digests
