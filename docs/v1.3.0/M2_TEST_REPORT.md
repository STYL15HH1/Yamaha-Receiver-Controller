# M2 test and artifact report

2026-12-05. Automated milestone complete; physical acceptance pending.

## Validation

- Complete Gradle test: **596 passed**, zero failures/errors/skips across 62 suites.
- Original 571-test baseline unchanged byte-for-byte; added 9 pure model/storage, 3 repository integration, 13 native production preview/interaction cases.
- Debug lint: zero errors, 10 warnings. Release lint: zero errors, 12 warnings. Counts/IDs unchanged from M1.3 (target API, local HTTP, unused resources, icon formats, plural heuristic).
- Signed `assembleRelease`: BUILD SUCCESSFUL.
- `git diff --check`: passed.
- 13 native production previews reviewed; `.work/previews/v1.3.0/M2/index.html`.

Tests cover create/edit/remove/empty names, Unicode code points/control rejection, persisted restoration, all40 slots, FM/AM normalization, receiver isolation/rebinding without added reads, authoritative frequency mismatch and failed-refresh retention, strict matching/stale RDS, long press/custom accessibility action versus short-tap commands, zero commands during local edits, saveable editor state, raw metadata/export isolation, phone/tablet/narrow/large fonts and ellipsized names. Dialog width/layout idling and multi-window native capture issues found during testing were resolved; final tests pass without excluding cases.

## Scope and identity

No protocol, command builder/parser, discovery implementation, widget, Compatibility Report, theme, dependency or rotary component changes. Repository additions observe existing reads for local connection identity and RDS confirmation; they add no transport call or polling. The local profile fallback and immutable station-key stale-label policy are documented in M2_TUNER_PERSONALIZATION.md. Without a confirmed hardware UDN, users explicitly select a local receiver profile after reconnect; labels remain persisted. No IP-only identity guess.

Modified existing application files:
- `app\src\main\java\com\styl15hh1\rn301controller\data\model\FmTuning.kt`
- `app\src\main\java\com\styl15hh1\rn301controller\data\repository\YamahaRepository.kt`
- `app\src\main\java\com\styl15hh1\rn301controller\data\settings\AppSettings.kt`
- `app\src\main\java\com\styl15hh1\rn301controller\ui\ActiveSourceCard.kt`
- `app\src\main\java\com\styl15hh1\rn301controller\ui\ReceiverViewModel.kt`
- `app\src\main\java\com\styl15hh1\rn301controller\ui\TunerControls.kt`
- `app\src\main\java\com\styl15hh1\rn301controller\ui\TunerScreen.kt`
- `app\src\main\res\values\strings.xml`
- `app\src\main\res\values-de\strings.xml`
- `app\src\main\res\values-es\strings.xml`
- `app\src\main\res\values-fr\strings.xml`
- `app\src\main\res\values-it\strings.xml`
- `app\src\main\res\values-ja\strings.xml`
- `app\src\main\res\values-ko\strings.xml`
- `app\src\main\res\values-pl\strings.xml`

Added model/storage/editor files: PresetNames.kt, PresetNameStore.kt, PresetNameEditor.kt. Three new M2 test files. All eight locales include the19 new strings. M1.3 visual acceptance is recorded separately from unperformed functional regression testing.

## Signed M2 test APK

- Path: `D:\Codex\Projects\Yamaha\.work\testing\v1.3.0\M2\Yamaha-Receiver-Controller-v1.3.0-M2-test.apk`
- Size: 9,193,439 bytes (8.77 MiB)
- SHA-256: `BDFAA5C1749F434D670522D95AFCD00F5FE76F86B4CEE6194EB003EC9B787693`
- applicationId: `com.styl15hh1.rn301controller`
- versionName: `1.2.0`; versionCode: `17`
- Certificate SHA-256: `AB:2A:CE:5A:9A:33:D2:F9:EC:C1:D3:48:2D:FA:51:58:DD:AE:44:A5:89:79:FA:18:5E:F1:32:96:E0:1D:A0:92`
- aapt2 identity/version/non-debuggable and apksigner verification passed.

Archived M1/M1.1/M1.2/M1.3 APK hashes verified unchanged. No signing secrets printed. This M2 artifact is preserved before starting the separately authorized M2.1 refinement.

## Git and remaining acceptance

No staged files, commit, tag, push or publication. Existing milestone changes remain uncommitted. M2 physical testing remains pending; use the checklist in M2_TUNER_PERSONALIZATION.md. M2.1 is the next authorized task; M3 remains out of scope.

```text
 M app/src/main/java/com/styl15hh1/rn301controller/MainActivity.kt
 M app/src/main/java/com/styl15hh1/rn301controller/data/model/FmTuning.kt
 M app/src/main/java/com/styl15hh1/rn301controller/data/repository/YamahaRepository.kt
 M app/src/main/java/com/styl15hh1/rn301controller/data/settings/AppSettings.kt
 M app/src/main/java/com/styl15hh1/rn301controller/ui/CompactSourceTile.kt
 M app/src/main/java/com/styl15hh1/rn301controller/ui/ExpandableSources.kt
 M app/src/main/java/com/styl15hh1/rn301controller/ui/ExpandableVolume.kt
 M app/src/main/java/com/styl15hh1/rn301controller/ui/MediaBrowserScreen.kt
 M app/src/main/java/com/styl15hh1/rn301controller/ui/PlayerScreen.kt
 M app/src/main/java/com/styl15hh1/rn301controller/ui/PowerAction.kt
 M app/src/main/java/com/styl15hh1/rn301controller/ui/QuickSourcesUi.kt
 M app/src/main/java/com/styl15hh1/rn301controller/ui/ReceiverHeader.kt
 M app/src/main/java/com/styl15hh1/rn301controller/ui/ReceiverScreen.kt
 M app/src/main/java/com/styl15hh1/rn301controller/ui/ReceiverTheme.kt
 M app/src/main/java/com/styl15hh1/rn301controller/ui/ReceiverViewModel.kt
 M app/src/main/java/com/styl15hh1/rn301controller/ui/RotaryVolumeControl.kt
 M app/src/main/java/com/styl15hh1/rn301controller/ui/SettingsScreen.kt
 M app/src/main/java/com/styl15hh1/rn301controller/ui/SourceTiles.kt
 M app/src/main/java/com/styl15hh1/rn301controller/ui/TunerControls.kt
 M app/src/main/java/com/styl15hh1/rn301controller/ui/TunerScreen.kt
 M app/src/main/java/com/styl15hh1/rn301controller/ui/VolumeControls.kt
 M app/src/main/res/values-de/strings.xml
 M app/src/main/res/values-es/strings.xml
 M app/src/main/res/values-fr/strings.xml
 M app/src/main/res/values-it/strings.xml
 M app/src/main/res/values-ja/strings.xml
 M app/src/main/res/values-ko/strings.xml
 M app/src/main/res/values-pl/strings.xml
 M app/src/main/res/values/strings.xml
 M app/src/main/res/values/themes.xml
 M app/src/test/java/com/styl15hh1/rn301controller/CompatibilityUiTest.kt
 M app/src/test/java/com/styl15hh1/rn301controller/HomeUiTest.kt
 M app/src/test/java/com/styl15hh1/rn301controller/TunerPlayerUiTest.kt
 M app/src/test/java/com/styl15hh1/rn301controller/V074HomeUiTest.kt
 M app/src/test/java/com/styl15hh1/rn301controller/V076UiTest.kt
 M app/src/test/java/com/styl15hh1/rn301controller/VolumeValuePolishTest.kt
?? app/src/main/java/com/styl15hh1/rn301controller/data/model/PresetNames.kt
?? app/src/main/java/com/styl15hh1/rn301controller/data/settings/PresetNameStore.kt
?? app/src/main/java/com/styl15hh1/rn301controller/ui/ActiveSourceCard.kt
?? app/src/main/java/com/styl15hh1/rn301controller/ui/AdaptiveLayoutPolicy.kt
?? app/src/main/java/com/styl15hh1/rn301controller/ui/AdaptiveSections.kt
?? app/src/main/java/com/styl15hh1/rn301controller/ui/CompactVolumeActions.kt
?? app/src/main/java/com/styl15hh1/rn301controller/ui/HiFiCard.kt
?? app/src/main/java/com/styl15hh1/rn301controller/ui/HomeDashboard.kt
?? app/src/main/java/com/styl15hh1/rn301controller/ui/KeepScreenOn.kt
?? app/src/main/java/com/styl15hh1/rn301controller/ui/PresetNameEditor.kt
?? app/src/main/java/com/styl15hh1/rn301controller/ui/ReceiverNavigationRail.kt
?? app/src/main/res/drawable/ic_display.xml
?? app/src/main/res/drawable/ic_info.xml
?? app/src/main/res/drawable/ic_language.xml
?? app/src/main/res/drawable/ic_mute.xml
?? app/src/main/res/drawable/ic_star.xml
?? app/src/main/res/drawable/ic_volume.xml
?? app/src/main/res/drawable/ic_widget.xml
?? app/src/main/res/values-v31/
?? app/src/test/java/com/styl15hh1/rn301controller/M11DesignSystemTest.kt
?? app/src/test/java/com/styl15hh1/rn301controller/M11ProductionPreviewTest.kt
?? app/src/test/java/com/styl15hh1/rn301controller/M11VisualPreviewTest.kt
?? app/src/test/java/com/styl15hh1/rn301controller/M12InteractionTest.kt
?? app/src/test/java/com/styl15hh1/rn301controller/M12ProductionPreviewTest.kt
?? app/src/test/java/com/styl15hh1/rn301controller/M13ControlsTest.kt
?? app/src/test/java/com/styl15hh1/rn301controller/M13ProductionPreviewTest.kt
?? app/src/test/java/com/styl15hh1/rn301controller/M1AdaptiveUiTest.kt
?? app/src/test/java/com/styl15hh1/rn301controller/M1PolicyTest.kt
?? app/src/test/java/com/styl15hh1/rn301controller/M2PresetNamesTest.kt
?? app/src/test/java/com/styl15hh1/rn301controller/M2ProductionPreviewTest.kt
?? app/src/test/java/com/styl15hh1/rn301controller/M2RepositoryIntegrationTest.kt
?? docs/v1.3.0/
```
