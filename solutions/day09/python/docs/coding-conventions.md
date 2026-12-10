# Coding conventions

## Names

- Name things with the words of `docs/glossary.md`.
- No `Helper`, `Manager` or the other banned words listed there. A class that needs one hasn't found its name yet.
  Renaming it isn't enough: if it is still a class of static methods full of rules, the rules belong on the objects.
- Don't add code to a class with a banned name (today: `DeliveryManagerHelper`). Move its rules first, as their own
  `refactor` steps.
- Python naming (PEP 8): `snake_case` for functions, methods, attributes and modules, `PascalCase` for classes, `UPPER_SNAKE_CASE` for constants (`courier.DRONE`). No Java-style `get_` / `set_` accessors. Identifiers can change; **ledger code values (`"EML"`, `"SLG"`, `"DRN"`...) never do.**

## Readable code

- One level of indentation per method. Extract a well-named method instead of nesting.
- No `else`. Use a guard clause or an expression, but never a `return` that skips the magic truck (see `AGENTS.md`).
- Methods short enough to read in one go, and named in the team's words: `is_near_for_deliveries`, `fits_a_drone`.
- No comments in the code. The reasons (the Kiruna incident, the Stable's script) live in `AGENTS.md`, `docs/`
  and the test names.

## Explicit objects

- A rule lives on the domain object it is about: `Gift`, `Destination`, a courier. It doesn't go in a class of static methods.
- A courier is an object: it knows its ledger code and whether it carries a given gift to a given destination.
- Domain limits (1 kg, 500 km, 30 kg) are named constants on the object that owns them, not bare numbers.
- Tell, don't ask: `gift.fits_a_drone`, not `gift.weight_in_grams < 1000 and not gift.is_digital` in the planner.

## Modern Python (3.11+)

Use it in new and refactored code:

- **Dataclasses for values:** `@dataclass(frozen=True)` for objects compared by value (`Gift`, `Destination`, a
  courier). They replace the hand-written accessors, `__eq__`, `__hash__` and `__repr__`. Check that nothing reads
  the old `repr` format before replacing it.
- **Properties for derived rules:** `@property def fits_a_drone`, read like an attribute.
- **Immutable by default:** frozen dataclasses, tuples for fixed lists, no setters.
- **Type hints** on every new function, with `X | None` for what may be missing, and `collections.abc` types.
- **Comprehensions and generator expressions** over loops that append.
- **`match`** for a choice between shapes, rather than `if` / `elif` chains on strings.
- **No new library** for any of this. Only the standard library, and pytest for the tests, already in
  `pyproject.toml`.

## Design changes

Propose the plan once, before the first `refactor` commit: what moves where, in which order. Then do it in small
`refactor` commits, each one green, with the golden master green and the night printing the same.

## Tests

- **Builders express the domain.** Build gifts and destinations with test builders named in the team's words, for
  example `a_parcel().weighing(600)`, `a_digital_gift()`, `a_destination().at(500).across_the_sea()`. A builder hides the values that don't matter to the test, never the ones that do: a
  Kiruna test shows `500`, a drone test shows `999`.
- **Expected object (oracle).** Build the full expected result, for example every ledger line of the gift in order,
  and compare it once. No series of `assert ... in` / `assert ... not in`. This pins the truck as the last line for free. The golden
  master is the same idea for a whole night.
- **pytest** and plain `assert`, already in `pyproject.toml`. No other test library: the rule "no new library" applies to tests too.
- **Tests the ticket touches follow these conventions.** Refactor them in their own `test` commit, before the
  feature, with the night printing the same. Tests the ticket doesn't touch stay as they are.
