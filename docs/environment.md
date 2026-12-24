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

Android platform 35, sources 35, build tools 35.0.0 and platform tools 37.0.3 are installed. The signed Android Studio 2026.2.3.7 app lives in the tools folder. PICO Spatial Global 6.3.0 was extracted into the matching Android Studio user plugins folder. Run `./scripts/studio` to open SetupCheck with the same environment as the terminal.

PICO CLI setup configured Codex for the global region. Its local documentation service reports Spatial knowledge 6.3 ready. The installer also provisions shared tools under the user profile, including Unity CLI, which the Kotlin build does not use.

## Virtual headset

PICO Emulator 6.3.1 passed the bundle check and booted as RewindTest. ADB returned the correct device name and boot completion flag 1. PICO keeps device state in `~/.pico/avd`. Android Studio’s startup log confirmed PICO Spatial (Global) 6.3.0 loaded.

```sh
./scripts/pico emulator doctor
./scripts/pico emulator start --avd RewindTest
```
