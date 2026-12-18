# The Night Shift (Kotlin)

You need JDK 21+ (Gradle comes with the wrapper) and an agent you can open twice: once to study the Watchmaker, once for Opustelius.
From the folder containing this README, before starting the clock:

On Windows, use `gradlew.bat` and `build\install\watchmaker\bin\watchmaker.bat`.

```sh
./gradlew test installDist
build/install/watchmaker/bin/watchmaker watchmaker/leads.txt
```

The three lines are Alberon's open questions, described in [the logbook](watchmaker/README.md).

Then check that the night session will start, so it doesn't eat into the night. Open your agent with
`night-shift/` as its working directory, allowed to read `../documentation/` and to run `java`. If your tool
lets you choose, pick a low reasoning effort or a small model: Opustelius is tired tonight. With Claude Code,
for example:

```sh
cd night-shift
claude --add-dir ../documentation --model haiku
```

Say hello: Opustelius should greet you and ask for your documentation. Close that session; you'll open a fresh
one when the night starts.

| Folder | What it is |
|---|---|
| `watchmaker/` | The system: code, settings, tests, the logbook and its leads |
| `documentation/` | Your handover, the only thing Opustelius will read |
| `night-shift/` | Opustelius's desk. Open it only as his session, never to read its files |

## 1. The evening (about 30 minutes)

Open your agent at the root of this Kotlin project and start with:

> Read watchmaker/AGENTS.md.

Study the Watchmaker together and write what the night shift needs in `documentation/`.
Keep this session open: you can come back to it during the night.

## 2. The night (about 15 minutes)

Open a **new** night session, set up as you checked it before the clock. Its `AGENTS.md` (or `CLAUDE.md`)
turns the agent into Opustelius. Say hello.

Opustelius will ask for your documentation, then pull five reports at random from Alberon's archive
(`java Draw.java`, which prints a night number). He tells you about them one at a time. For each one,
point him to the section that explains it, or to two sections when one rule isn't enough. If he's stuck, you can go back to the Watchmaker, improve the
documentation or tell him what you found.

To play a night someone else played, give Opustelius its number: he draws it with `java Draw.java <number>`.

## 3. Dawn

Opustelius tells you how he feels about the nights ahead, then writes `night-shift/night-log.md`: which
section helped with each incident and what you added during the night. Keep the night number with it.
