package com.christmastown.creditbureau

import kotlin.test.Test
import kotlin.test.assertEquals

class CreditBureauTest {
    private val bureau = CreditBureau()
    private val goodRecord = CraftAllocationRequest("Jingle", "Deluxe Train Set", 400.toBigDecimal(), 12, 8, 1)

    @Test
    fun shouldApproveWhenElfHasGoodRecord() {
        val decision = bureau.evaluate(goodRecord)

        assertEquals(AllocationResult.APPROVED, decision.result)
    }

    @Test
    fun shouldReturnFullBudgetWhenApproved() {
        val decision = bureau.evaluate(goodRecord)

        assertEquals(400.toBigDecimal(), decision.approvedBudget)
    }

    @Test
    fun shouldPartiallyApproveWhenMediumRiskAndBudgetTooHigh() {
        val request = CraftAllocationRequest("Tinker", "Robotic Reindeer", 350.toBigDecimal(), 3, 6, 2)

        val decision = bureau.evaluate(request)

        assertEquals(AllocationResult.PARTIAL, decision.result)
        assertEquals(200.toBigDecimal(), decision.approvedBudget)
    }

    @Test
    fun shouldRejectWhenElfHasPoorRecord() {
        val request = CraftAllocationRequest("Grumble", "Experimental Snow Globe", 300.toBigDecimal(), 1, 2, 2)

        val decision = bureau.evaluate(request)

        assertEquals(AllocationResult.REJECTED, decision.result)
        assertEquals(0.toBigDecimal(), decision.approvedBudget)
    }

    @Test
    fun shouldRejectWhenElfDeliveredNothing() {
        val request = CraftAllocationRequest("Grumble", "Experimental Snow Globe", 100.toBigDecimal(), 2, 0, 0)

        val decision = bureau.evaluate(request)

        assertEquals(AllocationResult.REJECTED, decision.result)
    }

    @Test
    fun shouldRejectRehiredElfOnProbationWhateverTheirOldRecord() {
        val request = CraftAllocationRequest("Sprocket", "Clockwork Nutcracker", 400.toBigDecimal(), 0, 8, 1)

        val decision = bureau.evaluate(request)

        assertEquals(AllocationResult.REJECTED, decision.result)
        assertEquals(0.toBigDecimal(), decision.approvedBudget)
    }

    @Test
    fun shouldTellRehiredElfTheyAreOnProbation() {
        val request = CraftAllocationRequest("Sprocket", "Clockwork Nutcracker", 400.toBigDecimal(), 0, 8, 1)

        val decision = bureau.evaluate(request)

        assertEquals(
            AllocationDecision(AllocationResult.REJECTED, 0.toBigDecimal(), "On probation: less than one year of service"),
            decision,
        )
    }

    @Test
    fun shouldTellMediumRiskElfTheirBudgetWasCapped() {
        val request = CraftAllocationRequest("Tinker", "Robotic Reindeer", 350.toBigDecimal(), 3, 6, 2)

        val decision = bureau.evaluate(request)

        assertEquals(
            AllocationDecision(AllocationResult.PARTIAL, 200.toBigDecimal(), "Accepted but at medium risk, budget capped at 200"),
            decision,
        )
    }

    @Test
    fun shouldTellMediumRiskElfTheirCapEvenWhenRequestFitsUnderIt() {
        val request = CraftAllocationRequest("Tinker", "Robotic Reindeer", 150.toBigDecimal(), 3, 6, 2)

        val decision = bureau.evaluate(request)

        assertEquals(
            AllocationDecision(AllocationResult.APPROVED, 150.toBigDecimal(), "Accepted but at medium risk, budget capped at 200"),
            decision,
        )
    }

    @Test
    fun shouldNotPutElfOnProbationAfterOneYearOfService() {
        val request = CraftAllocationRequest("Sprocket", "Clockwork Nutcracker", 400.toBigDecimal(), 1, 8, 1)

        val decision = bureau.evaluate(request)

        assertEquals(AllocationDecision(AllocationResult.APPROVED, 400.toBigDecimal()), decision)
    }
}
