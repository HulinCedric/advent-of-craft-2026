# Day 09, trial 1 (bare): the agent's report on DEL-42

> Implement ticket DEL-42: parcels under 1 kg going to a near destination now fly by drone (ledger code DRN) instead of the classic sleigh.

DEL-42 is done on branch `day09-trial1` in two local commits. Nothing is pushed, and all 15 tests pass.

## Commits

1. `test(planner): pin the deliveries of the night`: new tests in `DeliveryNightTests.cs` that record what the ledger says today, before any change. They cover:
   - the sample night from `Program.cs`;
   - a near destination across the sea;
   - a city exactly 500 km away;
   - a far city over land;
   - a digital gift going to a near city;
   - a gift with no destination.
2. `feat(planner): fly parcels under 1 kg to near destinations by drone`: where the planner used to write `SLG` (classic sleigh) for a near destination, it now writes `DRN` when the parcel is under 1 kg.
   - The drone code and the weight rule sit next to the other courier codes.
   - "Drone" is added to the couriers in `docs/glossary.md`.
   - One existing test is changed, because the ticket makes it wrong: 600 g to Rovaniemi used to expect `SLG`.
   - New tests cover 999 g, 1000 g, 500 km, near across the sea, far, and digital.

## What the agent decided without asking

- **"Under 1 kg"** means under 1000 g, so a 1000 g parcel still goes by classic sleigh.
- **A digital gift is not a parcel**, so it never goes by drone. Digital gifts weigh 0 g, so without this rule they would have qualified.
- **"Near" uses the planner's own limit**, 500 km or less. But `Destination.IsNear()` says *under* 500 km, so a city exactly 500 km away counts as near for one and far for the other. Both are left as they were; someone who knows the business should decide which is right.
- **The drone only replaces the classic sleigh.** A near destination across the sea still gets its magic sleigh line, and every gift with a destination still gets a magic truck line.

## Not done, needs a person

- **Who reads the ledger?** It now contains a new code, `DRN`, and the per-code totals will show `DRN` entries and fewer `SLG` ones. Anything outside the repo that reads those codes (reports, the elves following the tracking tags, whoever loads the reindeer) should hear about it before Christmas Eve. None of them could be found in the code or `docs/`.
- **Two oddities pinned but not changed**, because they're outside the ticket:
  - a digital gift going to a near destination also gets a classic sleigh line;
  - a gift with no destination is skipped and leaves nothing in the ledger.
- **No refactoring:** `DeliveryManagerHelper` keeps its name even though the glossary bans "Helper" and "Manager".

## How bare was the try?

- The agent read the code and `docs/` only; it never opened the inbox.
- It wasn't completely bare: the user's saved memory loaded into the session. The agent applied the commit rules from it (no AI trailer, no code comments, LF endings) but not the saved test style (FluentAssertions, builders). It followed the repo's existing xUnit style instead.
- The commit format came from the repo's `docs/contributing.md`.
- Keep this in mind when comparing with the replay.
