![A New Breach in the Water Network's Architecture](img/card-en.webp)

# Day 21: A New Breach in the Water Network's Architecture

## The Scenario

One more architecture challenge to kick off the final stretch before Christmas!

You don't need to have done Day 15, but if you did, you'll recognize its solution as the starting point. The team has gone a step further by adding architecture tests for water distribution. They're all green: the domain, application and adapters respect their boundaries.

Meanwhile, another team has added dashboard notifications. The functional tests pass, so do the architecture tests, and the alerts reach the right teams.

**The actual requirement is simple:**
> The dashboard domain must stop depending on the water distribution team's internal model. Teams must keep receiving the same alerts.

## Your Task (30 minutes)

**A reminder of hexagonal architecture principles**

A *bounded context* is a part of the system with its own domain model. When the domain depends on neither adapters nor another context's model, you can test and change it independently. Otherwise, a change in one context can break the other, even if the alerts work today. Architecture tests make those dependencies visible, even when an AI-generated change "works".

**Read the rules** → **Expose the coupling** → **Fix it at the boundary**

- All the starting tests are green. The existing architecture rules check the boundaries within water distribution.
- It's up to you to write a rule that protects the dashboard domain and make the code respect that boundary without changing what users see.
- The water distribution model stays in its own context. The functional tests stay green. No message bus or event system is needed.
- **The trap:** the dashboard domain uses the water distribution model directly, yet every test passes. Which boundary is missing from the current suite?

## Hints (if stuck)

<details><summary>Hint 1</summary>

Take an existing rule and ask which types it selects. Does any of the current rules apply to the dashboard domain?
</details>

<details><summary>Hint 2</summary>

Follow one allocation from water distribution to the alert. Which component receives it just before the dashboard domain processes it?
</details>

## How to play

1. **Open the code with or without your agent:** the team needs your judgment on which boundary to protect.
2. **Do the challenge** in 30 minutes.
3. **Post on [Discord](https://discord.gg/qEVTkqD4E)** the rule you added and what it catches that the functional tests missed.
4. **Compare** your rule's scope with the other crafters': which dependencies does each rule still allow?

## Getting started

[C#](../../exercises/day21/csharp/README.md)
[Java](../../exercises/day21/java/README.md)
[Kotlin](../../exercises/day21/kotlin/README.md)
[Python](../../exercises/day21/python/README.md)
[TypeScript](../../exercises/day21/typescript/README.md)
