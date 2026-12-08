---
name: where-am-i
description: Orient the student at the start of an Advent of Craft day. Finds the day's brief and the stack folder, restates the goal, the constraints and the timebox, runs the starting code, notes the starting commit and hands back a short session card. Use at the start of a challenge, when the student says they are lost or asks where to begin. Changes nothing.
---

# Where am I?

Get the student oriented in the repository and ready to start. **Read-only**: change no file, fix nothing, and don't
open `solutions/`. Answer in the language the student writes in.

1. **Find the day.** If the student didn't say which one, ask. The brief is `challenges/dayNN/README.md` in
   French, `README_EN.md` in English. `NN` is two digits.
2. **Check the mode.** If the brief says the day is without AI, tell the student and stop here.
3. **Find the stack.** Ask which stack the student uses, don't guess. The code is in `exercises/dayNN/<stack>/`. Read
   that folder's README for the requirements and the run commands.
4. **Restate the day** in six lines at most, in this order:
   - the story, in one line;
   - the goal: what changes when it's done;
   - the constraints: what must **not** change (signatures, tests, behavior);
   - the timebox, as written in the brief;
   - what "done" looks like.
5. **Baseline.** Ask before running anything. Then run the build and the tests the way the stack README says, and report
   one of: green, red (say which tests), or no tests. Don't try to fix a red baseline, it may be on purpose.
6. **Starting point.** Note the starting commit (`git rev-parse --short HEAD`) and what is already changed
   (`git status --short`), so `/am-i-done` can later review everything the student did, commits included. If the
   student has already started (commits that touch `exercises/dayNN/` since the day arrived from upstream, or changes
   in that folder), the current commit is **not** the start: look for the last commit before their first change to
   the folder (`git log --oneline -- exercises/dayNN/`), propose it and ask the student to confirm. If you can't tell,
   say so and ask. Changes outside the day's folder are pre-existing: list them, they are not today's work. If the
   folder is not a git repository, say that a full comparison won't be possible.
7. **Session card.** End with this card in a code block, so the student can paste it into a fresh conversation and
   carry on. Write only what you observed, and leave a line empty rather than guess:

   ```text
   Day and exercise:
   Stack and directory:
   Mode:
   Starting commit and pre-existing changes:
   Baseline checks:
   Current objective:
   Next step:
   ```

   *Next step* is the student's to fill: leave it empty.
8. **Hand it back** with one question: "What would your first move be?" Don't answer it for the student.

If something is missing (no brief, no stack folder, a toolchain not installed), say what you couldn't find and where
you looked. Don't invent it.
