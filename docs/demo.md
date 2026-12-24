# Rewind live demo

**Opening line** — “When I come back to a project, reopening the files is easy. Remembering the decision I was making is the hard part.”

## Before presenting

- On RewindTest, save any work and close the regular Rewind window so the two desks do not overlap. Run `./scripts/demo` from the repository. This builds, tests, installs and launches **Rewind Demo** with the right controller. The regular app and its database stay separate.
- The first launch creates three fictional checkpoints with illustrative times. Later launches keep changes. Start on **Final two**. If another save is active, select Final two in Timeline, then Restore and Confirm restore. Do not clear app data.
- For optional live AI, keep the [paired Mac bridge](recap.md) running. Run `./scripts/demo-check` shortly before presenting. It checks the emulator and warms Mistral without reading the desk. Exit code 2 means use the offline recap. No login is required.
- Aim with the controller dot and release inside the button. Moving off cancels a press. Eye-hand automation sometimes delivered the previous location on this emulator. Use the controller for this walkthrough.

## Walkthrough

1. **Show the decision.** “These two apartments are $75 apart. Riverside includes parking. Oak Court might cost more once I add parking.” Point to the unanswered note.
2. **Travel back.** Open Timeline. Pick Rent comparison on the left. “This is the desk I had before I narrowed it down.” Point out Maple House. Select Restore, check the name, then Confirm restore.
3. **Return.** Open Timeline, choose Undo restore, then Confirm undo. “My two choices and my note are back where I left them.”
4. **Recover context.** Choose Where was I? Show the edited note and removed apartment. “Rewind compares my actual saves. It knows what changed. It doesn't know the missing fee.”
5. **Choose a next step.** If paired, tap Send to Mac AI and check the numbered sources. If offline, point to the question and the instruction to call the leasing office. Resume work. “I can make that call instead of rereading every listing.”

The walkthrough leaves Final two active and can be repeated. AI wording varies. The demo uses real storage, navigation and inference with sample data. The development APK is debug-signed for rehearsal.
