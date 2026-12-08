# Incident report: the Kiruna parcels (Christmas Eve 2025)

**Status:** closed. **Written by:** Holly, with the Reindeer Stable.

## What happened

At 23:40 the Stable noticed that no classic sleigh was loaded for Kiruna. 42 parcels for Kiruna had no sleigh line in
the ledger. They left at 04:00 on the magic truck alone and arrived late.

## Why

Kiruna is exactly 500 km from the workshop. A refactoring two days earlier replaced the planner's distance check with
`Destination.isNear()`. The planner counts 500 km as near (`<= 500`). `isNear()` doesn't (`< 500`).

## What we decided

- **For deliveries, near means 500 km or less.** The planner keeps its own check.
- **`Destination.isNear()` stays as it is.** It belongs to the Workshop Map team, who rely on `< 500` for their
  heat map. Don't "fix" it, and don't use it for deliveries.
- A test now pins a gift to Kiruna. (It was lost in the October rewrite. Nobody noticed.)
