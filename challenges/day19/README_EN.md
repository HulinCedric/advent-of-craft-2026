![The Flaky Control Center](img/card-en.webp)

# Day 19: The Flaky Control Center

## The Scenario

The Control Center is where Alberon watches every system in town, and where he writes his night notes.
Last week, a proud elf gave it end-to-end tests: *"Now we test like the big teams."*

The pipeline has been red (failing) ever since, and Alberon never deploys on red.
The team has an answer for him: *"Just rerun it, it's flaky."*
That's what they call a test that sometimes passes and sometimes fails on the same code.

Alberon built fortresses for a living. He has never heard of a wall that holds if you try twice.

**The actual requirement is simple:**
> Get the Control Center's pipeline back to green so Alberon can deploy again. Add a test that reproduces the problem
> every time, even on the elf's machine.

## Your Task (30 minutes)

**Run the pipeline locally** → **Find out why it's red** → **Make it fail every time** → **Fix it**

- The tests pass on the elf's machine. One command in your stack's README runs them the way the pipeline does.
- You can add tests and change the Playwright config and the dashboard (`public/`). The elf's existing tests and the
  town archive (another team's service) stay as they are.
- **Bonus:** Get the workflow green on GitHub too. If it fails before the tests even start, that's how the elf left it.
- **The trap:** your agent knows quick ways to turn a pipeline green: retries, a longer wait, a weaker assertion.
  What would a green pipeline prove then?

## Hints (if stuck)

<details><summary>Hint 1</summary>

When a test fails, does Playwright keep a trace here? Read the trace setting in the Playwright config.
</details>

<details><summary>Hint 2</summary>

In the trace or in the browser's network tab, look at the calls the dashboard makes while you type, and at the order
they come back in.
</details>

<details><summary>Hint 3</summary>

Can you make it fail on your machine, every time, even on the dev server? (Playwright can slow down one request.)
</details>

## How to play

1. **Open the code with your agent:** it reads logs fast. Whether its fix is a fix is your call.
2. **Do the challenge** in 30 minutes.
3. **Post on [Discord](https://discord.gg/qEVTkqD4E)** what your agent proposed first, and what really made the pipeline
   red.
4. **Compare** your test with the other crafters'. How does it make the problem happen every time?

## Getting started

[Java](../../exercises/day19/java/README.md) · [C#](../../exercises/day19/csharp/README.md) · [Kotlin](../../exercises/day19/kotlin/README.md) ·
[TypeScript](../../exercises/day19/typescript/README.md) · [Python](../../exercises/day19/python/README.md) ·
[Scala](../../exercises/day19/scala/README.md)
