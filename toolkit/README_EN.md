# The toolkit

A small kit for your own AI assistant: one set of ground rules and four skills. It's here to help you *understand*
the code on the days you work with an assistant, not to do the exercise for you.

A day, in four commands:

| When | Skill | What it does |
|---|---|---|
| You start | `/where-am-i` | Finds the brief and your stack, tells you the goal and the constraints, runs the starting code, tells you where you stand and gives you a session card to pick up later. |
| You're stuck | `/hint` | Hints in four levels, from a nudge to a small example. It never hands you the answer. |
| You think you're done | `/am-i-done` | Reviews all your changes since the start, commits included, against what the brief intended, and says what it actually checked. Green tests aren’t always done. |
| You stop | `/reflect` | Three questions, your own words, saved in `exercises/dayNN/journey.md` and committed with your work. Done or not: you say whether the day is finished. |

## Install

1. **Rules.** Paste [`ground-rules.md`](ground-rules.md) into your assistant's instruction file (`AGENTS.md`,
   `CLAUDE.md` or what it reads). They apply to every message.
2. **Skills.** Copy the four folders (`where-am-i`, `hint`, `am-i-done`, `reflect`) into your assistant's skills
   folder. For Claude Code, that is `.claude/skills/` in your project or `~/.claude/skills/` for all projects. Other
   assistants have their own place: check its documentation.

## Good to know

- **Without-AI days.** Some days ask you to switch your assistant off. The rules tell it to stay quiet on those,
  except for `/reflect` once you have stopped working on it: reflecting is not solving.
- **Your journey.** Each day's `journey.md` lives in your fork, next to that day's code. Share your fork and people
  can read what you learned. The "My journey" section of the dashboard is a separate notebook for quick notes, kept
  in your browser.
- **Read before you install.** Each skill is one short text file, with no scripts and nothing downloaded. Read them
  before installing: a skill is text your assistant obeys, so you should know what it says.
- **Earned skills.** Some days add a skill to the kit once their solution is out. Mark the day as done on your
  dashboard to earn it: the rack of earned skills shows which day hides one. They build on each other, and a skill can
  grow when a later day deepens its lesson.
- **They're yours.** Change the wording, drop the ones you don't like, write your own.
