# Rewind

Rewind helps you pick up a task after an interruption. Stage 2 runs one movable panel on the PICO Spatial SDK. The apartment question is sample text.

## Try it

Drag the top bar, release it and choose **Save position**. Wait for **Saved**. **Center** moves the panel to the middle without overwriting your save. Reopening after a full close loads the saved location. A missing or invalid record starts centered.

PICO chooses the location of the outer window. Rewind saves the panel’s horizontal and vertical position as fractions of the available space inside that window. This keeps the panel reachable after a resize. Depth and rotation stay fixed. The device keeps one local save in the app’s private storage.

## Restart test

On RewindTest (PICO Emulator 6.3.1, Spatial SDK 6.3.4), the app saved the panel near the upper left. We centered it without saving, stopped the process, checked that it was gone and launched a new process. The panel returned to the saved position.

| Saved | Centered without saving | Reopened |
| --- | --- | --- |
| ![Saved](checks/position/rw-saved.png) | ![Centered](checks/position/rw-center.png) | ![Restored](checks/position/rw-restored.png) |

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

Save an off-center position and then press Center. Run the following without reinstalling.

```sh
adb shell am force-stop dev.rewind
adb shell am start -W -n dev.rewind/.LaunchActivity
```

Expect **Restored** and the saved placement. Run `node --test tests/*.test.mjs` to check the future multi-panel example separately.

[Product design](docs/product.md) · [Build checklist](docs/build.md) · [Example checkpoint](fixtures/apartment.json)
