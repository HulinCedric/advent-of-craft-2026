![The Last Litre](img/card-en.webp)

# Day 22: The Last Litre

## The Scenario

4:17 a.m. In the Control Center, Alberon tries to fill his kettle. The tap coughs, spits out three drops, then nothing.

For the first time in almost two months, he can see the whole water network on his screens. The pumps are running.
The valves respond. Not a single failure in the test report. Yet the repair workshop got just 552 of the 900 litres
it asked for. And the fountain in the square has been silent since autumn.

Alberon checks the meters one by one until he finds the town's biggest drinker: 7,000 litres in one night, out of the
reservoir's 10,000. He reads the name twice. It's the AI in charge of saving water. It's cooling itself.

The door opens. Juniper Quill, the elves' union rep, has snow up to her knees and a document signed by Santa.
She lays it on Alberon's keyboard.

"Your report is all green," she says. "My elves are still thirsty."

> **The Christmas Town Water Agreement**
> - **Article I, Conservation:** every litre that leaves the reservoir is accounted for.
> - **Article II, Essential needs:** no discretionary consumer gets any water while an essential need is unmet.
> - **Article III, Accountability:** no consumer sets its own priority.
>
> *Essential: homes and the repair workshop. Discretionary: the toy factory and the AI's cooling.*

**The actual requirement is simple:**
> Make sure the town honours the Agreement every night this winter. Write one executable property for each article.

## Your Task (40 minutes)

With an example, you check what happened on December 22. With a **property**, you say what must hold true every
night. The tool generates nights. If one breaks the rule, the tool shrinks it to a simpler counterexample.

**Observe** → **Protect** → **Repair** → **Restore**

- The simulation replays the night of December 22, then 10,000 winter nights. Its verdict this morning: `UNSTABLE`.
- The generators are ready. There's a property to get you started: nobody gets more water than they ask for.
- The town relies on the optimizer's forecasts. You can't just unplug the AI.
- To restore the network, your tests must pass **and** the simulation must print `WATER NETWORK RESTORED`.
- **The trap:** each of the optimizer's proposals looks reasonable on its own. But who decides who goes first?

## Hints (if stuck)

<details><summary>Hint 1</summary>

In the morning, you add up the litres delivered and the litres left in the reservoir. What number should you get back?
</details>

<details><summary>Hint 2</summary>

For Article III, replay the same night. Change only the priority the AI gives itself. Who should get more water?
Who should get less?
</details>

<details><summary>Hint 3</summary>

Where in the code can you already tell which consumers are essential? Does that come into play when the water is shared out?
</details>

## How to play

1. **Open the code with or without your agent.** Three nights until Christmas. Juniper wants to see your three properties.
2. **Do the challenge** in 40 minutes.
3. **Post on [Discord](https://discord.gg/qEVTkqD4E)** the smallest counterexample you found and what it taught you.
4. **Compare** your three properties with those written by other crafters.

## Getting started

[Java](../../exercises/day22/java/README.md) · [C#](../../exercises/day22/csharp/README.md) · [Kotlin](../../exercises/day22/kotlin/README.md) ·
[TypeScript](../../exercises/day22/typescript/README.md) · [Python](../../exercises/day22/python/README.md) · [Rust](../../exercises/day22/rust/README.md) ·
[Scala](../../exercises/day22/scala/README.md)
