![Day 08: No red test, no bounty](img/card-en.webp)

# Day 08: No red test, no bounty

## The Scenario

Every night, `LeakAlerts` watches the water level of each zone of Christmas Town. When a level drops, it pages the
elves on night shift, so someone closes the valves before the workshop runs dry.

This week the complaints piled up on Alberon's desk. He pinned them to a board and put a bounty on each one.

"I don't pay for opinions," he says. "Show me a test that fails. Then we can talk."

| Bounty | Reported by | What happened |
|---|---|---|
| 1 | Pip, night shift | "I got paged six times for the same drop." |
| 1 | The sensor team | "Our database chokes every night, and it gets worse when the night roster is big." |
| 3 | The build team | "The build fails about one night in three. Rerun it and it passes." |
| 5 | Wren, night shift | "Tuesday night the north reservoir ran dry. I was on shift. My pager never rang." |

Every test is green. Nobody can reproduce Wren's night.

**The actual requirement is simple:**
> Take each report and show me what went wrong. I want to see the test fail for that reason before you touch the code.
> Only then can you fix it.

## Your Task (40 minutes)

**Identify a possible cause** → **Prove it with a failing test** → **Fix one bug**

- To claim a bounty, write a test that fails because of the bug you suspect.
- Fix one bug at a time. Once its test passes, you can refactor as long as the passing tests stay green.
- **The trap:** A bug report tells you what happened at one point in time. Under what other circumstances could a user
  or another part of your system be affected in the same way?

## Hints (if stuck)

<details><summary>Hint 1: the build that fails one night in three</summary>

A test that fails only sometimes is waiting for a condition. Which one, and can you create it on purpose?
</details>

<details><summary>Hint 2: Wren's night</summary>

Who else was on shift with Wren? What else could go wrong on Tuesday night, apart from the water?
</details>

<details><summary>Hint 3: still Wren</summary>

What happens to the rest of the night shift when one pager says no?
</details>

## How to play

1. **Open the code with or without your agent:** Alberon is not fond of AI, but he pays for evidence, not for the
   hands that wrote it. Built a pairing skill yesterday? Bring it: two pairs of eyes catch more bugs.
2. **Do the challenge** in 40 minutes.
3. **Post on [Discord](https://discord.gg/qEVTkqD4E)** your bounty board: the bounties you claimed, the red test you
   are proudest of, and the bounty you were least sure about. Keep Wren's night to yourself until the solution is out.
4. **Compare** your red tests with the other crafters'.

## Getting started

[Java](../../exercises/day08/java/README.md) · [C#](../../exercises/day08/csharp/README.md) · [Kotlin](../../exercises/day08/kotlin/README.md) ·
[TypeScript](../../exercises/day08/typescript/README.md) · [Python](../../exercises/day08/python/README.md) · [Rust](../../exercises/day08/rust/README.md) ·
[Scala](../../exercises/day08/scala/README.md)
