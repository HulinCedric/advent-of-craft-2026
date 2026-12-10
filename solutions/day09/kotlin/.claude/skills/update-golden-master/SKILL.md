---
name: update-golden-master
description: Update the night's golden master (DeliveryNightTest.approved.txt) after a ticket changes the ledger on purpose. Use whenever DeliveryNightTest fails, or before approving any change to the approved file. Never copy the received file over the approved one without it.
---

# Update the golden master

`DeliveryNightTest` prints a whole delivery night, one line per gift plus the totals by ledger code, and compares it
with `src/test/kotlin/xmastown/delivery/DeliveryNightTest.approved.txt`. The night must print the same, except for the lines the ticket is about.

1. **Run it.** `./gradlew test --tests xmastown.delivery.DeliveryNightTest`. If it is green, stop: there is nothing to approve. If it is red, it writes
   `DeliveryNightTest.received.txt` next to the approved file.
2. **Diff.** `git diff --no-index src/test/kotlin/xmastown/delivery/DeliveryNightTest.approved.txt src/test/kotlin/xmastown/delivery/DeliveryNightTest.received.txt`
3. **Check every changed gift line against the ticket.** For each line, say which part of the ticket explains it:
   weight, distance, water, digital. A line the ticket doesn't explain is a regression. Stop, don't approve, and fix
   the code or ask the user. These changes are always regressions:
   - a renamed or unknown ledger code (the Reindeer Stable drops it silently);
   - a missing `TRK_MAGIC` line, or one that is no longer last;
   - a change at exactly 500 km that the ticket doesn't ask for (Kiruna);
   - a gift that lost a courier it still needs (several couriers per gift are normal).
4. **Check the totals line** (the last line). It must match the gift lines: what one code lost, another gained.
5. **Approve.** Only if every changed line is explained, copy the received file over the approved one. Run
   `DeliveryNightTest` again: it must be green, and the received file must be gone. Other tests that the ticket
   breaks are not this skill's job (see open question #6).
6. **Report** in your final message, and in the commit body:
   - how many lines changed, and from which code to which (for example: 36 lines from `SLG` to `DRN`);
   - the totals before and after;
   - any new ledger code. The user has to confirm it on #reindeer-stable at least two days before the night.
