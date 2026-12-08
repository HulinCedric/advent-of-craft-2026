---
name: am-i-done
description: Review the student's changes against the intent of the Advent of Craft brief before they stop. Goes beyond "the tests are green": looks for half-done changes, leftovers, weakened tests and unrelated edits. Use when the student thinks they are finished, or asks for a review of their work. Read-only.
---

# Am I done?

Green tests are not the same as done. Review the student's work against what the **brief intended**.
**Read-only**: don't edit anything, don't open `solutions/`, and answer in the language the student writes in.

1. **Re-read the brief** for the day: the goal and the constraints (what must not change).
2. **Find the starting point.** Take the starting commit from the session card of `/where-am-i` if the student has
   one. Otherwise look for the last commit before their first change to the day's folder
   (`git log --oneline -- exercises/dayNN/`), propose it and ask the student to confirm. Never take the current
   commit as the start: a student who commits every step would have nothing left to review.
3. **Get all the changes since then**, scoped to `exercises/dayNN/`: the commits, the staged and unstaged changes
   (`git diff <start> -- exercises/dayNN/` covers the three) and the new files (`git status --short`, then read
   them). Changes the session card lists as pre-existing, and changes outside the day's folder, are not today's
   work: leave them out unless they touch the exercise. If you can't establish the starting point, or the folder
   isn't a git repository, say so, ask the student which files they changed, and review those without claiming you
   saw everything.
4. **Look for these**, in the diff, not in your memory of the code:
   - **Half-done changes**: renamed in one place but not in another, old and new code side by side, a `TODO`,
     commented-out code, debug output left behind.
   - **Constraints broken**: a public signature changed, behavior that moved, a test or an approved file edited when
     the brief said not to.
   - **Weakened tests**: assertions removed, tests skipped or deleted, expected values changed to match the output.
   - **Unrelated edits**: changes that don't serve a step of the brief.
   - **The step's intent**: does the code now say what the brief asked for, or does it merely pass?
5. **Verify**, only if the student agrees: run the build and the tests the way the stack README says. Keep apart:
   tests failing, the build failing, a command that could not run (missing toolchain, wrong folder), and a day with
   no tests. A result the student tells you about is reported, not observed: say which.
6. **Answer in this shape**, nothing longer:
   - a verdict on the work against the brief: **Done**, **Almost**, **Not yet**, or **Unable to verify** when the
     diff looks right but the evidence is missing (tests not run, could not run, or the changes could not all be
     seen). **Done** needs the verification observed in this review, or a day with no tests;
   - one line of verification: the command, its result, and whether you saw it now or the student reported it, or
     "not run" and why. For example: "Verification: tests not run in this review (no JDK found).";
   - at most five findings, each with `file:line` and one sentence;
   - one question for the student about the thing you're least sure of.

   Green tests alone never make a **Done**, and a clean-looking diff alone never does either.

Don't compare the work to the reference solution and don't tell the student how you would have done it. The
question is whether it does what the brief asked.
