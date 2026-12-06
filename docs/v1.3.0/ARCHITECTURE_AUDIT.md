# v1.3.0 Architecture Audit

Audited 2026-12-04 against release commit 3686403f331bd724ded838bfd8d68759b50d1e4a. Findings are source inspection, not measured tablet defects. Repository initially clean; v1.2.0 is an annotated tag whose commit matches HEAD and local origin/main. No remote fetch or APK inspection performed.

## Existing architecture

Paths below are relative to app/src/main/java/com/styl15hh1/rn301controller unless otherwise stated.

- MainActivity.kt creates the activity ViewModel from the application-scoped data/repository/ReceiverRuntime.kt; applies locale/theme and forwards START/STOP lifecycle to foreground(). Runtime combines repository/settings streams for widget snapshots.
- ui/ReceiverViewModel.kt owns StateFlows for page, receiver state, busy/discovery and control state. ReceiverPage covers HOME, SETTINGS, ABOUT, TUNER, PLAYER, BROWSER, CONNECTION, COMPATIBILITY. This is explicit page navigation, not Navigation Compose. home()/back() and browser navigation are behavior contracts. Foreground refresh contains 2000ms/8000ms cadence; pane composition must not create another loop.
- ui/ReceiverScreen.kt collects lifecycle-aware state, owns global header, errors and Back handling, and dispatches pages. Non-browser pages share a vertically scrolling, 720dp maximum-width column. Browser has a separate bounded-height route.
- ui/MediaBrowserScreen.kt already separates ViewModel binding from MediaBrowserContent(state, callbacks). It uses LazyColumn, local search state keyed to list/navigation identity, and scroll reset on list/query changes. Search and scrolling can be lost when a structural branch is recreated.
- ui/TunerScreen.kt composes player/options/presets/manual tuning. PresetGrid already calculates columns from available width and font scale. Manual visibility is remember state. Reuse this responsive behavior rather than replacing it with fixed tablet columns.
- ui/PlayerScreen.kt has reusable compact metadata and controls but some helpers are private. ui/SettingsScreen.kt renders sections and dialogs with remember flags. Reusable building blocks include Section, ReceiverHeader, SourceArtwork/SourceTiles, QuickSourceRow, ExpandableVolume/Sources, TunerHomeInformation, TunerOptions and ControlPolicy.
- data/repository/YamahaRepository.kt remains the communication authority; data/protocol builders/parsers and existing discovery stay below UI. widget/ReceiverWidget.kt uses RemoteViews, cached state and finite jobs, not Compose. Compatibility diagnostics are separately presented but reuse the data layer.

## Layout risks and proposed composition

| Screen | Current limitation/risk | Recommended expanded behavior |
|---|---|---|
| Home | 720dp single stack underuses wide windows; landscape consumes height in header/volume | Primary receiver/current-source pane plus favorites/source/volume supporting pane; compact order unchanged |
| Tuner | Controls and presets stack even with horizontal room | Player/manual controls beside scrollable preset pane; retain adaptive preset sizing |
| NET RADIO / SERVER | 720dp browser cap; player requires separate route | Existing single authoritative browser list plus read-only/current-player supporting pane; no simultaneous independent folder sessions |
| Player | Centered single column; controls and metadata compete in short windows | Metadata/control grouping across available width; dedicated fullscreen deferred to M4 |
| Settings | Long section stack and connection controls; dialogs can lose local state | General/display alongside receiver/application groups; bound text widths and accessible scrolling |
| Connection/About/Compatibility | Widening text alone offers little benefit | Center readable-width content; diagnostics remain manually invoked and privacy-safe |

Do not classify by device model or orientation alone. Proposed policy: compact width below 600dp, medium 600–839dp, expanded from 840dp. Supporting panes only when each can retain a usable width and height; short landscape windows need bounded independent scroll and inset/IME handling. Very wide windows retain a maximum content envelope rather than stretching controls. These are product layout thresholds to test, not device guarantees. Font scaling may force a single pane. Navigation selection and data state are independent of pane visibility.

## Dependency evaluation

Observed: Compose BOM 2026.09.00, Material3 from BOM, activity-compose 1.13.0, lifecycle Compose 2.11.0, coroutines 1.11.0, Kotlin Compose plugin 2.4.20, AGP 9.4.1, Gradle 9.6.0, Java17, compileSdk37/target36/min26. No Adaptive or Navigation Compose dependency is declared.

Material 3 Adaptive is architecturally suitable for window/posture classification and supporting/list-detail scaffolds. Official release information lists stable 1.3.0; use that as an evaluation candidate, not an already-proven compatible lock. Candidate artifacts are androidx.compose.material3.adaptive:adaptive and adaptive-layout; adaptive-navigation only if pane history actually requires it. Do not copy alpha examples or assume every Adaptive artifact is controlled by the existing BOM. No Navigation3 migration or navigation-suite dependency is needed merely to rearrange existing pages.

M1 must inspect resolved constraints, Kotlin metadata and SDK requirements and compile a minimal integration before adopting the candidate. M0 deliberately did not resolve dependencies or build, so binary compatibility is unproven. If adopting Adaptive would require unrelated upgrades, use existing BoxWithConstraints/Compose layouts for the first slice and document the tradeoff. No new dependency is necessary for local names; avoid a database/DataStore migration for small settings maps.

Sources consulted: [AndroidX Adaptive release notes](https://developer.android.com/jetpack/androidx/releases/compose-material3-adaptive), [Material3 release notes](https://developer.android.com/jetpack/androidx/releases/compose-material3). Recheck exact stable artifacts at M1 execution.

## Persistence

data/settings/AppSettings.kt exposes StateFlow SettingsState through SettingsStore string reads/writes. AndroidSettings.kt uses application_settings SharedPreferences. Existing keys: language, appearance, quick_sources, last_source, volume_expanded, sources_expanded. Explicit empty favorites differ from unconfigured favorites; bounded migration already preserves that distinction. Receiver address storage and widget_snapshot cache are separate concerns. No custom preset/source alias maps or volume-safety preference are present in inspected settings.

Recommend a versioned local personalization payload through the existing SettingsStore, keyed by saved-receiver scope plus preset number, band and normalized frequency; source aliases use canonical source ID. Decide and document scope migration if the saved address changes; do not silently transfer names to another receiver. A local address-based scope is acceptable initially but is not a permanent hardware identity. No System_ID should enter exported reports. Display resolution: nonblank user alias, receiver-provided label where relevant, localized default. Whitespace-only resets alias; bound lengths; corrupted records fall back safely. Never feed an alias into Yamaha commands, favorites membership, capability checks or browser identifiers. New display preferences default to v1.2 behavior. Widget label integration in M3 must observe settings revisions without new network activity.

## Regression risks

Highest: duplicated polling or receiver commands from dual panes; volume gestures cancelled/recreated during resize; UI navigation confused with receiver folder navigation; loss of browser search/scroll; locale/activity recreation resetting transient state; alias leakage into canonical IDs; cross-receiver cached names; widget fallback widths/centered groups changing accidentally; safety bypass via a second volume action path. Use existing action entry points and ControlPolicy. Preserve unknown/not-ready capability semantics. A local volume limit can constrain this app's writes, not physical remote/other clients; specify that honestly in M3.

Existing tests cover repository/protocol, navigation/browser, native volume/rotary, preferences, localization, widget rendering/actions and Compatibility Report. Extend these layers rather than replacing tests. No fresh test-count or signing verification claim is made by this audit.

## Accepted M1 corrections (2026-12-04)

M1 includes Automatic (default), Phone and Tablet layout preferences, safe forced-Tablet fallback, expanded side navigation, and optional Keep Screen On (off by default, visible application only). Retain SettingsStore/SharedPreferences. M2 includes long-press manual preset naming, reset, and Use current RDS name; aliases are keyed by receiver + preset number + band + normalized frequency. A frequency change invalidates display of the previous alias. No receiver preset memory writes. These M2 changes are planning only.

Intermediate milestone test APKs are explicitly authorized after automated validation, retaining 1.2.0 / 17 and the original package/signature to update the installed baseline. M1 artifact: `.work/testing/v1.3.0/M1/Yamaha-Receiver-Controller-v1.3.0-M1-test.apk`. Do not overwrite archived v1.2.0 assets. Final v1.3.0 versioning and release artifact remain M5; no publication is authorized.
