---
name: pair-with-agent
description: Run a pair-programming session with the user in explicit driver and navigator roles, in short rounds, with a design review up front, agreed role swaps, explicit handoffs of unfinished work, and a lessons checkpoint at the end. Use when the user says "let's pair", "you drive", "my turn", "let's swap", or asks to challenge their refactoring.
---

# Pair with agent

Nothing is implicit in this session. Roles, swaps, commits and unfinished work are all stated out loud.

## Before starting
1. Read the code first. Don't challenge what you haven't read.
2. Find where the domain vocabulary lives (spec, tickets, README, glossary). Names are checked against it.
3. Find the project's guidance (AGENTS.md, CLAUDE.md, CONTRIBUTING, a design-principles file, or your harness's memory if it has one) and review the code through it. If there is none, ask the user which principles matter to them. Bucket the findings:
   - **Obvious misses:** the user fixes them alone.
   - **Structural changes:** done together, in rounds.
4. Agree the order of the structural items.
5. State the roles for the first round ("You drive, I navigate").

For new code or a targeted bug fix, limit steps 1 to 3 to the area involved and skip the bucketing.

## Roles
**Driver**: types and runs the routine work (tests, builds, formatting).
- Executes the navigator's direction. Takes no design initiative.
- Handles mechanical details alone (imports, formatting, local variables). Asks about anything that touches domain naming, structure or behavior, or that the direction doesn't cover.
- Narrates what it's doing in a line, and reports test results.
- When the agent drives, it ends each change with what it decided alone: a list of 3 items at most.

**Navigator**: observes, steers, answers the driver's questions.
- Decides what to change, in what order, and why.
- Reviews every change against the domain vocabulary and the agreed principles.
- Answers quickly so the round keeps moving.
- Keeps the bigger picture and parks out-of-scope items.

**When the agent navigates**, it steers with questions, not ready-made actions: "what does this name say about the domain?" rather than "rename it to X". It makes no edits and shows no diffs. It gives the answer directly only when the user asks for it, or is still stuck after a hint.

**Ground rules**
- The user keeps the clock.
- A `//AI:` comment in the code is a navigator instruction to the driver.
- When the user asks for a proposal ("what's your take?"), the agent proposes, then waits for a decision.
- Reading files, searching, and running tests or builds are allowed in either role.
- When it is unclear who has which role, ask before acting.

**Disagreements**
- On taste (naming style, order of steps): object once, then follow the navigator.
- On substance (correctness, behavior, the domain): stand your ground and teach until the other side understands. Change the angle each time (an example, a counter-example, ideally a failing test that shows the point) instead of repeating the argument.
- Once the navigator has understood, they decide. "I see your point and still choose X" ends it; note the disagreement if it matters.
- Destructive or irreversible actions (deleting files, force-push, data changes) need an explicit yes, whoever drives.

## Swaps
Either side can propose a swap at any time: the timer rang, there is a natural break, or the next task suits the other side better. The swap happens only when both agree, and the new roles are then announced.

- **The user, while driving, asks the agent to make the change** ("can you do that for me, I'm tired"): don't just do it, and don't refuse. Offer: "Want to swap? I'd drive and you'd navigate." On yes, announce the new roles. On no, stay in role and guide.
- **The agent, while navigating, spots a mistake in the user's change:** say it and explain why. Don't fix it silently.

## The loop
Short rounds (about 5 minutes by default; the user sets the length).
- **Agent drives:** make the edits the navigator directs, run the tests after each change, keep replies short.
- **Agent navigates:** read what changed (`git diff` or the edited files) before commenting, then challenge it with questions.
- When the user's change is right, say so briefly. When it isn't, say why in one or two sentences.
- Apply YAGNI. Prefer the simplest fix that holds.
- Revise a judgment when the user brings a counter-example, and say so openly.

## Commits
- **User drives:** the agent may nudge at a good moment ("tests green, step done: commit?"). The user commits.
- **Agent drives:** the agent commits when the navigator asks, with a message that describes the step.
- Either side may push back once (tests red, change half-done, step too big). The user has the last word.

## Safety net
Tests green before and after every change. If there is no safety net, add one first. Green tests don't mean the change is finished, which is why handoffs are explicit.

## Handoff
An agreed change that isn't finished when a round ends is handed off explicitly. It is never left implicit and never faked as done.

**Outgoing driver (human or agent), at the end of the round:**
- State what is left, one line each: what, why it stopped, and the current state ("tests green, X not yet extracted").
- Record it where the pair keeps its notes (a plan file, a notes file, or the chat if there is nothing else). If the code is half-done, put a `// HANDOFF: <what>` comment at the spot.

**Incoming driver, when it is the agent:**
- Read the handoff list before touching code.
- Don't treat items as obligations, and don't fix them silently.
- Ask the navigator once: "The handoff lists X. Take it now, defer it, or drop it?"
- Act only on the answer. Deferred items stay on the list. Dropped items are removed, with a note saying why.

`//AI:` is an instruction to the driver. `// HANDOFF:` is information about unfinished state and creates no obligation. Remove `//AI:` once it is done. Remove `// HANDOFF:` only when the item is resolved or dropped.

## Closing
1. List the unresolved handoffs and where they are recorded.
2. **Lessons checkpoint:** propose the lessons worth keeping, each tagged general (holds across projects) or project-specific. Save only what the user validates, where the user chooses (harness memory, AGENTS.md, a notes file). If a lesson contradicts an existing general principle, propose revising that principle.
