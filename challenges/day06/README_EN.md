![Day 06: Workshops in crisis](img/card-en.webp)

# Day 06: Workshops in crisis

## The Scenario

The water crisis is hitting Xmas Town hard. Starting Monday, every workshop must ration its water. Alberon, the new
CTO, has opened a ticket, WATER-214, and he wants you to take care of it. He is needed in another part of the town,
where things are worse. He asks **you** to come back to him with what is missing before anything ships.

What he told his colleagues is in [two short email threads](resources/emails/) between Alberon, Hazel (the
Chief Workshop Officer) and Santa. None of it made it into the ticket.

Alberon had time to automate his inspection, the **WHIP** (*Water Health Inspection Protocol*): the
`WhipAcceptanceTests`. "We will not fix everything in one day. Please document every rule, and let's implement the
most critical ones."

A **shift** is one working period of an elf (day or night). Each workshop has a **tank**, and its **stock** is the
litres of water left in it.

**The actual requirement is simple:**
> Compute the daily water ration per elf: 3 L per shift. Night shift gets 50% more.
> If the workshop stock is low, reduce the rations.

## Your Task (25 minutes)

**Implement the ticket** → **Run the inspection** → **Fix the two critical rules** → **Report the rest**

- The base ration (3 L per shift) is already in the ration calculator, with its unit test. The rest of the ticket is
  yours, with unit tests. Open the emails after the first inspection run.
- The inspection is the `WhipAcceptanceTests` (or `acceptance.sh`: same scenarios). They tell you *what* fails, never
  *why*. Do not touch them.
- Weigh which two rules are critical right now, and implement them with unit tests. The rest can stay red.
- Document every rule for Alberon in the **missing-specs report**, in three parts: the rules you implemented, the
  rules you left red, and your open questions.
- **The trap:** the ticket looks complete, the code you write from it looks clean, and the inspection still fails on
  rules missing from WATER-214. Which two cannot wait until Monday, and how do you know what they really say?

## Hints (if stuck)

<details><summary>Hint 1</summary>

Group the failing scenarios by what they have in common before looking for the cause.
</details>

<details><summary>Hint 2</summary>

The code you wrote from the ticket holds rules too. Which message says so?
</details>

<details><summary>Hint 3</summary>

Two people disagree in the emails. Find out who decides, and which message comes last.
</details>

## How to play

1. **Open the code with or without your agent:** your call. If an agent writes your report, check every line against
   its source: Santa never wants to hear "the AI understood it that way" again.
2. **Do the challenge** in 25 minutes.
3. **Post on [Discord](https://discord.gg/qEVTkqD4E)** the two rules you chose and why, and the first question you
   would ask Alberon.
4. **Compare** your two rules with the other crafters'.

## Getting started

[Java](../../exercises/day06/java/README.md) · [C#](../../exercises/day06/csharp/README.md) · [Kotlin](../../exercises/day06/kotlin/README.md) ·
[TypeScript](../../exercises/day06/typescript/README.md) · [Python](../../exercises/day06/python/README.md) · [Rust](../../exercises/day06/rust/README.md) ·
[Scala](../../exercises/day06/scala/README.md)
