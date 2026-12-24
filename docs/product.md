# Rewind · Product decisions

## Who and why

For someone comparing several documents when an interruption breaks their train of thought. Recover the relevant passage, the layout that encoded the comparison, and the next decision. Rewind can remember work done within its own workspace. The user supplies intent that cannot be inferred from activity.

## First experience

1. Open a furnished sample called “Apartment shortlist” with two fictional listings. Put Riverside on the left and Oak Court on the right. Each panel can be moved and resized. Use a seated, forward-facing workspace with a recenter control.
2. Highlight “Parking fee not listed” on Oak Court. Pin the question “Does Oak Court parking cost more than $75 a month?” beside the passage. The user can edit this note or save without one.
3. Select **Save my place**. Persist the checkpoint immediately. Show a saved confirmation only after commit. A model response must never delay saving.
4. Switch to a blank desk. Open **Where was I?** to bring up a short arc of miniature saved desks. Each preview preserves the layout and shows the task title, save time and selected passage. Offer buttons for previous and next, plus a list alternative. No forced camera movement.
5. Select a preview to inspect the last action and next question. Selecting **Resume** restores the desk around the current seated position. Give the relevant line a brief outline and a text label. Keep the note beside its source. Undo returns to the outgoing desk.

**Demo payoff** — The cheaper base rent is not necessarily the better deal. Riverside costs $1,875 including parking. Oak Court is $1,800 plus an unknown fee. The user returns directly to the $75 question, with the evidence still visible. At exactly $75 they tie. Never invent the fee.

## Product boundaries

- Support an editable note and local documents with stable paragraph IDs. Bundle sample documents for judging. A user must also be able to create their own comparison by entering text.
- Keep a checkpoint immutable. Editing after a restore creates a new revision on the next save. Preview is read-only. Before replacing a dirty desk, preserve an undo snapshot or leave the current desk untouched if saving fails.
- Store data locally in app-private storage. No background capture, device-wide activity history, screen recording, eye tracking or arbitrary third-party window restoration. Delete checkpoints and their unreferenced content locally. Exclude private data from automatic backup.
- AI is optional. Start with a factual recap from the selected text and user note. Later, with explicit opt-in, send only selected excerpts and notes through a proxy for a short recap with passage references. Label inferred next actions as suggestions. Reject unknown citations. Preserve the original note, show source text and fall back locally on timeout or errors.
- Defer voice, remote sync, live browsing, custom 3D assets and unrestricted file import. A keyboard and pointer must cover the complete demo.

## How to know this helps

Give a tester two comparable tasks in alternating order, one with ordinary reopened documents and one with Rewind. Interrupt each with a separate task. Measure time to the first correct next action, wrong-document selections and whether they can explain the pending decision. Aim for a correct answer within 10 seconds of Resume without coaching. Record actual results before making benefit claims.
