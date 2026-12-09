![Day 10: The changes nobody noticed](img/card-en.webp)

# Day 10: The changes nobody noticed

## The Scenario

Last night the rogue AI still had push access to the sleigh dispatch.

Alberon is sure it changed *something* in `SleighDispatcher`. CI stayed green, and the coverage report says every line
is covered.

Tonight is only a test flight. We still have time to find out what changed. Come Christmas Eve, it'll be too late.

If the AI could change the dispatcher without a single test turning red, so could anyone.

**The actual requirement is simple:**
> Strengthen the dispatcher's tests so they catch behavior changes they currently miss.

## Your Task (30 minutes)

A mutation tool makes small changes to the code, one at a time, and runs the tests against each one. The report shows
which changes the tests caught and which ones *survived*.

**Baseline run** → **Kill survivors** → **Final run** → **Look beyond the report**

- The suite is green, every line is covered, and the dispatcher is right: only the tests change.
- Three runs of the mutation tool: a baseline, a joker, a final one for the score. A partial score is fine. Tests
  are unlimited.
- After the final run, try by hand a change the tool never made, then put the code back.
- **The trap:** the score only counts the changes the tool tried. What change would you try by hand, and which test,
  if any, would you expect to fail?

## Hints (if stuck)

<details><summary>Hint 1: a boundary survivor</summary>

Which value sits exactly on the limit, and which one just past it? Do the tests use either?
</details>

<details><summary>Hint 2: the mocks</summary>

Look at what the mocks answer, and at what they accept.
</details>

<details><summary>Hint 3: a mutant by hand</summary>

Mutating the code by hand is cheap. Rerun the tests against your change: it shows you the blind spots in your tests.
</details>

## How to play

1. **Open the code without your agent:** it's up to you to decide whether the tests would notice a change to the
   dispatcher.
2. **Do the challenge** in 30 minutes.
3. **Post on [Discord](https://discord.gg/qEVTkqD4E)** one survivor you tackled and what you learned from it. If you
   spotted a change the tool didn't try, share that too.
4. **Compare** your approach with the other crafters'.

## Getting started

[Java](../../exercises/day10/java/README.md) · [C#](../../exercises/day10/csharp/README.md) · [Kotlin](../../exercises/day10/kotlin/README.md) ·
[TypeScript](../../exercises/day10/typescript/README.md) · [Python](../../exercises/day10/python/README.md) · [Rust](../../exercises/day10/rust/README.md) ·
[Scala](../../exercises/day10/scala/README.md)
