# Rewind entry review

Checked against the [official rules](https://pico-space-program.devpost.com/rules), [event page](https://pico-space-program.devpost.com/) and live Devpost submission fields on December 24, 2026, with the form fields rechecked on December 26, 2026. The submission cutoff is February 1, 2027 at noon Pacific time. Recheck event updates before final submission.

## Evidence for the judges

| Criterion | Weight | What to inspect |
| --- | --- | --- |
| Innovation & Creativity | 25% | At 00:37 the miniature uses panel geometry to help someone recognize a previous decision. The question about parking explains why the cheaper listing might cost more. |
| Spatial Experience Design | 25% | At 00:48 the selected preview becomes the active desk. Restore returns its saved layout. Undo makes the exploration reversible. The timeline also offers a list. |
| Technical Implementation | 25% | At 01:00 the offline recap shows changes. At 01:30 the walkthrough shows the [controller and recovery tests](../checks/final/README.md). See the [recovery evidence](../checks/recovery/README.md). See the [timing checks](../checks/demo/README.md) and [persistence test](../checks/demo/restart.png). |
| Polish & Presentation | 25% | The [film](Rewind.mp4) uses the real controller run, English narration, captions, source highlights and a purpose-made score. The same mint, violet and amber cues connect the desk, timeline and recap. |

## Prepared

- [x] Devpost registration verified. New Kotlin project with development commits inside the entry window. Official emulator build using PICO Spatial SDK 6.3.4 and PICO CLI. The form calls the native track Best Android Track Submission.
- [x] Best Use of Agentic Workflow is supported by the video and development record. No headset, port, frontier model, university or social award claim is made.
- [x] Free [commit-pinned APK](https://raw.githubusercontent.com/ritesh-1912/Rewind-Pico-Hackathon/b6eefd83417132266a5b69fd316dc9c6489c263a/releases/submission/Rewind-Demo.apk) downloaded without credentials. SHA-256 matched the emulator install. Keep it available without changes until winners are announced.
- [x] [Judge instructions](judges.md) include setup, a repeatable example, expected results, optional Mac pairing and offline use. The AI feature requires a paired Mac and is clearly identified in the video and draft.
- [x] [English project copy and all eleven form fields](../devpost-submission.md). No separate website or ZIP is required by the current form.
- [x] [YouTube copy and cover](youtube.md). Film duration is 110 seconds at 1920 × 1080. The film uses demo footage and [QA recordings and stills](../checks/recovery/README.md). English narration and music were generated with OpenAI Sound.
- [x] Published the [public YouTube demo](https://www.youtube.com/watch?v=pqZV6dy7ZWQ), verified playback and captions while signed out, and added the watch URL to the [Devpost draft](../devpost-submission.md#demo-video-and-gallery).

## Still required before submitting

- [ ] Verify the actual representative's legal residence, age of majority, eligibility and team status under section 3. Use the formal rules over the broad registration summary. An individual outside the permitted countries cannot enter solo or represent a team. Check all other exclusions, team affiliations and entry limits. Keep representative details out of this repository.
- [ ] Confirm the active PICO developer account and membership in the [official Discord](https://discord.gg/bCFgjmjKCr). Confirm all entrants accept the rules, have rights to the materials, comply with applicable PICO policies, and have checked the AI model list against their records. Keep prompt records private in case the sponsor requests them.
- [ ] Review the final form and eligibility declarations with the representative. Obtain explicit authorization before sending. Verify the receipt and public project URL.

## Development evidence

- [Spatial timeline](https://github.com/ritesh-1912/Rewind-Pico-Hackathon/commit/ded6b7f) — Kotlin controls move saved previews through depth.
- [Recap bridge](https://github.com/ritesh-1912/Rewind-Pico-Hackathon/commit/e2f0ef9) — bounded excerpts and structured local inference.
- [Input guard](https://github.com/ritesh-1912/Rewind-Pico-Hackathon/commit/f325038) — the coding agent compared logs and screen captures, then tested a separate restore action.
- [Separate demo](https://github.com/ritesh-1912/Rewind-Pico-Hackathon/commit/f9c8271) — fictional checkpoints use the same database and restore paths.
