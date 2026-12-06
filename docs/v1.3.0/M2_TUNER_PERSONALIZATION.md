# M2 Tuner Personalization

2026-12-05. M1.3 visual design was accepted by the user; no unperformed physical regression tests are claimed. M2 physical acceptance remains pending.

## Interaction and presentation

Stored preset numbers and receiver-provided frequencies remain primary. Optional local names appear underneath, one line with ellipsis. All 40 positions are supported. The existing adaptive grid and selected colors remain; when any name is present the grid reserves a consistent minimum tile height of 76dp rather than 68dp, with natural growth for larger fonts. Unnamed presets show no placeholder text. Existing receiver-title/station metadata is not repurposed as a custom name.

Short tap follows the existing preset-selection command flow. Long press opens the local editor and does not retune. The same action is available through Compose custom accessibility actions. A localized hint explains long press. Editing is possible only for a preset whose receiver-provided band/frequency can be interpreted safely.

The editor shows preset number, band, frequency, custom name, and eligible current RDS Program Service. Save trims surrounding whitespace; an empty saved name removes the label. Remove deletes only the exact local label. Cancel leaves it untouched. Control characters and unpaired surrogates are rejected; the limit is 40 Unicode code points, not UTF-16 code units. Unicode/international names are supported. The editor uses saveable state and adaptive dialog bounds; entered text survives layout mode changes and saved-state restoration. If the receiver/preset key changes, saving that stale editor is disabled.

On Home and the detailed Tuner, a matching custom name precedes RDS. Frequency, preset, band, status and Radio Text stay receiver-owned. These are presentation parameters, never mutations of NowPlaying or Yamaha identifiers. Compatibility Report and widget implementations are unchanged and receive only canonical metadata.

## Local receiver identity

PresetNameStore uses the existing SettingsStore/SharedPreferences architecture and adds no dependency. Each receiver profile gets a random local UUID. A trustworthy UDN from existing verified discovery, or the already-fetched supported UPnP description, may be associated with that UUID by a local SHA-256 digest. No extra identity request or discovery scan is made. Model names, System_ID and IP addresses are not used as receiver identity.

When a UDN is known and linked, the local profile is restored automatically, including across IP changes. If no reliable identifier is available, the app asks the user to choose or create a local receiver profile. This is explicit association, not an IP-based guess. Such a connection requires profile selection again after reconnect/restart; stored names remain intact. Users can select the profile from the Presets panel. An unlinked local profile can be explicitly associated with a subsequently verified UDN; conflicting known identities cannot be silently merged. Phone and tablet installations maintain independent local UUIDs/names.

This conservative fallback is intentional for the R-N301, whose control API may work while description XML is unavailable. It prevents another receiver at a reused IP inheriting names. Names survive application restart, reboot and normal updates in app-private preferences; clearing app data or uninstalling is not a supported preservation path. No cloud, telemetry, upload or synchronization is implemented.

## Canonical station keys and refresh handling

Each label is keyed by local receiver UUID + preset number (1-40) + FM/AM band + integer frequency in Hz. BigDecimal exact conversion normalizes MHz/kHz/Hz without floating-point comparisons. Receiver preset-title interpretation is reused; XML parsing and command builders are unchanged.

Labels are retained under immutable station keys. A successful preset refresh returning a changed band/frequency immediately stops displaying the old label for that slot. It can receive a new label under its new key. Failed refreshes, absent entries or unavailable frequency data never delete saved names. Restoring exactly the same old station key may make its retained label visible again. An authoritative list contradicting live cached station metadata also prevents the old active name being shown.

## RDS suggestion provenance

RdsConfirmation observes existing tuner read results only. It requires two consistent ready/tuned observations for the same preset/band/frequency and Program Service. A station change quarantines unchanged PS text carried from the previous station until a different name or a cleared-then-confirmed name is observed. Tuning commands and read failures invalidate confirmation. The editor additionally requires a connected, non-stale, powered-on receiver, active Tuner, no tuner error and an exact target-key match.

No preset switching, additional polling or background scanning is used to gather names. If confirmation is insufficient, Use RDS name is disabled. Clicking it fills the text field; saving remains explicit. Existing custom names are never overwritten automatically. Conservative confirmation can withhold an otherwise plausible RDS name; manual naming remains available.

## Architecture and scope

- Pure model: PresetNames.kt (keys, validation, RDS confirmation).
- Persistence: PresetNameStore.kt, owned by existing AppSettings.
- Existing repository: exposes local-only connection provenance and observed confirmed RDS. Existing transport calls/order/command semantics remain unchanged.
- Existing ReceiverViewModel: local profile selection and state exposure.
- Existing TunerScreen/PresetGrid/PresetCard: editor entry, name line and profile control.
- PresetNameEditor.kt: local editor/profile dialog.
- ActiveSourceCard/TunerHeroInformation: optional presentation override.
- Nineteen new resource strings in all eight languages.

No preset creation/deletion/overwrite, new Yamaha XML, polling interval change, discovery implementation change, widget/report change, dependency upgrade, theme change or M3 work. M2.1 is queued separately and must not begin until M2 validation and its signed APK are complete. M1.3 rotary dimensions are preserved in M2.

## Validation and previews

Nine pure-model/storage tests, three repository integration tests and 13 native production preview/interaction cases extend the unchanged 571-test baseline. Coverage includes 40 positions, Unicode, persistence, receiver isolation/rebinding, frequency mismatch/failure retention, RDS eligibility, long press/accessibility versus short tap, no network commands during editing, raw metadata/export isolation, editor restoration, Home precedence, phone/tablet/narrow/large-font layouts and 40-preset reachability.

Native gallery: `.work/previews/v1.3.0/M2/index.html`. Dialog frames draw the actual Android dialog decorView because Robolectric activity PixelCopy otherwise captures the wrong window. All data is deterministic/offline sample UI, not physical receiver evidence. Final results and signed artifact details are recorded in M2_TEST_REPORT.md.

## Physical checklist

Test S23 Ultra/Pad 6/R-N301: tap versus long press, TalkBack edit action, save/cancel/remove/empty name, Unicode and long names, FM/AM and slots through 40, RDS matching/unavailable/stale transitions, local profile selection and verified-UDN reconnect, restart/update persistence, actual receiver preset overwrite, offline/failed refresh, Home name precedence, rotation/keyboard/font scaling, widget and report regressions. M2 physical acceptance remains pending.
