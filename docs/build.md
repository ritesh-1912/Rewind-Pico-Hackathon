# Rewind · Build and verification checklist

## Local baseline

Apple M2 with 16 GB memory. [Stage 1 setup and test results](environment.md)

## Implementation order

Each step has an observable exit test. Keep the last working build when probing new platform capabilities.

- [x] Define the first workspace, local checkpoint example and expected results. Validate the example with Node.
- [x] **Stage 1.** Build and launch the isolated Kotlin sample, verify a tap, restart the emulator and repeat without reinstalling.
- [x] **Stage 2.** Verified a saved X/Y position within the PICO workspace after a full process restart. [Stage 2 evidence](../checks/position)
- [x] **Stage 3.** Create, edit, move, resize and arrange panels. Restore one saved desk after process death. [Evidence](../README.md#restart-test)
- [x] **Stage 4.** Named timestamped checkpoints, recovery copies and persistent single-level restore undo. [Emulator evidence](../README.md#checkpoint-test)
- [x] **Storage hardening.** Rewind QA's disposable SQLite probe forces SQLITE_FULL with a page limit, checks rollback after reopening, damages a database header, restores the verified local copy including Undo, and rejects a damaged backup. This tests SQLite exhaustion without filling the host volume. Run `./gradlew assembleQa`, install `app/build/outputs/apk/qa/app-qa.apk` on RewindTest, then run `adb shell am instrument -w dev.rewind.qa/dev.rewind.StorageProbe`. Expect `checks=PASS`. A snapshot lives in private app storage, so uninstalling or losing the device also loses that copy. A failed snapshot leaves the previous copy in place. Recovery keeps damaged files private for troubleshooting.
- [x] **Reading state.** Select a range or use Select paragraph, enter a next step, Apply and Save. Rewind QA has no INTERNET permission. With a new 14-line travel document, switched checkpoints, restarted, used Undo and restarted again. The front panel reopened at Station 4. Resume restored the editor at Station 5 with Station 10 selected and “Check fares” pinned. Offsets target the exact saved text and emulator viewport.
- [x] **Stage 5.** Browse miniature desks with PICO depth and rotation, switch to list, restore, restart and undo. [Emulator evidence](../README.md#timeline-test)
- [x] **Desk controls.** Recenter moves the front panel to the middle of the desk. Timeline → List → Delete requires confirmation and protects the active and Undo saves. Tested in the separate Rewind QA emulator app with unsaved changes.
- [x] **Stage 6.** Compare saves, display original excerpts and optionally query Mistral on a paired Mac. [Live and offline tests](recap.md)
- [x] **Stage 7.** Apply Aurora to the workspace, timeline and AI recap. Verify spatial transitions, restore, restart and undo in [RewindTest](../checks/aurora/README.md).
- [x] **Stage 8.** Refine Aurora, overlap spatial transitions and confirm Undo. [RewindTest recording and checks](../checks/aurora-polish/README.md)
- [x] **Stage 9.** Test input, guard restores and rehearse with a separate [demo APK and presenter guide](demo.md). [Evidence](../checks/demo/README.md)
- [x] **Offline rehearsal.** Recorded a clean QA install walkthrough on RewindTest without login or network. Verified restart, Undo and fallback and compared the saved recap with the current documents. [Checks and limitations](../checks/recovery/README.md)
- [ ] **Hardware verification.** No physical PICO headset was attached. Repeat the walkthrough and check readability, controller precision and typing on a headset before claiming hardware support.

## Data contract for the first implementation

A checkpoint owns a versioned copy of document content, panel transforms relative to a shared desk origin, focused panel, stable paragraph anchors, selection and optional user-authored next action. Positions are metres and rotations are normalized xyzw quaternions in app coordinates. The platform adapter handles coordinate conversion and re-anchoring. Paragraph IDs, not pixel offsets alone, identify the reading position. The example uses whole-paragraph selection. Extend it with character ranges for partial selection.

Use one atomic local transaction per save. Validate before applying. Treat the current desk and saved history separately. On restore, build the candidate scene first, swap only after success and preserve an undo state. Compare relative transforms within 2 cm and 2 degrees in the initial emulator test, then document observed error. Never assume a fixed physical room origin.

## Competition record

Target a new Native Spatial SDK submission and Best Use of Agentic Workflow. Add Frontier Models only if a working model materially improves the experience. Keep a development record with prompts, tool/model names, changes and verification evidence, excluding secrets. Explain the agent workflow in the demo for AI categories. Preserve the downloadable APK unchanged through results, provide free testing access, English instructions and a public YouTube demo under three minutes. Include inspiration, process, track, categories and future plans.

Confirm participant eligibility, Devpost registration, PICO developer account and Discord membership before submission. A separate Space Pro headset prize entry requires a public licensed GitHub repository. See the [submission checklist](../submission/checklist.md) for registration and publication status.

[Official rules](https://pico-space-program.devpost.com/rules) · [Resources](https://pico-space-program.devpost.com/resources) · [Native spatial sample](https://github.com/XRBootcamp/pico-space-spatial-track)
