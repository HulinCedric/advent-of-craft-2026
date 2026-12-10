# Coding conventions

## Names

- Name things with the words of `docs/glossary.md`.
- No `Helper`, `Manager` or the other banned words listed there. A class that needs one hasn't found its name yet.
  Renaming it isn't enough: if it is still a unit struct of associated functions full of rules, the rules belong on the objects.
- Don't add code to a class with a banned name (today: `DeliveryManagerHelper`). Move its rules first, as their own
  `refactor` steps.
- Rust naming: `snake_case` for functions, methods, fields and modules, `UpperCamelCase` for types and enum variants (`Courier::Drone`), `SCREAMING_SNAKE_CASE` for constants. Getters without `get_`. Identifiers can change; **ledger code values (`"EML"`, `"SLG"`, `"DRN"`...) never do.**

## Readable code

- One level of indentation per method. Extract a well-named method instead of nesting.
- No `else`. Use a guard clause or an expression, but never a `return` that skips the magic truck (see `AGENTS.md`).
- Methods short enough to read in one go, and named in the team's words: `is_near_for_deliveries`, `fits_a_drone`.
- No comments in the code. The reasons (the Kiruna incident, the Stable's script) live in `AGENTS.md`, `docs/`
  and the test names.

## Explicit objects

- A rule lives on the domain object it is about: `Gift`, `Destination`, a courier. It doesn't go in a unit struct of associated functions.
- A courier is an object: it knows its ledger code and whether it carries a given gift to a given destination.
- Domain limits (1 kg, 500 km, 30 kg) are named constants on the object that owns them, not bare numbers.
- Tell, don't ask: `gift.fits_a_drone()`, not `gift.weight_in_grams() < 1000 && !gift.is_digital()` in the planner.

## Idiomatic Rust (edition 2024)

`cargo clippy` is the reference: new and refactored code has no clippy warning. Use in new and refactored code:

- **Derive what a value is:** `#[derive(Debug, Clone, PartialEq, Eq)]` instead of hand-written `PartialEq`. Fields
  stay private behind getters named after the field (`gift.id()`), with no setters.
- **Enums for a closed set with behaviour:** the couriers are an `enum` with a `match` for the ledger code and one
  for the rule. The compiler checks that every courier is handled.
- **`Option` all the way:** `let ... else`, `is_some_and`, `?`, `map`. No `is_some()` followed by `unwrap()`.
- **Iterators** (`filter`, `map`, `collect`) over loops that push, and the `entry` API for counts.
- **Borrow, don't clone:** take `&str` and `&T`, return `&str` from getters.
- **No new crate** for any of this. Only the standard library: `[dependencies]` stays empty.

## Design changes

Propose the plan once, before the first `refactor` commit: what moves where, in which order. Then do it in small
`refactor` commits, each one green, with the golden master green and the night printing the same.

## Tests

- **Builders express the domain.** Build gifts and destinations with test builders named in the team's words, for
  example `a_parcel().weighing(600)`, `a_digital_gift()`, `a_destination().at(500).across_the_sea()`. A builder hides the values that don't matter to the test, never the ones that do: a
  Kiruna test shows `500`, a drone test shows `999`.
- **Expected object (oracle).** Build the full expected result, for example every ledger line of the gift in order,
  and compare it once. No series of `assert!(lines.contains(...))`. This pins the truck as the last line for free. The golden
  master is the same idea for a whole night.
- **The built-in test harness** and `assert_eq!`. No test crate: the rule "no new crate" applies to tests too. Shared builders live in `tests/common/mod.rs`.
- **Tests the ticket touches follow these conventions.** Refactor them in their own `test` commit, before the
  feature, with the night printing the same. Tests the ticket doesn't touch stay as they are.
