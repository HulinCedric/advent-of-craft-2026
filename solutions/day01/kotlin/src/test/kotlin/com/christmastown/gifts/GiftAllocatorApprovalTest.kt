package com.christmastown.gifts

import org.approvaltests.Approvals
import kotlin.test.Test

/**
 * Approval test: the allocator's behavior must match the approved baseline
 * (GiftAllocatorApprovalTest.allocationMatchesApprovedBaseline.approved.txt, next to this file).
 *
 * The baseline was captured from the LEGACY code before the refactor. If this
 * test fails, you changed behavior, even if the change "looks like a fix."
 */
class GiftAllocatorApprovalTest {

    private val allocator = GiftAllocator()

    @Test
    fun allocationMatchesApprovedBaseline() {
        val report = buildString {
            append(line("Carol", 20, false))        // base: naughty adult
            append(line("Alice", 20, true))         // nice: +2
            append(line("Carol", 12, false))        // under 13: +1
            append(line("Carol", 13, false))        // 13: no bonus (the comment says 18)
            append(line("Timmy", 20, false))        // Timmy: doubled
            append(line("Timmy", 8, true))          // doubled BEFORE the little-nice bonus
            append(line("Emma", 8, true))           // nice and under 10: +1
            append(line("Emma", 12, true))          // ...and nice at 12
            append("TOTAL|${GiftAllocator.totalGifts}\n")
        }

        Approvals.verify(report)
    }

    private fun line(name: String, age: Int, nice: Boolean): String =
        "$name,$age,$nice -> ${allocator.allocate(name, age, nice)}\n"
}
