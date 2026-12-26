# Submission rehearsal on RewindTest

## Regression check for the reading selection

1. Open an apartment note. Select the first paragraph with the parking question.
2. Tap the next-step field and edit the reminder. The editor must retain “50 selected” even while the keyboard focus is on the reminder.
3. Apply, save a new checkpoint and restart the process. Choose Resume on the note.
4. Verify both the highlight and the edited reminder. Tap the body to choose a new cursor position.

The earlier build saved a collapsed range after the focus change. With the fix, the stored range was 0 through 50 (exclusive) and the reminder was “Ask about parking fee today”. We verified the saved record and reopened the editor after a cold start.

[While entering the pin](pin.png) · [After restarting](resume.png)

## Automated checks

The same 32 Kotlin cases ran from scratch on debug, demo and QA. No failures, skipped cases or errors. Three Node fixture cases passed. Android lint reported zero errors and 11 warnings each on debug and demo, six on QA. The isolated storage probe verified SQLite rollback after storage exhaustion, recovery from corruption, Undo and rejection of a broken copy.

Run from the repository root with RewindTest connected. The last command installs the separate QA app and restarts it. Save any QA changes first.

```sh
. ./scripts/env.sh
./gradlew --rerun-tasks testDebugUnitTest testDemoUnitTest testQaUnitTest assembleDebug assembleDemo assembleQa lintDebug lintDemo lintQa
node --test tests/*.mjs
./scripts/verify-qa
shasum -a 256 -c releases/submission/SHA256SUMS
```

## Scope

Use the controller dot to aim inside each control. The emulator can change the window's position across launches. A tap at fixed coordinates can hit a different control after a restart. The [offline test](../recovery/README.md) used a separate QA package. No physical headset was available.

The installed submission package matched the signed GitHub download byte for byte. We checked the [pin field](release.png), [repeated Restore tap](guard.png), [four-panel restoration](restore.png), [Undo](undo.png) and [live response from the paired Mac](lastai.png). The generative answer can take several seconds. The local recap is available during inference.
