# v1.3.0 - Adaptive UI & Tuner Personalization

Stable release. Automated validation and physical acceptance completed successfully.

## New features

- Adaptive phone and tablet layouts with Automatic, Phone and Tablet preferences, including readable fallbacks for narrow windows and large text.
- Local tuner preset names: hold a preset to edit its name, or use the accessibility edit action. A confirmed RDS station name can fill the editor for explicit saving.
- Local receiver profiles keep names associated with the receiver and exact preset/band/frequency.
- Optional Keep Screen On while the app is visible.

## UI and usability improvements

- Dark Hi-Fi design, compact Home dashboard, prominent active-source cards, organized Favorites/Sources and tablet navigation rail.
- Redesigned Settings with adaptive section layouts.
- Larger rotary volume controls, centered native Yamaha values and header Mute. Compact Tuner minus/mute/plus controls remain available.
- Adaptive playback buttons and clearer track/station typography; passive inputs show source information without invented playback controls.
- Cleaner preset grids and better-balanced Manual Tuning controls.

## Fixes and reliability

- Restore local names through verified receiver-profile association after reconnection; retain names when identity is unavailable instead of guessing a profile.
- Finish local name/profile writes before reporting success, preserving previous state if a write fails.
- Prevent stale names from appearing against a changed preset frequency; RDS suggestions require a matching confirmed station.
- Retain existing receiver controls, discovery, browsing/search/pagination, widget instances and passive Compatibility Report. No additional recurring polling or measured performance improvement is claimed.

## Compatibility and upgrade notes

- Android 8.0 or newer; English, Spanish, German, French, Italian, Polish, Korean and Japanese.
- R-N301 remains the only physically verified reference receiver. Other models are not newly claimed as verified; legacy API and service availability vary.
- Same application ID and production signing certificate as v1.2.0; versionCode increases to 18. Install over the existing signed app to preserve settings. Physical upgrade and persistence testing completed successfully.
- Custom names are local display labels only: receiver preset memory is unchanged. Names do not synchronize across Android devices.
- Existing unbound profiles from earlier test builds need one explicit selection in the preset editor. Without verifiable receiver identity, explicit association may be needed after reconnecting; stored names are retained.
- Application appearance is Dark Hi-Fi only; widget System/Light/Dark appearance remains independent.

## Known limitations

- Receiver/network identity is not cryptographic authentication. Local legacy control requires HTTP on a trusted LAN.
- Receiver presets are retrieved/selected only; creation, overwrite and deletion are managed on the receiver/remote.
- AirPlay remains input selection only; Spotify Stop/Shuffle/Repeat are not implemented. Network services and metadata depend on the receiver.
- SERVER/NET RADIO search covers the loaded menu; loading remains bounded to 64 pages/90 seconds. YTuner is optional, not an app dependency.
- No fullscreen mode, source renaming or application-side volume limit is included.

Independent open-source project; not affiliated with or endorsed by Yamaha Corporation.
