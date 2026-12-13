![Day 14: Reindeer Scheduling Service](img/card-en.webp)

# Day 14: Reindeer Scheduling Service

## The Scenario

Alberon has invited the stable master to check the reindeer formation. He has just opened the code for the Reindeer
Scheduling Service, and calls you over.

Alberon: "Look at this. Every pattern in the book, just to sort nine reindeer. And the stable master's the only one
who uses it! A suite of 56 tests... which one do I pick to check?"

The stable master: "But otherwise, it works?"

Alberon: "It works. Until someone has to change it."

Your challenge: simplify the code and the tests so the next elf can find every rule on their first day.

**The actual requirement is simple:**

> Given a team of reindeer, produce the sleigh formation:
>
> - Rudolph always leads;
> - the others follow, fastest first;
> - unfit reindeer stay in the stable;
> - a team has 2 to 9 reindeer, and at least 2 of them are fit.

## Your Task (30 minutes)

**Read** → **Sort the tests** → **Simplify** → **Read it back**

- A golden master checks the program's output against tonight's formation.
- The formation must stay the same. The classes, the patterns and the API aren't sacred.
- You decide which tests to keep, which to delete and where to start. It's fine if you don't finish.
- **The trap:** all 56 tests pass. Most of them check something true. Which ones would you miss if they were gone?

## Hints (if stuck)

<details><summary>Hint 1</summary>

Imagine a test fails after your last edit. Did you change the order of the reindeer or just how it's calculated?
</details>

<details><summary>Hint 2</summary>

Some rules have two tests at different levels. If you removed one of the classes involved, which test would still
make sense?
</details>

## How to play

1. **Open the code with or without your agent:** the agent that built this service followed the ticket to the letter.
   If you ask yours to clean it up, what will you put in the ticket?
2. **Do the challenge** in 30 minutes.
3. **Post on [Discord](https://discord.gg/qEVTkqD4E)** how many classes and tests you kept. Which test did you
   hesitate to delete, and why?
4. **Compare** the tests you kept with the ones other crafters kept.

## Getting started

[Java](../../exercises/day14/java/README.md) · [C#](../../exercises/day14/csharp/README.md) · [Kotlin](../../exercises/day14/kotlin/README.md) · [TypeScript](../../exercises/day14/typescript/README.md) · [Python](../../exercises/day14/python/README.md) · [Rust](../../exercises/day14/rust/README.md) · [Scala](../../exercises/day14/scala/README.md)
