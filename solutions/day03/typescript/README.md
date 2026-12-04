# The Frost Golem (TypeScript)

**New to the game? [Read the sample game first](#sample-game).** Follow one prediction, one lost life and one perfect call.

**Requires:** Node 24 or later (it runs `golem.ts` as it is, no build step), npm, git (the exercise folder must be
inside a git repository, as in your clone).

Before the session, install everything. The tests are green; the gate is red until the Golem is back to its normal
size:

```bash
npm ci
npm test
npm run gate
```

## The rules of the game

Play without AI. Use your IDE's refactorings, but hide complexity metrics: the prediction is yours.
Keep the public signature and the tests unchanged. Run Alberon's simulator from this folder:

```bash
node golem.ts look
node golem.ts play <your call> [what you did]
node golem.ts restart
```

| Word | Meaning |
|---|---|
| **Size** | the total cognitive complexity of the code, all functions together |
| **Frost shard** | a function at 6 or more. The Golem feeds on it |
| **Move** | one refactoring, made in your IDE |
| **Call** | your prediction of the size after the move |
| **Perfect call** ❄ | your call was exact, and the size changed |
| **Life** | you have three. A red move cracks the simulated Great Frost and costs one. With none left: game over |

1. Between moves, `look` shows the Golem's size, the functions scoring above zero, the shards and your remaining lives.
2. Make **one** change, then submit it with `play <your call>`. The number is your prediction for the new total size.
3. The simulator type-checks the code and runs the tests. **Green:** it commits your move and compares the new size with your call.
   **Red** (including a type error): it undoes the move and you lose a life.
4. Add what you did after your call (`play 31 extract the swap`) for a readable `git log` at the end. It is optional.
5. The game ends when no frost shard is left. `restart` starts a new game: the starting code, three lives.

## Sample game

These three moves use different code so you can see how to play without spoiling the frost map.

```text
> node golem.ts look
Alberon's simulation. You look at the golem...
  ❄  FROST GOLEM   size █████████████████████████   40   lives ♥♥♥
     ✶ sort()    34   frost shard
     ✶ print()    6   frost shard

> node golem.ts play 28 extract the swap
Move 1, your call: 28...
  ❄  FROST GOLEM   size ███████████████████░░░░░░   30   -10   lives ♥♥♥
     ✶ sort()    22   frost shard
     ✶ print()    6   frost shard
       swap()     2
     Your call: 28. The size is 30.

> node golem.ts play 27 guard clause in print
Move 2, your call: 27...
CRACK! The tests are red: the simulated Great Frost cracked. Your move is undone. You lose a life.
     (the failing test and its error)
  ❄  FROST GOLEM   size ███████████████████░░░░░░   30   lives ♥♥♡

> node golem.ts play 27 guard clause in print, this time with the empty list
Move 3, your call: 27...
  ❄  FROST GOLEM   size █████████████████░░░░░░░░   27    -3   lives ♥♥♡
     ✶ sort()    22   frost shard
       print()    3
       swap()     2
     ❄ PERFECT CALL!
```

## Where things are

- The frost map: `render` in `src/frostMap.ts`. The survey is one string per row.
- The tests that protect the Great Frost: `test/frostMap.test.ts` (vitest).
- The size is read by `eslint-plugin-sonarjs` (rule `cognitive-complexity`), pinned at 1.0.4: later versions stop
  counting `||` and `??`, and the Golem counts them like every other stack. `npm run gate` is the gate (a function at 6
  or more fails it); `golem.ts` reads every function (`GOLEM_RULES=size`, see `eslint.config.js`).
- `play` commits or undoes `src/` and `test/` only. Your game (lives, moves, the moves that cracked) is kept in
  `.golem`, which git ignores.
- The output uses ❄ ♥ █; set `GOLEM_ASCII=1` if your terminal shows them as boxes.
