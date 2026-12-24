# Stage 7 · Aurora in RewindTest

These are emulator captures of the debug app using the existing seven sample checkpoints and PICO eye-hand input. The original four-panel desk was active at the start.

- [Workspace](workspace.png) · Opened the new document form and canceled. Resized and [moved Oak Court](drag.png) independently, then opened the save dialog. The test rearrangement was discarded on reinstall.
- [Timeline](timeline.png) · Jumped from save 7 to 3, checked adjacent previews, Earlier, Later, the list and Back to desk. The [navigation recording](navigation.mp4) shows the shorter jump after correcting a gap between previews.
- [Restore recording](restore.mp4) · Restored Final two and opened recovery. This earlier recording includes the long-jump gap fixed in the navigation recording. After a [cold restart](restart.png), Undo restore [returned the original four panels](undo.png).
- [Live recovery](recovery.png) · Mistral cited sources 1 and 3. Hide AI returned to the saved recap and Resume work returned to the desk. On checkpoint 7, removing the local reverse port [left the recap usable](offline.png). Reconnecting and choosing [Retry AI](retry.png) returned a new answer.

The debug build and 25 Kotlin tests passed. The three Node fixture tests also passed. Emulator recordings show a brief view of the room between surfaces during fades. Glass uses tinted gradients and translucent borders. Physical headset comfort, frame rate and real-world legibility remain unverified.
