# The Frost Golem (Java)

**New to the game? [Read the sample game first](#sample-game).** Follow one prediction, one lost life and one perfect call.

**Requires:** JDK 21+, Maven 3.9+, git (the exercise folder must be inside a git repository, as in your clone).

Before the session, download everything (PMD included). The tests are green; the gate is red until the Golem is back
to its normal size:

```bash
mvn verify
```

## The rules of the game

Play without AI. Use your IDE's refactorings, but hide complexity metrics: the prediction is yours.
Keep the public signature and the tests unchanged. Run Alberon's simulator from this folder:

```bash
java Golem.java look
java Golem.java play <your call> [what you did]
java Golem.java restart
```

| Word | Meaning |
|---|---|
| **Size** | the total cognitive complexity of the code, all methods together |
| **Frost shard** | a method at 6 or more. The Golem feeds on it |
| **Move** | one refactoring, made in your IDE |
| **Call** | your prediction of the size after the move |
| **Perfect call** ❄ | your call was exact, and the size changed |
| **Life** | you have three. A red move cracks the simulated Great Frost and costs one. With none left: game over |

1. Between moves, `look` shows the Golem's size, the methods scoring above zero, the shards and your remaining lives.
2. Make **one** change, then submit it with `play <your call>`. The number is your prediction for the new total size.
3. The simulator runs the tests. **Green:** it commits your move and compares the new size with your call.
   **Red** (including a build failure): it undoes the move and you lose a life.
4. Add what you did after your call (`play 31 extract the swap`) for a readable `git log` at the end. It is optional.
5. The game ends when no frost shard is left. `restart` starts a new game: the starting code, three lives.

## Sample game

These three moves use different code so you can see how to play without spoiling the frost map.

```text
> java Golem.java look
Alberon's simulation. You look at the golem...
  ❄  FROST GOLEM   size █████████████████████████   40   lives ♥♥♥
     ✶ sort()    34   frost shard
     ✶ print()    6   frost shard

> java Golem.java play 28 extract the swap
Move 1, your call: 28...
  ❄  FROST GOLEM   size ███████████████████░░░░░░   30   -10   lives ♥♥♥
     ✶ sort()    22   frost shard
     ✶ print()    6   frost shard
       swap()     2
     Your call: 28. The size is 30.

> java Golem.java play 27 guard clause in print
Move 2, your call: 27...
CRACK! The tests are red: the simulated Great Frost cracked. Your move is undone. You lose a life.
     (the failing test and its error)
  ❄  FROST GOLEM   size ███████████████████░░░░░░   30   lives ♥♥♡

> java Golem.java play 27 guard clause in print, this time with the empty list
Move 3, your call: 27...
  ❄  FROST GOLEM   size █████████████████░░░░░░░░   27    -3   lives ♥♥♡
     ✶ sort()    22   frost shard
       print()    3
       swap()     2
     ❄ PERFECT CALL!
```

## Where things are

- The frost map: `FrostMap.render` in `src/main/java/xmastown/greatfrost/FrostMap.java`.
- The tests that protect the Great Frost: `src/test/java/xmastown/greatfrost/FrostMapTest.java` (JUnit 5, AssertJ).
- The size is read by PMD (`CognitiveComplexity`): `config/golem-gate.xml` is the gate of `mvn verify`,
  `config/golem-size.xml` reads every method.
- `play` commits or undoes `src/` only. Your game (lives, moves, the moves that cracked) is kept in `.golem`, which git
  ignores.
- Pretty output (❄ ♥ █) needs a UTF-8 terminal (on Windows: `chcp 65001`); otherwise it falls back to ASCII.
- On a JDK 25 or later, PMD prints `Parsing failed ... ClassStub` errors: that is noise, the size is right.
