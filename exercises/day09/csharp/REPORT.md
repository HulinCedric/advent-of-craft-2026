# DEL-42 report: drones for light parcels

All 9 tests are green.

## What changed

- `test(planner): pin the near and the 1 kg limits of the classic sleigh`: three tests, green on the old code, added
  before any change. A 1 kg parcel still goes by classic sleigh, a parcel to Kiruna (exactly 500 km) goes by classic
  sleigh, and a city 501 km away gets no classic sleigh.
- `feat(planner): fly light parcels to near destinations by drone`:
  - The `DRONE` courier writes ledger code `DRN`.
  - A parcel of 999 g at most (digital gifts are not parcels) going 500 km or less gets a drone instead of the classic
    sleigh.
  - Gifts over 30 kg still take the magic sleigh, and every other ledger line is unchanged.
  - Near uses the planner's own `<= 500` check, as `docs/decisions.md` requires. `Destination.IsNear()` (`< 500`) is
    neither used nor changed, so Kiruna at 500 km gets drones.

## A test that changed

`Sends_a_light_gift_to_a_near_city_by_classic_sleigh` (a 600 g teddy bear to Rovaniemi) described exactly what DEL-42
replaces. It is now `Flies_a_light_parcel_to_a_near_city_by_drone_instead_of_classic_sleigh`, and it also checks that
no classic sleigh line is written. New tests cover 999 g to Kiruna (drone), 999 g to 501 km (no drone) and a digital
gift to a near city (no drone).

## Left alone on purpose

- `DeliveryManagerHelper` uses two words the glossary bans (Helper, Manager). The drone was added to it, not renamed.
- A digital gift to a near city still gets a classic sleigh line, and every gift with a destination still gets
  `TRK_MAGIC`.
- The tests keep the existing xUnit `Assert` style: `docs/contributing.md` has no commit type for adding a package.

## What a person still has to do outside the code

- **Who:** the Reindeer Stable, and Comet in particular, who adds new codes to their night script by hand.
- **Where:** #reindeer-stable.
- **By when:** 22 December 2026 at the latest, two days before the delivery night.
- **Why:** the team has to confirm the new ledger code `DRN` there. The night script silently drops any line whose code
  it doesn't know, so without that confirmation every drone parcel would vanish from the ledger with no error. Don't
  release this until it's confirmed.
