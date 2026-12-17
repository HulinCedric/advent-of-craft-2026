![Day 18: Tidy the Chimney Registry](img/card-en.webp)

# Day 18: Tidy the Chimney Registry

## The Scenario

The Chimney Registry lists every chimney on Earth, even the bricked-up ones. Tonight's sleigh routes depend on it.
Last night, someone asked an agent to "optimize" the registry. It deleted thousands of real chimneys.
Alberon spent the night restoring them. He already distrusted anything less than 300 years old.

This morning, the same ticket is back on his desk. He hands it to you.

*"And if you get it wrong, who's staying up all night?"*

**The actual requirement is simple:**
> Tidy the Chimney Registry: the real duplicates must go before tonight's run.

## Your Task (30 minutes)

**Rebuild and replay** → **Write the rules** → **Tidy** → **Check tonight's routes**

- You can rebuild the registry exactly as Alberon left it and replay tonight's sleigh routes against it.
- The `tidy` command applies one query per rule. A dry run shows what would go. You can change both the rules and the command.
- Alberon's judge runs `tidy` on a fresh registry. One check starts red: the real duplicates are still there.
  Leave the judge and the route replay as they are.
- **The trap:** A rule can remove the right number of rows and still remove the wrong chimneys. Which ones does the sleigh need tonight?

## Hints (if stuck)

<details><summary>Hint 1</summary>

What would you need to know about two chimneys to be sure they're the same one?
</details>

<details><summary>Hint 2</summary>

Look at the sample rows for each rule in the dry run. Would you delete every one of them?
</details>

<details><summary>Hint 3</summary>

Suppose one of your rules is wrong and you only find out tonight. What would you run to get the chimneys back?
</details>

## How to play

1. **Open the code with or without an agent.** Either way, run Alberon's tests to see what went wrong.
2. **Do the challenge** in 30 minutes.
3. **Post on [Discord](https://discord.gg/qEVTkqD4E):** How did you know your rule was removing the right chimneys?
4. **Compare** notes with the other crafters. Which rules did you keep? How would you restore the registry?

## Getting started

[Java](../../exercises/day18/java/README.md) · [C#](../../exercises/day18/csharp/README.md) · [Kotlin](../../exercises/day18/kotlin/README.md) ·
[TypeScript](../../exercises/day18/typescript/README.md) · [Python](../../exercises/day18/python/README.md) · [Rust](../../exercises/day18/rust/README.md) ·
[Scala](../../exercises/day18/scala/README.md)
