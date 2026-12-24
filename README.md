# Rewind

Stage 3 lets you compare text documents and keep notes in a PICO workspace. A new desk opens with two fictional apartments and a question about parking.

![Workspace restored on PICO](checks/desk/rw-deskRestored.png)

## Try it

- Use **+ Document** or **+ Note** to enter a title and text. Create adds the panel. **Edit** opens an existing panel. Apply changes the working desk, Cancel discards the draft, and Remove asks for confirmation.
- Drag a panel by the header. Pull **Resize** at the bottom right to resize it. Tap a visible panel to bring it forward.
- **Arrange** lays out up to six panels per layer. **Next panel** brings the back panel to the front, including panels hidden beneath another layer.
- Select **Save my place** and wait for **Saved** before closing. This replaces one private local save. The app restores text, panel type, size, position and stacking order. It does not yet save scroll offsets, text selections or older revisions.

The panel positions are relative to the PICO workspace. Depth and rotation are fixed. Stage 2 single-panel coordinates remain in a separate file and are not applied to the new desk.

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
