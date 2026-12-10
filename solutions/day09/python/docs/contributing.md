# Contributing to the Delivery Service

## Commit messages

```
<type>(<area>): <what changed, in the present tense>
```

- `type`: `test`, `refactor`, `feat` or `fix`.
- `area`: `planner`, `ledger`, `gift`, `destination` or `courier`.
- Lower case, no full stop at the end, 72 characters at most.

Examples: `test(planner): pin the deliveries of the night`, `refactor(gift): turn the gift into a frozen dataclass`.

## Build

```bash
pytest
```

Green before every commit.
