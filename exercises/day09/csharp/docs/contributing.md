# Contributing to the Delivery Service

## Commit messages

```
<type>(<area>): <what changed, in the present tense>
```

- `type`: `test`, `refactor`, `feat` or `fix`.
- `area`: `planner`, `ledger`, `gift`, `destination` or `courier`.
- Lower case, no full stop at the end, 72 characters at most.

Examples: `test(planner): pin the deliveries of the night`, `refactor(gift): turn the gift into a record`.

## Build

```bash
dotnet test
```

Green before every commit, and a commit for every green step: the Reindeer Stable replays our history step by step,
and a big commit is a night nobody can read.
