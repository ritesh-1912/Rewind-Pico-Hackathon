# Recovery checks on RewindTest

Use the right controller. The emulator sometimes shifts the entire window vertically on launch. Aim at the visible controls each time. These checks cover the emulator. They leave headset comfort, tracking, keyboard behavior and controller accuracy on real hardware unverified.

## Resume a document

1. Create a document. Enter enough lines to scroll. Tap within a line and choose **Select paragraph**, or select a shorter passage. Enter an optional next step. Choose **Create** or **Apply**.
2. Scroll the panel independently. Use **Save** and name this checkpoint. The front panel and both scroll positions are saved with the text. A selection belongs to the saved version of that text.
3. Restore another checkpoint, restart and undo. Open **Resume**. In the travel example the desk showed Station 4, the editor showed part of Station 5, Station 10 was selected and the pin was “Check fares”. Typing went to the restored document. **Where was I?** also showed the pin and selected text offline. The new pin field stays local.
4. **Recenter** moves the front panel within the desk and preserves its size. **Timeline → List → Delete** requests confirmation. The current checkpoint and Undo target are protected. Deleting an older save preserved an unsaved panel move.

[Restored selection](selection.png) · [Recovered desk](recovered.png)

## Exercise storage faults

Run `./scripts/verify-qa` from the repository root with RewindTest running. Save any work in the QA app before running it. The script restarts QA and checks that it lacks network permission. The probe uses a disposable database and leaves personal and demo saves alone.

A SQLite page limit forced a real failed write. The old state survived reopening. Corrupting the header preserved the damaged file, recovery restored the history and Undo, and an unreadable backup was rejected. The interactive recovery check separately used a damaged QA desk. **Recover local copy → Confirm recovery** restored the travel document. No host volume was filled. These checks do not simulate physical drive loss.

[Recovery prompt](recovery.png) · [Desk after confirmation](recovered.png)

## Rehearse offline

Installed the QA build into an empty app sandbox. QA uses the demo data and app code with Internet permission removed. Turned on emulator airplane mode, disabled Wi-Fi, removed the Mac AI port forwarding rule and verified there was no default network or route. Opened Timeline, previewed and restored Rent comparison, stopped the app and launched again. Maple House remained visible. Undo brought back Final two. The saved recap worked without login, and trying AI left the evidence visible. Resume returned to the desk. Restored the previous emulator network and Mac connection and verified live inference in the updated demo app.

[After restart](restart.png) · [Offline fallback](offline.png) · [Connected demo](connected.png)

The current documents alone show Oak Court and Riverside and the note asks about parking. Reading those three items cannot identify the removed listing. Comparing the two stored document lists verified that Maple House was present in Rent comparison and absent from Final two. Rewind surfaced that difference and the note edit in one view. This is a comparison of available information, with no claim about measured time savings.

## Build record

The same 32 unit tests passed for each of debug, demo and QA. All three fixture tests passed. Android lint finished with zero errors and 11 warnings each for debug and demo and six for QA. The development demo was installed over its existing data. The versioned Stage 9 APK and submission film still represent the earlier build.
