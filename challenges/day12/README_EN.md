![Santa's Workshop Credit Bureau](img/card-en.webp)

# Day 12: Santa's Workshop Credit Bureau

## The Scenario

Elves apply for **craft budgets**: money to buy materials and tools for their toy projects.
The bureau evaluates their record and decides: approved, partial, or rejected.

Following a failed AI automation experiment, a wave of elves who had left has been rehired. They come back with
their old delivery record, and their years of service start again at 0. The bureau judges them on that old record,
as if they had never left. Santa wants them to prove themselves first.

And a letter reached Santa: elves whose budget was capped never knew why. They asked for 350, got 200, and nobody
told them they were medium risk.

**The actual requirement is simple:**
> - **Probationary Elf Protocol:** if an elf has less than one year of service, reject the request, grant no budget,
>   and tell them they're on probation, whatever their old record.
> - **No more silent caps:** tell every medium-risk elf that they're medium risk and that their cap is 200, even
>   when their request fits under it.

## Your Task (30 minutes)

**Read and decide** → **Red, green, refactor** → **Debrief**

- The tests are green. The bureau scores the elf, picks a risk level and decides in one place. A decision contains
  only the result and the budget.
- Where each rule belongs is your call: in the score, the risk assessment or the final decision. The budget policy
  stays the same outside probation, and the exact wording of the messages is up to you.
- One mode for the whole run:
  - **Classic TDD** (the default): no agent. You write each test, then the simplest code that makes it pass, then you
    tidy up.
  - **Agentic TDD:** your agent writes and runs everything, tests included. You decide where the rules live and agree
    on each example and why it fails today before the agent writes the test.
- **The trap:** only some elves need an explanation, and the decision has nowhere to put one. Once the tests are
  green, how will you tell which changes a red test actually called for?

## Hint (if stuck)

<details><summary>Hint</summary>

What does the bureau answer today for a rehired elf with a strong record, or for a medium-risk elf who asks for 150?
What would you need to see fail before you change that answer?
</details>

## How to play

1. **Open the code with or without your agent:** an AI built this bureau with nobody watching; this time you decide
   what gets written. In agentic mode, a plain prompt is enough to get started.
2. **Do the challenge** in 30 minutes.
3. **Post on [Discord](https://discord.gg/qEVTkqD4E)** which mode you chose, one red test that drove a change, and
   what you left out or threw away.
4. **Compare** where you put the rules with where other crafters put them. What kept the change small in each mode?

## Getting started

[Java](../../exercises/day12/java/README.md) · [C#](../../exercises/day12/csharp/README.md) · [Kotlin](../../exercises/day12/kotlin/README.md) ·
[TypeScript](../../exercises/day12/typescript/README.md) · [Python](../../exercises/day12/python/README.md) · [Rust](../../exercises/day12/rust/README.md) ·
[Scala](../../exercises/day12/scala/README.md)
