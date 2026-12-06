# M3 volume capability investigation and scope closure

Recorded: 2026-12-06. Source: physical read-only XML API test results supplied by the user. No new receiver queries were run for this documentation update.

## Test context

- Receiver: Yamaha R-N301, the project's physically verified reference receiver.
- Firmware: **1.13/0.05**.
- Investigation: read-only queries of configuration/status and possible native volume-setting paths.
- Results were consistent in **On and Standby** modes for the repeated queries, as reported by the user.
- This evidence covers the tested receiver/firmware and queried paths only. No raw response bodies or additional response details are inferred.

## Reported observations

| Query / resource | Reported result |
|---|---|
| `System/Config` | Yamaha `RC=0` |
| `Main_Zone/Basic_Status` | Yamaha `RC=0` |
| `Main_Zone/Volume` | Yamaha `RC=2` |
| `Main_Zone/Volume/Max_Lvl` | HTTP 400 |
| `Main_Zone/Volume/Init_Lvl` | HTTP 400 |
| `Main_Zone/Volume/Config` | HTTP 400 |
| `Main_Zone/Config` | HTTP 400 |
| `System/Volume` | HTTP 400 |
| `System/Config/Volume` | HTTP 400 |
| `desc.xml` | HTTP 404 |
| `UnitDesc.xml` | HTTP 404 |

## Interpretation and limits

System configuration and Main Zone basic-status reads succeeded. The tested volume-setting queries did not produce successful capability evidence: one returned a nonzero Yamaha result code and the others HTTP 400. These are recorded as distinct API/HTTP outcomes; no undocumented meaning is assigned to RC=2 or to the HTTP error bodies.

**Native Max Volume and Initial Volume control remain unverified.** These results do not prove that the receiver lacks every possible implementation of those features, and do not show that they are universally unsupported by Yamaha receivers. A successful general configuration/status query is not proof of native volume-limit or initial-volume control. Missing description resources likewise do not negate the working control API.

Read-only results do not validate any corresponding PUT command. No experimental writes are authorized or required. Existing verified volume, mute and rotary behavior must remain unchanged.

## Release decision

The user removed **Source Personalization** and **Volume Safety** from the v1.3.0 scope. Source Personalization is not required. M3 is closed as a documentation-only scope decision, not a completed feature implementation or a claim of unsupported Yamaha hardware.

- Do not implement source aliases or native Max/Initial Volume controls for this release.
- Do not implement an application-side volume limit as a substitute.
- Do not send experimental PUT commands.
- Retain existing display preferences, local tuner names, the M2.1 rotary and compact Tuner volume controls.
- Preserve the accepted M2.2 implementation and **635-test baseline**. That is the previously validated baseline; tests were not rerun for this documentation-only closure.
- Preserve application ID, signing configuration, version **1.2.0 / 17** during milestone testing, and previous signed APKs.
- M4 and M5 remain planned, subject to separate authorization. They have no dependency on removed M3 features.

Only ROADMAP.md, IMPLEMENTATION_PLAN.md and this investigation document are changed by the closure. No application source changes, APK build, commit, tag, push or publication are authorized.
