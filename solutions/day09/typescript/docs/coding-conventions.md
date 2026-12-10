# Coding conventions

## Names

- Name things with the words of `docs/glossary.md`.
- No `Helper`, `Manager` or the other banned words listed there. A class that needs one hasn't found its name yet.
  Renaming it isn't enough: if it is still a class of static functions full of rules, the rules belong on the objects.
- Don't add code to a class with a banned name (today: `DeliveryManagerHelper`). Move its rules first, as their own
  `refactor` steps.
- TypeScript naming: `camelCase` for functions, properties and object keys (`Courier.drone`), `PascalCase` for classes and types, `UPPER_SNAKE_CASE` for `static readonly` constants. Files in `camelCase.ts`. Identifiers can change; **ledger code values (`"EML"`, `"SLG"`, `"DRN"`...) never do.**

## Readable code

- One level of indentation per method. Extract a well-named method instead of nesting.
- No `else`. Use a guard clause or an expression, but never a `return` that skips the magic truck (see `AGENTS.md`).
- Methods short enough to read in one go, and named in the team's words: `isNearForDeliveries`, `fitsADrone`.
- No comments in the code. The reasons (the Kiruna incident, the Stable's script) live in `AGENTS.md`, `docs/`
  and the test names.

## Explicit objects

- A rule lives on the domain object it is about: `Gift`, `Destination`, a courier. It doesn't go in a class of static functions.
- A courier is an object: it knows its ledger code and whether it carries a given gift to a given destination.
- Domain limits (1 kg, 500 km, 30 kg) are named constants on the object that owns them, not bare numbers.
- Tell, don't ask: `gift.fitsADrone`, not `gift.weightInGrams < 1000 && !gift.isDigital` in the planner.

## Modern TypeScript

`strict` is on, and Node runs the `.ts` files directly, so only erasable syntax compiles: no `enum`, no
`namespace`, no parameter properties (`erasableSyntaxOnly` in `tsconfig.json`). Use it in new and refactored code:

- **Values that don't change:** `readonly` fields set once in the constructor, getters for derived rules
  (`get fitsADrone()`), no setters. Check that nothing reads the old `toString()` format before removing it.
- **A closed set with behaviour:** an object of couriers checked with `as const satisfies Record<string, Courier>`,
  each with its ledger code and its rule, instead of an `enum` or a `switch` on strings.
- **Immutable by default:** `const`, `readonly` arrays, `map` / `filter` over loops that push.
- **Null safety:** `?.`, `=== true` on an optional `boolean`, no `!` non-null assertion, no `any`. The planner's
  public signature still accepts a missing destination: handle it with the type system, not with nested `if`s.
- **`import type`** for imports used as types only, and `.ts` extensions in imports.
- **No new library** for any of this. Only Node, TypeScript and Vitest, already in `package.json`.

## Design changes

Propose the plan once, before the first `refactor` commit: what moves where, in which order. Then do it in small
`refactor` commits, each one green, with the golden master green and the night printing the same.

## Tests

- **Builders express the domain.** Build gifts and destinations with test builders named in the team's words, for
  example `aParcel().weighing(600)`, `aDigitalGift()`, `aDestination().at(500).acrossTheSea()`. A builder hides the values that don't matter to the test, never the ones that do: a
  Kiruna test shows `500`, a drone test shows `999`.
- **Expected object (oracle).** Build the full expected result, for example every ledger line of the gift in order,
  and compare it once. No series of `toContain` / `not.toContain`. This pins the truck as the last line for free. The golden
  master is the same idea for a whole night.
- **Vitest** and its `expect`, already in `package.json`. No other test library: the rule "no new library" applies to tests too.
- **Tests the ticket touches follow these conventions.** Refactor them in their own `test` commit, before the
  feature, with the night printing the same. Tests the ticket doesn't touch stay as they are.
