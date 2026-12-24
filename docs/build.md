# Rewind · Build and verification checklist

## Local baseline

Apple M2, 16 GB memory, macOS 27.3.1, about 39 GiB free at inspection. Node 24.16.0 and Git available. No working Java runtime, Android Studio, default Android SDK, PICO emulator or official PICO CLI detected in standard locations. The system pico editor is unrelated. Host compatibility and sufficient disk space remain unverified.

## Implementation order

Each step has an observable exit test. Keep the last working build when probing new platform capabilities.

- [x] Define the first workspace, local checkpoint example and expected results. Validate the example with Node.
- [ ] **Native proof.** Check the [official native setup](https://picospaceprogram.com/setup/native-kotlin.md), host support, storage headroom, licenses and compatible release versions. Verify the official @picoxr/pico-cli, JDK, Android SDK, Spatial SDK and emulator with a minimal installed APK. Move a panel, persist its relative pose, force-stop, relaunch and restore. Record actual versions and results. If system windows cannot be positioned reliably, use app-controlled panels inside one spatial scene. Do not promise exact placement until tested.
- [ ] **Checkpoint engine.** Implement Kotlin data classes and a repository behind a small interface. Round-trip the shared fixture through local persistence. Test process death, failed writes, immutable history, unknown versions, invalid transforms and missing content. A bad checkpoint must not replace a good desk.
- [ ] **Working desk.** Create, edit and compare two text panels. Select a passage and pin a next action. Save, switch to a different task, restart and recover exact content, selection, scroll and focus offline. Repeat with new user text, not just the example.
- [ ] **Spatial history.** Render previews from snapshot data. Scrub between at least three revisions without altering the current desk. Verify Resume, Undo, recenter, deletion, no overlapping controls and pointer-only navigation.
- [ ] **Recap.** Ship deterministic local recap first. If adding a live model, verify consent, source links, unsupported claims, timeout and no embedded secrets. Test an unknown parking fee and a later confirmed fee without mixing revisions.
- [ ] **Judge build.** Clean-install the APK on the official emulator, run the full flow without login or network, test restart and record real footage. Compare recovery against ordinary documents. Document any emulator-only limitations.

## Data contract for the first implementation

A checkpoint owns a versioned copy of document content, panel transforms relative to a shared desk origin, focused panel, stable paragraph anchors, selection and optional user-authored next action. Positions are metres and rotations are normalized xyzw quaternions in app coordinates. The platform adapter handles coordinate conversion and re-anchoring. Paragraph IDs, not pixel offsets alone, identify the reading position. The example uses whole-paragraph selection. Extend it with character ranges for partial selection.

Use one atomic local transaction per save. Validate before applying. Treat the current desk and saved history separately. On restore, build the candidate scene first, swap only after success and preserve an undo state. Compare relative transforms within 2 cm and 2 degrees in the initial emulator test, then document observed error. Never assume a fixed physical room origin.

## Competition record

Target a new Native Spatial SDK submission and Best Use of Agentic Workflow. Add Frontier Models only if a working model materially improves the experience. Keep a development record with prompts, tool/model names, changes and verification evidence, excluding secrets. Explain the agent workflow in the demo for AI categories. Preserve the downloadable APK unchanged through results, provide free testing access, English instructions and a public YouTube demo under three minutes. Include inspiration, process, track, categories and future plans.

Confirm participant eligibility, Devpost registration, PICO developer account and Discord membership before submission. A separate Space Pro headset prize entry requires a public licensed GitHub repository. No registration or publication has been performed.

[Official rules](https://pico-space-program.devpost.com/rules) · [Resources](https://pico-space-program.devpost.com/resources) · [Native spatial sample](https://github.com/XRBootcamp/pico-space-spatial-track)
