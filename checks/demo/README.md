# Stage 9 · RewindTest rehearsal

[Watch the 28-second controller run](rehearsal.mp4) · [Follow the walkthrough](../../docs/demo.md)

The first install of dev.rewind.demo opened [Final two](desk.png). We selected Rent comparison, tapped Restore twice at the same location, verified the [confirmation stayed open](confirm.png), and confirmed from the separate button. The [four-panel desk survived a cold launch](restart.png). Undo returned to Final two. With the local bridge disconnected, [the saved recap remained readable](offline.png). Retry after reconnecting produced a [live Mistral response](live.png). The rehearsal ended on Final two.

## Input checks

Temporary timing probes recorded Android pointer delivery and animation completion on the same emulator using 140 ms eye-hand presses. Each row is one observation from each build, measured from release to the end of the app animation. These numbers exclude the press, CLI startup and display scanout.

| Action | Before | After |
| --- | ---: | ---: |
| Open timeline | 435 ms | 251 ms |
| Jump to save 3 | 428 ms | 237 ms |
| Earlier | 488 ms | 265 ms |

PICO eye-hand injection sent the previous coordinates after a canceled drag. This could switch desks in the earlier build. The updated app checks bounds and movement, highlights presses and separates Restore from Confirm restore. The right controller selected both neighboring cards and completed the walkthrough. Use this mode for presenting. The app cannot reconstruct a different intended target when the emulator delivers a valid press at stale coordinates. Physical headset input is unverified.

## Build checks

- 29 Kotlin tests passed in each of the debug and demo variants, plus three Node fixture tests.
- The preflight returned exit code 2 without port forwarding and succeeded after reconnection. In this run the local model request took 22.1 seconds cold and 4.3 seconds warm. Warming loads the model for five minutes. Response time and wording vary.
- The locally retained rehearsal APK verified with Android's v2 signature check. Its SHA-256 matched the installed demo APK, `b18446785f819a38ef20f8d855a616053b5cabc9298f09a6cf83878966de3be4`. Rebuilds can differ.
