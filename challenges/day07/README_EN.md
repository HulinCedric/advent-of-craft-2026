![Pair with an agent](img/card-en.webp)

# Day 07: Pair with an agent

## The Scenario

Santa and Alberon were discussing AI adoption last night and it was spicy! Windows were broken, words exchanged...
But Santa assured us that's just how they debate.

The issue was how newcomers can join the engineering team faster than usual.

Alberon wants to pair with them for 2 months. "That's how we've always done it!" he said.

Santa wants to use AI to speed up the process.

Your challenge is to help them figure it out while working on the sleigh loading system.

The Sleigh Loading Bay weighs the gifts and prints `OK` or `OVERLOAD` against a flat limit of 500 kg. The elves
now harness more reindeer, sometimes fewer, and nobody remembers who wrote `printLoad`.

This time you won't take the keyboard alone, and you won't hand it over either.

*You will pair with an agent.*

**The actual requirement is simple:**
> The limit is 100 kg per reindeer, times the size of the team.

- `printLoad` receives the number of reindeer along with the gifts.
- Above `100 kg x reindeer` it prints `OVERLOAD`, otherwise `OK <total>`. Exactly the limit is still `OK`.
  The old flat 500 kg is simply a team of 5 reindeer.
- The output format doesn't change.

## Your Task (25 minutes)

Pair programming has two roles: the **driver** has the hands on the keyboard, the **navigator** reads along,
thinks ahead and spots problems. Either role can be played by you or by the agent, and you can swap.

**Write your pairing skill** → **Load it in your agent** → **Pair on the feature**

- A skill is a short instruction file your agent loads. Yours sets up the session and starts with this rule, in
  your own words if you prefer:

  > Before touching any file, the driver states the next step in one sentence and the navigator says go.
  > One step is small enough to commit on its own.

  The rest is yours: when roles swap (or not), a timer, always asking a question first, how the agent reports…
  Never written a skill? `tutorial.md` shows how.
- Any agent that can load instructions works (Claude Code, OpenCode…).
- Your `git log` is the record of the session.
- **The trap:** adding the feature is a three-line change, and an agent will happily make it as its first step.
  What would you change first to make it easy?

## Hint (if stuck)

<details><summary>Hint</summary>

Look at what `printLoad` does besides printing.
</details>

## How to play

1. **Open the code with your agent:** that's the point, but it never touches a file without a "go".
2. **Do the challenge** in 25 minutes.
3. **Post on [Discord](https://discord.gg/qEVTkqD4E)** your skill, and what you would tell Santa and Alberon about
   onboarding newcomers. Borrow one idea from someone else's skill.
4. **Compare** your skill and your `git log` with the other crafters'.

## Getting started

[Java](../../exercises/day07/java/README.md) · [C#](../../exercises/day07/csharp/README.md) · [Kotlin](../../exercises/day07/kotlin/README.md) ·
[TypeScript](../../exercises/day07/typescript/README.md) · [Python](../../exercises/day07/python/README.md) · [Rust](../../exercises/day07/rust/README.md) ·
[Scala](../../exercises/day07/scala/README.md)
