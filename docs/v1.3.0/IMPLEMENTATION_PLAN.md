# v1.3.0 Implementation Plan — current release requirements

Updated 2026-12-06. Feature scope is frozen at accepted M2.2. This current section supersedes the archived planning proposals below; their unchecked implementation lists are not remaining work.

## Completed implementation reconciliation

| Original milestone / proposal | Delivered implementation and evidence |
|---|---|
| M0 audit | ARCHITECTURE_AUDIT.md and original planning record |
| M1 adaptive shell / optional Adaptive dependency | AdaptiveLayoutPolicy, AdaptiveSections, HomeDashboard and ReceiverNavigationRail use existing Compose constraints; no dependency upgrade required. M1_TEST_REPORT.md |
| M1.1 visual system | ReceiverTheme, HiFiCard, source artwork and dark-only application. M1.1_TEST_REPORT.md |
| M1.2 compact Home / Settings | Expandable sections, adaptive dashboard, settings categories/state holder. M1.2_TEST_REPORT.md |
| M1.3 control polish | Balanced tuner/manual layout and preserved responsive presets. M1.3_TEST_REPORT.md |
| M2 generic Personalization proposal | Delivered focused PresetNames/PresetNameStore/PresetNameEditor instead of a generic source-personalization framework. Local aliases only; no receiver preset writes. M2_TEST_REPORT.md |
| M2.1 rotary refinement | Shared VolumeControls/ExpandableVolume, 218dp normal dial, 48dp header targets; Tuner bar unchanged. M2.1_TEST_REPORT.md |
| M2.2 refinement and persistence | Verified profile restoration, durable local writes, simplified preset grid, centered manual pairs, adaptive playback sizes. M2.2_TEST_REPORT.md; accepted 635-test baseline |
| M3 | Withdrawn; completed documentation-only closure. No source aliases or VolumeSafetyPolicy |
| M4 | Excluded; do not create FullscreenNowPlaying or change navigation for fullscreen mode |

Completed milestones' detailed reports, rather than original proposed interfaces or unchecked boxes, describe what shipped in the accepted implementation. M3_VOLUME_CAPABILITY_INVESTIGATION.md remains unchanged and is the existing evidence record.

## M5.1 audit and cleanup — completed

Validated: 635 tests pass; debug lint 0 errors / 4 warnings; release lint 0 errors / 6 warnings; diff check passes. See M5.1_TEST_REPORT.md. The following records the completed audit scope, not additional pending work.

- Review accumulated changes, lifecycle/cancellation, persistence/profile isolation, navigation, widgets, local HTTP/XML, report privacy, manifest and repository hygiene.
- Remove only proven unused code/resources/imports. Preserve useful historical tests and diagnostic/compatibility behavior. No visual redesign or speculative performance changes.
- Preserve single ReceiverViewModel/application ReceiverRuntime, polling intervals, command semantics, all eight locales, M2.2 behavior and 635-test coverage.
- Application is **Dark Hi-Fi only**. Widget System/Light/Dark appearance remains independently configurable. Earlier application light/dark requirements are withdrawn; widget theme tests remain required.
- Run complete Gradle tests, debug/release lint and git diff --check after cleanup. Classify remaining warnings. Do not run redundant builds or create a new APK. Existing test fixtures may render internally; no new visual gallery is required for unused-code/resource cleanup.
- Deliver M5.1_CODE_AUDIT.md, M5.1_SECURITY_REVIEW.md, M5.1_TEST_REPORT.md and M5.1_CHECKPOINT.md. Stop for separate M5.2 authorization.

## M5.2 Release Candidate preparation — completed

Completed: version **1.3.0 / 18** using the audited functionality, unchanged package/signing/dependencies/SDKs and no M3/M4 implementation. README/release notes/screenshot inventory prepared; 635 tests pass, lint has 0 errors / 4 debug and 6 release warnings, debug and signed release builds pass, candidate/checksum verified and archived, exact commit inventory recorded without staging. Preserve earlier artifacts and historical documentation. See M5.2_CHECKPOINT.md and M5.2_TEST_REPORT.md.

M5.3 physical regression remains pending on S23 Ultra, Pad 6 and R-N301: update/persistence, layouts, controls, aliases, browser, widget and report privacy. Publication and Git mutations require separate authorization.

## Historical plan — retained proposals, not pending requirements

The original plan below records earlier intent and superseded scope. Checkbox markers have been converted to historical proposals to avoid presenting completed, replaced or withdrawn work as pending. Proposed file names/interfaces and optional dependency choices are reconciled in the current table above.

<details>
<summary>M0–M3 plan and dated intermediate corrections</summary>

# v1.3.0 Implementation Plan

Goal: deliver Adaptive UI & Personalization while preserving v1.2.0 receiver behavior.

Architecture: one activity, one application receiver runtime and existing ViewModel/action authority. Adapt presentation by current window constraints; local personalization decorates labels only.

Tech stack: existing Kotlin/Compose/Material3/StateFlow/SharedPreferences; optional stable Material3 Adaptive after M1 compatibility verification.

Spec: ROADMAP.md and ARCHITECTURE_AUDIT.md. Originally prepared in M0; scope updated 2026-12-06. Historical implementation slices below are retained for context. Execute remaining milestones only when requested. No commit/tag/push/publication is implied by any step.

Current baseline: accepted M2.2, **635 automated tests**, application version 1.2.0 / 17. Preserve its implementation, tests, identity, signing configuration and archived APKs. M3 is removed from v1.3.0; this update authorizes documentation changes only, with no source edits or APK build.

## Global constraints

Preserve com.styl15hh1.rn301controller and signing; preserve XML/discovery/repository behavior and all eight locales. No cloud/telemetry. R-N301 is the verified receiver. M0 changes documents only; version remains 1.2.0/17 and no APK builds occur.

## Review focus

Resize during rotary gesture; source change during browser navigation; process recreation with search open; enlarged text in short landscape; settings from another saved receiver. Each is explicitly assigned below.

Paths use production prefix app/src/main/java/com/styl15hh1/rn301controller/ and test prefix app/src/test/java/com/styl15hh1/rn301controller/.

## M1 implementation slices

### 1. Window policy and dependency gate

Files: create ui/AdaptiveLayoutPolicy.kt and tests AdaptiveLayoutPolicyTest.kt; optionally modify app/build.gradle.kts only after compatibility evaluation.

Proposed interface: AdaptiveLayoutPolicy.resolve(widthDp: Float, heightDp: Float, fontScale: Float): LayoutMode, with SINGLE and SUPPORTING modes. Expanded width alone is insufficient: preserve minimum pane readability and allow short-height scrolling. Keep device names out of logic.

- Historical proposal: Add boundary tests at 599/600/839/840dp and compact heights, font scales 1/1.3/2; assert compact remains single and oversized fonts can fall back.
- Historical proposal: Inspect Adaptive 1.3.0 candidate constraints with dependencyInsight; document any BOM overrides/minimum SDK/compiler implications. Add only adaptive and adaptive-layout if the compatibility spike passes without unrelated upgrades; otherwise use current Compose constraints.
- Historical proposal: Implement policy and run focused tests; verify resize changes layout only, with zero repository calls.

### 2. Home and Tuner composition

Files: modify ui/ReceiverScreen.kt, ui/TunerScreen.kt; create ui/HomeContent.kt and ui/AdaptiveReceiverLayout.kt; tests AdaptiveHomeUiTest.kt, AdaptiveTunerUiTest.kt.

Interface: AdaptiveReceiverLayout(mode: LayoutMode, primary: @Composable () -> Unit, supporting: @Composable () -> Unit). Content consumes existing state and callbacks, never constructs another ViewModel/runtime. Extract only sections needed for placement.

- Historical proposal: Add compact-order and expanded-pane UI assertions before changing composition; include preset counts 0/1/6/40, large fonts and short heights.
- Historical proposal: Preserve compact defaults, existing header and ControlPolicy. Separate scroll owners with bounded heights; retain preset width/font policy.
- Historical proposal: Keep volume action/gesture ownership stable across resize; test interrupted gesture causes no extra volume write. Run existing Home/Tuner/rotary tests and new tests.

### 3. Browser and player supporting pane

Files: modify ui/MediaBrowserScreen.kt, ui/PlayerScreen.kt, ui/ReceiverScreen.kt; tests AdaptiveBrowserUiTest.kt and existing NetRadioNavigationTest/V110BrowserTest.

- Historical proposal: Test resize with active search, list scroll, folder navigation and source switch. Assert no duplicate selection, request or pagination.
- Historical proposal: Hoist search/scroll and pane selection above layout branches; preserve list identity keys and existing reset-on-real-navigation behavior. Use saveable UI state where appropriate; do not persist live receiver status as authoritative state.
- Historical proposal: Reuse player presentation in supporting pane with existing callbacks. Back still respects receiver folder semantics; Home still means application Home. Do not add a second browser history or Navigation3.
- Historical proposal: Run browser/repository regression tests and confirm lifecycle polling count is unchanged.

### 4. Settings and remaining screens

Files: modify ui/SettingsScreen.kt and shell placement; tests AdaptiveSettingsUiTest.kt. About, Connection and Compatibility use bounded readable content.

- Historical proposal: Add rotation/locale recreation tests for active dialog and navigation; cover IME, long text and font scale 2.
- Historical proposal: Place settings groups in supporting layout only when readable. Preserve receiver connection/discovery/report actions exactly.
- Historical proposal: Run all unit tests, debug/release lint and UI geometry tests. Inspect S23 Ultra and Pad 6 portrait/landscape/split screen against R-N301. M1 excludes alias editing, safety limits, fullscreen and widget redesign.

## M2: Tuner personalization

Files: extend data/settings/AppSettings.kt; create data/settings/Personalization.kt, ui/PresetNameEditor.kt; adapt ui/TunerScreen.kt display mapping; tests PersonalizationTest.kt and PresetNamesUiTest.kt.

Proposed interfaces: presetName(scope: String, number: Int, band: TunerBand, frequency: ReceiverFrequency): String? and setPresetName(scope: String, number: Int, band: TunerBand, frequency: ReceiverFrequency, name: String?). Store versioned local maps, default empty. Reset removes the override. Retain receiver-provided frequency and canonical numeric selection.

- Historical proposal: Test encoding/migration, invalid payload, whitespace reset, Unicode and receiver isolation before implementation.
- Historical proposal: Add local edit/reset flow and ensure no Yamaha write is emitted for renaming. Test refresh retains aliases without treating them as receiver preset contents.
- Historical proposal: Test overwritten receiver presets: old alias must no longer display after band/frequency changes; compare normalized frequency and omit aliases when current identity cannot be established. Run preset/protocol/localization regressions.

## M3: Closed — removed from release scope

Source Personalization is not required. Volume Safety is excluded from v1.3.0. The former source-alias, volume-policy, migration and integration work items are withdrawn; do not create SourceDisplayName or VolumeSafetyPolicy implementations for this release. Existing M1 display preferences and accepted M2/M2.1/M2.2 behavior remain intact.

- Documentation closure only: update this plan and ROADMAP.md; record user-reported physical read-only results in [M3_VOLUME_CAPABILITY_INVESTIGATION.md](M3_VOLUME_CAPABILITY_INVESTIGATION.md).
- Native Max Volume and Initial Volume control remain unverified on the tested R-N301/firmware. Do not generalize the observations to all Yamaha receivers.
- Do not implement an application-side volume limit, send experimental PUT commands, or alter existing volume semantics.
- No M3 implementation, tests or artifact gate remains. Do not modify source code, build another APK, commit, tag, push or publish as part of this closure.

## M4: Fullscreen Now Playing

M4 depends on the accepted adaptive UI and existing source labels/state, not removed M3 personalization or volume-safety work. Separate implementation authorization is required.

Files: create ui/FullscreenNowPlaying.kt; adapt ReceiverPage/navigation and PlayerScreen only as needed; tests FullscreenNowPlayingTest.kt.

- Historical proposal: Define entry, Back/Home exit, system bars and screen-awake policy explicitly; default to no new wake lock/background work.
- Historical proposal: Test missing metadata, source changes, offline/not-ready, resize, lifecycle and process recreation.
- Historical proposal: Reuse current player/tuner state and supported callbacks, with no additional fetch loop or invented artwork. Verify phone/tablet readability and accessibility.

## M5 validation and release gate

Validate retained release scope against the accepted M2.2 635-test baseline and any subsequently authorized M4 changes. Source Personalization and Volume Safety are excluded from release acceptance; preserve existing volume controls and display preferences.

- Historical proposal: Run complete test suite and debug/release lint; git diff --check; verify all locale keys and phone baseline screenshots.
- Historical proposal: At M5 authorization: update version and build final debug and signed release using unchanged owner signing configuration; verify app ID, version/code, size/hash and expected certificate AB:2A:CE:5A:9A:33:D2:F9:EC:C1:D3:48:2D:FA:51:58:DD:AE:44:A5:89:79:FA:18:5E:F1:32:96:E0:1D:A0:92. Do not expose credentials.
- Historical proposal: Execute ROADMAP physical matrix; verify widget centered counts 1/2/3/4, resize, cache, actions and multiple instances; verify report read-only/privacy behavior.
- Historical proposal: Prepare documentation and release notes; stop before commit/tag/push/publication unless explicitly authorized.

## Verification commands for implementation milestones, not M0

Use the configured project Gradle runner: testDebugUnitTest (focused --tests filters), then test, lintDebug and lintRelease. M5 adds assembleDebug and assembleRelease with existing signing provisioning. Use git diff --check and git status --short. Baseline test names may evolve; retain all existing tests and add behavior-focused tests rather than weakening assertions.

M0 self-review: all nine audit tasks covered; dependency compatibility deliberately conditional, physical defects labeled hypotheses, later milestone product decisions isolated, no implementation performed.

## Accepted M1 corrections (2026-12-04)

M1 includes Automatic (default), Phone and Tablet layout preferences, safe forced-Tablet fallback, expanded side navigation, and optional Keep Screen On (off by default, visible application only). Retain SettingsStore/SharedPreferences. M2 includes long-press manual preset naming, reset, and Use current RDS name; aliases are keyed by receiver + preset number + band + normalized frequency. A frequency change invalidates display of the previous alias. No receiver preset memory writes. These M2 changes are planning only.

Intermediate milestone test APKs are explicitly authorized after automated validation, retaining 1.2.0 / 17 and the original package/signature to update the installed baseline. M1 artifact: `.work/testing/v1.3.0/M1/Yamaha-Receiver-Controller-v1.3.0-M1-test.apk`. Do not overwrite archived v1.2.0 assets. Final v1.3.0 versioning and release artifact remain M5; no publication is authorized.


## M1.1 approved superseding design (2026-12-04)

Implement the complete Dark Hi-Fi / Emerald Audio redesign for both compact and expanded windows. The two approved image references replace the earlier Phase A direction. App appearance is dark-only; legacy appearance is retained as Widget appearance to preserve widget behavior. Preserve M1 adaptive policy, source/network behavior, identity and version. See DESIGN_SYSTEM.md and M1.1_UI_REDESIGN.md for components and intentional visual-test changes; M1.1_TEST_REPORT.md records final validation.

M1.1 acceptance remains pending physical S23 Ultra / Pad 6 / R-N301 testing. An intermediate signed M1.1 test APK is authorized after validation, without version changes or publication. M2/M3/M4 remain out of scope. The historical M0/M1 planning statements above do not override this approved redesign; light-mode app acceptance is superseded by dark-only app / unchanged widget appearance checks.

## M1.2 compact usability refinement (2026-12-05)

Dark Hi-Fi direction is retained. M1.2 supersedes the earlier large card dimensions, forced-open tablet Sources/manual tuning and long Settings page. Compact Home must show expanded volume, source metadata, all Favorites and collapsed Sources simultaneously in normal phone/tablet viewports. Settings becomes phone accordions/tablet list-detail. See M1.2_UX_REFINEMENT.md for physical evidence, dimensions, measured bounds and intentional assertion changes; M1.2_TEST_REPORT.md records final validation. Identity remains 1.2.0/17; a signed M1.2 test artifact is authorized without commit or publication. Physical acceptance remains pending.

## M1.3 visual acceptance / M2 transition (2026-12-05)

The user physically reviewed and accepted the M1.3 visual design on Galaxy S23 Ultra and Xiaomi Pad 6. This records visual acceptance only; it does not assert completion of unperformed functional or physical regression tests. M1.3 automated baseline: 571 tests. M2 tuner personalization is now authorized; later milestones remain out of scope. Preserve the accepted layouts and rotary dimensions. No commit, tag, push or publication.

</details>
