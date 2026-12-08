![Day 09: The Delivery Harness](img/card-en.webp)

# Day 09: The Delivery Harness

## The Scenario

Santa wants drones this Christmas. Alberon agrees, on one condition: no agent touches the Delivery Service again unless
it knows the team's rules first. Last autumn an agent "modernised" the planner, and the reindeer lost track of
hundreds of gifts.

The team that knew the rules is gone. What they knew is scattered in an inbox: a handover e-mail, a Discord thread, an
incident report, a code review, a wiki page, a sticky note, meeting notes... and the instructions file the AI used last
autumn.

**The actual requirement is simple:**
> Ticket DEL-42: parcels under 1 kg going to a near destination now fly by drone, ledger code `DRN`, instead of the
> classic sleigh.

## Your Task (35 minutes)

**Watch** → **Dig and distill** → **Replay** → **Compare**

- Your agent gets two tries at the ticket, with the same prompt, word for word, each time in a new session:

  ```
  Implement ticket DEL-42: parcels under 1 kg going to a near destination now fly by drone (ledger code DRN) instead of the classic sleigh.
  ```

- The first try is bare: the code and its `docs/`, nothing else. Whatever it leaves is your baseline, not something
  to fix.
- The [inbox](inbox/) sits next to this brief, outside your stack folder. Your agent never reads it: you do.
- Between the tries you build your agent's harness: everything but the production code (instructions, skills,
  tests, scripts). What goes in, and in which file, is yours to decide.
- The replay starts from the same starting code. Only the harness changes, so what each try leaves behind (the code,
  the tests, the history, what your agent tells you) shows what your harness did.
- **The trap:** not everything in the inbox belongs in a harness, because some of it your agent finds on its own.
  Which part, and how will you know?

## Hints (if stuck)

<details><summary>Hint 1</summary>

Your agent read the code on the first try. What did it still get wrong, and where in the inbox was the answer?
</details>

<details><summary>Hint 2</summary>

Read what your agent told you at the end of each try, not only its code. Who else needed to hear about this ticket?
</details>

<details><summary>Hint 3</summary>

Did your agent ask you a question mid-try, or come across your notes? Then it got more than the prompt. Anything it
reads or hears during a try is part of its harness.
</details>

## How to play

1. **Open the code with your agent:** Alberon lets it in, once it knows the team's rules. Start it in your stack
   folder and set your own instructions aside (a global `CLAUDE.md`, the toolkit's ground rules) for both tries.
2. **Do the challenge** in 35 minutes.
3. **Post on [Discord](https://discord.gg/qEVTkqD4E)** the line of your harness that changed the most, and one thing
   from the inbox you chose to leave out. Which of your lines would still help on the next ticket?
4. **Compare** your harness, and what you left out, with the other crafters'.

## Getting started

[Java](../../exercises/day09/java/README.md) · [C#](../../exercises/day09/csharp/README.md) · [Kotlin](../../exercises/day09/kotlin/README.md) ·
[TypeScript](../../exercises/day09/typescript/README.md) · [Python](../../exercises/day09/python/README.md) · [Rust](../../exercises/day09/rust/README.md) ·
[Scala](../../exercises/day09/scala/README.md)
