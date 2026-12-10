# Coding conventions

## Names

- Name things with the words of `docs/glossary.md`.
- No `Helper`, `Manager` or the other banned words listed there. A class that needs one hasn't found its name yet.
  Renaming it isn't enough: if it is still a static utility class full of rules, the rules belong on the objects.
- Don't add code to a class with a banned name (today: `DeliveryManagerHelper`). Move its rules first, as their own
  `refactor` steps.
- Java naming: `camelCase` for methods and fields, `PascalCase` for types, `UPPER_SNAKE_CASE` for constants and enum constants (`Courier.DRONE`). Identifiers can change; **ledger code values (`"EML"`, `"SLG"`, `"DRN"`...) never do.**

## Readable code

- One level of indentation per method. Extract a well-named method instead of nesting.
- No `else`. Use a guard clause or an expression, but never a `return` that skips the magic truck (see `AGENTS.md`).
- Methods short enough to read in one go, and named in the team's words: `isNearForDeliveries`, `fitsADrone`.
- No comments in the code. The reasons (the Kiruna incident, the Stable's script) live in `AGENTS.md`, `docs/`
  and the test names.

## Explicit objects

- A rule lives on the domain object it is about: `Gift`, `Destination`, a courier. It doesn't go in a static utility class.
- A courier is an object: it knows its ledger code and whether it carries a given gift to a given destination.
- Domain limits (1 kg, 500 km, 30 kg) are named constants on the object that owns them, not bare numbers.
- Tell, don't ask: `gift.fitsADrone()`, not `gift.weightInGrams() < 1000 && !gift.digital()` in the planner.

## Modern Java (Java 21)

Use it in new and refactored code:

- **Records for values:** `record` for objects compared by value (`Gift`, `Destination`, a weight). They replace
  the hand-written getters, setters, `equals` and `hashCode`. Check that nothing reads the old `toString()` format
  before replacing it.
- **Enums for a closed set with behaviour:** the couriers are a fixed list, each with its ledger code and its rule.
- **Immutable by default:** no setters, `final` fields, `List.of`, `Stream.toList()`.
- **Switch expressions and pattern matching:** `switch` with `->`, `instanceof` patterns, record patterns.
- **`var`** for local variables when the type is obvious from the right-hand side.
- **No `null` from new code.** The planner's public signature still accepts a missing destination: check it in one
  place, not in every rule.
- **No new library** for any of this. Only the JDK, and JUnit 5 and AssertJ for the tests, already in `pom.xml`.

## Design changes

Propose the plan once, before the first `refactor` commit: what moves where, in which order. Then do it in small
`refactor` commits, each one green, with the golden master green and the night printing the same.

## Tests

- **Builders express the domain.** Build gifts and destinations with test builders named in the team's words, for
  example `aParcel().weighing(600)`, `aDigitalGift()`, `aDestination().at(500).acrossTheSea()`. A builder hides the values that don't matter to the test, never the ones that do: a
  Kiruna test shows `500`, a drone test shows `999`.
- **Expected object (oracle).** Build the full expected result, for example every ledger line of the gift in order,
  and compare it once. No series of `contains` / `doesNotContain`. This pins the truck as the last line for free. The golden
  master is the same idea for a whole night.
- **JUnit 5 and AssertJ**, already in `pom.xml`. No other test library: the rule "no new library" applies to tests too.
- **Tests the ticket touches follow these conventions.** Refactor them in their own `test` commit, before the
  feature, with the night printing the same. Tests the ticket doesn't touch stay as they are.
