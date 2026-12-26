# Rewind

Save named versions of a PICO workspace and return to an earlier comparison without losing the current one. A new desk opens with two fictional apartments and a question about parking.

## PICO Space Program

[Watch Rewind on YouTube](https://www.youtube.com/watch?v=pqZV6dy7ZWQ) · [Download the demo APK](https://raw.githubusercontent.com/ritesh-1912/Rewind-Pico-Hackathon/b6eefd83417132266a5b69fd316dc9c6489c263a/releases/submission/Rewind-Demo.apk) · [Install and test](submission/judges.md)

[Final test results](checks/final/README.md) · [Original video](submission/Rewind.mp4) · [English captions](submission/Rewind.en.srt)

## Reading and recovery

Reopen a selected passage with **Resume**, pin a next step and restore your scroll position. **Recenter** moves the front panel. **Timeline → List** lets you delete older checkpoints with confirmation. Rewind keeps a verified recovery copy in private app storage. [Instructions and emulator checks](checks/recovery/README.md).

The download above includes the reading and recovery improvements. Run `./scripts/demo` to build from source. The [original Stage 9 package](releases/stage9/) remains available.

## Hackathon demo

[Watch the original Stage 9 rehearsal](checks/demo/rehearsal.mp4) · [Presenter guide](docs/demo.md) · [Test results](checks/demo/README.md)

With RewindTest running, use `./scripts/demo` to install the separate sample workspace. Run `./scripts/demo-check` before presenting to check the connection and warm the optional local model.

## Aurora

![Aurora workspace in RewindTest](checks/aurora-polish/workspace.png)

The upper bar opens the timeline and recovery view. The lower dock creates and arranges panels and saves the desk. Documents use dark glass and notes use amber. The desk and the incoming screen move together. Open history to shrink the desk, restore to expand a saved layout, or open recovery to move panels aside.

![Timeline with three miniature desks](checks/aurora-polish/timeline.png)

[Emulator recordings and test notes](checks/aurora-polish/README.md)

## Where was I?

Open **Where was I?** to see the saved question, document excerpts and changes since the previous checkpoint. **Send to Mac AI** adds a local Mistral summary and suggested next action. [Pair the Mac and review privacy details](docs/recap.md).

![Live AI recap in the PICO emulator](checks/aurora-polish/recovery.png)

## Try it

- Use **+ Doc** or **+ Note** to enter a title and text. Create adds the panel. **Edit** opens an existing panel. Apply changes the working desk, Cancel discards the draft, and Remove asks for confirmation.
- Drag a panel by the header. Pull **Resize** at the bottom right to resize it. Tap a visible panel to bring it forward.
- **Arrange** places two documents above a single wide note when those are the only panels. Other desks fit up to six panels per layer. **Next** brings the back panel to the front, including panels hidden beneath another layer.
- **Save** opens a name field. Enter up to 64 characters and press Save. Each version has a unique number and a local timestamp. Reusing a name creates another version.
- **Timeline** opens miniature desks in save order. Select a neighboring card, tap a numbered stop or use Earlier and Later. The center card shows the selected checkpoint. Use List for names and timestamps, or Back to desk to leave without switching.
- **Restore → Confirm restore** opens the selected desk. **Timeline → Undo restore → Confirm undo** returns to the desk you just left. Undo covers one restore, survives a restart and is replaced by the next restore.
- When you switch with unsaved changes, Rewind keeps a separate **Before restore** or **Before undo** checkpoint. Ordinary edits still need a manual save before quitting.

The first upgrade imports the Stage 3 save as **Previous workspace**. The original file remains untouched. SQLite stores panel text, type, order and geometry on the device in one transaction per operation. The current version does not save scroll offsets, text selections or drafts still open in the editor.

The panel positions are relative to the PICO workspace. Depth and rotation are fixed. Stage 2 single-panel coordinates remain in a separate file and are not applied to the new desk.

## Timeline test

The PICO Spatial SDK moves the selected preview forward and turns the neighboring cards inward. Each preview uses saved panel sizes, position, order and text excerpts. The timeline loads at most three visible desks. It keeps the current desk separate until you restore.

On RewindTest 6.3.1 we browsed six saves, checked both ends and switched between the timeline and list. We restored Final two, force-stopped Rewind and verified that the [three-panel layout](checks/timeline/restored.png) survived. Undo returned to [four panels](checks/timeline/undo.png). With an unsaved rearrangement we verified Back preserved the desk. A second restore created a seventh checkpoint and Undo [recovered the arrangement](checks/timeline/recovery.png). Empty, single and 100-save navigation are covered by Kotlin tests.

## Checkpoint test

On RewindTest, save four panels as Rent comparison, remove one and save Final two. Restore Rent comparison, force-stop, and reopen. [Undo was available after restart](checks/history/reopened.png) and [returned to three panels](checks/history/undone.png). Add a note without saving, restore again and undo. [The note returned](checks/history/recovered.png). [Duplicate names](checks/history/duplicates.png) remained independently selectable. The emulator used sample data. Disk failure and invalid destination tests use a fake store in the Kotlin test suite.

## Restart test

On RewindTest (PICO Emulator 6.3.1, Spatial SDK 6.3.4), we created and edited Maple House, canceled one note edit, applied a second edit, created and removed a temporary note, arranged the panels, cycled focus and resized and moved Riverside. After saving we stopped the app and verified the old process was gone. Android reported a cold launch with a new process. The 720-pixel [saved](checks/desk/rw-deskSaved.png) and [restored](checks/desk/rw-deskRestored.png) screenshots matched byte for byte.

## Build and repeat

See [Mac setup](docs/environment.md). Open the project with `./scripts/studio` or use the terminal from this repository. Select the serial for RewindTest from `adb devices`.

```sh
. ./scripts/env.sh
./gradlew testDebugUnitTest assembleDebug
adb devices
export ANDROID_SERIAL=emulator-5554
adb emu avd name
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb shell am start -W -n dev.rewind/.LaunchActivity
```

Save the desk, then drag a panel without saving again. Run the following without reinstalling.

```sh
adb shell am force-stop dev.rewind
adb shell am start -W -n dev.rewind/.LaunchActivity
```

Expect **Saved** and the earlier layout. Run `node --test tests/*.test.mjs` to check the future multi-panel example separately.

[Product design](docs/product.md) · [Build checklist](docs/build.md) · [Example checkpoint](fixtures/apartment.json)
