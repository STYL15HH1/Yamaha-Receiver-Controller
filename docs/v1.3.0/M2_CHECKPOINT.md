# M2 checkpoint — automated milestone complete

2026-12-05. M2 implementation, 596 tests, debug/release lint (0 errors, 10/12 warnings), diff check,13 reviewed production previews, documentation and signed test APK are complete. Full evidence/artifact metadata: M2_TEST_REPORT.md and .work/testing/v1.3.0/M2/artifact.json. Physical M2 acceptance pending.

Exact next action: execute the separately authorized M2.1 Rotary Volume Refinement, preserving this M2 APK. Do not restart M2 or rerun generator scripts. No commit/tag/push/publication/M3. Application identity/version/certificate unchanged.

## Implementation history

# M2 recovery checkpoint

2026-12-05. In progress. Original brief: attachment 31fe0a3f-1ecb-4501-a312-bff1e968e801/Pasted text.txt. Repository D:/Codex/Projects/Yamaha. Continue existing uncommitted tree. No commit/tag/push/publication/M3. Physical M2 acceptance pending.

Completed: brief and architecture inspection; M1.3 visual acceptance recorded (not unperformed regression acceptance); baseline app hashes saved in .work/testing/v1.3.0/M2/baseline.json.

Plan:
1. Pure station keys (FM/AM integer Hz), Unicode validation, SettingsStore-backed local UUID profiles and exact station-key labels; focused tests.
2. Reuse existing discovery UDN / already-fetched description identity, no new requests. A manually connected receiver without trustworthy identity requires explicit local profile selection per connection; never infer identity from IP or model/System_ID. Persist profiles/names, use UDN hashes for automatic reliable relinking.
3. Track confirmation from existing tuner reads only. RDS suggestion gated by connected active receiver, matching preset/band/frequency, stable current-station observations and no reused prior-station RDS. No scanning/polling added.
4. Preset long-press/accessibility editor, save/remove/RDS/cancel, saved dialog input, optional tile names, Home/detail presentation override only. Preserve raw receiver data/report/widget.
5. Tests/production previews/eight locales; full 571 baseline plus additions, lint, diff check, signed M2 APK identity/certificate verification; docs/report.

Stale-label strategy: retain labels under immutable receiver+number+band+Hz keys, hide on mismatch, do not delete on failures/missing entries. Reverting to exactly the same station key may restore the old label. No preset memory writes.

Next action: implement and test the pure key/validation/storage layer. No M2 application code written yet.

Pure layer complete: PresetNames.kt and PresetNameStore.kt, nine M2PresetNamesTest tests pass. SettingsStore local UUID profiles + integer-Hz immutable station keys, Unicode40-code-point validation and retained stale labels implemented. Added minimal repository observation metadata: local connection token/optional UDN from existing discovery/description and RDS confirmation from existing reads. Protocol files/requests unchanged. ReceiverViewModel exposes profile choice/RDS and AppSettings owns store. Next: compile/regress this integration, then UI/editor/localization and production previews.

Continuation: approval-review usage-limit block cleared on reviewed retry; m2-integrate.py now applied once. Targeted domain/repository/discovery regression run in progress. User queued M2.1 rotary refinement strictly AFTER M2 automated validation and signed APK; do not change rotary during M2. M2.1 requirements remain in chat.

UI/editor layer implemented: PresetNameEditor.kt, optional customName presentation, long-press and custom accessibility action, explicit local profile chooser, Home/detail alias precedence, 19 strings across eight locales. PresetGrid old callback overload retained; existing V072/M13/domain targeted tests pass. M2 production tests (13) running; three new repository identity/refresh/privacy tests prepared for next run. M2.1 still queued; rotary unchanged. Next: resolve M2 UI test failures if any; inspect native previews; full tests/lint; signed M2 APK/docs before M2.1.

Resolved phone dialog idle/layout issue with explicit adaptive dialog bounds (max560dp, 24dp margins) and captured actual native Dialog decorView instead of activity PixelCopy. Phone saved-state/layout restoration and tablet RDS editor targeted tests now pass. Three M2RepositoryIntegrationTest cases passed in prior mixed run (only phone editor failed then). Next: full signed-wrapper tests+lint, review all13 final native images, docs/artifact.
