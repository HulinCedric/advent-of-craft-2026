package com.christmastown.creditbureau;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CreditBureauTest {
    private final CreditBureau bureau = new CreditBureau();

    @Test
    void shouldApproveWhenElfHasGoodRecord() {
        var request = new CraftAllocationRequest("Jingle", "Deluxe Train Set", BigDecimal.valueOf(400), 12, 8, 1);

        var decision = bureau.evaluate(request);

        assertEquals(AllocationResult.APPROVED, decision.result());
    }

    @Test
    void shouldReturnFullBudgetWhenApproved() {
        var request = new CraftAllocationRequest("Jingle", "Deluxe Train Set", BigDecimal.valueOf(400), 12, 8, 1);

        var decision = bureau.evaluate(request);

        assertEquals(BigDecimal.valueOf(400), decision.approvedBudget());
    }

    @Test
    void shouldPartiallyApproveWhenMediumRiskAndBudgetTooHigh() {
        var request = new CraftAllocationRequest("Tinker", "Robotic Reindeer", BigDecimal.valueOf(350), 3, 6, 2);

        var decision = bureau.evaluate(request);

        assertEquals(AllocationResult.PARTIAL, decision.result());
        assertEquals(BigDecimal.valueOf(200), decision.approvedBudget());
    }

    @Test
    void shouldRejectWhenElfHasPoorRecord() {
        var request = new CraftAllocationRequest("Grumble", "Experimental Snow Globe", BigDecimal.valueOf(300), 1, 2, 2);

        var decision = bureau.evaluate(request);

        assertEquals(AllocationResult.REJECTED, decision.result());
        assertEquals(BigDecimal.ZERO, decision.approvedBudget());
    }

    @Test
    void shouldRejectWhenElfDeliveredNothing() {
        var request = new CraftAllocationRequest("Grumble", "Experimental Snow Globe", BigDecimal.valueOf(100), 2, 0, 0);

        var decision = bureau.evaluate(request);

        assertEquals(AllocationResult.REJECTED, decision.result());
    }

    @Test
    void shouldRejectRehiredElfOnProbationWhateverTheirOldRecord() {
        var request = new CraftAllocationRequest("Sprocket", "Clockwork Nutcracker", BigDecimal.valueOf(400), 0, 8, 1);

        var decision = bureau.evaluate(request);

        assertEquals(AllocationResult.REJECTED, decision.result());
        assertEquals(BigDecimal.ZERO, decision.approvedBudget());
    }

    @Test
    void shouldTellRehiredElfTheyAreOnProbation() {
        var request = new CraftAllocationRequest("Sprocket", "Clockwork Nutcracker", BigDecimal.valueOf(400), 0, 8, 1);

        var decision = bureau.evaluate(request);

        assertEquals(
            new AllocationDecision(AllocationResult.REJECTED, BigDecimal.ZERO, "On probation: less than one year of service"),
            decision);
    }

    @Test
    void shouldTellMediumRiskElfTheirBudgetWasCapped() {
        var request = new CraftAllocationRequest("Tinker", "Robotic Reindeer", BigDecimal.valueOf(350), 3, 6, 2);

        var decision = bureau.evaluate(request);

        assertEquals(
            new AllocationDecision(AllocationResult.PARTIAL, BigDecimal.valueOf(200), "Accepted but at medium risk, budget capped at 200"),
            decision);
    }

    @Test
    void shouldTellMediumRiskElfTheirCapEvenWhenRequestFitsUnderIt() {
        var request = new CraftAllocationRequest("Tinker", "Robotic Reindeer", BigDecimal.valueOf(150), 3, 6, 2);

        var decision = bureau.evaluate(request);

        assertEquals(
            new AllocationDecision(AllocationResult.APPROVED, BigDecimal.valueOf(150), "Accepted but at medium risk, budget capped at 200"),
            decision);
    }

    @Test
    void shouldNotPutElfOnProbationAfterOneYearOfService() {
        var request = new CraftAllocationRequest("Sprocket", "Clockwork Nutcracker", BigDecimal.valueOf(400), 1, 8, 1);

        var decision = bureau.evaluate(request);

        assertEquals(new AllocationDecision(AllocationResult.APPROVED, BigDecimal.valueOf(400)), decision);
    }
}
