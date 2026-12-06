# Dark Hi-Fi / Emerald Audio

## Approved references

- Phone portrait: `D:\Dropbox\W A Z N E\Projekty\Yamaha\wygląd\Elegancki panel Yamaha R-N301 z neonowym interfejsem.png`
- Tablet landscape: `D:\Dropbox\W A Z N E\Projekty\Yamaha\wygląd\Obraz ChatGPT 4 gru 2026, 19_05_52-1.png`

Both originals were inspected and retained unchanged. Native Compose recreates their hierarchy; neither image is shipped as a UI asset. The prior M1.1 Phase A proposals are superseded.

## Tokens and components

`ReceiverTheme` owns the dark palette, typography and shape system. Graphite background #0B1215, navigation #151C1E, card #172325, selected #204039, mint #8DE8D0, border #304746, text #EDF3F3, secondary #A3AEAD. Cards use 18dp corners, tiles 16dp, 1dp borders; selected presets retain a 2dp outline. Spacing follows 4/8/12/16/24dp.

Android's sans family preserves script coverage and font scaling. Source/station titles use headline typography; metadata uses title/body styles; reception details use body text. The native volume value fits a centered region using measured text, retaining large-font support without converting Yamaha units.

`HiFiCard` provides a static graphite/green gradient. `ActiveSourceCard` reads existing state, filters media metadata to the active source, and delegates playback to existing capability-gated controls. `TunerHeroInformation` promotes station and frequency, with optional radio text and truthful reception state. `EmeraldWave` is static decorative Canvas art, not audio analysis, reception strength, or an animation.

`CompactSourceTile` preserves canonical identifiers and selection semantics. The existing Spotify wordmark and other source assets remain in use. Four-column phone source grids reduce columns at narrow widths/large fonts; expanded grids target bounded readable tile widths. Favorites remain limited to four and retain saved order and explicit empty configuration. All supported sources remain accessible in the Sources grid, even when also favorites.

`HomeDashboard` measures the active source beside a narrower rotary panel in supporting mode (approximately 68:32), maintaining composition identities during resizing. Compact ordering is volume, active source, Favorites, Sources. Saved phone expansion choices are preserved; tablet controls are expanded without overwriting those choices. `ReceiverNavigationRail` uses Material selection semantics with icons and localized labels.

## Appearance migration

App appearance is unconditionally dark, including old SYSTEM/LIGHT installations. No destructive settings rewrite occurs. The legacy `appearance` preference remains authoritative for the unchanged widget; its Settings entry is renamed **Widget appearance** in all eight languages. Existing widget theme choices therefore survive the app redesign. App/system bar/splash backgrounds are dark independently of that value. Keyboard colors remain under the user's IME control; the host Android theme is dark.

## Constraints

No added dependencies, network commands, polling, artwork fetching, microphone access or continuously rendered effects. Compact and expanded screens share one ViewModel/runtime. Keep Screen On and adaptive fallback stay under M1 policy. All eight languages remain supported. Physical acceptance is pending.

## M1.2 compact usability refinement (2026-12-05)

Dark Hi-Fi direction is retained. M1.2 supersedes the earlier large card dimensions, forced-open tablet Sources/manual tuning and long Settings page. Compact Home must show expanded volume, source metadata, all Favorites and collapsed Sources simultaneously in normal phone/tablet viewports. Settings becomes phone accordions/tablet list-detail. See M1.2_UX_REFINEMENT.md for physical evidence, dimensions, measured bounds and intentional assertion changes; M1.2_TEST_REPORT.md records final validation. Identity remains 1.2.0/17; a signed M1.2 test artifact is authorized without commit or publication. Physical acceptance remains pending.
