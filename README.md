# Yamaha Receiver Controller

A native **Android controller for compatible Yamaha network receivers**, built around the **Yamaha legacy XML API**. **Yamaha R-N301** is the primary physically verified receiver. Control volume, sources, DLNA media and Internet Radio directly through the receiver, without an application cloud backend, Yamaha account or Spotify account integration in the app.

**Stable Release: v1.3.0 (code 18) · Android 8.0+ · Eight languages · MIT**

[Download from GitHub Releases](https://github.com/STYL15HH1/Yamaha-Receiver-Controller/releases) · [v1.3.0 release notes](docs/v1.3.0/RELEASE_NOTES.md) · [Protocol documentation](docs/YAMAHA_PROTOCOL.md)

**Independent open-source project. Not affiliated with or endorsed by Yamaha Corporation.**

Version 1.3.0 was released on December 6, 2026, following successful automated validation and physical acceptance.

## Screenshots

Explore the v1.3.0 interface below. Images marked **Native preview** are rendered from the application UI with offline sample data, not physical-device captures. The physical widget capture shows the unchanged widget carried forward from v1.2.0. Click any image for its full-resolution version.

### Phone Experience

<table>
<tr>
  <td align="center" valign="top"><a href="docs/screenshots/v1.3.0/phone-home-spotify.png"><img src="docs/screenshots/v1.3.0/phone-home-spotify.png" width="220" alt="Home with Spotify — Native preview"></a><br><strong>Home with Spotify</strong><br><sub>Native preview</sub></td>
  <td align="center" valign="top"><a href="docs/screenshots/v1.3.0/phone-tuner-preset-names.png"><img src="docs/screenshots/v1.3.0/phone-tuner-preset-names.png" width="220" alt="Personalized Tuner — Native preview"></a><br><strong>Personalized Tuner</strong><br><sub>Native preview</sub></td>
  <td align="center" valign="top"><a href="docs/screenshots/v1.3.0/phone-now-playing.png"><img src="docs/screenshots/v1.3.0/phone-now-playing.png" width="220" alt="Now Playing — Native preview"></a><br><strong>Now Playing</strong><br><sub>Native preview</sub></td>
  <td align="center" valign="top"><a href="docs/screenshots/v1.3.0/phone-settings.png"><img src="docs/screenshots/v1.3.0/phone-settings.png" width="220" alt="Settings — Native preview"></a><br><strong>Settings</strong><br><sub>Native preview</sub></td>
</tr>
</table>

### Tablet Experience

<table>
<tr>
  <td align="center" valign="top"><a href="docs/screenshots/v1.3.0/tablet-home-spotify.png"><img src="docs/screenshots/v1.3.0/tablet-home-spotify.png" width="480" alt="Home with Spotify — Native preview"></a><br><strong>Home with Spotify</strong><br><sub>Native preview</sub></td>
  <td align="center" valign="top"><a href="docs/screenshots/v1.3.0/tablet-tuner-manual-tuning.png"><img src="docs/screenshots/v1.3.0/tablet-tuner-manual-tuning.png" width="480" alt="Tuner &amp; Manual Tuning — Native preview"></a><br><strong>Tuner &amp; Manual Tuning</strong><br><sub>Native preview</sub></td>
</tr>
<tr>
  <td align="center" valign="top"><a href="docs/screenshots/v1.3.0/tablet-settings.png"><img src="docs/screenshots/v1.3.0/tablet-settings.png" width="480" alt="Adaptive Settings — Native preview"></a><br><strong>Adaptive Settings</strong><br><sub>Native preview</sub></td>
  <td align="center" valign="top"><a href="docs/screenshots/v1.3.0/tablet-now-playing.png"><img src="docs/screenshots/v1.3.0/tablet-now-playing.png" width="480" alt="Now Playing — Native preview"></a><br><strong>Now Playing</strong><br><sub>Native preview</sub></td>
</tr>
</table>

### Additional Features

<table>
<tr>
  <td align="center" valign="top"><a href="docs/screenshots/v1.3.0/net-radio-catalogue.png"><img src="docs/screenshots/v1.3.0/net-radio-catalogue.png" width="480" alt="NET RADIO catalogue — Native preview"></a><br><strong>NET RADIO catalogue</strong><br><sub>Native preview</sub></td>
  <td align="center" valign="top"><a href="docs/screenshots/v1.3.0/server-dlna-browser.png"><img src="docs/screenshots/v1.3.0/server-dlna-browser.png" width="480" alt="SERVER / DLNA browser — Native preview"></a><br><strong>SERVER / DLNA browser</strong><br><sub>Native preview</sub></td>
</tr>
</table>

<table>
<tr>
  <td align="center" valign="top"><a href="docs/screenshots/v1.3.0/home-screen-widget.jpg"><img src="docs/screenshots/v1.3.0/home-screen-widget.jpg" width="480" alt="Home Screen Widget — Physical capture · unchanged widget"></a><br><strong>Home Screen Widget</strong><br><sub>Physical capture · unchanged widget</sub></td>
</tr>
</table>

## New in v1.3.0

### Adaptive Dark Hi-Fi interface

- Shared phone and tablet layouts adapt to window size, orientation and font scale. Choose **Automatic**, **Phone** or **Tablet** in Display settings; narrow windows retain a readable fallback even with Tablet selected.
- A compact dashboard brings the active source, Favorites and collapsible Sources together. Tablet layouts place the current-source panel beside volume controls and use an icon navigation rail.
- The application uses a consistent **Dark Hi-Fi** theme. Redesigned Settings group receiver, display, connection, widget and language preferences.
- Larger adaptive rotary controls keep the native Yamaha volume value centered, with confirmed-state Mute in the card header. Expanded rotary cards no longer have a bottom minus/plus row; accessibility increment/decrement actions remain. The compact Tuner volume bar retains minus, mute and plus.
- Adaptive playback controls and clearer media typography emphasize available track, artist and station information. Passive inputs such as Optical have a meaningful source card without unsupported playback buttons.
- Improved Manual Tuning groups step/seek controls into balanced pairs and adapts the frequency field to the available width.
- Optional **Keep screen on while app is visible** applies only while the application is visible.

### Local tuner preset names

Hold a stored preset (or use its accessibility edit action) to add, change or remove a local name. Short taps still select the receiver's preset. **Use RDS name** can fill the editor when the currently tuned station has a confirmed, matching RDS Program Service; saving is explicit. No background station scanning or automatic overwrite occurs.

Names are stored **locally on this Android device**, associated with a receiver profile and the exact preset number, band and frequency. They do not rename, create, overwrite or delete presets in receiver memory. Presets must still be managed using the receiver/remote control. Changed frequencies stop displaying an old mismatched name without deleting the retained label.

Local profiles restore when the receiver's identity can be verified. **Existing unbound profiles from earlier test builds require one explicit selection in the preset editor** to associate them with the verified receiver. If identity cannot be verified, names remain stored but explicit profile selection may be needed after reconnecting. The app does not guess identity from an IP address alone; LAN discovery identity is not cryptographic authentication. There is no cloud synchronization between phone and tablet.

## Continuing features from v1.2.0

### Home Screen Widget

- Power On / Standby, manual Refresh, current source and source-specific station/track metadata.
- Up to four Favorite Sources: one to three are centered; four fill the row. The selected source is highlighted.
- Responsive resizing, light/dark appearance, and an offline/cached state with a stale update time.
- No continuous background polling and no volume controls. All instances use the saved receiver and existing favorites.
- Add it through the launcher's widget picker after connecting in the app; tap the information area to open the app.

### Tuner

FM/AM, manual frequency entry, step tuning, seek, Auto/Mono and available RDS metadata remain supported. The responsive preset grid shows only presets returned by the receiver, with support for up to 40 stored positions; it does not assume all positions are populated. Refresh reloads receiver frequencies, while local names remain a separate display overlay.

### Compatibility Report

Open **Settings → Receiver → Compatibility Report** for read-only GET diagnostics: model and firmware, a capability map, Tuner / RDS / presets, and SERVER / NET RADIO / Spotify / AirPlay information where available. Declared capability, successful API reads and runtime readiness are distinct: “Not Ready” does not mean unsupported. AirPlay information is declaration-based where advertised.

Use **Copy Report** or **Share Report** explicitly. No automatic telemetry or uploads occur. Export excludes IP address and System_ID, as well as raw XML, raw errors, network identifiers and station/track metadata. Unfamiliar identity formats may appear as unknown.

Only **Yamaha R-N301** is physically verified. Reports can diagnose another local Yamaha model without enabling normal controls or establishing physical compatibility. See the [v1.2.0 release notes](docs/RELEASE_NOTES_v1.2.0.md) and [final validation](docs/VALIDATION_v1.2.0.md).

## Features

| Area | Controls and capabilities |
| --- | --- |
| Receiver | Automatic SSDP discovery, saved receiver reconnect, manual IPv4/hostname fallback, receiver status, Power / Standby and firmware information |
| Volume | Native Yamaha values, adaptive live rotary with header Mute, accessibility adjustment, and compact Tuner − / Mute / + controls |
| Favorites | Up to four configurable quick sources, with saved order |
| Tuner | FM / AM, saved-preset recall, manual tuning, seek, FM Auto / Mono, available RDS metadata and local preset names |
| Spotify | Receiver-provided track/artist/album metadata and Previous / Play-Pause / Next |
| SERVER / DLNA | Browse receiver-visible media in continuous lists with automatic pagination, local search, folder navigation and playback controls |
| Net Radio | Multi-level receiver catalogue browsing, search within the loaded menu, station selection, Now Playing and Stop |

Sources include **Tuner, CD, Optical, Line 1–3, Spotify, SERVER, Net Radio and AirPlay**, plus **Coaxial when advertised/supported by the receiver**. AirPlay is source selection only. Available controls reflect the receiver's supported capabilities.

Volume remains in native receiver units; the app does not invent a dB conversion. Spotify is controlled through the R-N301, without a Spotify SDK, Web API or OAuth flow.

SERVER and Net Radio share a compact browser toolbar and continuous lists. Search filters only the loaded directory on the Android device. **App Home** in the receiver header or tablet rail returns to the main Receiver screen without changing input or playback. The separate **Server root / Radio root** folder button returns to the current catalogue root. Receiver / Now Playing navigation follows the adaptive layout; expanded screens use the navigation rail.

## Languages and appearance

Choose **System default** or English, Español, Deutsch, Français, Italiano, Polski, 한국어 or 日本語.

The application is **Dark Hi-Fi only**. Home Screen Widget appearance remains independently configurable as **System / Light / Dark**. Display layout and Keep Screen On preferences are saved locally.

## Compatibility

**Yamaha R-N301 is the primary and physically tested target.** The application communicates through Yamaha's legacy local XML control endpoint: `/YamahaRemoteControl/ctrl`.

Other Yamaha network receivers exposing the same legacy XML API may be partially or fully compatible. Yamaha R-N500 and selected older RX-V and RX-A receivers are potential compatibility candidates only; they are not claimed as supported, verified or tested. The current connection check still requires an R-N301 model identification; the diagnostic report does not broaden normal device acceptance.

Compatibility can vary because receivers expose different inputs, tuner capabilities, network services and XML command trees.

If you test another receiver, please [open a GitHub issue](https://github.com/STYL15HH1/Yamaha-Receiver-Controller/issues) with the exact Yamaha model, working features and non-working features.

### Tested devices

| Device / feature | Yamaha R-N301 |
| --- | --- |
| Device/model status | Verified |
| Power | Verified |
| Volume/Mute | Verified |
| Sources | Verified |
| Tuner | Verified |
| Spotify | Verified |
| NET RADIO | Verified |
| SERVER/DLNA | Verified |

## Requirements

- A **Yamaha R-N301** network receiver. Other Yamaha models have not been validated and are not guaranteed to work.
- **Android 8.0 or newer** (minSdk 26).
- Phone and receiver reachable on the same local network, with the receiver's network features available.
- Network standby enabled on the receiver if you want to wake it from standby.

Manual connection is available when the network blocks multicast discovery.

## Installation

1. Open [GitHub Releases](https://github.com/STYL15HH1/Yamaha-Receiver-Controller/releases).
2. Download the signed **Yamaha-Receiver-Controller-v1.3.0.apk** release asset.
3. Open the APK on your phone or tablet and, when prompted, allow installation from the trusted browser or file manager.
4. Discover your receiver or enter its address in Settings.

Android may display security or Play Protect warnings for applications installed outside Google Play. Verify the download source and review any warning before proceeding; do not disable Play Protect globally.

Version 1.3.0 keeps the existing package and production signing identity and increases versionCode from 17 to 18, allowing an in-place update from signed v1.2.0. Install over the existing application to retain local settings; do not uninstall first. Physical upgrade and persistence testing completed successfully. Updates require the same package and signing identity. A differently signed development installation cannot be updated in place with the production APK; uninstalling it removes local settings.

## Net Radio and YTuner

The app browses the Internet Radio catalogue **exposed by the receiver**. Catalogue navigation and station selection use Yamaha XML; the receiver retrieves and plays the audio. The app does not proxy radio streams, query Radio Browser directly, or submit arbitrary stream URLs.

The receiver can use its normal Internet Radio service where available. **YTuner is not an application dependency and is not bundled.** Advanced users may independently configure it at receiver/network level as a self-hosted catalogue alternative. Service availability and catalogue contents depend on the chosen backend.

## Privacy and network model

Receiver control happens over the local network. The app has **no analytics, advertising, telemetry, application cloud backend or required user account**.

Legacy receiver control uses cleartext HTTP. The transport restricts destinations to local/private IPv4 addresses, uses fixed receiver endpoints and disables proxies/redirects. Discovery uses SSDP multicast. Hostnames are resolved through Android's network resolver; numeric addresses avoid hostname lookups. The author link opens an external browser only when selected.

The receiver and its Spotify, radio or DLNA services have their own network behavior; this app does not provide or authenticate those services.

## Architecture

~~~text
Jetpack Compose
    ↓
ViewModel / StateFlow
    ↓
YamahaRepository
    ↓
Yamaha XML protocol / HTTP transport
    ↓
Yamaha R-N301
~~~

XML construction and parsing are isolated from Compose. Communication stays local, and the app does not proxy audio. SERVER and Net Radio content is handled by the receiver itself.

## Build from source

Use **JDK 17**, the checked-in **Gradle 9.6.0 wrapper**, Android SDK platform 37 and build tools 36.0.0. Accept SDK licenses and configure ANDROID_HOME or an untracked local.properties.

~~~sh
./gradlew testDebugUnitTest assembleDebug
~~~

Use gradlew.bat on Windows. Debug APKs are for development, not the normal end-user installation.

Signed release builds use owner-controlled Gradle properties configured outside the repository:

- YAMAHA_RELEASE_STORE_FILE
- YAMAHA_RELEASE_KEY_ALIAS
- YAMAHA_RELEASE_STORE_PASSWORD
- YAMAHA_RELEASE_KEY_PASSWORD

~~~sh
./gradlew assembleRelease lint lintRelease
~~~

Release builds fail if signing properties are missing; debug builds remain independent. Never commit keystores or signing credentials. See [v1.3.0 release preparation](docs/v1.3.0/M5.2_RELEASE_PREPARATION.md) for candidate validation and signing evidence; [earlier release preparation](docs/RELEASE_PREPARATION.md) remains historical.

## Known limitations

- Other receiver models are not guaranteed.
- AirPlay is input selection only; Spotify Stop, Shuffle and Repeat are not implemented.
- Preset storage, tone controls, speaker A/B selection and Sleep are not implemented.
- SERVER and Net Radio search cover the loaded menu, not the entire catalogue. Loading is bounded to 64 pages and 90 seconds; large or slow menus can reach those limits.
- Another controller can change the receiver menu during browsing. Unavailable services/media and missing metadata are reported without inventing content.
- No direct stream URLs or artwork fetching. Widget actions use finite background jobs; there is no continuous background polling.

## Documentation

- [v1.3.0 release notes](docs/v1.3.0/RELEASE_NOTES.md)
- [Release Candidate validation](docs/v1.3.0/M5.2_TEST_REPORT.md)
- [Physical acceptance checklist](docs/v1.3.0/PHYSICAL_ACCEPTANCE_CHECKLIST.md)

- [Yamaha protocol and verified commands](docs/YAMAHA_PROTOCOL.md)
- [Capability audit and unresolved features](docs/RN301_CAPABILITY_AUDIT.md)
- [Discovery](docs/DISCOVERY.md)
- [Final v1.2.0 validation](docs/VALIDATION_v1.2.0.md)
- [Widget implementation notes](docs/WIDGET_REFINEMENT_v1.2.0.md)
- [Physical test findings](docs/PHYSICAL_TEST_CHECKLIST.md)
- [v1.2.0 release notes](docs/RELEASE_NOTES_v1.2.0.md)
- [Third-party notices](THIRD_PARTY_NOTICES.md)

## License and attribution

Original project source is licensed under the [MIT License](LICENSE). Third-party resources and supplied brand artwork retain their respective ownership and terms; the MIT license does not grant trademark or logo rights.

Yamaha is a trademark of Yamaha Corporation, Spotify of Spotify AB, and AirPlay of Apple Inc. This project is not affiliated with, endorsed by, or supported by those companies.

Created by [STYL15HH1](https://github.com/STYL15HH1).
