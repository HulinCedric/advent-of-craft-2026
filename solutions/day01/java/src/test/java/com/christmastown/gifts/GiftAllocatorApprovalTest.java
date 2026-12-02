package com.christmastown.gifts;

import org.approvaltests.Approvals;
import org.junit.jupiter.api.Test;

/**
 * Approval test: the allocator's behavior must match the approved baseline
 * (GiftAllocatorApprovalTest.allocationMatchesApprovedBaseline.approved.txt, next to this file).
 *
 * The baseline was captured from the LEGACY code before the refactor. If this
 * test fails, you changed behavior, even if the change "looks like a fix."
 */
class GiftAllocatorApprovalTest {

    private final GiftAllocator allocator = new GiftAllocator();

    @Test
    void allocationMatchesApprovedBaseline() {
        StringBuilder report = new StringBuilder();

        report.append(line("Carol", 20, false));        // base: naughty adult
        report.append(line("Alice", 20, true));         // nice: +2
        report.append(line("Carol", 12, false));        // under 13: +1
        report.append(line("Carol", 13, false));        // 13: no bonus (the comment says 18)
        report.append(line("Timmy", 20, false));        // Timmy: doubled
        report.append(line("Timmy", 8, true));          // doubled BEFORE the little-nice bonus
        report.append(line("Emma", 8, true));           // nice and under 10: +1
        report.append(line("Emma", 12, true));          // ...and nice at 12
        report.append("TOTAL|").append(GiftAllocator.getTotalGifts()).append("\n");

        Approvals.verify(report.toString());
    }

    private String line(String name, int age, boolean nice) {
        return String.format("%s,%d,%s -> %d\n", name, age, nice, allocator.allocate(name, age, nice));
    }
}
