![Day 15: The valve in the wrong place](img/card-en.webp)

# Day 15: The valve in the wrong place

## The Scenario

Less than one week before Christmas, Xmas Town is rationing water after damage caused by the AI-run systems. Alberon has one clear priority: the workshop repairing the leaks must come before non-essential uses.

The distribution service works: it allocates water, operates the valves, and updates the dashboard. The tests are green. But if the database or the communication system controlling the valves changes, that shouldn't affect the distribution service's code, should it? And if the priority rule changes, what would be affected?

**The actual requirement is simple:**
> During a shortage, supply the network repair workshop before non-essential uses.

## Your Task (30 minutes)

A **port** is an application-side contract; an **adapter** connects that contract to an actor or technology. An inbound port lets an actor call the application; an outbound port describes a service the application needs.

**Read the system** → **Trace the flow** → **Examine the decisions** → **Propose** → **Share**

- Run the tests and restate the business rule.
- Follow the HTTP request through storage, valves, and the dashboard. Draw the dependencies, then find where the rule is applied and what could make it vary.
- In `../../exercises/day15/<stack>/`, create a dependency diagram (for example, `architecture.mmd` in Mermaid) and `architecture-proposal.md`. In the proposal, justify one architecture decision and suggest a test that would protect the rule.
- Do not change the application code. The demo API exposes `POST /distribution`, for example with `{"availableLitres":30}`.
- **The trap:** the boundaries already look clear, and tests cover the behavior. Will the rule still hold if a component around the use case changes?

### System concepts

| Concept | Question to ask |
|---------|-----------------|
| HTTP entry point | How does the request enter the application? |
| Composition or assembly | Where are concrete implementations selected? |
| Use case and ports | What does the use case expect from the components it calls? |
| Domain model and distribution rule | Which data guides the decision, and where is the priority applied? |
| Storage, valves, and dashboard adapters | What role does each secondary adapter play? |
| Scenario test | Which behavior does the test guarantee? |

## Hints (if stuck)

<details><summary>Hint 1</summary>

Start at the HTTP route, then follow the interface called by the route and the interfaces called by the use case.
</details>

<details><summary>Hint 2</summary>

Compare how the domain iterates over zones with how those zones are provided to it.
</details>

## How to play

1. **Open the code with or without your agent:** it can help you trace the flow, but the architecture decision stays yours.
2. **Do the challenge** in 30 minutes.
3. **Post on [Discord](https://discord.gg/qEVTkqD4E)** your dependency map, and explain your proposal.
4. **Compare** your proposal with the other crafters'. Imagine another storage adapter returning the same zones in a different order. Does your proposal still guarantee the business rule?

## Getting started

[Java](../../exercises/day15/java/README.md) · [C#](../../exercises/day15/csharp/README.md) · [Kotlin](../../exercises/day15/kotlin/README.md) · [TypeScript](../../exercises/day15/typescript/README.md) · [Python](../../exercises/day15/python/README.md)
