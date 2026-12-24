# Rewind

## One-line summary

Rewind saves your spatial desk on PICO so you can revisit a decision, see what changed and pick up where you left off.

## Inspiration

One apartment costs $1,800 a month. Another costs $1,875 and includes parking. A week after comparing them, I can still find both listings. What I can't remember is why I hadn't picked the cheaper one.

That gap inspired Rewind. When a task gets interrupted, a list of recently opened files tells me very little about the decision I was making. The arrangement of the two listings, the place where a third option used to be and a question on a note tell me much more.

## What it does

Rewind is a native spatial workspace for PICO. Move and resize documents and notes, then give the desk a name and save it. Each checkpoint keeps the writing, positions, sizes and stacking order together.

Open Timeline and the desk shrinks into a row of miniature workspaces along a curved rail. Tilted previews show what came before and after. Bring one forward to inspect it. Restore it only when you're ready. Undo takes you back, even after a restart.

In the fictional apartment example, **Where was I?** shows that Maple House disappeared from the shortlist and a note changed. The note asks whether Oak Court parking costs more than $75 a month. That's the detail that could flip the decision.

## How it was built

Rewind uses Kotlin, the PICO Spatial SDK, Compose and SQLite. The panels share one spatial window. Their coordinates are relative to the desk, so the same saved layout drives both the full workspace and the miniature. The timeline reads at most three visible desks at a time. A restore and its recovery copy share a database transaction.

**Track** — Best Native Spatial SDK Track Submission, entered under Best Android Track Submission in the form. New emulator project.

**Award category** — Best Use of Agentic Workflow.

## How AI was used

OpenAI Codex helped implement the Kotlin screens, write tests, run the PICO CLI and inspect emulator captures. The agent compared touch logs with the intended targets and tested a fix for accidental restores. The submission preparation used Codex with GPT-6. OpenAI ImageGen supported early interface studies. The working interface is drawn in code, and the demonstration shows real emulator footage. OpenAI Sound generated the instrumental soundtrack.

The in-app AI is separate. The saved recap works locally. Only after someone chooses Send to Mac AI does Rewind send the displayed excerpts and change labels to a paired Mac running Ollama with mistral:latest. The response contains a summary, a next action and numbered sources. Rewind checks the references and numerical claims against the supplied material. People can inspect the original note and dismiss the answer. The model never edits a checkpoint.

## Challenges and what we learned

During a test, the emulator delivered a tap at the coordinates of an earlier, canceled drag. A valid-looking input could open the wrong saved desk. The agent used PICO CLI to repeat the sequence and checked Android input events against the pictures on screen. Rewind now shows press feedback and names the destination before switching. The second button appears in a different location, so another tap in the same spot cannot confirm the restore.

A second lesson came from testing the timeline. Fading out one screen before drawing the next briefly left an empty room. Moving both screens together kept a recognizable desk in view.

## What worked

The controller rehearsal restored the four-panel comparison, returned to the two finalists and recovered the open question. A separate cold-start test preserved the restored desk and its undo option. With the Mac bridge disconnected, the saved recap remained readable. Reconnecting and retrying produced a live answer. The same 29 Kotlin tests passed in both the regular and demo builds, alongside three Node tests.

## What's next

No post-competition plans are committed. The most useful open questions are how comfortable the transitions feel on physical hardware and whether people return to a task faster than they do with ordinary saved documents.

---

## Official form fields

Use the description above for the project story. Keep personal details in Devpost only.

| Field | Answer |
| --- | --- |
| Track · 29989 | Best Android Track Submission |
| Award categories · 29991 | Best Use of Agentic Workflow |
| Representative · 30463 | Enter the verified eligible representative’s name and legal country of residence privately. |
| University · 30508 | Leave blank unless all members qualify and an affiliation is confirmed. |
| Repository · 29992 | https://github.com/ritesh-1912/Rewind-Pico-Hackathon |
| Installable APK · 29993 | https://raw.githubusercontent.com/ritesh-1912/Rewind-Pico-Hackathon/129727f34b223ccc346737c2fcebe9b64ab7c38c/releases/stage9/Rewind-Demo.apk |
| Testing · 29994 | Use the testing instructions below. |
| AI tools · 29995 | Use both paragraphs under How AI was used. |
| Existing app · 29996 | Leave blank. This is a new project. |
| After the competition · 29998 | No plans yet |
| Platform · 30671 | Emulator Project |

**Built with** — Kotlin, Android Studio, PICO Spatial SDK 6.3.4, Compose, SQLite, PICO CLI, Codex, Node.js, Ollama, Mistral.

## Testing instructions

Download the free Rewind-Demo.apk from the APK field. Start the official PICO emulator. Tested on RewindTest 6.3.1 with the right controller. No login, payment or headset is needed. Install via the emulator or run `adb install -r Rewind-Demo.apk`. Open Rewind Demo. Alternatively run `adb shell am start -W -n dev.rewind.demo/dev.rewind.LaunchActivity`.

1. First launch loads three fictional checkpoints. Start at Final two. On a repeat run, restore Final two first if necessary.
2. Choose Timeline, then Rent comparison. Check that the preview includes Maple House. Choose Restore, then Confirm restore at the top. Four panels should appear.
3. Reopen Timeline. Choose Undo restore and Confirm undo. Two listings and a note should return.
4. Open Where was I? Check the parking question, edited note and removed listing. These work offline. Resume work returns to the desk.
5. Optional live AI needs a paired Mac. Follow the setup at https://github.com/ritesh-1912/Rewind-Pico-Hackathon/blob/main/submission/judges.md before choosing Send to Mac AI. Check the displayed numbered references against the saved note. AI answers vary.

## Demo video and gallery

The required video field needs the public YouTube URL after publication. The [finished film](submission/Rewind.mp4) and [YouTube upload copy](submission/youtube.md) are ready. The [storyboard](submission/story.md) gives the timing. No separate website is needed. Use the APK field for access.

- [Two finalists](checks/demo/desk.png) — Compare the rent and the unanswered question side by side.
- [Timeline](checks/demo/confirm.png) — Inspect the earlier comparison before switching.
- [Restored workspace](checks/demo/restart.png) — Four panels survive a restart.
- [Live recap](checks/demo/live.png) — Check the suggested action against the original note.
- [Offline fallback](checks/demo/offline.png) — Read the saved evidence without a Mac.

## Submission readiness notes

The demo uses one spatial window and fictional checkpoints. The live model runs on a paired Mac. This project has been tested on the emulator only. Eye-hand automation sometimes reported stale targets, so use the right controller. There is no automatic save of ordinary edits. See the [entry checklist](submission/checklist.md) before submitting.
