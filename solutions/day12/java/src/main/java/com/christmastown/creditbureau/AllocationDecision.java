package com.christmastown.creditbureau;

import java.math.BigDecimal;

public record AllocationDecision(AllocationResult result, BigDecimal approvedBudget, String reason) {
    public AllocationDecision(AllocationResult result, BigDecimal approvedBudget) {
        this(result, approvedBudget, "");
    }

    public static AllocationDecision rejected() {
        return rejected("");
    }

    public static AllocationDecision rejected(String reason) {
        return new AllocationDecision(AllocationResult.REJECTED, BigDecimal.ZERO, reason);
    }

    public static AllocationDecision partial(BigDecimal cap) {
        return new AllocationDecision(AllocationResult.PARTIAL, cap, mediumRiskReason(cap));
    }

    public static AllocationDecision approvedAtMediumRisk(BigDecimal budget, BigDecimal cap) {
        return new AllocationDecision(AllocationResult.APPROVED, budget, mediumRiskReason(cap));
    }

    private static String mediumRiskReason(BigDecimal cap) {
        return "Accepted but at medium risk, budget capped at " + cap;
    }
}
