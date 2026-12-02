![The Frost Golem](img/card-en.webp)

# Day 03: The Frost Golem

## The Scenario

The Frost Golem guards the Great Frost of the North Pole. It keeps the Earth's temperature in check and brings the
snow that makes Christmas magical. We don't want to destroy it.

Every night it feeds on the frost map, the system that shows where the Great Frost is cracked. We let that code grow
so tangled that nobody could reach its source, and the Golem grew with it. Now it is freezing other systems: even
the pumps of the reservoir have stopped.

Nobody touches the real Great Frost. Alberon built a simulation of the frost map: you play your moves there, and a
maintenance crew will take them on site, to the Golem and the pumps.

**The actual requirement is simple:**
> Bring the Golem back to its normal size: get every method's cognitive complexity below 6 without changing the map it draws.

**Start with the sample game in [your stack's README](#getting-started).** The rules are easier to pick up when you
see a move: what the player predicts, what they type and how the Golem responds.

The Golem's size is the sum of all methods' cognitive complexity.

<details><summary>How to count the points</summary>

| In the code | Points | Example |
|---|---|---|
| `if`, loop, `catch`, `switch`, ternary | **1** + **1** per enclosing `if`, `else`, loop or lambda | `for { for { if } }` → 1 + 2 + 3 = **6** |
| `else` | **1** at any depth | `if (…) … else …` → **2** at the top level |
| `&&` or `\|\|` | **1** per run of the same operator | `a && b && c` → **1**; `a && b \|\| c` → **2** |
| Method call, `return`, stream | **0** on its own | `return drawMap()` → **0** |

</details>

## Your Task

**Meet the Golem** → **Play, one move at a time** → **Look back**

- One method draws the whole frost map. Its tests are green. They protect the Great Frost in this simulation.
  Refactor the method, but keep its public signature and the tests unchanged.
- Alberon's simulator shows the Golem's size and tracks how many of your three lives you have left.
- Make one change, then use `play` to submit your move with your prediction for the Golem's new size. The simulator
  runs the tests. Green tests keep the move; red tests crack the simulated Great Frost, undo the move and cost a life.
- A method at 6 or more is a frost shard, and the Golem feeds on it. Exactly 6 is still a shard.
- **The trap:** even after you split a method, the Golem may still feed on the pieces. Where does a cut really take
  complexity away?

## Hints (if stuck)

<details><summary>Hint 1</summary>

The deepest `if` of the map costs 9. How much of the 51 comes from the five deepest lines?
</details>

<details><summary>Hint 2</summary>

Nesting multiplies. What happens to that cost if the deepest part becomes a method of its own, with a name?
</details>

## How to play

1. **Play without AI.** Use your IDE's refactorings, but turn off complexity metrics: the prediction is yours.
2. **Do the challenge:** bring the Golem back to its normal size without cracking the Great Frost.
3. **Post on [Discord](https://discord.gg/qEVTkqD4E)** the move that counted most, and why.
4. **Compare** your game with the other crafters'.

## Getting started

[Java](../../exercises/day03/java/README.md) · [C#](../../exercises/day03/csharp/README.md) · [Kotlin](../../exercises/day03/kotlin/README.md) ·
[TypeScript](../../exercises/day03/typescript/README.md) · [Python](../../exercises/day03/python/README.md)
