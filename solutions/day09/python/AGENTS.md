# AGENTS.md

## Team rules

Read [coding conventions](docs/coding-conventions.md) before changing code and
[contributing](docs/contributing.md) before committing. Use the team's [glossary](docs/glossary.md) and update
it in the same commit when you add a courier or domain term.

- **Read the change brief first.** For each requested change ID, read `docs/changes/<id>.md` before editing. If
  there is none, ask for it instead of working from the title alone.
- **Ask instead of choosing.** Consult [open questions](docs/open-questions.md) for prior decisions. If the
  change depends on an unsettled question, ask and record the answer with its source.
- **The night must print the same, except for the change.** `tests/test_delivery_night.py` is the golden master of a whole
  night. Run it before editing the planner and confirm it is green against the approved snapshot. After the change,
  every line that differs must be explained by the change; any other difference is a regression. To update
  `test_delivery_night.approved.txt`, always follow the `update-golden-master` skill
  (`.claude/skills/update-golden-master/SKILL.md`).
- **Near means `<= 500` km for deliveries:** `Destination.is_near_for_deliveries`. `Destination.is_near()` (`< 500`)
  belongs to the Workshop Map team: don't change it, don't reuse it, and don't use it for deliveries. On Christmas Eve
  2025, a refactoring that used it left 42 parcels to Kiruna (exactly 500 km) without a sleigh (`tests/test_kiruna.py`).
- **Ledger codes and the line format are frozen.** The Reindeer Stable's night script silently drops any code it
  doesn't know. Never rename a code. A new code must be confirmed on #reindeer-stable at least two days before the
  night: tell the user, in your final message, that they have to post it there.
- **Keep courier checks independent.** A gift can need several couriers (PR #118). The magic truck carries the
  tracking tag, so it must be last for every gift that leaves, including e-mails. An `else if` chain or an
  early `return` can drop a required courier.
- **Make the change easy, then make the easy change.** Follow the design-change workflow in
  `docs/coding-conventions.md` before adding the feature.
- **Commit every green step.** The Stable replays the history step by step, so make one small commit per step: test,
  refactoring, then feature.
