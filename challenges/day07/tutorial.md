# Tutorial: your first skill

## What is a skill?

A skill is a short instruction file that your agent can load when it is relevant. It is a folder with one
file, `SKILL.md`, with a small header (a name and a description saying when to use it) and then plain
instructions written for the agent.

```markdown
---
name: pair-with-agent
description: Pair-program with the user in explicit driver and navigator roles. Use when the user says "let's pair".
---

<your rule and your workflow, in plain words>
```

The description matters: it is how the agent decides when the skill applies. Put the phrases you will say
("let's pair", "you drive") in it.

## Option 1: ask your agent to write it with you

Many harnesses ship a helper skill for this, often called `skill-creator`. If yours has it, tell the agent
what you want and let it ask you questions, for example:

> Use skill-creator to help me write a skill called pair-with-agent. It sets up a pair-programming session
> with explicit driver and navigator roles. The rule: before touching any file, the driver states the next
> step in one sentence and the navigator says go.

Then read what it wrote. You are the one who has to follow it. Shorten it, and cut whatever you would not
enforce.

If your harness has no such helper, ask any agent to draft the file, or go to option 2.

## Option 2: write it by hand

1. Create a folder named after the skill.
2. Put a `SKILL.md` inside with the header above and your instructions.
3. Keep it short. A page of rules is a page of rules nobody follows.

## Where does it go?

| Agent | Location (project) |
|-------|--------------------|
| Claude Code | `.claude/skills/pair-with-agent/SKILL.md` |
| OpenCode | `.opencode/skills/pair-with-agent/SKILL.md` (it also reads `.claude/skills/`) |
| Another agent | Check its documentation, or paste the instructions at the start of your session |

These locations are examples and harnesses change them, so check your agent's documentation for the current one.
You can also put the skill in your user-level folder to reuse it in every project.

## How do I make the agent use it?

- Start a new session after creating the file, as many agents only discover skills at startup.
- Say one of the phrases from the description ("let's pair"), or call the skill by name.
- If the agent seems to ignore it, ask: "which skills do you have loaded?"

## A good first skill, in a few lines

- The rule, copied at the top.
- Who does what: driver, navigator.
- When roles swap and who decides.
- What the agent asks at the start: "who's driving, you or me?"
- What the driver does before a swap: commit, with `[driver: human]` or `[driver: agent]` at the end.

Then try it, notice what the agent ignores or overdoes, and edit the skill.
