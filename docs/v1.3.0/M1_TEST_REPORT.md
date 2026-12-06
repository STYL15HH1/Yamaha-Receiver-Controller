# M1 automated test report

Date: 2026-12-04. Automated status: **PASS**. Physical acceptance: **PENDING**.

Baseline: 3686403f331bd724ded838bfd8d68759b50d1e4a (v1.2.0). No commit, tag, push, publication or GitHub release edits.

## Validation evidence

- Complete Gradle `test`: 486 tests in 52 suites, zero failures/errors/skips.
- `lintDebug`: zero errors, 8 warnings.
- `lintRelease`: zero errors, 8 warnings.
- `git diff --check`: passed.
- Signed `assembleRelease`: passed using existing owner signing configuration.
- No dependency or version changes. Package identity verified with aapt2; signature verified with apksigner. Release is not debuggable.

Warnings: IconXmlAndPng, InsecureBaseConfiguration, OldTargetApi, UnusedResources. These concern existing target/build metadata, legacy cleartext networking, unused resources and launcher artwork. New test uses the deprecated JUnit4 Compose rule solely to pair with its available StateRestorationTester adapter; no production dependency upgrade. All existing test assertions retained.

## Added coverage

M1PolicyTest (3 tests): boundaries 599/600/839/840dp; font scales 1/1.3/2; all three modes; short height and forced-Tablet fallback; defaults, unknown enum fallback and preference round trip.

M1AdaptiveUiTest (6 tests): expanded Home and preference/width changes with no receiver commands; resize during active rotation cancels without writing; side Settings navigation and Back to Home; 0/1/6/40 responsive presets in supporting pane; browser search/scroll across width change and Compose saved-state restoration with no action callback; Keep Screen On enable/disable, stopped/started lifecycle and disposal. Existing tests cover phone hierarchy, full feature navigation, pagination/search, tuner actions, localization, widget and Compatibility Report.

First full run detected changed compact Settings visibility; fixed by appending Display controls after original compact sections. Existing GlobalHeaderUiTest was unchanged and passes. No UI test claims full Android process-death restoration or hardware validation.

## Test APK (not the M5 release)

- Path: `D:\Codex\Projects\Yamaha\.work\testing\v1.3.0\M1\Yamaha-Receiver-Controller-v1.3.0-M1-test.apk`
- Size: 9,103,823 bytes
- SHA-256: `58F6ABC173842FD33D96312226F9957CD24758367C91D0A646571D244E430FD9`
- Application ID: `com.styl15hh1.rn301controller`
- versionName: `1.2.0`; versionCode: `17`
- Certificate SHA-256: `AB:2A:CE:5A:9A:33:D2:F9:EC:C1:D3:48:2D:FA:51:58:DD:AE:44:A5:89:79:FA:18:5E:F1:32:96:E0:1D:A0:92`

The named intermediate artifact is separate from archived v1.2.0 assets. Installing this same-version signed APK is intended as a development update, not a final v1.3.0 release.

## Changed files

Tracked implementation changes:

- `app/src/main/java/com/styl15hh1/rn301controller/MainActivity.kt`
- `app/src/main/java/com/styl15hh1/rn301controller/data/settings/AppSettings.kt`
- `app/src/main/java/com/styl15hh1/rn301controller/ui/MediaBrowserScreen.kt`
- `app/src/main/java/com/styl15hh1/rn301controller/ui/PlayerScreen.kt`
- `app/src/main/java/com/styl15hh1/rn301controller/ui/ReceiverScreen.kt`
- `app/src/main/java/com/styl15hh1/rn301controller/ui/SettingsScreen.kt`
- `app/src/main/java/com/styl15hh1/rn301controller/ui/TunerScreen.kt`
- `app/src/main/res/values-de/strings.xml`
- `app/src/main/res/values-es/strings.xml`
- `app/src/main/res/values-fr/strings.xml`
- `app/src/main/res/values-it/strings.xml`
- `app/src/main/res/values-ja/strings.xml`
- `app/src/main/res/values-ko/strings.xml`
- `app/src/main/res/values-pl/strings.xml`
- `app/src/main/res/values/strings.xml`

Added: ui/AdaptiveLayoutPolicy.kt, ui/AdaptiveSections.kt, ui/KeepScreenOn.kt, M1PolicyTest.kt, M1AdaptiveUiTest.kt. Planning documents ROADMAP, ARCHITECTURE_AUDIT, IMPLEMENTATION_PLAN updated; M1_ADAPTIVE_UI and this report created. Paths are under the existing app package or docs/v1.3.0 respectively.

Repository/protocol/discovery/widget/Compatibility Report source, signing/build configuration, package and version untouched. Working tree contains only unstaged modifications/new files; no staging performed.

## Physical gate and limitations

See M1_ADAPTIVE_UI.md for the S23 Ultra / Pad 6 / R-N301 checklist. Test portrait/landscape/split-screen, all layout modes and enlarged fonts, IME, light/dark, translated strings, 40 presets, browser paths/search/scroll, volume gesture resize, visible-only screen awake, connection recovery, widget and report regressions. Expanded main content uses shared outer scrolling; browser/player have independent scroll. Very narrow/short or large-font windows intentionally fall back. Side navigation does not select receiver sources. No physical tests were performed in this milestone session.
