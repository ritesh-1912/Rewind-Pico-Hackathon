# Rewind development setup

The command line tool talks to PICO. Java runs the build tools. The Android SDK builds the installable app. The emulator acts as a virtual headset.

## Verified on Apple silicon

- Node 24.16.0 and npm 11.13.0 work.
- PICO CLI 1.0.1 reports darwin-arm64. Run `./scripts/pico --version` in the repository. The system command `pico` opens a text editor.
- The first `./scripts/pico emulator doctor` run found no working Java runtime and no emulator bundle. Android SDK checks depend on Java.

To reproduce the isolated CLI installation, use Node 20 or newer and run the following from the repository.

```sh
npm install --prefix "$HOME/Developer/RewindTools" --ignore-scripts --no-audit --no-fund @picoxr/pico-cli@1.0.1 --registry=https://registry.npmjs.org
./scripts/pico --version
./scripts/pico doctor --agent-tool codex
./scripts/pico emulator doctor
```

## Stage 1 exit test

Build a native sample, start a dedicated virtual device, install the APK, launch it, interact with it, then repeat after a cold start. Record the tested tool versions and outcome here. No application feature work is required for this test.

[Official Kotlin setup](https://picospaceprogram.com/setup/native-kotlin.md)

## Java

Verified Temurin 21.0.13.1+2 for macOS ARM64 against Adoptium’s SHA-256. Both java and javac report 21.0.13.1. Extract the JDK bundle into `~/Developer/RewindTools/jdk` with Contents immediately underneath. Run `. ./scripts/env.sh` to set the Java, SDK, PICO and Gradle paths for the current shell. The project launcher does this automatically.

## Spatial Editor and test project

PICO verified the Spatial Editor 6.3.8 download. Its installation and launcher passed `./scripts/pico editor doctor`. The separate test project uses the official planar template 6.3 with Spatial SDK 6.3.4 and Android API 35. To generate a fresh copy in an empty location, run

```sh
. ./scripts/env.sh
pico-cli project create --sdk-type spatial --template planar --dir "$REWIND_TOOLS/SetupCheck" --name SetupCheck --package dev.rewind.setupcheck
```

Keep the test project outside Rewind to avoid shipping template code or SDK files in the submission.

## Android and Codex tools

Android platform 35, sources 35, build tools 35.0.0 and platform tools 37.0.3 are installed. The signed Android Studio 2026.2.3.7 app lives in the tools folder. PICO Spatial Global 6.3.0 was extracted into the matching Android Studio user plugins folder. Run `./scripts/studio "$HOME/Developer/RewindTools/SetupCheck"` to open SetupCheck with the same environment as the terminal.

PICO CLI setup configured Codex for the global region. Its local documentation service reports Spatial knowledge 6.3 ready. The installer also provisions shared tools under the user profile, including Unity CLI, which the Kotlin build does not use.

## Virtual headset

PICO Emulator 6.3.1 passed the bundle check and booted as RewindTest. ADB returned the correct device name and boot completion flag 1. PICO keeps device state in `~/.pico/avd`. Android Studio’s startup log confirmed PICO Spatial (Global) 6.3.0 loaded.

```sh
./scripts/pico emulator doctor
./scripts/pico emulator start --avd RewindTest
```

## Stage 1 result

Gradle 8.13 built the sample APK. ADB installed it on RewindTest and launched the activity. The first eye-hand tap changed the panel text. After stopping and restarting the emulator, the installed app launched cold and responded again without reinstallation. The counter is temporary. Saving a panel pose is the next feature test.

| Initial launch | Tap after restarting the emulator |
| --- | --- |
| ![Waiting for a tap](../checks/before.png) | ![The app received a tap](../checks/restart.png) |

To reproduce from the repository after creating the isolated project above, copy the test screen into that template and build it. Use the serial reported for RewindTest by ADB.

```sh
. ./scripts/env.sh
sample="$REWIND_TOOLS/SetupCheck"
cp checks/HomePage.kt "$sample/app/src/main/java/dev/rewind/setupcheck/content/HomePage.kt"
(cd "$sample" && sh gradlew assembleDebug --max-workers=3)
adb devices
export ANDROID_SERIAL=emulator-5554  # replace if the serial differs
adb emu avd name
adb install -r "$sample/app/build/outputs/apk/debug/app-debug.apk"
adb shell am start -W -n dev.rewind.setupcheck/.platform.LaunchActivity
```

When the panel appears, tap its center. With only RewindTest active in eye-hand mode, the equivalent command is `./scripts/pico emulator input tap --source eye_hand --x 0.5 --y 0.5`.

The local PICO MCP service answered graph_stats and query_graph for DefaultWindowContainer using a standalone client. A new Codex session may be needed for direct plugin discovery. The shared performance trace reader lives in ~/trace_processor.

Final checks passed for the PICO user environment, performance dependencies and an offline Gradle rebuild. Optional FPS logging remains off.
