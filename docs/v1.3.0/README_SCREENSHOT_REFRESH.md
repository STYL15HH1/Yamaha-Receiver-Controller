# v1.3.0 README screenshot refresh

Release baseline: `d8d35f33c20dccd83b6aa2dface63c98181b393b`. The user confirms publication and physical acceptance. This task changes documentation and image derivatives only; it does not change release assets or the tag.

## Selection and provenance

11 images: four Phone, four Tablet, two browser previews and one physical widget capture. M2.2 is used for Home, Tuner and Now Playing. M1.2 Settings captures are reused because the depicted category/Display UI remains the final design; the collapsed phone view also avoids the Receiver detail's address. Older rotary/tuner layouts and accessibility stress fixtures were rejected. UI labels are English; tuner RDS sample text is Polish receiver-style metadata, not an untranslated control. No suitable newer physical application captures were found in docs/screenshots; the existing physical widget is retained because its presentation is unchanged.

The user explicitly approved regenerating only SERVER and NET RADIO previews. Existing unchanged M11ProductionPreviewTest.tabletServer/tabletRadio were run against the published production code with normal scale, English locale and deterministic offline data. Both passed (2 tests, no failures/errors); no other preview tests or APK assemble tasks ran. Newly rendered originals are retained separately in ignored `.work/previews/v1.3.0/README-refresh/`; the two historical outputs were restored byte-for-byte immediately after copying.

## Image preparation and privacy review

PNG derivatives use lossless RGB PNG optimization, with pixel-equality checks against the source crop. No resampling, stretching, recoloring, blurring, UI alteration or metadata invention. M2.2/M1.2 images remove only the 24px synthetic status reserve and 48px navigation reserve; the two fresh browser images remove only their 28px test banner. Existing viewport clipping/scroll state is retained; no additional application content was cropped. The physical widget JPEG is copied unchanged to avoid lossy recompression.

All eleven selected images were visually reviewed: no private IP, System_ID, MAC/SSID, unique receiver identifier, account name or private library path/content is visible. R-N301 is a model name, not a unique identifier. Spotify metadata and generic sample names are presentation content; the widget shows only track/artist metadata already present in the published capture. Cropped PNG exports contain no source metadata. No credentials or raw debug information appear. The synthetic annotation strips are excluded, with preview provenance retained in the public captions.

## Exact image inventory

Paths below are repository-relative provenance, not public gallery URLs. Crop boxes use (left, top, right, bottom) pixels; dimensions are full-resolution output dimensions.

| Source | Destination | Dimensions | Size (bytes) | Classification | Crop |
|---|---|---:|---:|---|---|
| `.work/previews/v1.3.0/M2.2/07-phone-spotify-playing.png` | `docs/screenshots/v1.3.0/phone-home-spotify.png` | 384 × 752 | 99,174 | Native offline preview | (0, 24, 384, 776) |
| `.work/previews/v1.3.0/M2.2/01-phone-tuner.png` | `docs/screenshots/v1.3.0/phone-tuner-preset-names.png` | 384 × 752 | 96,657 | Native offline preview | (0, 24, 384, 776) |
| `.work/previews/v1.3.0/M2.2/13-phone-player.png` | `docs/screenshots/v1.3.0/phone-now-playing.png` | 384 × 752 | 52,309 | Native offline preview | (0, 24, 384, 776) |
| `.work/previews/v1.3.0/M1.2/06-phone-settings-collapsed.png` | `docs/screenshots/v1.3.0/phone-settings.png` | 384 × 752 | 75,691 | Native offline preview | (0, 24, 384, 776) |
| `.work/previews/v1.3.0/M2.2/08-tablet-spotify-playing.png` | `docs/screenshots/v1.3.0/tablet-home-spotify.png` | 1152 × 648 | 158,976 | Native offline preview | (0, 24, 1152, 672) |
| `.work/previews/v1.3.0/M2.2/04-tablet-manual-en.png` | `docs/screenshots/v1.3.0/tablet-tuner-manual-tuning.png` | 1152 × 648 | 189,416 | Native offline preview | (0, 24, 1152, 672) |
| `.work/previews/v1.3.0/M1.2/15-tablet-settings.png` | `docs/screenshots/v1.3.0/tablet-settings.png` | 1152 × 648 | 129,303 | Native offline preview | (0, 24, 1152, 672) |
| `.work/previews/v1.3.0/M2.2/14-tablet-player.png` | `docs/screenshots/v1.3.0/tablet-now-playing.png` | 1152 × 648 | 123,402 | Native offline preview | (0, 24, 1152, 672) |
| `.work/previews/v1.3.0/README-refresh/net-radio-catalogue.png` | `docs/screenshots/v1.3.0/net-radio-catalogue.png` | 1280 × 772 | 105,095 | Native offline preview (regenerated from published v1.3.0) | (0, 28, 1280, 800) |
| `.work/previews/v1.3.0/README-refresh/server-dlna-browser.png` | `docs/screenshots/v1.3.0/server-dlna-browser.png` | 1280 × 772 | 88,530 | Native offline preview (regenerated from published v1.3.0) | (0, 28, 1280, 800) |
| `docs/screenshots/Yamaha-Receiver-Controller-Widget-v1.2.0.jpg` | `docs/screenshots/v1.3.0/home-screen-widget.jpg` | 754 × 559 | 124,921 | Physical capture (v1.2.0; widget unchanged in v1.3.0) | None |

Total publication images: **1,243,474 bytes** (1.19 MiB), versus 1,573,215 bytes for the selected originals. Historical originals are untouched. README uses four columns at 220px for phone images, two columns at 480px for landscape images, and a standalone 480px widget. Width-only HTML sizing preserves aspect ratio; every thumbnail links to its full-resolution file.

## Validation

- All 11 image sources and full-resolution links exist and are repository-relative; no `.work`, absolute local path or file URI appears in the public gallery.
- HTML tags/tables are balanced, each image has descriptive alt text, image and anchor paths match, and Markdown headings have blank-line separation.
- Only the README Screenshots block changed; all bytes before and after it are preserved. Installation links, feature descriptions, compatibility and independent-project disclaimer are untouched.
- Hash checks preserve every previously tracked file except README, every historical native preview, all historical repository images and every archived APK. Production/test/version/dependency files are unchanged.
- Browser renders: 2 existing production preview tests passed; no full suite, APK build or other preview generation was performed.
- Local HTML rendering reviewed in headless Edge at 1280px width: all eleven images load, four-column phone and two-column tablet/browser rows align, captions and the widget remain visible, and synthetic test strips are absent. This checks local GitHub-compatible table HTML, not a live GitHub publication.
- Final `git diff --check`: passed on 2026-12-11. No staged files. Release HEAD remains unchanged.
- Automatic approval review previously stopped final checks due to a usage limit; after continuation the checks completed through normal approval. No build or preview regeneration was repeated.

## Retained README inconsistency outside scope

The published baseline still calls v1.3.0 an unpublished Release Candidate and uses pending-acceptance wording outside the gallery. The user confirms release/acceptance; those statements are stale. They are intentionally unchanged because this request explicitly preserves the rest of README. Correcting release-status prose is a separate documentation follow-up; no publication is implied here.

No stage, commit, tag, push or publication. Historical screenshot inventory docs remain historical, not rewritten.
