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
