# Where was I?

Open a saved workspace and tap **Where was I?**. Rewind reads the active checkpoint and compares it to the previous save in creation order, including recovery saves. These are snapshots, so a difference does not prove why a panel disappeared. A restored branch may have a different predecessor from the one you remember editing.

The offline view shows document titles, a question found in notes, excerpts and changes. Resume work returns to your open desk. Changes you have not saved stay out of the recap. Save first to include them.

## Optional AI on a paired Mac

The APK works alone for the saved recap. Live generation needs Node 24, Ollama with the local mistral:latest model and the running RewindTest emulator. No cloud API key is used. With the Mac environment configured as in [setup](environment.md), run:

```sh
./scripts/recap emulator-5554
```

Use the serial for RewindTest if different. The launcher checks the device, starts a dedicated local Ollama service if needed and connects the emulator to a loopback-only summary endpoint via ADB reverse. Ports 11439 and 18436 must be available for these services. Keep the terminal running. Stop with Ctrl+C and relaunch after restarting the emulator.

Review the scrollable excerpts, then choose **Send to Mac AI**. Only this tap or Retry AI sends the displayed source set and change labels to the paired computer. Up to eight sources (80 title characters and 400 body characters each) and eight change lines are included. Questions and edits get priority. Use a trusted Mac and emulator. The local bridge has no account authentication and should never be exposed on the network.

Mistral returns a task summary, one suggested action and numbered references. The app highlights cited excerpts. It checks source IDs, response lengths and numeric tokens against cited text. These checks cannot prove a model's interpretation or attribution. The app does not write the response into checkpoints. Hide AI or Resume work clears it from the screen. A rejected reply, unavailable connection or timeout leaves the saved recap usable.

## Verified in RewindTest

- On checkpoint 3, the app used checkpoint 2 for comparison even though seven checkpoints existed. The desk showed Maple House removed and an open question about parking.
- We disconnected only the recap reverse port. [The offline view remained available](../checks/recap/offline.png). After reconnecting, [Retry AI returned a live Mistral answer](../checks/recap/mistral.png) with sources 1 and 3.
- [An unsaved desk stayed separate](../checks/recap/unsaved.png). We returned to the original four-panel desk after testing.
- Kotlin tests cover save order, panel differences, reused IDs, empty inputs, context limits, inline reference numbers and unsupported amounts. Text generation can vary. No physical headset or hosted inference was tested.
