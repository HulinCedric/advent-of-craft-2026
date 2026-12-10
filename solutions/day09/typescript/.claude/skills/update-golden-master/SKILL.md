---
name: update-golden-master
description: Update the night's golden master (deliveryNight.approved.txt) after a ticket changes the ledger on purpose. Use whenever test/deliveryNight.test.ts fails, or before approving any change to the approved file. Never copy the received file over the approved one without it.
---

# Update the golden master

`test/deliveryNight.test.ts` prints a whole delivery night, one line per gift plus the totals by ledger code, and compares it
with `test/deliveryNight.approved.txt`. The night must print the same, except for the lines the ticket is about.

1. **Run it.** `npx vitest run test/deliveryNight.test.ts`. If it is green, stop: there is nothing to approve. If it is red, it writes
   `deliveryNight.received.txt` next to the approved file.
2. **Diff.** `git diff --no-index test/deliveryNight.approved.txt test/deliveryNight.received.txt`
3. **Check every changed gift line against the ticket.** For each line, say which part of the ticket explains it:
   weight, distance, water, digital. A line the ticket doesn't explain is a regression. Stop, don't approve, and fix
   the code or ask the user. These changes are always regressions:
   - a renamed or unknown ledger code (the Reindeer Stable drops it silently);
   - a missing `TRK_MAGIC` line, or one that is no longer last;
   - a change at exactly 500 km that the ticket doesn't ask for (Kiruna);
   - a gift that lost a courier it still needs (several couriers per gift are normal).
4. **Check the totals line** (the last line). It must match the gift lines: what one code lost, another gained.
5. **Approve.** Only if every changed line is explained, copy the received file over the approved one. Run
   `test/deliveryNight.test.ts` again: it must be green, and the received file must be gone. Other tests that the ticket
   breaks are not this skill's job (see open question #6).
6. **Report** in your final message, and in the commit body:
   - how many lines changed, and from which code to which (for example: 36 lines from `SLG` to `DRN`);
   - the totals before and after;
   - any new ledger code. The user has to confirm it on #reindeer-stable at least two days before the night.
