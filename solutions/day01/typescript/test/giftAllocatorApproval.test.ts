import { verify } from "approvals/lib/Providers/Jest/JestApprovals";
import { GiftAllocator } from "../src/giftAllocator.ts";

/**
 * Approval test: the allocator's behavior must match the approved baseline
 * (giftAllocatorApproval.test.allocation_matches_approved_baseline.approved.txt, next to this file).
 *
 * The baseline was captured from the LEGACY code before the refactor. If this
 * test fails, you changed behavior, even if the change "looks like a fix."
 */
const allocator = new GiftAllocator();

const line = (name: string, age: number, nice: boolean): string =>
  `${name},${age},${nice} -> ${allocator.allocate(name, age, nice)}\n`;

test("allocation matches approved baseline", () => {
  let report = "";

  report += line("Carol", 20, false); // base: naughty adult
  report += line("Alice", 20, true); // nice: +2
  report += line("Carol", 12, false); // under 13: +1
  report += line("Carol", 13, false); // 13: no bonus (the comment says 18)
  report += line("Timmy", 20, false); // Timmy: doubled
  report += line("Timmy", 8, true); // doubled BEFORE the little-nice bonus
  report += line("Emma", 8, true); // nice and under 10: +1
  report += line("Emma", 12, true); // ...and nice at 12
  report += `TOTAL|${GiftAllocator.totalGifts}\n`;

  verify(report);
});
