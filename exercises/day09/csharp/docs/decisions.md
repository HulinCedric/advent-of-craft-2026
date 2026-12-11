# Delivery Service decisions

What the team decided, and why.

## The ledger codes are frozen, and a new one needs the Reindeer Stable

Never rename a code. A new code is only delivered once the team has confirmed it on #reindeer-stable, two days before
the delivery night at the latest.

**Why:** the Reindeer Stable's night script keeps only the codes it knows and drops every other line, without an
error. Comet adds a new code to the script by hand.

## For deliveries, near is the planner's own check

The planner keeps `<= 500`. `Destination.IsNear()` (`< 500`) belongs to the Workshop Map team, for their heat map:
don't change it, and don't use it for deliveries.

**Why:** on Christmas Eve 2025, a refactoring swapped them. Kiruna is exactly 500 km away, and its 42 parcels had no
sleigh line.
