# Coding conventions

## Names

- Name things with the words of `docs/glossary.md`.
- No `Helper`, `Manager` or the other banned words listed there. A class that needs one hasn't found its name yet.
  Renaming it isn't enough: if it is still a static class full of rules, the rules belong on the objects.
- Don't add code to a class with a banned name (today: `DeliveryManagerHelper`). Move its rules first, as their own
  `refactor` steps.
- C# naming: `PascalCase` for types, members and constants (`Courier.Drone`, not `DRONE`), `_camelCase` for private
  fields. Identifiers can change; **ledger code values (`"EML"`, `"SLG"`, `"DRN"`...) never do.**

## Readable code

- One level of indentation per method. Extract a well-named method instead of nesting.
- No `else`. Use a guard clause or an expression, but never a `return` that skips the magic truck (see `AGENTS.md`).
- Methods short enough to read in one go, and named in the team's words: `IsNearForDeliveries`, `FitsADrone`.
- No comments in the code. The reasons (the Kiruna incident, the Stable's script) live in `AGENTS.md`, `docs/`
  and the test names.

## Explicit objects

- A rule lives on the domain object it is about: `Gift`, `Destination`, a courier. It doesn't go in a static utility
  class.
- A courier is an object: it knows its ledger code and whether it carries a given gift to a given destination.
- Domain limits (1 kg, 500 km, 30 kg) are named constants on the object that owns them, not bare numbers.
- Tell, don't ask: `gift.FitsADrone`, not `gift.WeightInGrams < 1000 && !gift.IsDigital` in the planner.

## Modern C# (C# 14, .NET 10)

The SDK compiles C# 14 by default. Use it in new and refactored code:

- **Records for values:** `sealed record` for objects compared by value (`Gift`, `Destination`, a weight, a
  courier), with primary constructors. They replace the hand-written `Equals`/`GetHashCode`. Check that nothing reads
  the old `ToString()` format before replacing it.
- **Immutable by default:** `init` or get-only properties, no public setters.
- **`field` keyword** when a property needs logic, instead of a hand-written backing field.
- **Expression-bodied members** for one-liners: `public bool FitsADrone => !IsDigital && WeightInGrams < 1000;`.
- **Collection expressions:** `[]`, `["EML", "SLG"]`, `[..lines, line]`.
- **Pattern matching:** `switch` expressions, `is null` and `is not null`, property patterns.
- **Extension members (`extension(...)` blocks)** only for types we don't own. Our own rules go on our own types.
- **Null safety:** the test project has nullable reference types on. Turning them on in the production project
  (`<Nullable>enable</Nullable>`) is its own `refactor` commit, with the night printing the same.
- **No new library** for any of this. Only the SDK.

## Design changes

Propose the plan once, before the first `refactor` commit: what moves where, in which order. Then do it in small
`refactor` commits, each one green, with the golden master green and the night printing the same.

## Tests

- **Builders express the domain.** Build gifts and destinations with test builders named in the team's words, for
  example `AParcel().Weighing(600)`, `ADigitalGift()`, `ADestination().At(500).AcrossTheSea()`. A builder hides the
  values that don't matter to the test, never the ones that do: a Kiruna test shows `500`, a drone test shows `999`.
- **Expected object (oracle).** Build the full expected result, for example every ledger line of the gift in order,
  and compare it once. No series of `Contains` / `DoesNotContain`. This pins the truck as the last line for free. The
  golden master is the same idea for a whole night.
- **Plain xUnit.** No assertion library: the rule "no new library" applies to tests too.
- **Tests the ticket touches follow these conventions.** Refactor them in their own `test` commit, before the
  feature, with the night printing the same. Tests the ticket doesn't touch stay as they are.
