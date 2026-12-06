# M1 Adaptive UI & Tablet Mode

Date: 2026-12-04. Baseline 3686403f331bd724ded838bfd8d68759b50d1e4a. Development version remains 1.2.0 / 17.

## Implementation

- SettingsStore/SharedPreferences add display_layout and keep_screen_on. Defaults Automatic and false; unknown layout values fall back to Automatic. All five new labels are translated in all eight locales.
- AdaptiveLayoutPolicy classifies compact <600, medium 600–839 and expanded >=840dp. Automatic supports panes from 840dp; forced Tablet from 720dp. Both require width >=720*fontScale (minimum scale 1) and height >=240dp. Phone always stays single-column. Available window dimensions, not model names or orientation, control the result.
- ReceiverScreen retains global connection/power/refresh controls. Expanded navigation offers App Home, Tuner, Now Playing and Settings via existing callbacks; source selection remains in Favorites/available sources. Header Back/Home behavior is unchanged.
- AdaptiveSections changes measurement/placement without replacing child compositions. Home places volume/current playback beside Favorites/sources. Tuner places player/manual controls beside the existing responsive preset grid. Player separates metadata from controls. Settings separates general/display from receiver/application groups. Readable informational pages retain the 720dp cap; adaptive content caps at 1280dp.
- Main pages retain one bounded outer vertical scroll so long preset/settings content stays reachable at short heights; browser and supporting playback scroll independently. Browser remains one authoritative list and one repository session. Local search is saveable; identity-aware reset avoids resetting restored scroll merely because composition was recreated.
- Window geometry changes cancel an active rotary interaction rather than finish at new coordinates. Existing live writer cancellation is reused; no new volume commands are introduced.
- KeepScreenOn uses only FLAG_KEEP_SCREEN_ON, enabled while lifecycle is STARTED or RESUMED, and clears on stop, preference change or disposal. No wake lock/service/polling added.

## Dependency decision

Material3 Adaptive offers window classes and pane scaffolds and is conceptually compatible with this Compose app. Official candidate reviewed at M0: stable 1.3.0; exact binary compatibility was not asserted. M1 needs stable re-placement of existing page content, not a new pane navigation history. Existing BoxWithConstraints, Layout and lifecycle APIs cover those needs. No Adaptive dependency was added and no upgrade was required. This is a deliberate minimal-dependency decision, not a claim that Adaptive is incompatible. The unchanged stack was compiled and tested.

Reference: https://developer.android.com/jetpack/androidx/releases/compose-material3-adaptive

## Boundaries

One MainActivity, one activity ViewModel, one application ReceiverRuntime. Repository/protocol/discovery/widget/Compatibility Report implementation untouched. No custom names, volume safety or fullscreen M4 work. Current receiver identifiers and Favorites configuration remain authoritative. Preset count 0/1/6/40 and previous frequency labels remain supported. No final release versioning or publication.

## Physical checklist

- S23 Ultra: compact portrait parity, landscape, large fonts, keyboard, theme/language changes, all layout modes and narrow forced-Tablet fallback.
- Pad 6: portrait, landscape, split-screen and live resize; Home/Tuner/browser/player/Settings supporting sections; 40-preset reachability and no oversized text/control stretching.
- R-N301: power, native volume/mute, resize during a volume gesture, input/Favorites, FM/AM/manual/seek/Auto-Mono/RDS/preset selection, SERVER search/pagination/folders, NET RADIO and Spotify.
- Verify Back vs browser folder Back vs App Home; search/scroll across rotation; foreground-only screen awake including multiwindow visibility, background and disabled preference.
- Recheck widget instances, centered favorite counts, cache/offline and Compatibility Report privacy/read-only behavior.

No physical acceptance is claimed. Large-font short windows may intentionally use a single pane. Scroll restoration tests exercise Compose saved state, not Android process death of the receiver runtime. Side navigation does not directly switch sources, avoiding accidental receiver writes.
