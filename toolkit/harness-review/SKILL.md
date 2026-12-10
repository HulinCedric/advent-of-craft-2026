---
name: harness-review
description: Review an agent harness (AGENTS.md, CLAUDE.md, rules files, skills, the docs they point to) and keep only what the agent cannot find on its own - team contracts with their reasons, settled answers to open questions, deterministic checks - while cutting what the code already says, what is out of date and copied noise. Use when the user writes or cleans up AGENTS.md or CLAUDE.md, adds a skill or a lesson to the harness, or asks why the agent keeps guessing.
---

# Harness review

A harness is curated team knowledge: what the agent can't find in the code. Every line is read in every session, so
every line has to earn its place. **Propose, never edit:** the user decides each change.

## 1. Gather
List the harness: `AGENTS.md`, `CLAUDE.md`, rules files (`.cursor/rules`, `.github/copilot-instructions.md`...), the
skills folders, and the docs they point to. Read them, then read the code they talk about.

## 2. Three questions per line
For every rule or fact, ask:
1. **Where does it come from?** A source: a decision, an incident, a test, a person.
2. **Do the code or the docs already show it?** The agent reads those on its own.
3. **Is it still true?**

Sort each line into:
- **Keep:** no other source holds it, and it is true.
- **Cut, already found:** the code, the tests or the docs say it (commit format, glossary, folder layout).
- **Cut, out of date or no source:** nobody can say why it is there.
- **Ask:** you can't tell. Ask the user rather than guess.

## 3. Make the kept lines hold
A kept line needs **the rule and its reason**: "near means `<= 500` km for deliveries: in 2025 a `< 500` sent 42
parcels nowhere". Without the reason, the rule gets bent on the first new case. Point to where it is checked when
something checks it (a test, a linter, a hook).

A rule that must never vary deserves a **deterministic check**, not more prose: a test, a golden master, a linter rule,
a hook. Prose is a request; a check is a gate. Suggest one when a rule matters that much.

## 4. Find what's missing
Ask the user: **"On the last task, what did the agent decide alone?"** Boundaries, edge cases, whether it may edit a
test the team wrote. Each answer goes in a decisions or open-questions file, with its source. Suggest one line in the
harness: "If a task depends on an open question, ask instead of choosing."

## 5. Watch for
- **The copy-paste harness:** a whole wiki, chat log or old instructions file pasted in. It brings back what it was
  meant to fix.
- **Instructions that push the wrong way:** "be bold", "rename freely", "one big commit".
- **Lessons saved by other skills** (a pairing checkpoint, a reflection): they are lines like any other and go through
  the same three questions.

## 6. Propose
Give a short list: each change, its bucket and one line of why. Apply only what the user accepts. Shorter is better.

## 7. Prove it
Suggest a replay: the same prompt, in a new session, on the same starting code, before and after the change. For each
difference, find the harness line that caused it. A line that changed nothing is a candidate to cut.
