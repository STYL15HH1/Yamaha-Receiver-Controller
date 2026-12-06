# v1.3.0 physical acceptance checklist (M5.3)

Status: pending. M5.2 automated evidence does not establish physical acceptance. Test the exact archived candidate/hash in M5.2_TEST_REPORT.md on Samsung Galaxy S23 Ultra, Xiaomi Pad 6 (8 GB / 256 GB) and Yamaha R-N301. Record Android/launcher versions, receiver firmware, result and observations per device. Do not query new API paths or send experimental commands.

## Upgrade and persistence — priority

- [ ] Install the candidate over production-signed v1.2.0 without uninstalling; verify About 1.3.0, receiver address, language, favorites and widget preferences retained.
- [ ] On a device with accepted M2.2 data, update in place and verify custom preset names, profile association, layout and Keep Screen On preferences. v1.2.0 itself has no custom tuner-name data to migrate.
- [ ] For an unbound profile, hold a preset and explicitly choose the existing profile once. Verify subsequent automatic restoration with verified identity. With unavailable identity, verify names stay stored and can be selected explicitly; no wrong-profile inference.
- [ ] Save/edit/remove a name, close/reopen, force-stop/process terminate and reboot the Android device. Reconnect and verify settings/names on both devices independently (no synchronization expected).

## Receiver, layouts and controls

- [ ] Discover, save, reconnect and manually connect; test standby/on and recovery after Wi-Fi or receiver interruption. Check a verified address change if practical; never reuse an unrelated receiver's labels.
- [ ] Phone portrait/landscape, tablet landscape/portrait, split-screen and larger text: test Automatic/Phone/Tablet, navigation/Back, scrolling and no inaccessible controls. Tablet preference may fall back on narrow windows.
- [ ] Home shows active source, expanded volume, all configured Favorites and collapsed Sources in normal conditions. Test 0–4 favorites and passive inputs.
- [ ] Rotary/native value, header mute/unmute confirmed state, phone collapse, accessibility adjustments and compact Tuner minus/mute/plus. Use an audible but safe receiver level chosen by the tester.
- [ ] Keep Screen On applies while visible and clears after leaving app; no unwanted wake behavior.
- [ ] Tuner FM/AM, Auto/Mono, previous/next, manual entry/step/seek, refresh and RDS. Preset count matches receiver; scroll all available entries (up to 40 supported, no filling empty slots). Do not alter receiver preset memory for this checklist.
- [ ] Short tap selects; long press/accessibility edits local name. Save/cancel/remove, Unicode/long names, mixed named/unnamed tiles; RDS suggestion only when eligible. Changed preset frequencies must not inherit stale names if that case can be tested without modifying presets for this run.
- [ ] Spotify metadata and supported transport; AirPlay selection; SERVER folders/search/pagination/Back; NET RADIO browsing/station/Stop. Preserve browser state during rotation. Record unavailable services separately from UI failures.
- [ ] Optical/CD/Line/Coaxial where advertised: meaningful source card, switching works, no unsupported media controls.

## Widget, report and recovery

- [ ] Samsung One UI compact 4x2 plus Pad 6 launcher: resize, 1–3 centered favorites/4 full row, selected state, metadata, power/refresh/app opening, offline cache, multiple instances and independent System/Light/Dark appearance.
- [ ] Compatibility Report remains read-only. Copy/Share only on request; verify no IP, System_ID, MAC/SSID, credentials, raw XML or custom labels. No automatic upload.
- [ ] Background/foreground, process termination, offline refresh and reconnection recover without repeated toggles, extra browser sessions or loss of local names.
- [ ] Smoke-check all eight languages (en/es/de/fr/it/pl/ko/ja), with detailed long-text/manual controls in English and Polish; record clipping or untranslated labels.

## Physical screenshot checklist

Capture lossless PNGs of the actual candidate, with device/orientation/version recorded. Hide notifications and review network/settings identifiers before sharing. Do not edit away UI defects. Use real available receiver data, not sample metadata. Proposed new filenames under `docs/screenshots/v1.3.0/` (not created or approved yet):

| File | Device / required content |
|---|---|
| phone-home.png | S23 Ultra portrait, expanded rotary/header mute, active source, four Favorites, collapsed Sources |
| tablet-home.png | Pad 6 landscape, rail, active-source and volume panels, Favorites/Sources |
| phone-tuner-names.png | S23 Ultra portrait, station/RDS and mixed custom/unnamed presets; scroll capture separately if needed |
| tablet-tuner.png | Pad 6 landscape, station, compact volume, available presets and Manual Tuning |
| phone-settings.png | S23 Ultra Settings category overview; no private address visible |
| tablet-settings.png | Pad 6 Display section showing layout preference/Keep Screen On |
| spotify-playback.png | Phone or tablet, actual playing metadata and transport; note service availability |

Optional evidence: tablet portrait, split-screen, large text, manual input, local-name editor, widget multi-instance. Native offline previews listed in M5.2_RELEASE_PREPARATION.md are reference images, not physical screenshots. Add approved new captures only after review; never overwrite historical v1.2.0 files.

## Decision record

Candidate SHA-256: see M5.2_TEST_REPORT.md. Tester/date: pending. S23 Ultra result: pending. Pad 6 result: pending. R-N301 firmware/result: pending. Issues and screenshot approvals: pending. Physical acceptance does not authorize commit/tag/push/publication; these require separate instructions.
