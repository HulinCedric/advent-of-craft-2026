# Day 18: Tidy the Chimney Registry

There are 1,175 duplicates in the registry. Writing a query that removes 1,175 rows is fairly easy.
How do you know they're the right ones?

## Before you write any SQL

Open `data/registry.db` in a SQL editor. Here are four rows from `chimney`. Which would you remove?

| id | address | flue | status | surveyed_in |
|---:|---|---|---|---:|
| 115 | 1 Rue du Four, Porto | A | ACTIVE | 2009 |
| 116 | 1 Rue du Four, Porto | B | ACTIVE | 1993 |
| 23 | 1 Rue des Lilas, Quebec | A | BRICKED | 2013 |
| 202394 | 1 Rue des Lilas, Quebec | A | BRICKED | 2009 |

If you're working with an agent, ask it to help you make sense of the numbers. Then try explaining to Alberon,
in your own words, **why you'd remove row 202394 but keep row 116**.

## Step 1: What counts as a duplicate?

Suppose you keep one row per address. Put this in `tidy-rules.sql` and run `node registry.ts tidy --dry-run`
if you're using TypeScript.

```sql
-- rule: duplicates (same address)
SELECT id FROM (
  SELECT id, ROW_NUMBER() OVER (PARTITION BY address ORDER BY id) AS n
  FROM chimney WHERE deleted_at IS NULL
) WHERE n > 1;
```

```text
  duplicates (same address)                           -3,568
      #116  1 Rue du Four, Porto  flue B  ACTIVE   (stays at this address: flue A)
```

There's our house in Porto. The query keeps A and removes B. Same roof, two different flues.
Across the registry, that's 2,393 real chimneys we'd lose.

In Quebec, both rows describe flue A. We can drop one. We still need the other to tell Santa it's bricked up.

So we group by **address and flue**. That tells us which rows describe the same chimney. Which survey do we keep?

In Quebec, the lower id happens to give us the more recent survey. Now look at 1 North Road in Krakow:

| id | flue | surveyed_in |
|---:|---|---:|
| 285 | A | 1998 |
| 202395 | A | 2009 |

Keep the lower id here and we lose the 2009 survey. **An id identifies a row. It doesn't date the survey.**
Two inserts can run at the same time, and an old survey can get a new id when someone imports it again.
So we keep the most recent survey. If the years match, `id` just makes the choice repeatable.

```sql
-- rule: duplicates (same address + same flue)
SELECT id FROM (
  SELECT id, ROW_NUMBER() OVER (PARTITION BY address, flue ORDER BY surveyed_in DESC, id) AS n
  FROM chimney WHERE deleted_at IS NULL
) WHERE n > 1;
```

Run the dry run again. This time, look at what stays.

```text
  duplicates (same address + same flue)               -1,175
      #285  1 North Road, Krakow  flue A  ACTIVE   (stays at this address: flue A)
```

Alberon's tests pass with either ordering. Can you explain why you'd keep the 2009 survey in Krakow and drop it in Quebec?

## Step 2: What if we got it wrong?

Before you run `tidy`, look at what it does with those 1,175 ids:

```ts
const del = db.prepare("DELETE FROM chimney WHERE id = ?");
```

Remember `WHERE deleted_at IS NULL`? The route planner already ignores rows marked as deleted.
We can leave the data in place and mark all 1,175 rows with the same run id.

```ts
  const run = `tidy-${new Date().toISOString()}`;
  const mark = db.prepare("UPDATE chimney SET deleted_at = ? WHERE id = ? AND deleted_at IS NULL");
```

Generate the timestamp **once**, before the loop. If the clock ticks over halfway through, you still have one run to undo.

## Step 3: Will the sleigh get through tonight?

```sh
node registry.ts tidy
node registry.ts verify --restore-check
npm test
```

All ten routes should pass, with no duplicates left. The restore check tells you that the original rows are still there.

Curious what the judge catches? Put the address-only rule back and run `npm test`. The routes test fails.
The restore test still passes. You can undo the damage, but Santa's still missing a chimney in Porto.
Put `flue` back before you go on.

## Going further

Alberon calls. He wants last night's registry back. What do you type?

Clear the marker for just that run. The `undo` command below defaults to the latest one.

```ts
  const result = db.prepare("UPDATE chimney SET deleted_at = NULL WHERE deleted_at = ?").run(target);
```

```sh
node registry.ts undo
node registry.ts verify
```

For once, this is exactly what you want to see:

```text
duplicates left (same address + same flue): 1,175
```

Run `node registry.ts tidy` again to leave the registry ready for tonight.

## The final code

The rule from step 1 and these changes to `src/tidy.ts` and `registry.ts` are all you need.

```ts
export function applyTidy(db: DatabaseSync, ids: number[]): string {
  const run = `tidy-${new Date().toISOString()}`;
  const mark = db.prepare("UPDATE chimney SET deleted_at = ? WHERE id = ? AND deleted_at IS NULL");
  db.exec("BEGIN");
  for (const id of ids) mark.run(run, id);
  db.exec("COMMIT");
  console.log(`tidied ${count(ids.length)} chimneys (run ${run})`);
  console.log(`undo with: node registry.ts undo ${run}`);
  return run;
}

export function undoTidy(db: DatabaseSync, run?: string): void {
  const target =
    run ?? (db.prepare("SELECT MAX(deleted_at) AS run FROM chimney").get() as { run: string | null }).run;
  if (!target) {
    console.log("Nothing to undo.");
    return;
  }
  const result = db.prepare("UPDATE chimney SET deleted_at = NULL WHERE deleted_at = ?").run(target);
  console.log(`undid ${target}: ${count(Number(result.changes))} chimneys are back`);
}
```

In `registry.ts`, add `undoTidy` to the import and handle `undo` in the switch:

```ts
import { tidy, undoTidy } from "./src/tidy.ts";
```

```ts
    case "undo": {
      const db = openRegistry();
      undoTidy(db, rest[0]);
      db.close();
      return 0;
    }
```

[Java](../../solutions/day18/java/) · [C#](../../solutions/day18/csharp/) · [Kotlin](../../solutions/day18/kotlin/) · [TypeScript](../../solutions/day18/typescript/) ·
[Python](../../solutions/day18/python/) · [Rust](../../solutions/day18/rust/) · [Scala](../../solutions/day18/scala/)

## Share your experience

- Which row made you hesitate?
- When did you feel ready to run `tidy`?
- If you used an agent, what did you need to check for yourself?

## What to remember

- A plausible query can be wrong, even when the numbers look right.
- Before deleting anything, look at what goes and what stays. Can you explain why?
- Work out how to reverse the change before you apply it.
- Replay the routes, then try the undo. Those are two different checks.
