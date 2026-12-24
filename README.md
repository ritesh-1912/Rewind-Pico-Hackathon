# Rewind

Save a workspace before an interruption. Return to the exact evidence and decision you left unfinished.

[Stage 1 verified](docs/environment.md) · Native PICO Spatial SDK · Kotlin · emulator first

[Product and interaction design](docs/product.md) · [Build sequence and verification](docs/build.md) · [Example checkpoint](fixtures/apartment.json)

The first proof is an apartment comparison. Arrange two listings, highlight the ambiguous fee, save, switch tasks, quit, and resume. The original highlight and next question should be the first things you see.

Run `node --test tests/*.test.mjs` with Node 24 to check the example data and expected outcomes. This is a design fixture, not a running Android application. No dependencies or credentials required.

**Next build** — Prove one movable native panel can be saved, closed and restored after relaunch on PICO. Keep this test independent of AI, networking and microphone access.
