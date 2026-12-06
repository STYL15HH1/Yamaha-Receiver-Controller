# v1.3.0 Roadmap — frozen release scope

Current status: 2026-12-06. Theme: Adaptive UI & Personalization Update. The user accepts M2.2 and freezes the feature scope. This section is authoritative; the historical record below is not an outstanding task list.

## Milestone status

| Milestone | Current disposition |
|---|---|
| M0 Architecture Audit | Completed; architecture and baseline documented |
| M1 Adaptive UI | Completed; shared adaptive layouts, display preferences and visible-app Keep Screen On |
| M1.1 Dark Hi-Fi Redesign | Completed; accepted dark-only application design |
| M1.2 Compact Dashboard & UX | Completed; compact Home and adaptive Settings |
| M1.3 Final UI Polish | Completed; phone/tablet visual refinement |
| M2 Tuner Personalization | Completed; local receiver-scoped preset names and RDS suggestion |
| M2.1 Rotary Volume Refinement | Completed; adaptive rotary and confirmed-state header Mute |
| M2.2 Tuner & Playback Refinement | Accepted; profile restoration, simplified presets, centered manual controls, adaptive playback |
| M3 Source Personalization / Volume Safety | Excluded; documentation closure already completed |
| M4 Fullscreen Now Playing | Excluded; no implementation or release gate |
| M5.1 Final audit and safe cleanup | Completed; 635 tests pass, lint 0 errors / 4 debug and 6 release warnings; no new APK |
| M5.2 Release Candidate preparation | Completed; signed 1.3.0 / 18 candidate, 635 tests and lint 4/6; physical acceptance pending |

## Accepted functionality and baseline

Accepted M2.2 has **635 passing tests**, debug lint 0 errors / 10 warnings and release lint 0 errors / 12 warnings before M5.1 cleanup. M5.1 results belong in M5.1_TEST_REPORT.md, not a rewritten historical baseline.

Retain adaptive phone/tablet/landscape composition; Dark Hi-Fi styling; complete normal Home fit; existing Settings categories; native-unit rotary volume with centered value and header Mute; unchanged compact Tuner volume bar; local station names keyed by receiver/preset/band/frequency; verified UDN restoration and safe explicit association for unbound profiles; centered Manual Tuning; adaptive source typography/playback controls; existing browser search/pagination/navigation; widgets and read-only Compatibility Report. All eight languages remain supported.

**Application appearance is Dark Hi-Fi only. Widget appearance remains independently configurable (System/Light/Dark).** App light-mode acceptance is obsolete. Do not remove widget appearance preferences or historical appearance regression tests.

M3 investigation is already documented in [M3_VOLUME_CAPABILITY_INVESTIGATION.md](M3_VOLUME_CAPABILITY_INVESTIGATION.md); do not repeat it. Native Max/Initial Volume remain unverified. No source aliases, app-side volume limit, experimental PUT commands or fullscreen mode are part of this release.

## Remaining release gates

M5.1 is complete; its 635-test and lint 4/6 evidence remains historical. M5.2 completed versioning to **1.3.0 / 18**, release documentation, tests/lint/builds and the signed unpublished candidate archive. See M5.2_TEST_REPORT.md. Application ID and signing identity remain unchanged. Preserve all prior signed artifacts and accumulated work.

M5.3 physical acceptance on Galaxy S23 Ultra, Xiaomi Pad 6 and R-N301 remains pending; see PHYSICAL_ACCEPTANCE_CHECKLIST.md. No commit/tag/push/publication is implied. M3/M4 are not dependencies. Follow M5.2_CHECKPOINT.md for current progress.

## Historical planning record — superseded where noted

The following dated M0–M3 planning text is preserved as history. Its proposed file names, pending status statements, M3/M4 plans and app light-mode checks are superseded by the current status above. It must not be executed as current requirements.

<details>
<summary>Original roadmap and intermediate milestone decisions</summary>

## Baseline and boundaries

M0 starts from clean main at 3686403f331bd724ded838bfd8d68759b50d1e4a, also the commit referenced by annotated tag v1.2.0 and local origin/main. Remote freshness was not checked by fetching. Gradle declares 1.2.0 / 17. Existing release notes record physical acceptance on R-N301; this audit does not repeat that test.

Preserve application ID com.styl15hh1.rn301controller, signing configuration, Yamaha XML layer, all eight languages (en, es, de, fr, it, pl, ko, ja), phone behavior, widget and Compatibility Report. R-N301 remains the physically verified reference. Custom names are local overlays, never receiver writes or replacements for command identifiers. No cloud, telemetry or automatic uploads.

## Milestones and exit gates

| Milestone | Scope | Acceptance |
|---|---|---|
| M0 | Architecture audit and plan only | Three reviewed documents; no code/dependency/version changes or APK builds |
| M1 | Window-aware Home, Tuner, browser, player and Settings composition | Compact phone parity; expanded supporting panes; resize/rotation retains state; no extra receiver calls |
| M2 | Local tuner preset naming and presentation | Receiver-scoped names keyed by preset number, band and normalized frequency; reset restores receiver-derived label; existing select/retrieve API unchanged |
| M3 — closed / removed | Source Personalization and Volume Safety excluded from v1.3.0 | Documentation-only closure; preserve existing display preferences and volume behavior; no implementation gate |
| M4 | Fullscreen Now Playing | Existing metadata/controls reused; resize, Back and lifecycle correct; no new polling or speculative commands |
| M5 | Regression, device acceptance and release preparation | Full tests/lint, identity/signature validation and physical acceptance; publication only with explicit authorization |

M1 provides the adaptive shell; M2 provides local tuner personalization. M4 reuses the accepted M2.2 UI, existing source labels, receiver state and supported controls, with no dependency on source aliases or volume safety. Fullscreen entry/exit behavior requires its own milestone design review. M5 validates the retained scope; removed M3 functionality is not an acceptance requirement.

## Physical acceptance

Samsung Galaxy S23 Ultra: portrait/landscape, enlarged font, widget and phone baseline. Xiaomi Pad 6 (8 GB / 256 GB): portrait/landscape, split-screen and live resizing. Yamaha R-N301: power, native volume/mute, sources, tuner FM/AM/manual/seek/mode/RDS/presets, SERVER browsing/search/pagination, NET RADIO, Spotify and offline recovery. Exercise both light/dark and all language resources; manually inspect long German/Polish text and Japanese/Korean glyphs.

M0 runs no tests or builds: prior results are historical, not new validation evidence. See ARCHITECTURE_AUDIT.md and IMPLEMENTATION_PLAN.md.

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
