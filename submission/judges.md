# Try Rewind on the PICO emulator

[Download Rewind-Demo.apk](https://raw.githubusercontent.com/ritesh-1912/Rewind-Pico-Hackathon/129727f34b223ccc346737c2fcebe9b64ab7c38c/releases/stage9/Rewind-Demo.apk) · [Verification checksum](../releases/stage9/SHA256SUMS)

The free, Android debug-signed APK is the build used in the video. It has its own app ID, dev.rewind.demo. Use the official ARM64 PICO emulator with the right controller. Close other app windows if they overlap. No account or cloud service is required to explore a desk, save, restore or read the local recap.

## Install and launch

Start the emulator and select it in ADB. The commands assume a single connected emulator and a terminal in the download folder.

```sh
adb devices
adb install -r Rewind-Demo.apk
adb shell am start -W -n dev.rewind.demo/dev.rewind.LaunchActivity
```

## Follow the film

1. Look for Final two with Oak Court, Riverside and an amber note. If returning to another saved desk, restore Final two first.
2. Select Timeline and the Rent comparison preview. Confirm the third listing is visible. Select Restore twice in the same location. The app should still ask for confirmation. Select Confirm restore at the top. Maple House returns.
3. Optional persistence test — force-stop the demo with `adb shell am force-stop dev.rewind.demo` and repeat the launch command. The four panels should return.
4. Choose Timeline, Undo restore and Confirm undo. The two listings and note return. Open Where was I? and compare the edited note and removed apartment with the source cards.
5. Choose Resume work. To try a personal checkpoint, drag a header, pull Resize, add a note, then choose Save and give the desk a name. Only use fictional information for testing. This adds a checkpoint to the local history.

## Optional live AI

The film includes live local inference. For this part only, use a Mac with Node 24, Ollama and ADB. Download [recap-server.mjs](../scripts/recap-server.mjs) using the raw file button. It needs no npm packages. Use a trusted emulator and leave both servers running.

Start the local model service in one terminal.

```sh
OLLAMA_HOST=127.0.0.1:11439 OLLAMA_NO_CLOUD=1 ollama serve
```

In the folder containing the script, run the following in a second terminal. The model download needs internet access and several GB of free space. Skip the pull if already installed.

```sh
OLLAMA_HOST=127.0.0.1:11439 ollama pull mistral:latest
adb reverse --no-rebind tcp:18436 tcp:18436
node recap-server.mjs
```

Open Where was I? Review the saved excerpts, then select Send to Mac AI. Only that action or Retry AI sends excerpts and changes to the local service. The first request may take longer while the model loads. Check the numbered sources. A failed connection or rejected reply leaves the saved recap available.

Stop the servers you started with Control-C and remove your mapping with `adb reverse --remove tcp:18436`. If a port is already in use, check for an existing bridge before making changes. [Technical details and privacy](../docs/recap.md)
